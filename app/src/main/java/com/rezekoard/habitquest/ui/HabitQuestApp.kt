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
import com.rezekoard.habitquest.data.FreeDayRepository
import com.rezekoard.habitquest.domain.Habit
import com.rezekoard.habitquest.domain.Milestone
import com.rezekoard.habitquest.domain.Milestones
import com.rezekoard.habitquest.domain.RelapseTrigger
import com.rezekoard.habitquest.domain.achievementsFor
import com.rezekoard.habitquest.domain.freeStretches
import com.rezekoard.habitquest.domain.relapsePattern
import com.rezekoard.habitquest.domain.summarizeProfile
import com.rezekoard.habitquest.notifications.AndroidReminderNotifications
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private enum class Destination(val label: String) {
    TODAY("Hari Ini"), PROGRESS("Progres"), PROFILE("Profil"),
}

/** Pages that cover the tabs. They stack, so closing one returns to whatever opened it. */
private enum class Page { CREATE, EDIT, DETAIL, MANAGE, SETTINGS, FIRST_HABIT, COUNTER_SETUP, COUNTER, RELAPSE_SAVED, COUNTER_HISTORY, COUNTER_PRIVACY }

/** Pages behind the counter's lock. */
private val CounterPages = listOf(Page.COUNTER, Page.RELAPSE_SAVED, Page.COUNTER_HISTORY, Page.COUNTER_PRIVACY)

/** Examples first, then the habit offered for each trigger. */
private fun templateAt(index: Int): HabitTemplate? = HabitTemplates.getOrNull(index) ?: RelapseTrigger.entries.getOrNull(index - HabitTemplates.size)?.let { Replacements[it]?.habit }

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
    freeDays: FreeDayRepository? = null,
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
    // The private counter. Unlocking lasts until its pages are closed or the app leaves the screen, and is never saved.
    val counter = state.counter
    var unlocked by remember { mutableStateOf(false) }
    var savedRelapseId by rememberSaveable { mutableLongStateOf(0) }
    val savedRelapse = state.relapses.find { it.id == savedRelapseId }
    var showAdd by rememberSaveable { mutableStateOf(false) }
    var showRelapse by rememberSaveable { mutableStateOf(false) }
    var relapseId by rememberSaveable { mutableStateOf<Long?>(null) }
    var showAlias by rememberSaveable { mutableStateOf(false) }
    var showDeleteCounter by rememberSaveable { mutableStateOf(false) }
    val page = stack.lastOrNull { name ->
        when (Page.valueOf(name)) {
            Page.EDIT -> editHabit != null
            Page.DETAIL -> detailHabit != null
            Page.COUNTER, Page.COUNTER_HISTORY, Page.COUNTER_PRIVACY -> counter != null
            Page.RELAPSE_SAVED -> counter != null && savedRelapse != null
            else -> true
        }
    }?.let(Page::valueOf)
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
    fun closeCounter() {
        CounterPages.forEach(::close)
        showRelapse = false; showAlias = false; showDeleteCounter = false
        pageStates.removeState("relapse")
        // Nothing about the counter may stay on screen after its pages close.
        snackbar.currentSnackbarData?.dismiss()
    }
    fun openDetail(habit: Habit, day: LocalDate) { detailHabitId = habit.id; detailDay = day.toEpochDay(); open(Page.DETAIL) }
    fun openForm(template: Int = -1) { templateIndex = template; open(Page.CREATE) }
    /** Someone without any habit yet starts from the examples. */
    fun startPlanting() = if (state.habits.isEmpty()) open(Page.FIRST_HABIT) else openForm()

    /** Saves once at a time, then reports the result. An empty message reports nothing, for pages that show the result themselves. [undo] adds "Batalkan" to a successful result. */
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
            else if (message.isEmpty()) Unit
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
    var hasDeviceLock by remember { mutableStateOf(context.hasDeviceLock()) }
    val counterLocked = counter?.locked == true && hasDeviceLock && !unlocked
    val onCounterPage = page in CounterPages
    val unlock = rememberDeviceUnlock("Buka kunci ${counter?.alias.orEmpty()}") { unlocked = true }
    val insideCounter = stack.any { Page.valueOf(it) in CounterPages }
    LaunchedEffect(insideCounter) { if (!insideCounter) unlocked = false }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { unlocked = false }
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
        hasDeviceLock = context.hasDeviceLock()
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
            closeCounter()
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
                    Page.CREATE -> CreateHabitScreen(templateAt(templateIndex), saving, onClose = { close(Page.CREATE) }) { name, category, target, unit, time, weekdays ->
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
                    Page.COUNTER_SETUP -> FreeDaysSetupScreen(hasDeviceLock, saving, onClose = { close(Page.COUNTER_SETUP) }) { alias, startedAt, locked, onToday ->
                        mutate("Penghitung belum tersimpan. Silakan coba lagi.") {
                            freeDays?.start(alias, startedAt ?: Instant.now(), locked, onToday)
                            close(Page.COUNTER_SETUP)
                            unlocked = true
                            open(Page.COUNTER)
                            "Penghitung dimulai."
                        }
                    }
                    Page.COUNTER, Page.RELAPSE_SAVED, Page.COUNTER_HISTORY, Page.COUNTER_PRIVACY -> if (counter != null) {
                        if (counter.locked && hasDeviceLock) SecureContent()
                        if (counterLocked) LockedCounterScreen(onBack = ::closeCounter, onUnlock = unlock)
                        else when (page) {
                            Page.COUNTER_HISTORY -> FreeDaysHistoryScreen(counter, state.relapses, onBack = { close(Page.COUNTER_HISTORY) }, onEdit = { relapseId = it.id; showRelapse = true })
                            Page.COUNTER_PRIVACY -> FreeDaysPrivacyScreen(
                                counter, hasDeviceLock, saving, onBack = { close(Page.COUNTER_PRIVACY) }, onAlias = { showAlias = true },
                                onChange = { next ->
                                    // Turning the lock on must not shut the page that is being used.
                                    unlocked = true
                                    scope.launch {
                                        try { freeDays?.update { next } }
                                        catch (error: CancellationException) { throw error }
                                        catch (_: Exception) { snackbar.showSnackbar("Pengaturan belum tersimpan. Silakan coba lagi.") }
                                    }
                                },
                                onDelete = { showDeleteCounter = true },
                            )
                            Page.RELAPSE_SAVED -> if (savedRelapse != null) {
                                val trigger = relapsePattern(state.relapses, ZoneId.systemDefault())?.mainTrigger
                                    ?.takeIf { trigger -> Replacements[trigger]?.let { offer -> state.activeHabits.none { it.name == offer.habit.name } } == true }
                                RelapseSavedScreen(
                                    freeStretches(counter.startedAt, state.relapses).find { it.endedBy.id == savedRelapse.id }?.days ?: 0,
                                    summaryOf(counter, state.relapses, rememberNow()), trigger, saving,
                                    onPlant = { trigger?.let { openForm(HabitTemplates.size + it.ordinal) } },
                                    onContinue = { close(Page.RELAPSE_SAVED) },
                                    onUndo = { mutate("Catatan belum dibatalkan. Silakan coba lagi.") { freeDays?.deleteRelapse(savedRelapse.id); close(Page.RELAPSE_SAVED); "Catatan dibatalkan. Hitungan sebelumnya berlanjut." } },
                                )
                            }
                            else -> FreeDaysScreen(
                                counter, state.relapses, onBack = ::closeCounter, onPrivacy = { open(Page.COUNTER_PRIVACY) },
                                onRelapse = { relapseId = null; showRelapse = true }, onHistory = { open(Page.COUNTER_HISTORY) },
                            )
                        }
                    }
                    null -> when (destination) {
                        Destination.TODAY -> TodayScreen(
                            state = state, day = shownDay,
                            onSelectDay = { selectedDay = if (it == state.date) null else it.toEpochDay() },
                            onComplete = { completeHabit(it, shownDay) },
                            // Adding to a total only applies to today; an earlier date edits its final amount.
                            onLog = { if (shownDay == state.date) progressHabitId = it.id else { correctHabitId = it.id; correctDate = shownDay.toString() } },
                            onOpen = { openDetail(it, shownDay) },
                            onCreate = ::startPlanting,
                            onAdd = { if (counter == null) showAdd = true else startPlanting() },
                            onManage = { open(Page.MANAGE) },
                            onProfile = { destinationName = Destination.PROFILE.name },
                            onCounter = { open(Page.COUNTER) },
                            notificationsAllowed = notificationsAllowed,
                            onRequestNotifications = { requestNotificationAccess() },
                        )
                        Destination.PROGRESS -> ProgressScreen(state, onOpen = ::openDetail, onCreate = ::startPlanting)
                        Destination.PROFILE -> ProfileScreen(state, onSettings = { open(Page.SETTINGS) }, onManageHabits = { open(Page.MANAGE) }, onCounter = { open(Page.COUNTER) })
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
    if (showAdd) AddChoiceSheet(onDismiss = { showAdd = false }, onHabit = { showAdd = false; startPlanting() }, onCounter = { showAdd = false; open(Page.COUNTER_SETUP) })
    // Panels of the counter follow its lock. Their unsaved text is kept and comes back after unlocking.
    if (counter != null && onCounterPage && !counterLocked) {
        if (showRelapse) pageStates.SaveableStateProvider("relapse") {
            val closeSheet = { showRelapse = false; pageStates.removeState("relapse") }
            val existing = state.relapses.find { it.id == relapseId }
            if (relapseId == null || existing != null) RelapseSheet(counter, state.relapses, existing, saving, onDismiss = closeSheet, onSave = { at, triggers, note ->
                val time = at ?: Instant.now()
                val failure = "Catatan belum tersimpan. Silakan coba lagi."
                if (existing != null) mutate(failure) { freeDays?.saveRelapse(existing.id, time, triggers, note); closeSheet(); "Catatan diperbarui." }
                else {
                    var added = 0L
                    // The newest relapse gets its own page with an undo; an older one only corrects the history.
                    val newest = state.relapses.none { it.at > time }
                    mutate(failure, undo = if (newest) null else { { freeDays?.deleteRelapse(added); "Catatan dibatalkan." } }) {
                        added = freeDays?.saveRelapse(null, time, triggers, note) ?: 0
                        closeSheet()
                        if (newest) { savedRelapseId = added; open(Page.RELAPSE_SAVED) }
                        if (newest) "" else "Catatan ditambahkan."
                    }
                }
            }, onDelete = {
                if (existing != null) mutate("Catatan belum terhapus. Silakan coba lagi.", undo = { freeDays?.saveRelapse(null, existing.at, existing.triggers, existing.note); "Catatan dikembalikan." }) {
                    freeDays?.deleteRelapse(existing.id)
                    closeSheet()
                    "Catatan dihapus."
                }
            })
        }
        if (showAlias) AliasSheet(counter.alias, saving, onDismiss = { showAlias = false }) { alias ->
            mutate("Nama belum tersimpan. Silakan coba lagi.") { freeDays?.update { it.copy(alias = alias) }; showAlias = false; "Nama di aplikasi diperbarui." }
        }
        if (showDeleteCounter) DeleteCounterSheet(saving, onDismiss = { showDeleteCounter = false }) {
            mutate("Data belum terhapus. Silakan coba lagi.") { freeDays?.deleteAll(); showDeleteCounter = false; closeCounter(); "Data penghitung dihapus." }
        }
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun HabitQuestPreview() {
    HabitQuestTheme { HabitQuestApp(HabitUiState(), { _, _ -> 0 }, { _, _, _, _, _, _ -> }) }
}
