package io.fluin.stoic.ui

import android.Manifest
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import io.fluin.stoic.notify.ReminderPrefs
import io.fluin.stoic.notify.ReminderScheduler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import io.fluin.stoic.data.Meditation
import io.fluin.stoic.data.MeditationRepository
import io.fluin.stoic.data.markdownToAnnotated
import io.fluin.stoic.data.markdownToPlain
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.temporal.ChronoUnit

// The pager is centred on the day the app opened and reaches about 27 years either way.
private const val PAGE_COUNT = 20_001
private const val CENTER = PAGE_COUNT / 2


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeditationScreen(requestedDate: LocalDate?, onRequestHandled: () -> Unit) {
    val context = LocalContext.current
    val repository = remember { MeditationRepository.get(context) }
    val scope = rememberCoroutineScope()

    val anchor = rememberSaveable { LocalDate.now().toEpochDay() }.let(LocalDate::ofEpochDay)
    fun dateFor(page: Int): LocalDate = anchor.plusDays((page - CENTER).toLong())
    fun pageFor(date: LocalDate): Int =
        (CENTER + ChronoUnit.DAYS.between(anchor, date)).toInt().coerceIn(0, PAGE_COUNT - 1)

    val pager = rememberPagerState(initialPage = CENTER) { PAGE_COUNT }
    val loaded = remember { mutableStateMapOf<LocalDate, Meditation>() }
    var today by remember { mutableStateOf(LocalDate.now()) }
    var showReminders by rememberSaveable { mutableStateOf(false) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    val currentDate = dateFor(pager.currentPage)
    val current = loaded[currentDate]

    LifecycleResumeEffect(Unit) {
        today = LocalDate.now()
        onPauseOrDispose { }
    }

    LaunchedEffect(Unit) { repository.prefetch(LocalDate.now()) }

    // First run: ask for notifications and, if allowed, turn the daily reminder on at its default time.
    val snackbar = remember { SnackbarHostState() }
    val askNotifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) return@rememberLauncherForActivityResult
        val settings = ReminderPrefs.load(context).copy(enabled = true)
        ReminderPrefs.save(context, settings)
        ReminderScheduler.reschedule(context)
        scope.launch {
            val time = settings.time.format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))
            val result = snackbar.showSnackbar(
                "You'll get each day's meditation at $time",
                actionLabel = "Change",
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) showReminders = true
        }
    }
    LaunchedEffect(Unit) {
        if (ReminderPrefs.shouldOfferReminder(context)) {
            ReminderPrefs.markReminderOffered(context)
            if (!ReminderPrefs.load(context).enabled) {
                askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(requestedDate) {
        if (requestedDate != null) {
            pager.scrollToPage(pageFor(requestedDate))
            onRequestHandled()
        }
    }

    val bar = LocalBarColors.current

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = {
                    Text("Meditations", fontWeight = FontWeight.Bold, fontSize = 24.sp)
                },
                actions = {
                    if (currentDate != today) {
                        TextButton(
                            onClick = { scope.launch { pager.animateScrollToPage(pageFor(today)) } },
                            colors = ButtonDefaults.textButtonColors(contentColor = bar.content),
                        ) {
                            Text("TODAY", fontWeight = FontWeight.Normal)
                        }
                    }
                    IconButton(
                        enabled = current != null,
                        onClick = { current?.let { context.startActivity(shareIntent(it)) } },
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "Share")
                    }
                    IconButton(onClick = { showReminders = true }) {
                        Icon(Icons.Filled.Notifications, contentDescription = "Daily reminder")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = bar.background,
                    titleContentColor = bar.content,
                    actionIconContentColor = bar.content,
                ),
            )
        },
        bottomBar = {
            DayNavigator(
                label = if (currentDate == today) "Today" else currentDate.toString(),
                onPrevious = { scope.launch { pager.animateScrollToPage(pager.currentPage - 1) } },
                onNext = { scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } },
                onPickDate = { showDatePicker = true },
            )
        },
    ) { padding ->
        HorizontalPager(
            state = pager,
            modifier = Modifier.fillMaxSize().padding(padding),
            beyondViewportPageCount = 1,
            key = { it },
        ) { page ->
            val date = dateFor(page)
            MeditationPage(
                date = date,
                isToday = date == today,
                repository = repository,
                onLoaded = { loaded[date] = it },
            )
        }
    }

    if (showReminders) {
        ReminderSheet(onDismiss = { showReminders = false })
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = currentDate.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        scope.launch { pager.scrollToPage(pageFor(picked)) }
                    }
                    showDatePicker = false
                }) { Text("Go") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } },
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun DayNavigator(
    label: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onPickDate: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.navigationBarsPadding()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onPrevious) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous day")
                }
                TextButton(onClick = onPickDate) {
                    Text(
                        label,
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = if (label == "Today") Montserrat else RobotoMono,
                        fontWeight = FontWeight.Bold,
                    )
                }
                IconButton(onClick = onNext) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next day")
                }
            }
        }
    }
}

private sealed interface PageState {
    data object Loading : PageState
    data object Failed : PageState
    data class Ready(val meditation: Meditation) : PageState
}

@Composable
private fun MeditationPage(
    date: LocalDate,
    isToday: Boolean,
    repository: MeditationRepository,
    onLoaded: (Meditation) -> Unit,
) {
    var attempt by remember { mutableIntStateOf(0) }
    val state by produceState<PageState>(PageState.Loading, date, attempt) {
        value = PageState.Loading
        value = repository.get(date)?.let { onLoaded(it); PageState.Ready(it) } ?: PageState.Failed
    }

    // Network is often unavailable while the app is in the background; try again once it's in front.
    val latestState by rememberUpdatedState(state)
    LifecycleResumeEffect(Unit) {
        if (latestState == PageState.Failed) attempt++
        onPauseOrDispose { }
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        when (val s = state) {
            PageState.Loading -> CircularProgressIndicator(Modifier.padding(top = 96.dp))
            PageState.Failed -> Column(
                Modifier.padding(top = 96.dp, start = 32.dp, end = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    "Couldn't load this meditation. Check your connection and try again.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))
                Button(onClick = { attempt++ }, shape = RoundedCornerShape(6.dp)) {
                    Text("Retry", fontWeight = FontWeight.Bold)
                }
            }
            is PageState.Ready -> MeditationContent(s.meditation, isToday)
        }
    }
}

@Composable
private fun MeditationContent(meditation: Meditation, isToday: Boolean) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxWidth()) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    meditation.date.toString(),
                    fontFamily = RobotoMono,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (isToday) {
                    Text(
                        "TODAY",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            meditation.theme?.let {
                Spacer(Modifier.height(4.dp))
                Text(
                    it.uppercase(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                meditation.title,
                modifier = Modifier.semantics { heading() },
                fontSize = 30.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(24.dp))
            Text(
                markdownToAnnotated(meditation.description),
                fontFamily = SourceSerif,
                fontSize = 18.sp,
                lineHeight = 30.sp,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(32.dp))
        }
    }
}

private fun shareIntent(meditation: Meditation): Intent {
    val text = buildString {
        append(meditation.title).append("\n\n")
        append(markdownToPlain(meditation.description)).append("\n\n")
        append("${MeditationRepository.API_BASE}/day/${meditation.date}")
    }
    return Intent.createChooser(
        Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text),
        null,
    )
}
