package app.thebridge.feature.arcade

import android.content.Context
import android.view.accessibility.AccessibilityManager
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.thebridge.R
import app.thebridge.ui.components.PrimaryButton
import app.thebridge.ui.components.SecondaryButton
import app.thebridge.ui.theme.BType
import app.thebridge.ui.theme.LocalBridgeColors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt

/** How a game reads its angle: up to [maxTurn] either side of straight ahead, or any direction ([maxTurn] null, wraps round). */
data class AimRange(val maxTurn: Float?)

private const val TURN_STEP = 0.05f   // about 3 degrees
private const val POWER_STEP = 0.1f

/** Steps an aim one press; full-circle aims wrap. */
fun stepAim(aim: Pair<Float, Float>, range: AimRange, turn: Int = 0, power: Int = 0): Pair<Float, Float> {
    var a = aim.first + turn * TURN_STEP
    a = if (range.maxTurn == null) ((a + PI.toFloat()).mod(2 * PI.toFloat())) - PI.toFloat() else a.coerceIn(-range.maxTurn, range.maxTurn)
    val p = ((aim.second + power * POWER_STEP) * 10).roundToInt() / 10f
    return a to p.coerceIn(0.1f, 1f)
}

/**
 * Aiming with buttons instead of a drag: turn, softer or harder, then shoot. It opens by itself with TalkBack on.
 * [value] is the aim the game draws while the pad is open (the same preview as a drag).
 */
@Composable
fun AimPad(value: Pair<Float, Float>?, onValue: (Pair<Float, Float>?) -> Unit, range: AimRange, enabled: Boolean, onShoot: (Float, Float) -> Unit, modifier: Modifier = Modifier) {
    val c = LocalBridgeColors.current
    val ctx = LocalContext.current
    val talkBack = remember { (ctx.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager)?.isTouchExplorationEnabled == true }
    var open by rememberSaveable { mutableStateOf(talkBack) }
    androidx.compose.runtime.LaunchedEffect(open) { if (open && value == null) onValue(0f to 0.5f) }
    Column(modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(stringResource(if (open) R.string.arc_aim_hide else R.string.arc_aim_buttons), style = BType.body(13, FontWeight.SemiBold), color = c.ink,
            modifier = Modifier.clickable(role = Role.Button) { open = !open; if (!open) onValue(null) }.heightIn(min = 44.dp).padding(horizontal = 12.dp, vertical = 12.dp))
        if (!open) return@Column
        val aim = value ?: return@Column
        val deg = (abs(aim.first) * 180 / PI).roundToInt()
        val dir = when {
            range.maxTurn == null -> stringResource(R.string.arc_aim_deg, ((aim.first * 180 / PI).roundToInt() + 360) % 360)
            deg == 0 -> stringResource(R.string.arc_aim_straight)
            aim.first < 0 -> stringResource(R.string.arc_aim_deg_left, deg)
            else -> stringResource(R.string.arc_aim_deg_right, deg)
        }
        Text(stringResource(R.string.arc_aim_state, dir, (aim.second * 100).roundToInt()), style = BType.body(13), color = c.mut, textAlign = TextAlign.Center,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SecondaryButton(stringResource(R.string.arc_aim_left), { onValue(stepAim(aim, range, turn = -1)) }, Modifier.weight(1f))
            SecondaryButton(stringResource(R.string.arc_aim_right), { onValue(stepAim(aim, range, turn = 1)) }, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SecondaryButton(stringResource(R.string.arc_aim_softer), { onValue(stepAim(aim, range, power = -1)) }, Modifier.weight(1f))
            SecondaryButton(stringResource(R.string.arc_aim_harder), { onValue(stepAim(aim, range, power = 1)) }, Modifier.weight(1f))
        }
        PrimaryButton(stringResource(R.string.arc_aim_shoot), { onShoot(aim.first, aim.second) }, enabled = enabled)
    }
}
