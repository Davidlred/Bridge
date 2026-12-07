package app.thebridge

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import app.thebridge.data.Appearance
import app.thebridge.feature.auth.AuthViewModel
import app.thebridge.nav.AppRoot
import app.thebridge.ui.theme.BridgeTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val auth: AuthViewModel by viewModels()
    @Inject lateinit var appearance: Appearance
    @Inject lateinit var rhythm: app.thebridge.data.RhythmStore
    @Inject lateinit var calls: app.thebridge.data.phone.ArcCalls
    @Inject lateinit var arc: app.thebridge.data.reminders.ArcReminders
    @Inject lateinit var reminders: app.thebridge.data.reminders.ReminderScheduler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) handle(intent)
        enableEdgeToEdge()
        setContent {
            // Until the setting is read the splash shows, which is black in both themes.
            val mode by appearance.mode.collectAsStateWithLifecycle(initialValue = "system")
            val dark = when (mode) { "dark" -> true; "light" -> false; else -> isSystemInDarkTheme() }
            // Status and navigation bar icons follow the app's theme, not the system's.
            LaunchedEffect(dark) {
                val bars = if (dark) SystemBarStyle.dark(Color.TRANSPARENT) else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
            }
            BridgeTheme(mode) { AppRoot(auth) }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        handle(intent)
    }

    /** A reminder's "Call" button: the alarm goes away and the call sheet opens. A tapped server push opens its screen. */
    private fun handle(intent: android.content.Intent?) {
        if (intent?.action != app.thebridge.data.reminders.ArcReminders.ACTION_CALL) { app.thebridge.data.PushLinks.offer(intent?.extras); return }
        intent.getStringExtra(app.thebridge.data.reminders.ArcReminders.EXTRA_ID)?.let { arc.dismissAlarm(it) }
        intent.getStringExtra(app.thebridge.data.reminders.ArcReminders.EXTRA_CALL)?.let { calls.call(app.thebridge.data.phone.CallTarget.Name(it)) }
    }

    /** Only recorded when the user turned on "Let Arc learn my routine". */
    override fun onResume() {
        super.onResume()
        lifecycleScope.launch { rhythm.recordOpen() }
        // Picks up "Alarms & reminders" being allowed in Settings, so Arc's reminders ring on the minute.
        lifecycleScope.launch { arc.rescheduleAll() }
        // Same for daily, streak and task reminders; also re-arms any that a phone's battery saver dropped.
        lifecycleScope.launch { reminders.reschedule() }
    }
}
