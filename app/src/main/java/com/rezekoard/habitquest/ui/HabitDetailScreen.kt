package com.rezekoard.habitquest.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rezekoard.habitquest.R
import com.rezekoard.habitquest.domain.DailyHabitProgress
import com.rezekoard.habitquest.domain.DayStatus
import com.rezekoard.habitquest.domain.Habit
import com.rezekoard.habitquest.domain.MonthlyHabitSummary
import com.rezekoard.habitquest.domain.PlantStage
import com.rezekoard.habitquest.domain.bestStreak
import com.rezekoard.habitquest.domain.completedDays
import com.rezekoard.habitquest.domain.currentStreak
import com.rezekoard.habitquest.domain.dayStatus
import com.rezekoard.habitquest.domain.plantStage
import com.rezekoard.habitquest.domain.summarizeMonth
import com.rezekoard.habitquest.domain.weekdayLabel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DetailLocale = Locale.forLanguageTag("id-ID")
private val FullDate = DateTimeFormatter.ofPattern("d MMMM yyyy", DetailLocale)
private val ShortDate = DateTimeFormatter.ofPattern("d MMMM", DetailLocale)
private val MonthAndYear = DateTimeFormatter.ofPattern("MMMM yyyy", DetailLocale)
private val MonthName = DateTimeFormatter.ofPattern("MMMM", DetailLocale)
private val CardShape = RoundedCornerShape(20.dp)

/** Everything about one habit. Opens with [initialDate] selected in the calendar. */
@Composable
internal fun HabitDetailScreen(
    state: HabitUiState, habit: Habit, initialDate: LocalDate, notificationsAllowed: Boolean,
    onBack: () -> Unit, onEdit: () -> Unit, onLog: () -> Unit, onComplete: () -> Unit,
    onCorrect: (LocalDate) -> Unit, onNote: (LocalDate) -> Unit, onReminder: () -> Unit, onArchive: () -> Unit,
) {
    val today = state.date
    var selectedKey by rememberSaveable(habit.id) { mutableLongStateOf(initialDate.toEpochDay()) }
    val selected = LocalDate.ofEpochDay(selectedKey).let { if (habit.startedOn > today) today else it.coerceIn(habit.startedOn, today) }
    val month = YearMonth.from(selected)
    val records = remember(habit, state.history, today) { state.recordsFor(habit) }
    val byDate = remember(records) { records.associateBy { it.date } }
    val summary = remember(habit, records, month, today) { summarizeMonth(habit, records, month, today) }
    val grown = remember(habit, records, today) { completedDays(habit, records, today) }
    val streaks = remember(habit, records, today) { currentStreak(habit, records, today) to bestStreak(habit, records, today) }
    fun showMonth(next: YearMonth) { selectedKey = (if (next == YearMonth.from(today)) today else next.atEndOfMonth()).toEpochDay() }

    Column(Modifier.widthIn(max = 600.dp).fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 20.dp, top = 12.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Kembali") }
            Button(onClick = onEdit, shape = RoundedCornerShape(16.dp), contentPadding = PaddingValues(horizontal = 16.dp), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = Forest), modifier = Modifier.heightIn(min = 48.dp)) {
                Icon(Icons.Outlined.Edit, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Edit habit")
            }
        }
        LazyColumn(Modifier.fillMaxWidth().weight(1f), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item(key = "plant") { PlantHeader(habit, grown) }
            if (!habit.isArchived && habit.isScheduledOn(today)) item(key = "today") { TodayProgress(habit, onLog, onComplete) }
            item(key = "stats") {
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val modifier = Modifier.weight(1f).fillMaxHeight()
                    Stat("${streaks.first} hari", "Streak berjalan", modifier)
                    Stat("${streaks.second} hari", "Streak terbaik", modifier)
                    val period = if (month == YearMonth.from(today)) "Bulan ini" else month.format(MonthName)
                    if (summary.scheduledDays == 0) Stat("–", "$period, tanpa jadwal", modifier)
                    else Stat("${summary.completionPercent}%", "$period, ${summary.completedDays} dari ${summary.scheduledDays}", modifier)
                }
            }
            item(key = "calendar") {
                Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(24.dp), border = BorderStroke(1.dp, Hairline)) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        MonthHeader(habit, month, today, summary, ::showMonth)
                        MonthGrid(habit, month, today, selected, byDate) { selectedKey = it.toEpochDay() }
                        Legend()
                        SelectedDate(habit, selected, today, byDate[selected], state.notes.find { it.habitId == habit.id && it.date == selected }?.body, { onCorrect(selected) }, { onNote(selected) })
                    }
                }
            }
            item(key = "settings") {
                RowCard {
                        val time = habit.reminderTime?.format(DateTimeFormatter.ofPattern("HH.mm"))
                        SettingRow(rememberVectorPainter(Icons.Outlined.Notifications), "Pengingat", onReminder, detail = when {
                            time == null -> "Tanpa pengingat"
                            habit.isArchived -> "$time, dihentikan selama diarsipkan"
                            !notificationsAllowed -> "$time, notifikasi belum aktif"
                            else -> "$time, ${scheduleText(habit.configuredWeekdays)}"
                        })
                        RowDivider()
                        SettingRow(painterResource(R.drawable.ic_archive), if (habit.isArchived) "Pulihkan habit" else "Arsipkan habit", onArchive, detail = if (habit.isArchived) "Aktif lagi mulai besok" else "Riwayat dan XP tetap tersimpan")
                }
            }
            item(key = "since") { Text("Dimulai ${habit.startedOn.format(FullDate)}.", style = MaterialTheme.typography.bodySmall, color = Muted) }
        }
    }
}

@Composable
private fun PlantHeader(habit: Habit, grown: Int) {
    val stage = plantStage(grown)
    val goal = PlantStage.BLOOM.fromDays
    Surface(color = DeepForest, contentColor = OnGarden, shape = RoundedCornerShape(24.dp)) {
        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Plant(stage, Modifier.size(108.dp))
            Column(Modifier.weight(1f)) {
                Text(habit.name, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
                Text("${habit.category} · " + if (habit.isArchived) "Diarsipkan" else weekdayLabel(habit.configuredWeekdays), style = MaterialTheme.typography.bodyMedium, color = GardenMuted)
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { grown.coerceAtMost(goal).toFloat() / goal }, modifier = Modifier.fillMaxWidth().height(10.dp).clearAndSetSemantics { },
                    color = Sun, trackColor = GardenSoil, gapSize = 0.dp, drawStopIndicator = {},
                )
                Spacer(Modifier.height(8.dp))
                Text(if (stage == PlantStage.BLOOM) "Mekar, $grown hari selesai" else "${stage.label}, $grown dari $goal hari menuju mekar", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun TodayProgress(habit: Habit, onLog: () -> Unit, onComplete: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface, shape = CardShape, border = BorderStroke(1.dp, Hairline)) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                Text("Hari ini", style = MaterialTheme.typography.bodySmall, color = Muted)
                Text("${habit.progress} / ${habit.target} ${habit.unit}", style = MaterialTheme.typography.titleLarge)
            }
            if (habit.isComplete) {
                Surface(color = SunSoft, contentColor = OnSunSoft, shape = RoundedCornerShape(12.dp)) { Text("+20 XP", Modifier.padding(horizontal = 12.dp, vertical = 8.dp), style = MaterialTheme.typography.labelLarge) }
            } else {
                // With a single unit left there is no amount to choose.
                val lastOne = habit.target - habit.progress == 1
                Button(onClick = if (lastOne) onComplete else onLog, shape = RoundedCornerShape(16.dp), modifier = Modifier.heightIn(min = 50.dp)) { Text(if (lastOne) "Selesaikan" else "Catat progres") }
            }
        }
    }
}

@Composable
internal fun Stat(value: String, label: String, modifier: Modifier) {
    Surface(modifier.semantics(mergeDescendants = true) { }, color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(18.dp), border = BorderStroke(1.dp, Hairline)) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(value, style = MaterialTheme.typography.headlineSmall)
            Text(label, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
    }
}

@Composable
private fun MonthHeader(habit: Habit, month: YearMonth, today: LocalDate, summary: MonthlyHabitSummary, onMonth: (YearMonth) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { onMonth(month.minusMonths(1)) }, enabled = month > YearMonth.from(habit.startedOn)) { Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, "Bulan sebelumnya") }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(month.format(MonthAndYear), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Text("Total ${summary.totalAmount} ${habit.unit}", style = MaterialTheme.typography.bodySmall, color = Muted, textAlign = TextAlign.Center)
        }
        IconButton(onClick = { onMonth(month.plusMonths(1)) }, enabled = month < YearMonth.from(today)) { Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, "Bulan berikutnya") }
    }
}

@Composable
private fun MonthGrid(habit: Habit, month: YearMonth, today: LocalDate, selected: LocalDate, byDate: Map<LocalDate, DailyHabitProgress>, onSelect: (LocalDate) -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth().clearAndSetSemantics { }) {
            listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min").forEach { Text(it, Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, color = Muted, textAlign = TextAlign.Center, maxLines = 1, softWrap = false) }
        }
        Spacer(Modifier.height(6.dp))
        val offset = month.atDay(1).dayOfWeek.value - 1
        repeat((offset + month.lengthOfMonth() + 6) / 7) { week ->
            Row(Modifier.fillMaxWidth()) {
                repeat(7) { weekday ->
                    val number = week * 7 + weekday - offset + 1
                    if (number !in 1..month.lengthOfMonth()) Spacer(Modifier.weight(1f).height(48.dp))
                    else month.atDay(number).let { date ->
                        DayCell(date, dayStatus(habit, date, today, byDate[date]), date == selected, enabled = date <= today && date >= habit.startedOn, Modifier.weight(1f)) { onSelect(date) }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(date: LocalDate, status: DayStatus, isSelected: Boolean, enabled: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(13.dp)
    Box(
        modifier.height(48.dp).clip(RoundedCornerShape(16.dp)).clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .border(3.dp, if (isSelected) Sun else Color.Transparent, RoundedCornerShape(16.dp)).padding(4.dp)
            .semantics(mergeDescendants = true) { contentDescription = "${date.format(FullDate)}, ${status.label}"; selected = isSelected }
            .statusMark(status, shape, 13.dp, LocalPalette.current),
        contentAlignment = Alignment.Center,
    ) {
        Text("${date.dayOfMonth}", style = MaterialTheme.typography.labelLarge, maxLines = 1, softWrap = false, color = when {
            status == DayStatus.COMPLETE -> OnForest
            status in listOf(DayStatus.PARTIAL, DayStatus.MISSED, DayStatus.TODAY_EMPTY) -> Ink
            enabled -> Muted
            else -> Muted.copy(alpha = .55f)
        })
    }
}

/** Filled, outlined, or dashed, so a status never depends on colour alone. */
private fun Modifier.statusMark(status: DayStatus, shape: Shape, corner: Dp, colors: Palette): Modifier = when (status) {
    DayStatus.COMPLETE -> background(colors.forest, shape)
    DayStatus.PARTIAL -> background(colors.completeDay, shape).border(2.dp, colors.forest, shape)
    DayStatus.MISSED -> drawBehind {
        val stroke = 2.dp.toPx()
        drawRoundRect(colors.missedDay, Offset(stroke / 2, stroke / 2), Size(size.width - stroke, size.height - stroke), CornerRadius(corner.toPx()),
            Stroke(stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))))
    }
    else -> this
}

@Composable
private fun Legend() {
    FlowRow(Modifier.clearAndSetSemantics { }, horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(DayStatus.COMPLETE, DayStatus.PARTIAL, DayStatus.MISSED).forEach { status ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Spacer(Modifier.size(16.dp).statusMark(status, RoundedCornerShape(5.dp), 5.dp, LocalPalette.current))
                Text(status.label, style = MaterialTheme.typography.bodySmall, color = Muted)
            }
        }
    }
}

@Composable
private fun SelectedDate(habit: Habit, date: LocalDate, today: LocalDate, record: DailyHabitProgress?, note: String?, onCorrect: () -> Unit, onNote: () -> Unit) {
    val status = dayStatus(habit, date, today, record)
    val worked = (record?.amount ?: 0) > 0
    Surface(color = Canvas, shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(date.format(ShortDate) + if (date == today) ", hari ini" else "", style = MaterialTheme.typography.titleMedium)
                Text(if (status == DayStatus.REST || status == DayStatus.ARCHIVED) status.label else "${record?.amount ?: 0} / ${record?.target ?: habit.planOn(date).target} ${habit.unit}", style = MaterialTheme.typography.titleMedium)
            }
            Text(note ?: "Belum ada catatan.", style = MaterialTheme.typography.bodyMedium, color = if (note == null) Muted else Ink)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (habit.isScheduledOn(date) || worked) DateAction("Koreksi", onCorrect, Modifier.weight(1f))
                DateAction(if (note == null) "Tambah catatan" else "Edit catatan", onNote, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DateAction(text: String, onClick: () -> Unit, modifier: Modifier) {
    OutlinedButton(onClick = onClick, shape = RoundedCornerShape(14.dp), border = BorderStroke(2.dp, FieldBorder), contentPadding = PaddingValues(horizontal = 8.dp), modifier = modifier.heightIn(min = 48.dp)) {
        Text(text, textAlign = TextAlign.Center)
    }
}
