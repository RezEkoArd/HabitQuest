package com.rezekoard.habitquest.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rezekoard.habitquest.domain.DailyHabitProgress
import com.rezekoard.habitquest.domain.Habit
import com.rezekoard.habitquest.domain.weekdayLabel
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val SheetDate = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("id-ID"))
private const val NOTE_LIMIT = 2_000

internal fun scheduleText(weekdays: Int): String = if (weekdays == 127) "setiap hari" else "setiap " + weekdayLabel(weekdays).replace(" · ", ", ")

/** Shared bottom panel. While [canDismiss] is false, swiping down or tapping outside keeps it open. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HabitSheet(title: String, subtitle: String?, onDismiss: () -> Unit, canDismiss: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    val dismissible by rememberUpdatedState(canDismiss)
    val confirm = remember { { value: SheetValue -> value != SheetValue.Hidden || dismissible } }
    ModalBottomSheet(
        onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true, confirmValueChange = confirm),
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
    ) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
                if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Muted)
            }
            content()
        }
    }
}

@Composable
private fun QuickButton(text: String, onClick: () -> Unit, modifier: Modifier, enabled: Boolean) {
    Button(
        onClick = onClick, enabled = enabled, shape = RoundedCornerShape(16.dp), contentPadding = PaddingValues(horizontal = 8.dp),
        colors = ButtonDefaults.buttonColors(containerColor = SoftGreen, contentColor = OnSoftGreen), modifier = modifier.heightIn(min = 48.dp),
    ) { Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center) }
}

@Composable
internal fun LogProgressSheet(habit: Habit, saving: Boolean, onDismiss: () -> Unit, onSave: (Int) -> Unit) {
    val remaining = (habit.target - habit.progress).coerceAtLeast(1)
    var amount by rememberSaveable(habit.id) { mutableStateOf("1") }
    val number = amount.toIntOrNull()?.takeIf { it >= 1 }
    val total = (habit.progress.toLong() + (number ?: 0)).coerceAtMost(habit.target.toLong()).toInt()
    val quick = quickAmount(habit.target)
    HabitSheet(habit.name, "Sudah ${habit.progress} dari ${habit.target} ${habit.unit}", onDismiss, canDismiss = !saving) {
        AmountStepper(amount, { amount = it }, 1..remaining, habit.unit, "Tambah ${habit.unit}", prefix = "+", enabled = !saving)
        if (remaining > 1) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (quick < remaining) QuickButton("+$quick", { amount = ((number ?: 0) + quick).coerceAtMost(remaining).toString() }, Modifier.weight(1f), !saving)
            QuickButton("Sisa $remaining", { amount = remaining.toString() }, Modifier.weight(1f), !saving)
            QuickButton("Ulang", { amount = "1" }, Modifier.weight(1f), !saving)
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LinearProgressIndicator(
                progress = { total.toFloat() / habit.target }, modifier = Modifier.fillMaxWidth().height(12.dp).clearAndSetSemantics { },
                color = Forest, trackColor = Hairline, gapSize = 0.dp, drawStopIndicator = {},
            )
            FlowRow(Modifier.fillMaxWidth().semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("$total / ${habit.target} ${habit.unit}", style = MaterialTheme.typography.labelLarge)
                Text(
                    when { number == null -> "Isi minimal 1."; total >= habit.target -> "Target tercapai, +20 XP"; else -> "${habit.target - total} lagi untuk +20 XP" },
                    style = MaterialTheme.typography.bodyMedium, color = if (number == null) MaterialTheme.colorScheme.error else Muted,
                )
            }
        }
        PrimaryButton(if (saving) "Menyimpan…" else "Simpan progres", { number?.let { onSave(it.coerceAtMost(remaining)) } }, enabled = number != null && !saving)
    }
}

@Composable
internal fun CorrectProgressSheet(habit: Habit, date: LocalDate, record: DailyHabitProgress?, saving: Boolean, onDismiss: () -> Unit, onSave: (Int) -> Unit) {
    val target = record?.target ?: habit.planOn(date).target
    val previous = record?.amount ?: 0
    var amount by rememberSaveable(habit.id, date.toString()) { mutableStateOf(previous.toString()) }
    val number = amount.toIntOrNull()?.takeIf { it in 0..target }
    HabitSheet("Koreksi progres", "${habit.name}, ${date.format(SheetDate)}", onDismiss, canDismiss = !saving) {
        AmountStepper(amount, { amount = it }, 0..target, "dari $target ${habit.unit}", "Jumlah akhir ${habit.unit}", enabled = !saving)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickButton("Kosongkan", { amount = "0" }, Modifier.weight(1f), !saving)
            QuickButton("Penuh $target", { amount = target.toString() }, Modifier.weight(1f), !saving)
        }
        val earned = (if (number == target) 20 else 0) - (if (previous == target) 20 else 0)
        Surface(color = if (number == null) MaterialTheme.colorScheme.errorContainer else SunSoft, contentColor = if (number == null) MaterialTheme.colorScheme.onErrorContainer else OnSunSoft, shape = RoundedCornerShape(14.dp)) {
            Text(
                when {
                    number == null -> "Isi angka 0 sampai $target."
                    number == previous -> "Isi jumlah akhir hari itu, bukan tambahannya."
                    else -> "Sebelumnya $previous ${habit.unit}. " + if (earned > 0) "XP bertambah $earned." else if (earned < 0) "XP berkurang ${-earned}." else "XP tetap."
                },
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp).semantics { liveRegion = LiveRegionMode.Polite }, style = MaterialTheme.typography.bodyMedium,
            )
        }
        PrimaryButton(if (saving) "Menyimpan…" else "Simpan koreksi", { number?.let(onSave) }, enabled = number != null && number != previous && !saving)
    }
}

@Composable
internal fun HabitNoteSheet(name: String, date: LocalDate, initial: String, saving: Boolean, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var body by rememberSaveable(name, date.toString()) { mutableStateOf(initial) }
    val changed = body.trim() != initial.trim()
    // A swipe must not throw away a long note, so unsaved text is discarded only on purpose.
    HabitSheet("Catatan", "$name, ${date.format(SheetDate)}", onDismiss, canDismiss = !changed && !saving) {
        LabeledField(
            body, { body = it.take(NOTE_LIMIT) }, "Catatan aktivitas", enabled = !saving, minLines = 5, maxLines = 8,
            placeholder = "Buku yang dibaca, latihan hari ini, atau hal yang ingin diingat…",
            hint = "${body.length} dari 2.000 karakter. Catatan tidak menambah XP.",
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            PrimaryButton(if (saving) "Menyimpan…" else "Simpan catatan", { onSave(body) }, enabled = changed && !saving)
            if (changed) QuietButton("Buang perubahan", onDismiss, enabled = !saving)
            else if (initial.isNotBlank()) QuietButton("Hapus catatan", { onSave("") }, enabled = !saving, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
internal fun ReminderSheet(habit: Habit, saving: Boolean, onDismiss: () -> Unit, onSave: (LocalTime?) -> Unit) {
    var time by rememberSaveable(habit.id) { mutableStateOf((habit.reminderTime ?: LocalTime.of(7, 0)).toString()) }
    HabitSheet("Pengingat", "${habit.name}, ${scheduleText(habit.configuredWeekdays)}", onDismiss, canDismiss = !saving) {
        TimeSelector(LocalTime.parse(time), { time = it.toString() }, enabled = !saving)
        Text(
            if (habit.isArchived) "Pengingat dihentikan selama habit diarsipkan. Jam ini dipakai lagi setelah dipulihkan."
            else "Tidak muncul jika target sudah selesai. Waktunya bisa sedikit bergeser karena penghemat baterai.",
            style = MaterialTheme.typography.bodyMedium, color = Muted,
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            PrimaryButton(if (saving) "Menyimpan…" else "Simpan pengingat", { onSave(LocalTime.parse(time)) }, enabled = !saving)
            if (habit.reminderTime != null) QuietButton("Matikan pengingat", { onSave(null) }, enabled = !saving)
        }
    }
}

@Composable
internal fun ArchiveHabitSheet(habit: Habit, saving: Boolean, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    HabitSheet(if (habit.isArchived) "Pulihkan ${habit.name}?" else "Arsipkan ${habit.name}?", null, onDismiss, canDismiss = !saving) {
        Text(
            if (habit.isArchived) "Habit kembali aktif mulai besok sesuai jadwalnya. Riwayat dan XP tetap tersimpan."
            else "Habit tidak muncul lagi di Hari Ini dan pengingatnya berhenti. Riwayat dan XP tetap tersimpan.",
            style = MaterialTheme.typography.bodyLarge, color = Muted,
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            PrimaryButton(if (habit.isArchived) "Pulihkan" else "Arsipkan", onConfirm, enabled = !saving)
            QuietButton("Batal", onDismiss, enabled = !saving)
        }
    }
}
