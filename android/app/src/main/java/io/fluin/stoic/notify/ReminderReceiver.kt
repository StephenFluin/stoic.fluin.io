package io.fluin.stoic.notify

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import io.fluin.stoic.data.MeditationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.time.LocalDate

/** Fires at the chosen time: posts today's meditation and queues tomorrow's alarm. */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_REMIND) return
        ReminderScheduler.reschedule(context)

        val result = goAsync()
        scope.launch {
            try {
                val today = LocalDate.now()
                val repository = MeditationRepository.get(context)
                val meditation = withTimeoutOrNull(15_000) { repository.get(today) }
                Notifications.showDaily(context, today, meditation)
                withTimeoutOrNull(10_000) { repository.prefetch(today.plusDays(1)) }
            } finally {
                result.finish()
            }
        }
    }

    companion object {
        const val ACTION_REMIND = "io.fluin.stoic.action.REMIND"
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }
}

/** Restores the pending alarm after a reboot, an app update or a clock or time zone change. */
class RescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        ReminderScheduler.reschedule(context)
    }
}
