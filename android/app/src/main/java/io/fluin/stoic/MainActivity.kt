package io.fluin.stoic

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.fluin.stoic.notify.Notifications
import io.fluin.stoic.notify.ReminderScheduler
import io.fluin.stoic.ui.MeditationScreen
import io.fluin.stoic.ui.StoicTheme
import java.time.LocalDate

class MainActivity : ComponentActivity() {

    /** A day to jump to, set when the app is opened from a notification. */
    private var requestedDate by mutableStateOf<LocalDate?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        // The header bar is charcoal in both themes, so status bar icons are always light.
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        Notifications.ensureChannel(this)
        ReminderScheduler.reschedule(this)
        if (savedInstanceState == null) requestedDate = intent.requestedDate()

        setContent {
            StoicTheme {
                MeditationScreen(
                    requestedDate = requestedDate,
                    onRequestHandled = { requestedDate = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.requestedDate()?.let { requestedDate = it }
    }

    private fun Intent.requestedDate(): LocalDate? =
        getStringExtra(EXTRA_DATE)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

    companion object {
        const val EXTRA_DATE = "date"
    }
}
