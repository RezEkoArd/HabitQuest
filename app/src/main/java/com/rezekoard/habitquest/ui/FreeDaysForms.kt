package com.rezekoard.habitquest.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.rezekoard.habitquest.R
import com.rezekoard.habitquest.data.FreeDayRepository
import com.rezekoard.habitquest.domain.FreeDayCounter
import com.rezekoard.habitquest.domain.Relapse
import com.rezekoard.habitquest.domain.RelapseTrigger
import com.rezekoard.habitquest.domain.freeStretches
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

private const val DEFAULT_ALIAS = "Jaga diri"
internal const val TODAY_DETAIL = "Kartu kecil di bawah kebunmu. Kalau mati, buka lewat Profil."
private val ButtonDate = DateTimeFormatter.ofPattern("EEE, d MMMM yyyy", CounterLocale)
internal val CounterDate: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy", CounterLocale)
internal val ShortMoment: DateTimeFormatter = DateTimeFormatter.ofPattern("EEE, d MMM, HH.mm", CounterLocale)

/** First step of "Tambah": something to do, or something to stop. */
@Composable
internal fun AddChoiceSheet(onDismiss: () -> Unit, onHabit: () -> Unit, onCounter: () -> Unit) {
    HabitSheet("Mau menambah apa?", null, onDismiss) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            AddChoice(R.drawable.ic_sprout, SoftGreen, Forest, "Habit baru", "Yang ingin kamu kerjakan, misalnya baca 15 halaman.", onHabit)
            AddChoice(R.drawable.ic_shield, SunSoft, OnSunSoft, "Hitung hari bebas", "Yang ingin kamu hentikan. Untuk PMO, lengkap dengan catatan relapse.", onCounter)
        }
    }
}

@Composable
private fun AddChoice(icon: Int, tint: Color, color: Color, title: String, text: String, onClick: () -> Unit) {
    Surface(onClick = onClick, color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(22.dp), border = BorderStroke(2.dp, Hairline)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 96.dp).padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(Modifier.size(56.dp).background(tint, RoundedCornerShape(18.dp)), contentAlignment = Alignment.Center) { Icon(painterResource(icon), null, Modifier.size(30.dp), tint = color) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(text, style = MaterialTheme.typography.bodyMedium, color = Muted)
            }
        }
    }
}

@Composable
internal fun ToggleRow(title: String, detail: String, checked: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onChange).heightIn(min = 80.dp).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
        Switch(checked, onCheckedChange = null, enabled = enabled)
    }
}

/** The page's lock, and the way to the phone settings that hold the PIN and fingerprint it uses. */
@Composable
internal fun LockRows(locked: Boolean, hasDeviceLock: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    val context = LocalContext.current
    ToggleRow(
        "Kunci halaman ini",
        if (hasDeviceLock) "Dibuka dengan sidik jari atau PIN HP. Isinya juga disembunyikan dari daftar aplikasi terakhir." else "HP ini belum punya PIN atau sidik jari. Atur dulu di bawah ini.",
        locked && hasDeviceLock, enabled && hasDeviceLock, onChange,
    )
    RowDivider()
    Row(
        Modifier.fillMaxWidth().clickable(enabled = enabled, role = Role.Button, onClick = context::openDeviceLockSettings).heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Atur PIN dan sidik jari", style = MaterialTheme.typography.titleMedium)
            Text("Membuka Setelan HP.", style = MaterialTheme.typography.bodySmall, color = Muted)
        }
        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = Muted)
    }
}

/** Date button with an inline calendar, plus the shared time dial. */
@Composable
private fun MomentPicker(value: LocalDateTime, earliest: LocalDate, enabled: Boolean, onChange: (LocalDateTime) -> Unit) {
    val today = LocalDate.now()
    var calendar by rememberSaveable { mutableStateOf(false) }
    var monthKey by rememberSaveable { mutableStateOf(YearMonth.from(value).toString()) }
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Button(
            onClick = { calendar = !calendar; monthKey = YearMonth.from(value).toString() }, enabled = enabled, shape = FieldShape,
            colors = ButtonDefaults.buttonColors(containerColor = SoftGreen, contentColor = OnSoftGreen), modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
        ) {
            Icon(Icons.Outlined.DateRange, if (calendar) "Tutup kalender" else "Buka kalender", Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(value.format(ButtonDate), style = MaterialTheme.typography.labelLarge)
        }
        if (calendar) Column {
            val month = YearMonth.parse(monthKey)
            MonthSwitcher(month, YearMonth.from(earliest), YearMonth.from(today), null) { monthKey = it.toString() }
            CalendarGrid(month) { date, modifier ->
                val chosen = date == value.toLocalDate()
                val selectable = date in earliest..today
                Box(
                    modifier.height(48.dp).padding(3.dp).clip(RoundedCornerShape(14.dp)).background(if (chosen) Forest else Color.Transparent)
                        .clickable(enabled = enabled && selectable, role = Role.Button) { onChange(value.with(date)); calendar = false }
                        .semantics(mergeDescendants = true) { contentDescription = date.format(CounterDate); selected = chosen },
                    contentAlignment = Alignment.Center,
                ) { Text("${date.dayOfMonth}", style = MaterialTheme.typography.labelLarge, color = if (chosen) OnForest else if (selectable) Ink else Muted.copy(alpha = .55f)) }
            }
        }
        TimeSelector(value.toLocalTime(), { onChange(value.with(it)) }, enabled)
    }
}

private fun LocalDateTime.toInstant(): Instant = atZone(ZoneId.systemDefault()).toInstant()
private fun thisMinute(): LocalDateTime = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES)

@Composable
private fun ErrorText(text: String) = Text(text, Modifier.semantics { liveRegion = LiveRegionMode.Polite }, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)

/** [onSave] receives null to start at the moment of saving. */
@Composable
internal fun FreeDaysSetupScreen(hasDeviceLock: Boolean, saving: Boolean, onClose: () -> Unit, onSave: (alias: String, startedAt: Instant?, locked: Boolean, onToday: Boolean) -> Unit) {
    val focus = LocalFocusManager.current
    var earlier by rememberSaveable { mutableStateOf(false) }
    var moment by rememberSaveable { mutableStateOf(thisMinute().minusDays(1).toString()) }
    var alias by rememberSaveable { mutableStateOf(DEFAULT_ALIAS) }
    var locked by rememberSaveable { mutableStateOf(true) }
    var onToday by rememberSaveable { mutableStateOf(true) }
    val chosen = LocalDateTime.parse(moment)
    val arrived = !earlier || !chosen.isAfter(LocalDateTime.now())

    FormPage("Hitung hari bebas", onClose, "Mulai menghitung", saving, alias.isNotBlank() && arrived, onSave = { onSave(alias, if (earlier) chosen.toInstant() else null, locked && hasDeviceLock, onToday) }) {
        FormSection("Kapan terakhir kali PMO?") {
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StartChoice("Mulai dari sekarang", "Hitungan dimulai dari 0.", !earlier, !saving) { earlier = false }
                StartChoice("Sebelum ini", "Pilih tanggal dan jamnya. Perkiraan juga boleh.", earlier, !saving) { earlier = true }
            }
            if (earlier) {
                Spacer(Modifier.height(4.dp))
                MomentPicker(chosen, LocalDate.now().minusYears(10), !saving) { moment = it.toString() }
                if (!arrived) ErrorText("Waktunya belum tiba.")
            }
        }
        LabeledField(
            alias, { alias = it.take(FreeDayRepository.ALIAS_MAX) }, "Nama di aplikasi", enabled = !saving, hint = "Hanya nama ini yang tampil di Hari Ini dan Profil, jadi orang lain tidak tahu isinya.",
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done), keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
        )
        RowCard {
            LockRows(locked, hasDeviceLock, !saving) { locked = it }
            RowDivider()
            ToggleRow("Tampilkan di Hari Ini", TODAY_DETAIL, onToday, !saving) { onToday = it }
        }
    }
}

@Composable
private fun StartChoice(title: String, detail: String, selected: Boolean, enabled: Boolean, onSelect: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface, shape = FieldShape, border = BorderStroke(2.dp, if (selected) Forest else Hairline)) {
        Row(
            Modifier.fillMaxWidth().selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onSelect).heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(detail, style = MaterialTheme.typography.bodyMedium, color = Muted)
            }
            RadioButton(selected, onClick = null)
        }
    }
}

/** Records a new relapse, or edits [existing]. [onSave] receives null to mean the moment of saving. */
@Composable
internal fun RelapseSheet(
    counter: FreeDayCounter, relapses: List<Relapse>, existing: Relapse?, saving: Boolean,
    onDismiss: () -> Unit, onSave: (at: Instant?, triggers: Set<RelapseTrigger>, note: String) -> Unit, onDelete: () -> Unit,
) {
    val zone = ZoneId.systemDefault()
    val start = counter.startedAt.atZone(zone).toLocalDateTime()
    val original = existing?.at?.atZone(zone)?.toLocalDateTime()
    var otherTime by rememberSaveable { mutableStateOf(existing != null) }
    var moment by rememberSaveable { mutableStateOf((original ?: thisMinute()).toString()) }
    var triggers by rememberSaveable { mutableStateOf(existing?.triggers.orEmpty().map { it.name }) }
    var note by rememberSaveable { mutableStateOf(existing?.note.orEmpty()) }
    val chosen = LocalDateTime.parse(moment)
    val error = when {
        !otherTime -> null
        chosen.isAfter(LocalDateTime.now()) -> "Waktunya belum tiba."
        chosen.isBefore(start) -> "Pilih waktu setelah penghitung dimulai, ${start.format(ShortMoment)}."
        else -> null
    }
    val picked = triggers.map(RelapseTrigger::valueOf).toSet()
    val changed = note.trim() != existing?.note.orEmpty() || (existing != null && (picked != existing.triggers || chosen != original))
    val ended = remember(existing, relapses) { existing?.let { target -> freeStretches(counter.startedAt, relapses).find { it.endedBy.id == target.id }?.days } }

    HabitSheet(
        if (existing == null) "Catat relapse" else "Ubah catatan",
        if (existing == null) "Tidak apa-apa. Catatan yang jujur membantumu melihat polanya." else "Setelah ${ended ?: 0} hari bebas",
        onDismiss, canDismiss = !changed && !saving,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Kapan?", style = MaterialTheme.typography.labelLarge)
            if (existing == null) SegmentedChoice(listOf("Baru saja", "Waktu lain"), if (otherTime) 1 else 0) { if (!saving) otherTime = it == 1 }
            if (otherTime) MomentPicker(chosen, start.toLocalDate(), !saving) { moment = it.toString() }
            if (error != null) ErrorText(error)
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Apa pemicunya? Boleh lebih dari satu.", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                RelapseTrigger.entries.forEach { trigger ->
                    val on = trigger.name in triggers
                    Surface(
                        checked = on, onCheckedChange = { triggers = if (on) triggers - trigger.name else triggers + trigger.name }, enabled = !saving, shape = RoundedCornerShape(16.dp),
                        color = if (on) Forest else MaterialTheme.colorScheme.surface, contentColor = if (on) OnForest else Ink, border = BorderStroke(2.dp, if (on) Forest else FieldBorder),
                    ) { Box(Modifier.heightIn(min = 48.dp).padding(horizontal = 16.dp), contentAlignment = Alignment.Center) { Text(trigger.label, style = MaterialTheme.typography.labelLarge) } }
                }
            }
        }
        LabeledField(
            note, { note = it.take(FreeDayRepository.NOTE_MAX) }, "Catatan (tidak wajib)", enabled = !saving, placeholder = "Apa yang terjadi sebelumnya?", minLines = 2, maxLines = 6,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        )
        Surface(color = SoftGreen, contentColor = OnSoftGreen, shape = RoundedCornerShape(14.dp)) {
            val restartsToday = existing == null && (!otherTime || chosen.toLocalDate() == LocalDate.now())
            Text(
                if (restartsToday) "Hitungan mulai lagi dari 0. Bunga, total hari bebas, dan rekormu tetap tersimpan." else "Hari bebas, rekor, dan bunga dihitung ulang dari semua catatan.",
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), style = MaterialTheme.typography.bodyMedium,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            PrimaryButton(
                if (saving) "Menyimpan…" else if (existing == null) "Simpan" else "Simpan perubahan",
                { onSave(if (otherTime) chosen.toInstant() else null, picked, note) }, enabled = error == null && !saving && (existing == null || changed),
            )
            if (changed) QuietButton(if (existing == null) "Batal" else "Buang perubahan", onDismiss, enabled = !saving)
            else if (existing != null) QuietButton("Hapus catatan", onDelete, enabled = !saving, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
internal fun AliasSheet(current: String, saving: Boolean, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var alias by rememberSaveable { mutableStateOf(current) }
    val valid = alias.isNotBlank() && alias.trim() != current && !saving
    HabitSheet("Nama di aplikasi", null, onDismiss, canDismiss = !saving) {
        LabeledField(
            alias, { alias = it.take(FreeDayRepository.ALIAS_MAX) }, "Nama samaran", enabled = !saving, hint = "Tampil di Hari Ini dan Profil. Maksimal ${FreeDayRepository.ALIAS_MAX} karakter.",
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done), keyboardActions = KeyboardActions(onDone = { if (valid) onSave(alias) }),
        )
        PrimaryButton(if (saving) "Menyimpan…" else "Simpan nama", { onSave(alias) }, enabled = valid)
    }
}

@Composable
internal fun DeleteCounterSheet(saving: Boolean, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    HabitSheet("Hapus semua data penghitung?", null, onDismiss, canDismiss = !saving) {
        Text("Hitungan, catatan relapse, dan bunganya dihapus dan tidak bisa dikembalikan. Habit, riwayat, dan XP tidak ikut terhapus.", style = MaterialTheme.typography.bodyLarge, color = Muted)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(
                onClick = onConfirm, enabled = !saving, shape = FieldShape, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError),
            ) { Text("Hapus semua", style = MaterialTheme.typography.titleMedium) }
            QuietButton("Batal", onDismiss, enabled = !saving)
        }
    }
}
