package app.thebridge.data

import android.os.Bundle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.getAndUpdate

/**
 * Where a tapped server push should open. MainActivity offers the push's data (Android puts it on the launch intent
 * in the background, PushService does in the foreground); the signed-in shell takes it once and navigates.
 * Keys: matchId, bracketId, allianceId, open ("game" | "today"), kind ("dm").
 */
object PushLinks {
    private val keys = listOf("matchId", "bracketId", "allianceId", "open", "kind")
    private val _pending = MutableStateFlow<Map<String, String>?>(null)
    val pending = _pending.asStateFlow()

    fun offer(extras: Bundle?) { if (extras != null) offer { extras.getString(it) } }

    fun offer(get: (String) -> String?) {
        val data = keys.mapNotNull { k -> get(k)?.takeIf { it.isNotBlank() }?.let { k to it } }.toMap()
        if (data.isNotEmpty()) _pending.value = data
    }

    fun take(): Map<String, String>? = _pending.getAndUpdate { null }
}
