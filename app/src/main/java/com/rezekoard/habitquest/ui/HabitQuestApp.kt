package com.rezekoard.habitquest.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.rezekoard.habitquest.R
import com.rezekoard.habitquest.domain.Habit
import com.rezekoard.habitquest.domain.Milestone
import com.rezekoard.habitquest.domain.Milestones
import com.rezekoard.habitquest.domain.achievementsFor
import com.rezekoard.habitquest.domain.summarizeProfile
import com.rezekoard.habitquest.notifications.AndroidReminderNotifications
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private enum class Destination(val label: String) {
    TODAY("Hari Ini"), PROGRESS("Progres"), PROFILE("Profil"),
}

/** Pages that cover the tabs. They stack, so closing one returns to whatever opened it. */
private enum class Page { CREATE, EDIT, DETAIL, MANAGE, SETTINGS, FIRST_HABIT }

@Composable
fun HabitQuestApp(
    state: HabitUiState,
    onAdvance: suspend (Long, Int) -> Int,
    onAddHabit: suspend (String, String, Int, String, LocalTime?, Int) -> Unit,
    onUpdateReminder: suspend (Long, LocalTime?) -> Unit = { _, _ -> },
    onSyncReminders: suspend () -> Unit = {},
    requestedHabitId: Long? = null,
    onReminderHandled: () -> Unit = {},
    onEditHabit: suspend (Long, String, String, Int, Int) -> Unit = { _, _, _, _, _ -> },
    onArchiveHabit: suspend (Long, Boolean) -> Unit = { _, _ -> },
    onCorrectProgress: suspend (Long, LocalDate, Int) -> Int = { _, _, _ -> 0 },
    onEditName: suspend (String) -> Unit = {},
    onExportBackup: suspend (Uri) -> Unit = {},
    onRequestRestore: () -> Unit = {},
    onSaveNote: suspend (Long, LocalDate, String) -> Unit = { _, _, _ -> },
    onReorderHabits: suspend (List<Long>) -> Unit = {},
    theme: ThemeMode = ThemeMode.SYSTEM,
    onTheme: (ThemeMode) -> Unit = {},
    justWelcomed: Boolean = false,
) {
    var destinationName by rememberSaveable { mutableStateOf(Destination.TODAY.name) }
    val destination = Destination.valueOf(destinationName)
    var stack by rememberSaveable { mutableStateOf(if (justWelcomed) listOf(Page.FIRST_HABIT.name) else listOf()) }
    var saving by remember { mutableStateOf(false) }
    var templateIndex by rememberSaveable { mutableIntStateOf(-1) }
    var detailHabitId by rememberSaveable { mutableStateOf<Long?>(null) }
    var detailDay by rememberSaveable { mutableLongStateOf(state.date.toEpochDay()) }
    var editHabitId by rememberSaveable { mutableStateOf<Long?>(null) }
    val editHabit = state.habits.find { it.id == editHabitId }
    val detailHabit = state.habits.find { it.id == detailHabitId }
    val page = stack.lastOrNull()?.let(Page::valueOf)?.takeUnless { (it == Page.EDIT && editHabit == null) || (it == Page.DETAIL && detailHabit == null) }
    // Bottom panels.
    var progressHabitId by rememberSaveable { mutableStateOf<Long?>(null) }
    var reminderHabitId by rememberSaveable { mutableStateOf<Long?>(null) }
    var archiveHabitId by rememberSaveable { mutableStateOf<Long?>(null) }
    var correctHabitId by rememberSaveable { mutableStateOf<Long?>(null) }
    var correctDate by rememberSaveable { mutableStateOf(LocalDate.now().toString()) }
    var noteHabitId by rememberSaveable { mutableStateOf<Long?>(null) }
    var noteDate by rememberSaveable { mutableStateOf(state.date.toString()) }
    var showName by rememberSaveable { mutableStateOf(false) }
    var showTheme by rememberSaveable { mutableStateOf(false) }
    // Null follows today across midnight; only earlier days of the current week can be chosen.
    var selectedDay by rememberSaveable { mutableStateOf<Long?>(null) }
    val shownDay = selectedDay?.let(LocalDate::ofEpochDay)?.takeIf { it >= startOfWeek(state.date) && it < state.date } ?: state.date
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val pageStates = rememberSaveableStateHolder()

    fun open(next: Page) { stack = stack - next.name + next.name }
    fun close(closing: Page) {
        stack = stack - closing.name
        pageStates.removeState(closing.name)
    }
    fun openDetail(habit: Habit, day: LocalDate) { detailHabitId = habit.id; detailDay = day.toEpochDay(); open(Page.DETAIL) }
    fun openForm(template: Int = -1) { templateIndex = template; open(Page.CREATE) }
    /** Someone without any habit yet starts from the examples. */
    fun startPlanting() = if (state.habits.isEmpty()) open(Page.FIRST_HABIT) else openForm()

    /** Saves once at a time, then reports the result. [undo] adds "Batalkan" to a successful result. */
    fun mutate(failure: String = "Perubahan belum tersimpan. Silakan coba lagi.", undo: (suspend () -> String)? = null, onFailure: () -> Unit = {}, block: suspend () -> String) {
        if (saving) { onFailure(); return }
        saving = true
        scope.launch {
            val message = try { block() }
            catch (error: CancellationException) { throw error }
            catch (_: Exception) { null }
            finally { saving = false }
            // Show the newest result at once so "Batalkan" always refers to the last change.
            snackbar.currentSnackbarData?.dismiss()
            if (message == null) { onFailure(); snackbar.showSnackbar(failure) }
            else if (undo == null) snackbar.showSnackbar(message)
            else if (snackbar.showSnackbar(message, actionLabel = "Batalkan", duration = SnackbarDuration.Long) == SnackbarResult.ActionPerformed) mutate(block = undo)
        }
    }
    val progressFailure = "Progres belum tersimpan. Silakan coba lagi."
    fun completeHabit(habit: Habit, date: LocalDate) = mutate(
        failure = progressFailure,
        undo = { onCorrectProgress(habit.id, date, habit.progress); "Dibatalkan. Progres kembali ke ${habit.progress} ${habit.unit}." },
    ) {
        val earnedXp = onCorrectProgress(habit.id, date, habit.target)
        "${habit.name} selesai." + if (earnedXp > 0) " +$earnedXp XP" else ""
    }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) mutate("Backup belum tersimpan. Silakan coba lagi.") { onExportBackup(uri); "Backup berhasil disimpan." }
    }
    val context = LocalContext.current
    val preview = LocalInspectionMode.current
    val notificationAccess = remember(context, preview) { if (preview) null else AndroidReminderNotifications(context.applicationContext) }
    var notificationsAllowed by remember { mutableStateOf(preview || notificationAccess?.enabled() == true) }
    val openNotificationSettings = {
        context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        notificationsAllowed = notificationAccess?.enabled() == true
        scope.launch {
            onSyncReminders()
            if (!notificationsAllowed) {
                val result = snackbar.showSnackbar("Habit tetap tersimpan. Izinkan notifikasi untuk menerima pengingat.", actionLabel = "Pengaturan")
                if (result == SnackbarResult.ActionPerformed) openNotificationSettings()
            }
        }
    }
    val requestNotificationAccess = {
        if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            openNotificationSettings()
        }
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        if (!preview) {
            notificationsAllowed = notificationAccess?.enabled() == true
            scope.launch { onSyncReminders() }
        }
    }
    LaunchedEffect(requestedHabitId, state.date, state.habits) {
        if (requestedHabitId != null && state.date == LocalDate.now()) {
            destinationName = Destination.TODAY.name
            selectedDay = null
            // Forms and notes may hold unsaved text, so they stay open underneath.
            listOf(Page.DETAIL, Page.MANAGE, Page.SETTINGS).forEach(::close)
            correctHabitId = null
            reminderHabitId = null
            progressHabitId = state.habits.find { it.id == requestedHabitId && !it.isComplete && !it.isArchived && it.isScheduledOn(state.date) }?.id
            onReminderHandled()
        }
    }

    val badges = remember(state.habits, state.history, state.date) { achievementsFor(summarizeProfile(state.habits, state.history, state.date)) }
    val reached = Milestones(state.level, badges.filter { it.isUnlocked }.map { it.id }.toSet())
    var seenLevel by rememberSaveable { mutableIntStateOf(reached.level) }
    var seenBadges by rememberSaveable { mutableStateOf(reached.badges.toList()) }
    var celebrations by rememberSaveable { mutableStateOf(listOf<Milestone>()) }
    LaunchedEffect(reached) {
        // An undo can take a milestone away again before its celebration is closed.
        celebrations = celebrations.filter(reached::includes) + reached.since(Milestones(seenLevel, seenBadges.toSet()), badges.map { it.id })
        seenLevel = reached.level
        seenBadges = reached.badges.toList()
    }
    val milestone = celebrations.firstOrNull()
    val finishCelebration = { celebrations = celebrations.drop(1) }

    BackHandler(enabled = milestone != null || page != null || destination != Destination.TODAY) {
        when {
            milestone != null -> finishCelebration()
            page == null -> destinationName = Destination.TODAY.name
            !saving -> close(page)
        }
    }

    Scaffold(
        containerColor = milestone?.background ?: Canvas,
        contentColor = milestone?.foreground ?: Ink,
        bottomBar = {
            if (milestone != null) CelebrationButton(finishCelebration)
            else if (page == null) Surface(color = MaterialTheme.colorScheme.surface) {
                Column {
                    HorizontalDivider(color = Hairline)
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                        Destination.entries.forEach { item ->
                            NavigationBarItem(
                                selected = destination == item,
                                onClick = { destinationName = item.name; if (item == Destination.TODAY) selectedDay = null },
                                icon = {
                                    when (item) {
                                        Destination.TODAY -> Icon(Icons.Outlined.Home, null)
                                        Destination.PROGRESS -> Icon(painterResource(R.drawable.ic_chart), null)
                                        Destination.PROFILE -> Icon(Icons.Outlined.Person, null)
                                    }
                                },
                                label = { Text(item.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Forest, selectedTextColor = Forest,
                                    indicatorColor = SoftGreen, unselectedIconColor = Muted, unselectedTextColor = Muted,
                                ),
                            )
                        }
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding), contentAlignment = Alignment.TopCenter) {
            if (milestone != null) CelebrationScreen(milestone, state.xp, badges, finishCelebration)
            else pageStates.SaveableStateProvider(page?.name ?: destination.name) {
                when (page) {
                    Page.CREATE -> CreateHabitScreen(HabitTemplates.getOrNull(templateIndex), saving, onClose = { close(Page.CREATE) }) { name, category, target, unit, time, weekdays ->
                        mutate("Habit belum tersimpan. Silakan coba lagi.") {
                            onAddHabit(name, category, target, unit, time, weekdays)
                            close(Page.CREATE)
                            close(Page.FIRST_HABIT)
                            if (time != null && !notificationsAllowed) requestNotificationAccess()
                            "$name ditanam. Selamat memulai!"
                        }
                    }
                    Page.EDIT -> if (editHabit != null) EditHabitScreen(editHabit, saving, onClose = { close(Page.EDIT) }) { name, category, target, weekdays ->
                        mutate {
                            onEditHabit(editHabit.id, name, category, target, weekdays)
                            close(Page.EDIT)
                            "Habit diperbarui. Target dan hari baru berlaku mulai besok."
                        }
                    }
                    Page.DETAIL -> if (detailHabit != null) HabitDetailScreen(
                        state, detailHabit, LocalDate.ofEpochDay(detailDay), notificationsAllowed,
                        onBack = { close(Page.DETAIL) },
                        onEdit = { editHabitId = detailHabit.id; open(Page.EDIT) },
                        onLog = { progressHabitId = detailHabit.id },
                        onComplete = { completeHabit(detailHabit, state.date) },
                        onCorrect = { correctHabitId = detailHabit.id; correctDate = it.toString() },
                        onNote = { noteHabitId = detailHabit.id; noteDate = it.toString() },
                        onReminder = { reminderHabitId = detailHabit.id },
                        onArchive = { archiveHabitId = detailHabit.id },
                    )
                    Page.MANAGE -> ManageHabitsScreen(
                        state.habits, saving, onBack = { close(Page.MANAGE) },
                        onOpen = { openDetail(it, state.date) },
                        onRestore = { archiveHabitId = it.id },
                        onCreate = ::startPlanting,
                        onReorder = { ids, putBack -> mutate("Urutan belum tersimpan. Silakan coba lagi.", onFailure = putBack) { onReorderHabits(ids); "Urutan habit tersimpan." } },
                    )
                    Page.SETTINGS -> SettingsScreen(
                        state.userName, theme, notificationsAllowed, onBack = { close(Page.SETTINGS) },
                        onName = { showName = true }, onTheme = { showTheme = true },
                        onNotifications = { requestNotificationAccess() },
                        onExport = { if (!saving) exportLauncher.launch("habitquest-backup-${state.date}.json") },
                        onRestore = { if (!saving) onRequestRestore() },
                    )
                    Page.FIRST_HABIT -> FirstHabitScreen(state.userName, onBack = { close(Page.FIRST_HABIT) }, onPick = { openForm(it) }, onBlank = { openForm() })
                    null -> when (destination) {
                        Destination.TODAY -> TodayScreen(
                            state = state, day = shownDay,
                            onSelectDay = { selectedDay = if (it == state.date) null else it.toEpochDay() },
                            onComplete = { completeHabit(it, shownDay) },
                            // Adding to a total only applies to today; an earlier date edits its final amount.
                            onLog = { if (shownDay == state.date) progressHabitId = it.id else { correctHabitId = it.id; correctDate = shownDay.toString() } },
                            onOpen = { openDetail(it, shownDay) },
                            onCreate = ::startPlanting,
                            onManage = { open(Page.MANAGE) },
                            onProfile = { destinationName = Destination.PROFILE.name },
                            notificationsAllowed = notificationsAllowed,
                            onRequestNotifications = { requestNotificationAccess() },
                        )
                        Destination.PROGRESS -> ProgressScreen(state, onOpen = ::openDetail, onCreate = ::startPlanting)
                        Destination.PROFILE -> ProfileScreen(state, onSettings = { open(Page.SETTINGS) }, onManageHabits = { open(Page.MANAGE) })
                    }
                }
            }
        }
    }

    state.habits.find { it.id == progressHabitId }?.let { habit ->
        LogProgressSheet(habit, saving, onDismiss = { progressHabitId = null }) { amount ->
            mutate(progressFailure) {
                val earnedXp = onAdvance(habit.id, amount)
                progressHabitId = null
                if (earnedXp > 0) "Target tercapai! +$earnedXp XP untuk langkah baikmu." else "Progres tersimpan. Lanjutkan ritmemu!"
            }
        }
    }
    state.habits.find { it.id == correctHabitId }?.let { habit ->
        val date = LocalDate.parse(correctDate)
        CorrectProgressSheet(habit, date, state.recordsFor(habit).find { it.date == date }, saving, onDismiss = { correctHabitId = null }) { amount ->
            mutate(progressFailure) {
                val delta = onCorrectProgress(habit.id, date, amount)
                correctHabitId = null
                "Progres dikoreksi." + if (delta == 0) " XP tetap." else " XP disesuaikan ${if (delta > 0) "+" else ""}$delta."
            }
        }
    }
    state.habits.find { it.id == noteHabitId }?.let { habit ->
        val date = LocalDate.parse(noteDate)
        val note = state.notes.find { it.habitId == habit.id && it.date == date }?.body.orEmpty()
        HabitNoteSheet(habit.name, date, note, saving, onDismiss = { noteHabitId = null }) { body ->
            val failure = "Catatan belum tersimpan. Silakan coba lagi."
            if (body.isBlank()) mutate(failure, undo = { onSaveNote(habit.id, date, note); "Catatan dikembalikan." }) { onSaveNote(habit.id, date, ""); noteHabitId = null; "Catatan dihapus." }
            else mutate(failure) { onSaveNote(habit.id, date, body); noteHabitId = null; "Catatan tersimpan." }
        }
    }
    state.habits.find { it.id == reminderHabitId }?.let { habit ->
        ReminderSheet(habit, saving, onDismiss = { reminderHabitId = null }) { time ->
            mutate("Pengingat belum tersimpan. Silakan coba lagi.") {
                onUpdateReminder(habit.id, time)
                reminderHabitId = null
                if (time != null && !notificationsAllowed) requestNotificationAccess()
                if (time == null) "Pengingat dimatikan." else "Jam pengingat tersimpan."
            }
        }
    }
    state.habits.find { it.id == archiveHabitId }?.let { habit ->
        ArchiveHabitSheet(habit, saving, onDismiss = { archiveHabitId = null }) {
            mutate { onArchiveHabit(habit.id, !habit.isArchived); archiveHabitId = null; if (habit.isArchived) "Habit dipulihkan. Jadwal mulai besok." else "Habit diarsipkan." }
        }
    }
    if (showName) NameSheet(state.userName, saving, onDismiss = { showName = false }) { name ->
        mutate("Nama belum tersimpan. Silakan coba lagi.") { onEditName(name); showName = false; "Nama panggilan diperbarui." }
    }
    if (showTheme) ThemeSheet(theme, onDismiss = { showTheme = false }) { onTheme(it); showTheme = false }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun HabitQuestPreview() {
    HabitQuestTheme { HabitQuestApp(HabitUiState(), { _, _ -> 0 }, { _, _, _, _, _, _ -> }) }
}
