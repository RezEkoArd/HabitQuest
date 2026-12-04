package com.rezekoard.habitquest.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rezekoard.habitquest.data.BackupSummary
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** [onExport] is null while this device has no data yet, so a restore would not replace anything. */
@Composable
fun BackupRestoreHost(onRead: suspend (Uri) -> BackupSummary, onRestore: suspend () -> Unit, onExport: (suspend (Uri) -> Unit)?, content: @Composable (() -> Unit) -> Unit) {
    var summary by remember { mutableStateOf<BackupSummary?>(null) }
    var busy by remember { mutableStateOf(false) }
    var exportNote by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<Pair<String, String>?>(null) }
    // Restoring reloads the app with data in place; the open panel keeps describing the situation it started in.
    var replacesData by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    fun run(onFailure: () -> Unit, block: suspend () -> Unit) {
        busy = true
        scope.launch {
            try { block() }
            catch (error: CancellationException) { throw error }
            catch (_: Exception) { onFailure() }
            finally { busy = false }
        }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) run({ result = "Backup tidak bisa dibaca" to "File tidak valid, terlalu besar, atau tidak bisa dibuka. Data di perangkat ini tidak berubah." }) {
            exportNote = null
            replacesData = onExport != null
            summary = onRead(uri)
        }
    }
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null && onExport != null) run({ exportNote = "Backup data sekarang belum tersimpan. Silakan coba lagi." }) {
            onExport(uri)
            exportNote = "Backup data sekarang sudah tersimpan."
        }
    }
    content { if (!busy) picker.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) }

    val preview = summary
    if (preview != null) HabitSheet(if (replacesData) "Ganti dengan backup ini?" else "Pulihkan backup ini?", null, onDismiss = { summary = null }, canDismiss = !busy) {
        Surface(color = Canvas, shape = FieldShape) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                SummaryRow("Profil", preview.name)
                HorizontalDivider(color = Hairline)
                SummaryRow("Habit", "${preview.habits}" + if (preview.archived > 0) ", termasuk ${preview.archived} arsip" else "")
                HorizontalDivider(color = Hairline)
                SummaryRow("Catatan harian", "${preview.records}")
                if (preview.hasCounter) {
                    HorizontalDivider(color = Hairline)
                    SummaryRow("Penghitung pribadi", "Ikut dipulihkan")
                }
            }
        }
        if (replacesData) Text(if (preview.hasCounter) "Semua data di perangkat ini akan diganti, termasuk penghitung pribadi." else "Semua habit, riwayat, dan catatan di perangkat ini akan diganti.", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
        exportNote?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = Muted) }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    run({ summary = null; result = "Backup belum dipulihkan" to "Data sebelumnya tetap tersimpan. Silakan coba lagi." }) {
                        onRestore()
                        summary = null
                        result = "Backup berhasil dipulihkan" to "Semua habit, riwayat, dan catatan dari backup siap dipakai."
                    }
                },
                enabled = !busy, shape = FieldShape, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                colors = if (replacesData) ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error, contentColor = MaterialTheme.colorScheme.onError) else ButtonDefaults.buttonColors(),
            ) { Text(if (busy) "Menunggu…" else if (replacesData) "Ganti dan pulihkan" else "Pulihkan", style = MaterialTheme.typography.titleMedium) }
            if (replacesData) OutlinedButton(
                onClick = { exporter.launch("habitquest-backup-${LocalDate.now()}.json") },
                enabled = !busy, shape = FieldShape, border = BorderStroke(2.dp, FieldBorder), modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            ) { Text("Backup data sekarang dulu") }
            QuietButton("Batal", { summary = null }, enabled = !busy)
        }
    } else if (busy) AlertDialog(
        onDismissRequest = {}, containerColor = MaterialTheme.colorScheme.surface, title = { Text("Membaca backup…") },
        text = { LinearProgressIndicator(Modifier.fillMaxWidth()) }, confirmButton = {},
    )

    result?.let { (title, text) ->
        HabitSheet(title, null, onDismiss = { result = null }) {
            Text(text, style = MaterialTheme.typography.bodyLarge, color = Muted)
            PrimaryButton("Mengerti", { result = null })
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp).semantics(mergeDescendants = true) { }, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = Muted)
        Text(value, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.End)
    }
}
