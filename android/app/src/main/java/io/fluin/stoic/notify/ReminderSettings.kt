package io.fluin.stoic.notify

import android.content.Context
import java.time.LocalTime

data class ReminderSettings(val enabled: Boolean, val time: LocalTime)

object ReminderPrefs {
    private const val FILE = "reminder"
    private val DEFAULT_TIME: LocalTime = LocalTime.of(7, 0)

    fun load(context: Context): ReminderSettings {
        val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        return ReminderSettings(
            enabled = prefs.getBoolean("enabled", false),
            time = LocalTime.of(
                prefs.getInt("hour", DEFAULT_TIME.hour),
                prefs.getInt("minute", DEFAULT_TIME.minute),
            ),
        )
    }

    /** True only until the first-run reminder prompt has been shown. */
    fun shouldOfferReminder(context: Context): Boolean =
        !context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getBoolean("offered", false)

    fun markReminderOffered(context: Context) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putBoolean("offered", true).apply()
    }

    fun save(context: Context, settings: ReminderSettings) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit()
            .putBoolean("enabled", settings.enabled)
            .putInt("hour", settings.time.hour)
            .putInt("minute", settings.time.minute)
            .apply()
    }
}
