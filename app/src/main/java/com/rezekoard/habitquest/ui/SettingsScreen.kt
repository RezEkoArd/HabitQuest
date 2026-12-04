package com.rezekoard.habitquest.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.rezekoard.habitquest.R

internal const val NAME_LIMIT = 30

@Composable
internal fun SettingsScreen(
    name: String, theme: ThemeMode, notificationsAllowed: Boolean,
    onBack: () -> Unit, onName: () -> Unit, onTheme: () -> Unit, onNotifications: () -> Unit, onExport: () -> Unit, onRestore: () -> Unit,
) {
    Column(Modifier.widthIn(max = 600.dp).fillMaxSize()) {
        PageHeader("Pengaturan", onBack)
        Column(
            Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (!notificationsAllowed) NotificationNotice("Pengingat belum bisa muncul.", onNotifications)
            SectionTitle("Umum")
            RowCard {
                SettingRow(rememberVectorPainter(Icons.Outlined.Person), "Nama panggilan", onName, value = name)
                RowDivider()
                SettingRow(painterResource(R.drawable.ic_theme), "Tampilan", onTheme, value = theme.label)
                if (notificationsAllowed) {
                    RowDivider()
                    SettingRow(rememberVectorPainter(Icons.Outlined.Notifications), "Notifikasi", onNotifications, value = "Aktif")
                }
            }
            SectionTitle("Data")
            RowCard {
                SettingRow(painterResource(R.drawable.ic_backup), "Buat backup", onExport, detail = "Simpan semua habit, riwayat, dan catatan ke file")
                RowDivider()
                SettingRow(painterResource(R.drawable.ic_restore), "Pulihkan backup", onRestore, detail = "Mengganti semua data di perangkat ini")
            }
            Text("Data hanya tersimpan di perangkat ini. Buat backup sebelum ganti HP atau menghapus aplikasi.", style = MaterialTheme.typography.bodyMedium, color = Muted)
        }
    }
}

@Composable
private fun SectionTitle(text: String) = Text(text, Modifier.padding(top = 8.dp).semantics { heading() }, style = MaterialTheme.typography.titleMedium)

@Composable
internal fun NameSheet(current: String, saving: Boolean, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf(current) }
    val valid = name.isNotBlank() && name.trim() != current && !saving
    HabitSheet("Nama panggilan", null, onDismiss, canDismiss = !saving) {
        LabeledField(
            name, { name = it.take(NAME_LIMIT) }, "Kamu ingin dipanggil siapa?", enabled = !saving, hint = "Maksimal $NAME_LIMIT karakter",
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { if (valid) onSave(name.trim()) }),
        )
        PrimaryButton(if (saving) "Menyimpan…" else "Simpan nama", { onSave(name.trim()) }, enabled = valid)
    }
}

@Composable
internal fun ThemeSheet(current: ThemeMode, onDismiss: () -> Unit, onSelect: (ThemeMode) -> Unit) {
    HabitSheet("Tampilan", null, onDismiss) {
        Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ThemeMode.entries.forEach { mode ->
                val selected = mode == current
                Surface(color = if (selected) SoftGreen else MaterialTheme.colorScheme.surface, shape = FieldShape, border = BorderStroke(2.dp, if (selected) Forest else Hairline)) {
                    Row(
                        Modifier.fillMaxWidth().selectable(selected, role = Role.RadioButton) { onSelect(mode) }.heightIn(min = 60.dp).padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(mode.label, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                        RadioButton(selected, onClick = null)
                    }
                }
            }
        }
    }
}
