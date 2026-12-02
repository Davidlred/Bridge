package app.thebridge

import app.thebridge.data.PushLinks
import app.thebridge.feature.arcade.FLEET
import app.thebridge.feature.arcade.ShipSpot
import app.thebridge.feature.arcade.shuffleFleet
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ArcadeTest {
    @Test fun shuffledFleetIsValid() {
        repeat(200) { seed ->
            val ships = shuffleFleet(Random(seed))
            assertEquals(FLEET, ships.map { it.len })
            assertTrue(ships.all { it.fits() })
            val cells = ships.flatMap { it.cells }
            assertEquals(cells.size, cells.toSet().size)
            assertTrue(cells.all { it in 0 until 100 })
        }
    }

    @Test fun shipsMustFitTheGrid() {
        assertTrue(ShipSpot(5, 0, 5, across = true).fits())
        assertFalse(ShipSpot(6, 0, 5, across = true).fits())
        assertFalse(ShipSpot(0, 9, 2, across = false).fits())
        assertEquals(listOf(12, 22, 32), ShipSpot(2, 1, 3, across = false).cells)
    }

    @Test fun aimButtonsClampOrWrap() {
        val up = app.thebridge.feature.arcade.AimRange(0.55f)
        assertEquals(0.55f, app.thebridge.feature.arcade.stepAim(0.54f to .5f, up, turn = 1).first, 1e-6f)
        assertEquals(1f, app.thebridge.feature.arcade.stepAim(0f to 1f, up, power = 1).second, 1e-6f)
        assertEquals(0.1f, app.thebridge.feature.arcade.stepAim(0f to 0.1f, up, power = -1).second, 1e-6f)
        val round = app.thebridge.feature.arcade.stepAim(3.13f to .5f, app.thebridge.feature.arcade.AimRange(null), turn = 1).first
        assertTrue(round < -3.1f)
    }

    @Test fun pushLinksKeepOnlyKnownKeysAndAreTakenOnce() {
        PushLinks.offer(mapOf("matchId" to "m1", "google.message_id" to "x", "allianceId" to "")::get)
        assertEquals(mapOf("matchId" to "m1"), PushLinks.take())
        assertNull(PushLinks.take())
        PushLinks.offer(mapOf("google.message_id" to "x")::get)
        assertNull(PushLinks.take())
    }
}
