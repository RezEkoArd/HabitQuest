package com.rezekoard.habitquest.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val MonthAndYear = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("id-ID"))

/** Month title with arrows that stop at [first] and [last]. */
@Composable
internal fun MonthSwitcher(month: YearMonth, first: YearMonth, last: YearMonth, caption: String?, onMonth: (YearMonth) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { onMonth(month.minusMonths(1)) }, enabled = month > first) { Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, "Bulan sebelumnya") }
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(month.format(MonthAndYear), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            if (caption != null) Text(caption, style = MaterialTheme.typography.bodySmall, color = Muted, textAlign = TextAlign.Center)
        }
        IconButton(onClick = { onMonth(month.plusMonths(1)) }, enabled = month < last) { Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, "Bulan berikutnya") }
    }
}

/** Weeks of [month], starting on Monday. Each date is drawn by [cell]. */
@Composable
internal fun CalendarGrid(month: YearMonth, cell: @Composable (LocalDate, Modifier) -> Unit) {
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
                    if (number !in 1..month.lengthOfMonth()) Spacer(Modifier.weight(1f).height(48.dp)) else cell(month.atDay(number), Modifier.weight(1f))
                }
            }
        }
    }
}

internal fun Modifier.dashedOutline(color: Color, corner: Dp): Modifier = drawBehind {
    val stroke = 2.dp.toPx()
    drawRoundRect(color, Offset(stroke / 2, stroke / 2), Size(size.width - stroke, size.height - stroke), CornerRadius(corner.toPx()),
        Stroke(stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 3.dp.toPx()))))
}
