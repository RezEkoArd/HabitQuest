package com.rezekoard.habitquest.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rezekoard.habitquest.domain.Habit
import com.rezekoard.habitquest.domain.PlantStage
import com.rezekoard.habitquest.domain.completedDays
import com.rezekoard.habitquest.domain.habitsOn
import com.rezekoard.habitquest.domain.plantStage
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.util.Locale

private val Indonesian = Locale.forLanguageTag("id-ID")
private val DayAndMonth = DateTimeFormatter.ofPattern("d MMMM", Indonesian)
private val FullDay = DateTimeFormatter.ofPattern("EEEE, d MMMM", Indonesian)
private val WeekdayNames = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")

internal fun startOfWeek(date: LocalDate): LocalDate = date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

private data class WeekDay(val date: LocalDate, val habits: List<Habit>) {
    val completed: Int get() = habits.count { it.isComplete }
    val allComplete: Boolean get() = habits.isNotEmpty() && completed == habits.size
}

/** [day] is today or an earlier date of the current week. */
@Composable
fun TodayScreen(
    state: HabitUiState,
    day: LocalDate,
    onSelectDay: (LocalDate) -> Unit,
    onComplete: (Habit) -> Unit,
    onLog: (Habit) -> Unit,
    onOpen: (Habit) -> Unit,
    onCreate: () -> Unit,
    onAdd: () -> Unit,
    onManage: () -> Unit,
    onProfile: () -> Unit,
    onCounter: () -> Unit = {},
    notificationsAllowed: Boolean = true,
    onRequestNotifications: () -> Unit = {},
) {
    val week = remember(state.habits, state.history, state.date) {
        val monday = startOfWeek(state.date)
        val records = state.history.filter { it.date >= monday }
        List(7) { index -> monday.plusDays(index.toLong()).let { WeekDay(it, habitsOn(state.habits, records, it, state.date)) } }
    }
    val grown = remember(state.habits, state.history, state.date) {
        val records = state.history.groupBy { it.habitId }
        state.habits.associate { it.id to completedDays(it, records[it.id].orEmpty(), state.date) }
    }
    val isToday = day == state.date
    val counter = state.counter?.takeIf { isToday && it.onToday }
    val shown = week.first { it.date == day }

    LazyColumn(
        modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "header") { TodayHeader(state, day, onProfile) }
        item(key = "week") { WeekStrip(week, day, state.date, onSelectDay) }
        if (!notificationsAllowed && state.activeHabits.any { it.reminderTime != null }) {
            item(key = "notification-access") { NotificationNotice("Pengingat habit belum bisa muncul.", onRequestNotifications) }
        }
        if (shown.habits.isEmpty()) {
            item(key = "empty") {
                when {
                    !isToday -> EmptyGarden(PlantStage.LEAF, "Tidak ada jadwal", "Tidak ada habit yang dijadwalkan pada ${day.format(DayAndMonth)}.")
                    state.activeHabits.isEmpty() -> EmptyGarden(PlantStage.SPROUT, "Kebunmu masih kosong", "Tanam satu kebiasaan kecil untuk memulai.", "Tanam habit pertama", onCreate)
                    else -> EmptyGarden(PlantStage.BUD, "Hari istirahat", "Tidak ada jadwal hari ini. Hari istirahat tidak memutus streak.", "Lihat semua habit", onManage)
                }
            }
            if (counter != null) item(key = "counter") { CounterCard(counter, state.relapses, onCounter) }
        } else {
            item(key = "garden") { Garden(shown, isToday, grown, state.xp) }
            if (counter != null) item(key = "counter") { CounterCard(counter, state.relapses, onCounter) }
            item(key = "section") {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(if (isToday) "Rencana hari ini" else "Habit ${day.format(DayAndMonth)}", Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleLarge)
                    TextButton(onClick = onManage) { Text("Kelola") }
                }
            }
            items(shown.habits, key = { it.id }) { habit ->
                HabitCard(habit, isToday, onComplete = { onComplete(habit) }, onLog = { onLog(habit) }, onOpen = { onOpen(habit) })
            }
        }
        // Without a counter this also leads to it, so it stays available before the first habit.
        if (isToday && (state.activeHabits.isNotEmpty() || state.counter == null)) item(key = "create") { AddButton(if (state.counter == null) "Tambah" else "Tambah habit", onAdd) }
    }
}

@Composable
private fun TodayHeader(state: HabitUiState, day: LocalDate, onProfile: () -> Unit) {
    val title = when (val daysAgo = ChronoUnit.DAYS.between(day, state.date)) {
        0L -> "${greeting()}, ${state.userName}"
        1L -> "Kemarin"
        else -> "$daysAgo hari lalu"
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f)) {
            Text(day.format(FullDay).replaceFirstChar { it.titlecase(Indonesian) }, style = MaterialTheme.typography.bodyMedium, color = Muted)
            Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
        }
        Surface(onClick = onProfile, color = Sun, contentColor = OnSun, shape = CircleShape,
            modifier = Modifier.semantics { contentDescription = "Level ${state.level}, buka profil" }) {
            Box(Modifier.heightIn(min = 48.dp).padding(horizontal = 16.dp), contentAlignment = Alignment.Center) {
                Text("Level ${state.level}", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

private fun greeting(): String = when (LocalTime.now().hour) {
    in 4..10 -> "Selamat pagi"
    in 11..14 -> "Selamat siang"
    in 15..17 -> "Selamat sore"
    else -> "Selamat malam"
}

@Composable
private fun WeekStrip(week: List<WeekDay>, selected: LocalDate, today: LocalDate, onSelect: (LocalDate) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        week.forEachIndexed { index, item ->
            val isSelected = item.date == selected
            val future = item.date > today
            val status = when {
                future -> "belum tiba"
                item.habits.isEmpty() -> "tidak ada jadwal"
                else -> "${item.completed} dari ${item.habits.size} selesai"
            }
            Surface(
                selected = isSelected, onClick = { onSelect(item.date) }, enabled = !future,
                modifier = Modifier.weight(1f).semantics {
                    contentDescription = item.date.format(FullDay) + (if (item.date == today) ", hari ini" else "") + ", $status"
                },
                shape = RoundedCornerShape(16.dp),
                color = if (item.allComplete) CompleteDay else if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                contentColor = if (future) Muted else Ink,
                border = BorderStroke(2.dp, if (isSelected) Forest else Color.Transparent),
            ) {
                Column(Modifier.heightIn(min = 80.dp).padding(vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically)) {
                    Text(WeekdayNames[index], style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                    Text("${item.date.dayOfMonth}", style = MaterialTheme.typography.titleLarge, maxLines = 1, softWrap = false)
                    Text(if (item.habits.isEmpty()) "–" else "${item.completed}/${item.habits.size}", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

@Composable
internal fun NotificationNotice(text: String, onRequest: () -> Unit) {
    Surface(color = SunSoft, contentColor = OnSunSoft, shape = RoundedCornerShape(20.dp)) {
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, top = 12.dp, end = 12.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Outlined.Notifications, null)
            Column(Modifier.weight(1f)) {
                Text("Notifikasi belum aktif", style = MaterialTheme.typography.titleMedium)
                Text(text, style = MaterialTheme.typography.bodySmall)
            }
            Button(onClick = onRequest, shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = OnSunSoft, contentColor = SunSoft), modifier = Modifier.heightIn(min = 48.dp)) { Text("Izinkan") }
        }
    }
}

@Composable
private fun Garden(day: WeekDay, isToday: Boolean, grown: Map<Long, Int>, xp: Int) {
    Surface(color = DeepForest, contentColor = OnGarden, shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.fillMaxWidth().padding(vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                if (day.allComplete) (if (isToday) "Semua selesai hari ini!" else "Semua selesai!") else "${day.completed} dari ${day.habits.size} habit selesai",
                Modifier.padding(horizontal = 18.dp).semantics { heading() }, style = MaterialTheme.typography.titleLarge,
            )
            // Each date starts at its first plant instead of keeping the previous date's scroll position.
            LazyRow(Modifier.fillMaxWidth(), state = key(day.date) { rememberLazyListState() }, contentPadding = PaddingValues(horizontal = 10.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                items(day.habits, key = { it.id }) { habit ->
                    val days = grown[habit.id] ?: 0
                    val stage = plantStage(days)
                    Column(
                        Modifier.width(100.dp).padding(horizontal = 4.dp).clearAndSetSemantics { contentDescription = "Tanaman ${habit.name}: ${stage.label}, $days hari selesai" },
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Plant(stage, Modifier.size(92.dp), bright = habit.isComplete)
                        Text(habit.name, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            Row(Modifier.padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                LinearProgressIndicator(
                    progress = { (xp % 100) / 100f },
                    modifier = Modifier.weight(1f).height(10.dp).semantics { contentDescription = "Kemajuan menuju level ${xp / 100 + 2}" },
                    color = Sun, trackColor = GardenSoil, gapSize = 0.dp, drawStopIndicator = {},
                )
                Text("${xp % 100} / 100 XP", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
internal fun EmptyGarden(stage: PlantStage, title: String, text: String, action: String? = null, onAction: () -> Unit = {}) {
    Surface(color = DeepForest, contentColor = OnGarden, shape = RoundedCornerShape(28.dp)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Plant(stage, Modifier.size(168.dp))
            Spacer(Modifier.height(20.dp))
            Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(text, style = MaterialTheme.typography.bodyLarge, color = GardenMuted, textAlign = TextAlign.Center)
            if (action != null) {
                Spacer(Modifier.height(24.dp))
                Button(onClick = onAction, shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = Leaf, contentColor = OnLeaf), modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                    Text(action, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun HabitCard(habit: Habit, isToday: Boolean, onComplete: () -> Unit, onLog: () -> Unit, onOpen: () -> Unit) {
    val style = categoryStyle(habit.category)
    val amount = "${habit.progress} / ${habit.target} ${habit.unit}"
    val time = habit.reminderTime?.takeIf { isToday && !habit.isComplete }?.format(DateTimeFormatter.ofPattern("HH.mm"))
    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, Hairline)) {
        Row(Modifier.fillMaxWidth().padding(end = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                Modifier.weight(1f).clip(RoundedCornerShape(20.dp)).clickable(onClickLabel = "Buka pilihan", onClick = onOpen)
                    .semantics { contentDescription = "${habit.name}, ${habit.progress} dari ${habit.target} ${habit.unit}" + if (time == null) "" else ", pengingat $time" }
                    .padding(start = 14.dp, top = 14.dp, bottom = 14.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(Modifier.size(44.dp).background(style.tint, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                    Icon(painterResource(style.icon), null, Modifier.size(24.dp), tint = style.color)
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(habit.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    LinearProgressIndicator(
                        progress = { habit.progress.toFloat() / habit.target },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clearAndSetSemantics { },
                        color = Forest, trackColor = Hairline, gapSize = 0.dp, drawStopIndicator = {},
                    )
                    Text(if (time == null) amount else "$amount · $time", style = MaterialTheme.typography.bodySmall, color = Muted)
                }
            }
            if (habit.isComplete) {
                Surface(color = SunSoft, contentColor = OnSunSoft, shape = RoundedCornerShape(12.dp)) {
                    Text("+20 XP", Modifier.padding(horizontal = 12.dp, vertical = 8.dp), style = MaterialTheme.typography.labelLarge)
                }
            } else {
                if (habit.target > 1) {
                    OutlinedIconButton(onClick = onLog, shape = RoundedCornerShape(16.dp), border = BorderStroke(2.dp, Hairline), modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Outlined.Add, "Catat sebagian ${habit.name}", tint = Forest)
                    }
                }
                FilledIconButton(onClick = onComplete, shape = RoundedCornerShape(16.dp), modifier = Modifier.size(50.dp)) {
                    Icon(Icons.Outlined.Check, "Selesaikan ${habit.name}", Modifier.size(28.dp))
                }
            }
        }
    }
}

@Composable
private fun AddButton(text: String, onAdd: () -> Unit) {
    val outline = LocalPalette.current.dash
    TextButton(
        onClick = onAdd, shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).drawBehind {
            val stroke = 2.dp.toPx()
            drawRoundRect(
                outline, topLeft = Offset(stroke / 2, stroke / 2),
                size = Size(size.width - stroke, size.height - stroke), cornerRadius = CornerRadius(18.dp.toPx()),
                style = Stroke(stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()))),
            )
        },
    ) {
        Icon(Icons.Outlined.Add, null, Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(text)
    }
}
