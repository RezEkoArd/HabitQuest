package com.rezekoard.habitquest.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rezekoard.habitquest.domain.Habit
import com.rezekoard.habitquest.domain.PeriodComparison
import com.rezekoard.habitquest.domain.PeriodSlice
import com.rezekoard.habitquest.domain.PeriodSummary
import com.rezekoard.habitquest.domain.PlantStage
import com.rezekoard.habitquest.domain.comparePeriods
import com.rezekoard.habitquest.domain.slicePeriod
import com.rezekoard.habitquest.domain.summarizePeriod
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val ProgressLocale = Locale.forLanguageTag("id-ID")
private val LongMonth = DateTimeFormatter.ofPattern("MMMM yyyy", ProgressLocale)
private val DayLongMonth = DateTimeFormatter.ofPattern("d MMMM yyyy", ProgressLocale)
private val DayShortMonth = DateTimeFormatter.ofPattern("d MMM", ProgressLocale)
private val DayShortMonthYear = DateTimeFormatter.ofPattern("d MMM yyyy", ProgressLocale)
private val WeekdayAndDate = DateTimeFormatter.ofPattern("EEEE, d MMMM", ProgressLocale)
private val ShortWeekdays = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
private const val MAX_PERIODS_BACK = 120

/** "16–22 November 2026", or "30 Nov – 6 Des 2026" when the week crosses a month. */
internal fun periodLabel(start: LocalDate, end: LocalDate, monthly: Boolean): String = when {
    monthly -> start.format(LongMonth)
    start.month == end.month -> "${start.dayOfMonth}–${end.format(DayLongMonth)}"
    start.year == end.year -> "${start.format(DayShortMonth)} – ${end.format(DayShortMonthYear)}"
    else -> "${start.format(DayShortMonthYear)} – ${end.format(DayShortMonthYear)}"
}

/** Totals for all habits. Anything about a single habit lives on its detail page, opened with [onOpen]. */
@Composable
fun ProgressScreen(state: HabitUiState, onOpen: (Habit, LocalDate) -> Unit, onCreate: () -> Unit) {
    var monthly by rememberSaveable { mutableStateOf(false) }
    var offset by rememberSaveable { mutableIntStateOf(0) }
    val report = remember(state.habits, state.history, state.date, monthly, offset) { comparePeriods(state.habits, state.history, state.date, monthly, offset) }
    val slices = remember(report) { slicePeriod(state.habits, state.history, report.start, report.end, monthly, state.date) }
    val (planned, unplanned) = remember(report) {
        val records = state.history.filter { it.date in report.start..report.end }.groupBy { it.habitId }
        state.habits.map { it to summarizePeriod(listOf(it), records[it.id].orEmpty(), report.start, report.end, state.date) }.partition { it.second.scheduled > 0 }
    }
    val lastDay = minOf(report.end, state.date)

    LazyColumn(
        Modifier.widthIn(max = 600.dp).fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "title") { Text("Progres semua habit", Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge) }
        if (state.habits.isEmpty()) {
            item(key = "empty") { EmptyGarden(PlantStage.SPROUT, "Belum ada progres", "Tanam satu habit, lalu pertumbuhannya terlihat di sini.", "Tanam habit pertama", onCreate) }
            return@LazyColumn
        }
        item(key = "period") {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SegmentedChoice(listOf("Minggu", "Bulan"), if (monthly) 1 else 0) { monthly = it == 1; offset = 0 }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { offset++ }, enabled = offset < MAX_PERIODS_BACK && report.start > state.habits.minOf { it.startedOn }) { Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, "Periode sebelumnya") }
                    Text(periodLabel(report.start, report.end, monthly), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                    IconButton(onClick = { offset-- }, enabled = offset > 0) { Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, "Periode berikutnya") }
                }
            }
        }
        item(key = "overview") { Overview(report, slices, monthly, running = state.date < report.end) }
        item(key = "stats") {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Stat("${report.current.activeDays} hari", "Hari aktif", Modifier.weight(1f).fillMaxHeight())
                Stat("${report.current.xp}", "XP didapat", Modifier.weight(1f).fillMaxHeight())
            }
        }
        if (planned.isNotEmpty()) item(key = "planned") {
            HabitList("Per habit", planned, detail = { habit, summary -> "${summary.completed} dari ${summary.scheduled} hari" + if (habit.isArchived) " · Diarsipkan" else "" }) { onOpen(it, lastDay) }
        }
        if (unplanned.isNotEmpty()) item(key = "unplanned") {
            HabitList("Tanpa jadwal pada periode ini", unplanned, detail = { habit, _ ->
                if (habit.startedOn > lastDay) "Dimulai ${habit.startedOn.format(DayShortMonthYear)}" else if (habit.isArchived) "Diarsipkan" else "Tidak dijadwalkan"
            }) { onOpen(it, lastDay) }
        }
    }
}

@Composable
private fun Overview(report: PeriodComparison, slices: List<PeriodSlice>, monthly: Boolean, running: Boolean) {
    Surface(color = DeepForest, contentColor = OnGarden, shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            if (report.current.scheduled == 0) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Belum ada jadwal", style = MaterialTheme.typography.headlineSmall)
                    Text("Tidak ada target terjadwal pada periode ini.", style = MaterialTheme.typography.bodyLarge, color = GardenMuted)
                }
                return@Column
            }
            val change = report.difference
            FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalArrangement = Arrangement.spacedBy(10.dp), itemVerticalAlignment = Alignment.Bottom) {
                Column(Modifier.semantics(mergeDescendants = true) { }) {
                    // Already very large, so it keeps its size at bigger font scales.
                    val size = with(LocalDensity.current) { 52.dp.toSp() }
                    Text("${report.current.percent}%", style = MaterialTheme.typography.headlineLarge.copy(fontSize = size, lineHeight = size * 1.1f, letterSpacing = (-1.5).sp))
                    Text("${report.current.completed} dari ${report.current.scheduled} target selesai", style = MaterialTheme.typography.bodyLarge, color = GardenMuted)
                }
                if (change != null) Surface(color = if (change > 0) Sun else GardenSoil, contentColor = if (change > 0) OnSun else OnGarden, shape = RoundedCornerShape(12.dp)) {
                    Text(if (change > 0) "Naik $change poin" else if (change < 0) "Turun ${-change} poin" else "Sama", Modifier.padding(horizontal = 12.dp, vertical = 8.dp), style = MaterialTheme.typography.labelLarge)
                }
            }
            Bars(slices, monthly)
            if (change != null) {
                val unit = if (monthly) "bulan" else "minggu"
                Text("Dibanding ${report.previous.percent}% " + if (running) "pada hari yang sama $unit lalu." else "$unit sebelumnya.", style = MaterialTheme.typography.bodySmall, color = GardenMuted)
            }
        }
    }
}

@Composable
private fun Bars(slices: List<PeriodSlice>, monthly: Boolean) {
    // Labels sit under narrow bars, so they grow with the font setting only as far as the bars allow.
    val size = with(LocalDensity.current) { minOf(12.sp.toDp(), 15.dp).toSp() }
    val style = MaterialTheme.typography.labelMedium.copy(fontSize = size, lineHeight = size * 1.35f)
    Row(Modifier.fillMaxWidth().height(150.dp), horizontalArrangement = Arrangement.spacedBy(if (monthly) 8.dp else 6.dp)) {
        slices.forEach { slice ->
            val summary = slice.summary
            val name = when {
                !monthly -> slice.start.format(WeekdayAndDate)
                slice.start == slice.end -> slice.start.format(DayLongMonth)
                else -> periodLabel(slice.start, slice.end, monthly = false)
            }
            Column(
                Modifier.weight(1f).fillMaxHeight().clearAndSetSemantics { contentDescription = name + if (summary.scheduled == 0) ", tidak ada target" else ", ${summary.completed} dari ${summary.scheduled} target selesai" },
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(if (summary.scheduled == 0) "–" else "${summary.completed}/${summary.scheduled}", style = style, color = GardenMuted, maxLines = 1, softWrap = false)
                Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(GardenSoil), contentAlignment = Alignment.BottomCenter) {
                    if (summary.completed > 0) Spacer(Modifier.fillMaxWidth().fillMaxHeight(summary.completed.toFloat() / summary.scheduled).background(Leaf, RoundedCornerShape(10.dp)))
                }
                Text(
                    if (!monthly) ShortWeekdays[slice.start.dayOfWeek.value - 1] else if (slice.start == slice.end) "${slice.start.dayOfMonth}" else "${slice.start.dayOfMonth}–${slice.end.dayOfMonth}",
                    style = style, maxLines = 1, softWrap = false,
                )
            }
        }
    }
}

@Composable
private fun HabitList(title: String, rows: List<Pair<Habit, PeriodSummary>>, detail: (Habit, PeriodSummary) -> String, onOpen: (Habit) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, Modifier.padding(top = 6.dp).semantics { heading() }, style = MaterialTheme.typography.titleLarge)
        Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(24.dp), border = BorderStroke(1.dp, Hairline)) {
            Column {
                rows.forEachIndexed { index, (habit, summary) ->
                    if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = Hairline)
                    val style = categoryStyle(habit.category)
                    Row(
                        Modifier.fillMaxWidth().clickable(role = Role.Button, onClickLabel = "Buka detail") { onOpen(habit) }.heightIn(min = 72.dp).padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(Modifier.size(44.dp).background(if (habit.isArchived) ArchivedTint else style.tint, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                            Icon(painterResource(style.icon), null, Modifier.size(24.dp), tint = if (habit.isArchived) Muted else style.color)
                        }
                        Column(Modifier.weight(1f)) {
                            Text(habit.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(detail(habit, summary), style = MaterialTheme.typography.bodySmall, color = Muted)
                        }
                        if (summary.scheduled > 0) Text("${summary.percent}%", style = MaterialTheme.typography.titleLarge)
                        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = Muted)
                    }
                }
            }
        }
    }
}
