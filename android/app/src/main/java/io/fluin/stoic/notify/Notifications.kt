package io.fluin.stoic.notify

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import io.fluin.stoic.MainActivity
import io.fluin.stoic.R
import io.fluin.stoic.data.Meditation
import io.fluin.stoic.data.markdownToPlain
import java.time.LocalDate

object Notifications {
    private const val CHANNEL_DAILY = "daily"
    private const val ID_DAILY = 1

    fun ensureChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_DAILY,
            context.getString(R.string.channel_daily),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply { description = context.getString(R.string.channel_daily_desc) }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun canPost(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED &&
            NotificationManagerCompat.from(context).areNotificationsEnabled()

    fun showDaily(context: Context, date: LocalDate, meditation: Meditation?) {
        if (!canPost(context)) return
        ensureChannel(context)

        val open = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java)
                .putExtra(MainActivity.EXTRA_DATE, date.toString())
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_DAILY)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(0xFFB1934F.toInt())
            .setContentIntent(open)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)

        if (meditation != null) {
            val body = markdownToPlain(meditation.description)
            builder.setContentTitle(meditation.title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setSubText(meditation.theme)
        } else {
            builder.setContentTitle("Today's meditation is ready")
                .setContentText("Take a moment to reflect.")
        }

        try {
            NotificationManagerCompat.from(context).notify(ID_DAILY, builder.build())
        } catch (_: SecurityException) {
            // Permission revoked between the check and the post.
        }
    }
}
