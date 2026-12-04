package com.rezekoard.habitquest.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rezekoard.habitquest.domain.FreeDayCounter
import com.rezekoard.habitquest.domain.FreeDayStatus
import com.rezekoard.habitquest.domain.FreeDaySummary
import com.rezekoard.habitquest.domain.FreeStretch
import com.rezekoard.habitquest.domain.Relapse
import com.rezekoard.habitquest.domain.RelapsePattern
import com.rezekoard.habitquest.domain.averageFreeDays
import com.rezekoard.habitquest.domain.freeDayStatus
import com.rezekoard.habitquest.domain.freeStretches
import com.rezekoard.habitquest.domain.isWidening
import com.rezekoard.habitquest.domain.relapsePattern
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val BarDate = DateTimeFormatter.ofPattern("d MMM", CounterLocale)
private val MonthName = DateTimeFormatter.ofPattern("MMMM", CounterLocale)

@Composable
internal fun FreeDaysHistoryScreen(counter: FreeDayCounter, relapses: List<Relapse>, onBack: () -> Unit, onEdit: (Relapse) -> Unit) {
    val zone = ZoneId.systemDefault()
    val now = rememberNow()
    val today = now.atZone(zone).toLocalDate()
    val summary = summaryOf(counter, relapses, now)
    val stretches = remember(counter.startedAt, relapses) { freeStretches(counter.startedAt, relapses) }
    val pattern = remember(relapses, zone) { relapsePattern(relapses, zone) }
    val dates = remember(relapses, zone) { relapses.map { it.at.atZone(zone).toLocalDate() } }

    Column(Modifier.widthIn(max = 600.dp).fillMaxSize()) {
        PageHeader("Riwayat dan pola", onBack)
        LazyColumn(Modifier.fillMaxWidth().weight(1f), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            if (stretches.isEmpty()) item(key = "empty") {
                Text("Belum ada relapse yang tercatat. Jarak dan pemicunya muncul di sini setelah ada catatan.", style = MaterialTheme.typography.bodyLarge, color = Muted)
            } else {
                item(key = "stretches") { StretchChart(stretches, summary, zone) }
                item(key = "facts") {
                    val month = YearMonth.from(today)
                    val previous = month.minusMonths(1)
                    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        val modifier = Modifier.weight(1f).fillMaxHeight()
                        Stat("${averageFreeDays(stretches)} hari", "Rata-rata jarak", modifier)
                        Stat("${dates.count { YearMonth.from(it) == month }} kali", "Bulan ini" + if (YearMonth.from(counter.startedAt.atZone(zone)) <= previous) ", ${previous.format(MonthName)} ${dates.count { YearMonth.from(it) == previous }} kali" else "", modifier)
                    }
                }
            }
            item(key = "calendar") { FreeDayCalendar(counter.startedAt.atZone(zone).toLocalDate(), today, dates.toSet()) }
            if (pattern != null) item(key = "pattern") { PatternPanel(pattern, relapses.size) }
            if (stretches.isNotEmpty()) {
                item(key = "list-title") { Text("Catatan relapse", Modifier.padding(top = 6.dp).semantics { heading() }, style = MaterialTheme.typography.titleLarge) }
                items(stretches.asReversed(), key = { it.endedBy.id }) { stretch -> RelapseRow(stretch, zone) { onEdit(stretch.endedBy) } }
                item(key = "help") { Text("Kalau ini terasa berat atau mengganggu harimu, bicara dengan psikolog bisa membantu.", style = MaterialTheme.typography.bodyMedium, color = Muted) }
            }
        }
    }
}

/** Length of the latest stretches. The running one is outlined because it is not finished. */
@Composable
private fun StretchChart(stretches: List<FreeStretch>, summary: FreeDaySummary, zone: ZoneId) {
    val large = largeText()
    val shown = stretches.takeLast(if (large) 2 else 5)
    val bars = shown.map { it.days to it.endedBy.at.atZone(zone).format(BarDate) } + (summary.days to if (large) "Kini" else "Sekarang")
    val longest = bars.maxOf { it.first }.coerceAtLeast(1)
    Surface(color = DeepForest, contentColor = OnGarden, shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(if (isWidening(stretches)) "Jaraknya makin panjang" else "Jarak antar relapse", Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
                Text("Hari bebas sebelum setiap relapse", style = MaterialTheme.typography.bodyMedium, color = GardenMuted)
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                bars.forEachIndexed { index, (days, label) ->
                    val running = index == bars.lastIndex
                    Column(
                        Modifier.weight(1f).clearAndSetSemantics { contentDescription = if (running) "Sekarang, $days hari dan masih berjalan" else "$days hari sampai relapse $label" },
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text("$days", style = MaterialTheme.typography.titleLarge, maxLines = 1, softWrap = false)
                        val bar = Modifier.fillMaxWidth().height(8.dp + 116.dp * (days.toFloat() / longest))
                        Spacer(if (running) bar.dashedOutline(Sun, 10.dp) else bar.background(Leaf, RoundedCornerShape(10.dp)))
                        Text(label, style = MaterialTheme.typography.labelMedium, color = GardenMuted, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

@Composable
private fun FreeDayCalendar(startDate: LocalDate, today: LocalDate, relapseDates: Set<LocalDate>) {
    var monthKey by rememberSaveable { mutableStateOf(YearMonth.from(today).toString()) }
    val first = YearMonth.from(startDate)
    val last = YearMonth.from(today)
    val month = YearMonth.parse(monthKey).let { if (it < first) first else if (it > last) last else it }
    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(24.dp), border = BorderStroke(1.dp, Hairline)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MonthSwitcher(month, minOf(first, last), last, null) { monthKey = it.toString() }
            CalendarGrid(month) { date, modifier ->
                val status = freeDayStatus(date, startDate, today, relapseDates)
                Box(
                    modifier.height(48.dp).padding(3.dp).clearAndSetSemantics { contentDescription = "${date.format(CounterDate)}, ${status.label}" }.freeDayMark(status, LocalPalette.current),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("${date.dayOfMonth}", style = MaterialTheme.typography.labelLarge, color = when (status) {
                        FreeDayStatus.FREE -> OnSoftGreen; FreeDayStatus.RELAPSE -> OnSunSoft; FreeDayStatus.TODAY -> Ink; FreeDayStatus.OUTSIDE -> Muted.copy(alpha = .55f)
                    })
                }
            }
            FlowRow(Modifier.clearAndSetSemantics { }, horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(FreeDayStatus.FREE, FreeDayStatus.RELAPSE, FreeDayStatus.TODAY).forEach { status ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Spacer(Modifier.size(16.dp).freeDayMark(status, LocalPalette.current, small = true))
                        Text(status.label, style = MaterialTheme.typography.bodySmall, color = Muted)
                    }
                }
            }
        }
    }
}

/** Filled, dashed, or outlined, so a status never depends on colour alone. */
private fun Modifier.freeDayMark(status: FreeDayStatus, colors: Palette, small: Boolean = false): Modifier {
    val corner = if (small) 5.dp else 13.dp
    val shape = RoundedCornerShape(corner)
    return when (status) {
        FreeDayStatus.FREE -> background(colors.softGreen, shape)
        FreeDayStatus.RELAPSE -> background(colors.sunSoft, shape).dashedOutline(colors.onSunSoft, corner)
        FreeDayStatus.TODAY -> border(2.dp, colors.forest, shape)
        FreeDayStatus.OUTSIDE -> this
    }
}

@Composable
private fun PatternPanel(pattern: RelapsePattern, count: Int) {
    val part = pattern.part
    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(24.dp), border = BorderStroke(1.dp, Hairline)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(if (part == null) "Waktunya tidak menentu" else if (pattern.always) "Semuanya terjadi ${part.label}" else "Paling sering ${part.label}", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
                if (part != null) Text("Antara pukul ${part.hours}", style = MaterialTheme.typography.bodyMedium, color = Muted)
            }
            if (pattern.triggers.isEmpty()) Text("Pilih pemicu saat mencatat supaya polanya terlihat.", style = MaterialTheme.typography.bodyMedium, color = Muted)
            else {
                Text("Pemicu dari $count relapse", style = MaterialTheme.typography.labelLarge)
                pattern.triggers.forEach { (trigger, times) ->
                    Column(Modifier.clearAndSetSemantics { contentDescription = "${trigger.label}, $times kali" }, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row { Text(trigger.label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium); Text("$times", style = MaterialTheme.typography.labelLarge) }
                        LinearProgressIndicator(progress = { times.toFloat() / count }, modifier = Modifier.fillMaxWidth().height(10.dp), color = Forest, trackColor = Hairline, gapSize = 0.dp, drawStopIndicator = {})
                    }
                }
            }
        }
    }
}

@Composable
private fun RelapseRow(stretch: FreeStretch, zone: ZoneId, onEdit: () -> Unit) {
    val relapse = stretch.endedBy
    val detail = (relapse.triggers.sorted().map { it.label } + listOfNotNull(relapse.note.takeIf { it.isNotBlank() })).joinToString(", ")
    RowCard {
        Row(
            Modifier.fillMaxWidth().clickable(onClickLabel = "Ubah catatan", role = Role.Button, onClick = onEdit).heightIn(min = 72.dp).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(relapse.at.atZone(zone).format(ShortMoment), style = MaterialTheme.typography.titleMedium)
                Text(detail.ifEmpty { "Tanpa pemicu" }, style = MaterialTheme.typography.bodySmall, color = Muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            Text("${stretch.days} hari", style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.End)
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = Muted)
        }
    }
}

@Composable
internal fun FreeDaysPrivacyScreen(counter: FreeDayCounter, hasDeviceLock: Boolean, saving: Boolean, onBack: () -> Unit, onAlias: () -> Unit, onChange: (FreeDayCounter) -> Unit, onDelete: () -> Unit) {
    Column(Modifier.widthIn(max = 600.dp).fillMaxSize()) {
        PageHeader("Privasi", onBack)
        Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            RowCard { SettingRow(rememberVectorPainter(Icons.Outlined.Person), "Nama di aplikasi", onAlias, value = counter.alias, enabled = !saving) }
            RowCard {
                ToggleRow("Kunci halaman ini", lockDetail(hasDeviceLock), counter.locked && hasDeviceLock, !saving && hasDeviceLock) { onChange(counter.copy(locked = it)) }
                RowDivider()
                ToggleRow("Tampilkan di Hari Ini", TODAY_DETAIL, counter.onToday, !saving) { onChange(counter.copy(onToday = it)) }
                RowDivider()
                ToggleRow("Sembunyikan angkanya", "Kartu di Hari Ini hanya menampilkan nama.", counter.hideCount, !saving) { onChange(counter.copy(hideCount = it)) }
                RowDivider()
                ToggleRow("Ikutkan ke backup", "File backup bisa dibaca siapa pun yang membukanya. Kalau mati, data ini hilang saat ganti HP.", counter.inBackup, !saving) { onChange(counter.copy(inBackup = it)) }
            }
            OutlinedButton(
                onClick = onDelete, enabled = !saving, shape = FieldShape, border = BorderStroke(2.dp, MaterialTheme.colorScheme.error.copy(alpha = .4f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error), modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
            ) { Text("Hapus semua data penghitung") }
        }
    }
}
