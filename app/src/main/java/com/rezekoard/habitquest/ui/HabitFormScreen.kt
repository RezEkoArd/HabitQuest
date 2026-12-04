package com.rezekoard.habitquest.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.rezekoard.habitquest.domain.Habit
import java.time.LocalTime

private val TARGET_RANGE = 1..10_000
private val DefaultUnits = mapOf("Olahraga" to "km", "Belajar" to "halaman", "Kreativitas" to "konten", "Personal" to "kali")

@Composable
internal fun CreateHabitScreen(template: HabitTemplate?, saving: Boolean, onClose: () -> Unit, onSave: (name: String, category: String, target: Int, unit: String, reminder: LocalTime?, weekdays: Int) -> Unit) {
    var name by rememberSaveable { mutableStateOf(template?.name ?: "") }
    var category by rememberSaveable { mutableStateOf(template?.category ?: "Olahraga") }
    var target by rememberSaveable { mutableStateOf("${template?.target ?: 3}") }
    var unit by rememberSaveable { mutableStateOf(template?.unit ?: "km") }
    var weekdays by rememberSaveable { mutableIntStateOf(template?.weekdays ?: 127) }
    var reminder by rememberSaveable { mutableStateOf(true) }
    var time by rememberSaveable { mutableStateOf((template?.reminder ?: LocalTime.of(7, 0)).toString()) }
    val number = target.toIntOrNull()?.takeIf { it in TARGET_RANGE }
    val valid = name.isNotBlank() && unit.isNotBlank() && number != null && weekdays in 1..127

    FormPage("Habit baru", onClose, "Tanam habit ini", saving, valid, onSave = {
        if (number != null) onSave(name.trim(), category, number, unit.trim(), if (reminder) LocalTime.parse(time) else null, weekdays)
    }) {
        NameField(name, { name = it }, !saving)
        FormSection("Kategori") {
            CategoryPicker(category, !saving) { picked ->
                // Keep a unit the user typed; only swap the suggested one.
                if (unit.isBlank() || unit in DefaultUnits.values) unit = DefaultUnits.getValue(picked)
                category = picked
            }
        }
        FormSection("Target setiap hari") {
            TargetRow(target, { target = it }, !saving) { UnitField(unit, { unit = it }, !saving, Modifier.weight(1f)) }
            if (number == null) TargetError()
        }
        FormSection("Hari pelaksanaan") { WeekdayPicker(weekdays, !saving) { weekdays = it } }
        FormCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("Pengingat", style = MaterialTheme.typography.titleMedium)
                    Text(if (reminder && weekdays != 0) scheduleText(weekdays).replaceFirstChar { it.uppercase() } + ", jika target belum selesai" else "Tanpa pengingat", style = MaterialTheme.typography.bodySmall, color = Muted)
                }
                Switch(reminder, { reminder = it }, enabled = !saving, modifier = Modifier.semantics { contentDescription = "Pengingat" })
            }
            if (reminder) TimeSelector(LocalTime.parse(time), { time = it.toString() }, enabled = !saving)
        }
    }
}

@Composable
internal fun EditHabitScreen(habit: Habit, saving: Boolean, onClose: () -> Unit, onSave: (name: String, category: String, target: Int, weekdays: Int) -> Unit) {
    var name by rememberSaveable(habit.id) { mutableStateOf(habit.name) }
    var category by rememberSaveable(habit.id) { mutableStateOf(habit.category) }
    var target by rememberSaveable(habit.id) { mutableStateOf(habit.configuredTarget.toString()) }
    var weekdays by rememberSaveable(habit.id) { mutableIntStateOf(habit.configuredWeekdays) }
    val number = target.toIntOrNull()?.takeIf { it in TARGET_RANGE }
    val valid = name.isNotBlank() && number != null && weekdays in 1..127

    FormPage("Edit habit", onClose, "Simpan perubahan", saving, valid, onSave = { if (number != null) onSave(name.trim(), category, number, weekdays) }) {
        NameField(name, { name = it }, !saving)
        FormSection("Kategori") { CategoryPicker(category, !saving) { category = it } }
        FormCard {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(if (habit.isArchived) "Berlaku setelah dipulihkan" else "Berlaku mulai besok", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
                Text(
                    when {
                        habit.isArchived -> "Habit sedang diarsipkan. Riwayat lama tidak berubah."
                        number != null && number != habit.target -> "Hari ini tetap ${habit.target} ${habit.unit}, lalu menjadi $number ${habit.unit}. Riwayat lama tidak berubah."
                        else -> "Target hari ini dan riwayat lama tidak berubah."
                    },
                    Modifier.semantics { liveRegion = LiveRegionMode.Polite }, style = MaterialTheme.typography.bodyMedium, color = Muted,
                )
            }
            FormSection("Target setiap hari") {
                TargetRow(target, { target = it }, !saving) {
                    Row(Modifier.weight(1f).heightIn(min = 56.dp).semantics(mergeDescendants = true) { }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(habit.unit, Modifier.weight(1f, fill = false), style = MaterialTheme.typography.titleMedium)
                        Icon(Icons.Outlined.Lock, "Satuan terkunci", Modifier.size(18.dp), tint = Muted)
                    }
                }
                if (number == null) TargetError()
                Text("Satuan tidak bisa diubah supaya riwayat tetap bisa dijumlahkan.", style = MaterialTheme.typography.bodySmall, color = Muted)
            }
            FormSection("Hari pelaksanaan") { WeekdayPicker(weekdays, !saving) { weekdays = it } }
        }
    }
}

/** Full-screen form. The save button stays above the keyboard while the fields scroll. */
@Composable
internal fun FormPage(title: String, onClose: () -> Unit, action: String, saving: Boolean, valid: Boolean, onSave: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.widthIn(max = 600.dp).fillMaxSize().imePadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            FilledIconButton(
                onClick = onClose, enabled = !saving, shape = RoundedCornerShape(16.dp), modifier = Modifier.size(48.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = Ink),
            ) { Icon(Icons.Outlined.Close, "Tutup tanpa menyimpan") }
            Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(24.dp), content = content)
        PrimaryButton(if (saving) "Menyimpan…" else action, onSave, Modifier.padding(horizontal = 20.dp, vertical = 12.dp), enabled = valid && !saving)
    }
}

@Composable
internal fun FormSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.labelLarge)
        content()
    }
}

@Composable
internal fun FormCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(24.dp), border = BorderStroke(1.dp, Hairline)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(18.dp), content = content)
    }
}

@Composable
private fun NameField(name: String, onChange: (String) -> Unit, enabled: Boolean) {
    val focus = LocalFocusManager.current
    LabeledField(
        name, { onChange(it.take(60)) }, "Nama habit", enabled = enabled, placeholder = "Contoh: Lari pagi",
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
    )
}

@Composable
private fun UnitField(unit: String, onChange: (String) -> Unit, enabled: Boolean, modifier: Modifier) {
    val focus = LocalFocusManager.current
    LabeledField(unit, { onChange(it.take(20)) }, "Satuan", modifier, enabled, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done), keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }))
}

@Composable
private fun TargetRow(text: String, onChange: (String) -> Unit, enabled: Boolean, trailing: @Composable RowScope.() -> Unit) {
    val number = text.toIntOrNull()
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        StepButton(false, "Kurangi target", { onChange(((number ?: 2) - 1).coerceIn(TARGET_RANGE).toString()) }, enabled && number != null && number > TARGET_RANGE.first, 56.dp)
        Box(Modifier.width(76.dp).heightIn(min = 56.dp), contentAlignment = Alignment.Center) {
            FittedNumberInput(text, onChange, "Target harian", 76.dp, 28.dp, enabled)
        }
        StepButton(true, "Tambah target", { onChange(((number ?: 0) + 1).coerceIn(TARGET_RANGE).toString()) }, enabled && (number == null || number < TARGET_RANGE.last), 56.dp)
        trailing()
    }
}

@Composable
private fun TargetError() { Text("Isi target 1 sampai 10.000.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
