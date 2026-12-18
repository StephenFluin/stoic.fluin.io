package io.fluin.stoic.ui

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import io.fluin.stoic.data.MeditationRepository
import io.fluin.stoic.notify.Notifications
import io.fluin.stoic.notify.ReminderPrefs
import io.fluin.stoic.notify.ReminderScheduler
import io.fluin.stoic.notify.ReminderSettings
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderSheet(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var settings by remember { mutableStateOf(ReminderPrefs.load(context)) }
    var canNotify by remember { mutableStateOf(Notifications.canPost(context)) }
    var exactAllowed by remember { mutableStateOf(ReminderScheduler.canUseExactAlarms(context)) }
    var pickingTime by remember { mutableStateOf(false) }

    fun update(next: ReminderSettings) {
        settings = next
        ReminderPrefs.save(context, next)
        ReminderScheduler.reschedule(context)
    }

    LifecycleResumeEffect(Unit) {
        canNotify = Notifications.canPost(context)
        exactAllowed = ReminderScheduler.canUseExactAlarms(context)
        ReminderScheduler.reschedule(context)
        onPauseOrDispose { }
    }

    val askPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        canNotify = Notifications.canPost(context)
        if (granted) update(settings.copy(enabled = true))
    }

    val itemColors = ListItemDefaults.colors(containerColor = Color.Transparent)

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(Modifier.navigationBarsPadding().padding(bottom = 16.dp)) {
            Text(
                "Daily reminder",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            Spacer(Modifier.height(8.dp))

            ListItem(
                supportingContent = { Text("Shows that day's meditation in the notification") },
                trailingContent = {
                    Switch(
                        checked = settings.enabled,
                        onCheckedChange = { on ->
                            when {
                                !on -> update(settings.copy(enabled = false))
                                Notifications.canPost(context) -> update(settings.copy(enabled = true))
                                else -> askPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                    )
                },
                colors = itemColors,
            ) { Text("Notify me each day") }

            ListItem(
                trailingContent = {
                    Text(
                        settings.time.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                },
                modifier = Modifier.clickable { pickingTime = true },
                colors = itemColors,
            ) { Text("Time") }

            if (!canNotify) {
                Notice(
                    text = "Notifications are turned off for this app.",
                    action = "Settings",
                    onAction = {
                        context.startActivity(
                            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                        )
                    },
                )
            } else if (settings.enabled && !exactAllowed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Notice(
                    text = "Allow alarms so the reminder arrives right on time. Without it, Android may deliver it up to an hour late.",
                    action = "Allow",
                    onAction = {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                Uri.parse("package:${context.packageName}"),
                            ),
                        )
                    },
                )
            }

            if (canNotify) {
                TextButton(
                    modifier = Modifier.padding(horizontal = 12.dp),
                    onClick = {
                        scope.launch {
                            val today = LocalDate.now()
                            val meditation = MeditationRepository.get(context).get(today)
                            Notifications.showDaily(context, today, meditation)
                        }
                    },
                ) { Text("Send a test notification") }
            }
        }
    }

    if (pickingTime) {
        val state = rememberTimePickerState(
            initialHour = settings.time.hour,
            initialMinute = settings.time.minute,
            is24Hour = DateFormat.is24HourFormat(context),
        )
        AlertDialog(
            onDismissRequest = { pickingTime = false },
            title = { Text("Reminder time") },
            text = { TimePicker(state = state) },
            confirmButton = {
                TextButton(onClick = {
                    update(settings.copy(time = LocalTime.of(state.hour, state.minute)))
                    pickingTime = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { pickingTime = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun Notice(text: String, action: String, onAction: () -> Unit) {
    ListItem(
        trailingContent = { TextButton(onClick = onAction) { Text(action) } },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
