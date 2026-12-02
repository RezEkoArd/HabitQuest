package com.rezekoard.habitquest.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rezekoard.habitquest.R
import com.rezekoard.habitquest.domain.Habit
import com.rezekoard.habitquest.domain.PlantStage
import com.rezekoard.habitquest.domain.plantStage
import com.rezekoard.habitquest.domain.weekdayLabel
import java.time.format.DateTimeFormatter

/** Secondary actions for one habit. [habit] carries the target and progress of the date being viewed. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HabitActionsSheet(
    habit: Habit, completedDays: Int, note: String?,
    onDismiss: () -> Unit, onCorrect: () -> Unit, onNote: () -> Unit, onReminder: () -> Unit, onEdit: () -> Unit, onProgress: () -> Unit,
) {
    val stage = plantStage(completedDays)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = MaterialTheme.colorScheme.surface) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.padding(bottom = 12.dp)) {
                Box(Modifier.size(84.dp).background(DeepForest, RoundedCornerShape(24.dp)), contentAlignment = Alignment.Center) { Plant(stage, Modifier.size(72.dp)) }
                Column(Modifier.weight(1f)) {
                    Text(habit.name, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
                    Text("${habit.category} · ${weekdayLabel(habit.configuredWeekdays)}", style = MaterialTheme.typography.bodyMedium, color = Muted)
                    Text(
                        if (stage == PlantStage.BLOOM) "Mekar · $completedDays hari selesai" else "${stage.label} · $completedDays dari ${PlantStage.BLOOM.fromDays} hari menuju mekar",
                        style = MaterialTheme.typography.bodyMedium, color = Forest,
                    )
                }
            }
            SheetAction(painterResource(R.drawable.ic_correct), "Koreksi progres", "${habit.progress} / ${habit.target} ${habit.unit}", onCorrect)
            HorizontalDivider(color = Hairline)
            SheetAction(painterResource(R.drawable.ic_note), "Catatan", note ?: "Belum ada catatan", onNote)
            HorizontalDivider(color = Hairline)
            SheetAction(rememberVectorPainter(Icons.Outlined.Notifications), "Pengingat",
                habit.reminderTime?.let { "${it.format(DateTimeFormatter.ofPattern("HH.mm"))} · ${weekdayLabel(habit.configuredWeekdays)}" } ?: "Tanpa pengingat", onReminder)
            HorizontalDivider(color = Hairline)
            SheetAction(rememberVectorPainter(Icons.Outlined.Edit), "Edit habit", "Nama, kategori, target, hari, dan arsip", onEdit)
            HorizontalDivider(color = Hairline)
            SheetAction(painterResource(R.drawable.ic_chart), "Lihat progres", "Kalender dan riwayat habit ini", onProgress)
        }
    }
}

@Composable
private fun SheetAction(icon: Painter, title: String, detail: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).heightIn(min = 64.dp).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(icon, null, Modifier.size(24.dp), tint = Forest)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = Muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}
