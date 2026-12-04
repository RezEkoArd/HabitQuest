package com.rezekoard.habitquest.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rezekoard.habitquest.R
import com.rezekoard.habitquest.domain.FreeDayCounter
import com.rezekoard.habitquest.domain.FreeDaySummary
import com.rezekoard.habitquest.domain.PlantStage
import com.rezekoard.habitquest.domain.Relapse
import com.rezekoard.habitquest.domain.RelapseTrigger
import com.rezekoard.habitquest.domain.freeStretches
import com.rezekoard.habitquest.domain.isWidening
import com.rezekoard.habitquest.domain.summarizeFreeDays
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.delay

internal val CounterLocale: Locale = Locale.forLanguageTag("id-ID")
private val LongMoment = DateTimeFormatter.ofPattern("EEEE d MMMM, HH.mm", CounterLocale)

/** Current time, refreshed often enough for a counter that shows hours. */
@Composable
internal fun rememberNow(): Instant {
    val now by produceState(Instant.now()) { while (true) { delay(15_000); value = Instant.now() } }
    return now
}

internal fun summaryOf(counter: FreeDayCounter, relapses: List<Relapse>, now: Instant): FreeDaySummary = summarizeFreeDays(counter.startedAt, relapses, now, ZoneId.systemDefault())

private fun countText(summary: FreeDaySummary): String = if (summary.days > 0) "${summary.days} hari" else "${summary.hours} jam"

/** Entry on Today. It shows the alias only, never what is being counted. */
@Composable
internal fun CounterCard(counter: FreeDayCounter, relapses: List<Relapse>, onOpen: () -> Unit) {
    val count = if (counter.hideCount) null else countText(summaryOf(counter, relapses, rememberNow()))
    Surface(onClick = onOpen, color = SunSoft, contentColor = OnSunSoft, shape = RoundedCornerShape(20.dp)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 72.dp).padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(painterResource(R.drawable.ic_shield), null, Modifier.size(28.dp))
            Text(counter.alias, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (count != null) Text(count, style = MaterialTheme.typography.titleLarge)
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null)
        }
    }
}

@Composable
internal fun LockedCounterScreen(onBack: () -> Unit, onUnlock: () -> Unit) {
    Column(Modifier.widthIn(max = 600.dp).fillMaxSize()) {
        Row(Modifier.padding(start = 8.dp, top = 12.dp)) { IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Kembali") } }
        Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Box(Modifier.size(112.dp).background(DeepForest, RoundedCornerShape(38.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Outlined.Lock, null, Modifier.size(52.dp), tint = Leaf) }
            Spacer(Modifier.height(24.dp))
            Text("Halaman ini terkunci", Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text("Pakai sidik jari atau PIN HP-mu untuk membukanya.", style = MaterialTheme.typography.bodyLarge, color = Muted, textAlign = TextAlign.Center)
        }
        PrimaryButton("Buka kunci", onUnlock, Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
    }
}

@Composable
internal fun FreeDaysScreen(counter: FreeDayCounter, relapses: List<Relapse>, onBack: () -> Unit, onPrivacy: () -> Unit, onRelapse: () -> Unit, onHistory: () -> Unit) {
    val summary = summaryOf(counter, relapses, rememberNow())
    val widening = remember(counter.startedAt, relapses) { isWidening(freeStretches(counter.startedAt, relapses)) }
    Column(Modifier.widthIn(max = 600.dp).fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 20.dp, top = 12.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Kembali") }
            Text(counter.alias, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.headlineSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            FilledIconButton(
                onClick = onPrivacy, shape = RoundedCornerShape(16.dp), modifier = Modifier.size(48.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = Ink),
            ) { Icon(painterResource(R.drawable.ic_settings), "Privasi") }
        }
        Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            CountPanel(summary)
            OutlinedButton(
                onClick = onRelapse, shape = FieldShape, border = BorderStroke(2.dp, FieldBorder), colors = ButtonDefaults.outlinedButtonColors(contentColor = Ink),
                modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
            ) { Text("Catat relapse", style = MaterialTheme.typography.titleMedium) }
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val modifier = Modifier.weight(1f).fillMaxHeight()
                Stat(if (summary.recordDays == 0) "–" else "${summary.recordDays} hari", "Rekor terbaik", modifier)
                Stat("${summary.totalDays} hari", "Total hari bebas", modifier)
                Stat("${summary.relapses}", "Relapse tercatat", modifier)
            }
            FlowerPanel(summary)
            RowCard {
                SettingRow(painterResource(R.drawable.ic_chart), "Riwayat dan pola", onHistory, detail = when {
                    relapses.isEmpty() -> "Muncul setelah ada catatan"
                    widening -> "Jarak antar relapse makin panjang"
                    else -> "Lihat apa yang biasanya memicu"
                })
            }
        }
    }
}

@Composable
private fun CountPanel(summary: FreeDaySummary) {
    val firstDay = summary.days == 0
    val since = summary.since.atZone(ZoneId.systemDefault()).format(LongMoment)
    val lead = if (!firstDay) "Bebas selama" else if (summary.relapses == 0) "Hari pertama, sudah" else "Mulai lagi, sudah"
    val digits = (if (firstDay) summary.hours else summary.days).toString()
    val next = if (firstDay) "${24 - summary.hours} jam lagi menuju 1 hari" else "${summary.nextTarget - summary.days} hari lagi menuju ${summary.nextTarget} hari"
    Surface(color = DeepForest, contentColor = OnGarden, shape = RoundedCornerShape(28.dp)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Column(Modifier.clearAndSetSemantics { contentDescription = "$lead ${countText(summary)}, sejak $since" }, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(lead, style = MaterialTheme.typography.bodyLarge, color = GardenMuted)
                Row {
                    // Already the largest text on the page, so it keeps its size at any font scale.
                    val size = with(LocalDensity.current) { (if (digits.length < 4) 92.dp else 68.dp).toSp() }
                    Text(digits, Modifier.alignByBaseline(), style = MaterialTheme.typography.headlineLarge.copy(fontSize = size, lineHeight = size * 1.15f))
                    Spacer(Modifier.width(10.dp))
                    Text(if (firstDay) "jam" else "hari", Modifier.alignByBaseline(), style = MaterialTheme.typography.headlineLarge)
                }
                Text(if (!firstDay && summary.hours > 0) "${summary.hours} jam lebih, sejak $since" else "Sejak $since", style = MaterialTheme.typography.bodyMedium, color = GardenMuted, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(20.dp))
            LinearProgressIndicator(progress = { summary.progress }, modifier = Modifier.fillMaxWidth().height(12.dp).clearAndSetSemantics { }, color = Sun, trackColor = GardenSoil, gapSize = 0.dp, drawStopIndicator = {})
            Spacer(Modifier.height(10.dp))
            Text(next, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun FlowerPanel(summary: FreeDaySummary) {
    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(24.dp), border = BorderStroke(1.dp, Hairline)) {
        Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (summary.blooms == 0) "Bunga pertamamu" else "${summary.blooms} bunga mekar", Modifier.semantics { heading() }, style = MaterialTheme.typography.titleLarge)
            Text("Setiap 30 hari bebas menjadi satu bunga. Relapse hari ini tidak menghapusnya.", style = MaterialTheme.typography.bodyMedium, color = Muted)
            Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                FlowerBed(summary)
                Text(when (summary.blooms) {
                    0 -> "${summary.daysToNextBloom} hari lagi sampai mekar"
                    1 -> "${summary.daysToNextBloom} hari lagi sampai bunga kedua"
                    else -> "${summary.daysToNextBloom} hari lagi sampai bunga ke-${summary.blooms + 1}"
                }, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

/** Newest bloom beside the plant that is still growing; older blooms are counted in the title. */
@Composable
private fun FlowerBed(summary: FreeDaySummary) {
    Row(Modifier.background(DeepForest, RoundedCornerShape(20.dp)).padding(horizontal = 10.dp, vertical = 8.dp)) {
        if (summary.blooms > 0) Plant(PlantStage.BLOOM, Modifier.size(76.dp))
        Plant(summary.growing, Modifier.size(76.dp))
    }
}

/** A small habit that takes the place of a trigger. It is offered, never created on its own. */
internal class Replacement(val text: String, val habit: HabitTemplate)

private fun replacement(text: String, name: String, hour: Int, minute: Int = 0, category: String = "Personal", target: Int = 1, unit: String = "kali") =
    Replacement(text, HabitTemplate(name, category, target, unit, 127, LocalTime.of(hour, minute)))

internal val Replacements: Map<RelapseTrigger, Replacement> = mapOf(
    RelapseTrigger.LATE_NIGHT to replacement("taruh HP di luar kamar, setiap hari pukul 21.30.", "HP di luar kamar", 21, 30),
    RelapseTrigger.ALONE to replacement("hubungi satu teman, setiap hari pukul 19.00.", "Hubungi teman", 19),
    RelapseTrigger.BORED to replacement("jalan kaki 15 menit, setiap hari pukul 17.00.", "Jalan kaki", 17, category = "Olahraga", target = 15, unit = "menit"),
    RelapseTrigger.STRESS to replacement("tarik napas pelan 5 menit, setiap hari pukul 20.00.", "Napas pelan", 20, target = 5, unit = "menit"),
    RelapseTrigger.SOCIAL_MEDIA to replacement("tutup media sosial, setiap hari pukul 21.00.", "Tutup media sosial", 21),
    RelapseTrigger.SAD to replacement("tulis satu halaman jurnal, setiap hari pukul 20.00.", "Tulis jurnal", 20, unit = "halaman"),
)

/** Shown right after the newest relapse is recorded. [trigger] is set once a pattern is clear. */
@Composable
internal fun RelapseSavedScreen(endedDays: Int, summary: FreeDaySummary, trigger: RelapseTrigger?, saving: Boolean, onPlant: () -> Unit, onContinue: () -> Unit, onUndo: () -> Unit) {
    Column(Modifier.widthIn(max = 600.dp).fillMaxSize()) {
        Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            FlowerBed(summary)
            Spacer(Modifier.height(20.dp))
            Text(if (endedDays > 0) "$endedDays hari itu tetap milikmu" else "Kamu tetap bisa mulai lagi", Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text("Relapse tidak menghapus usahamu. Hitungan baru sudah dimulai.", style = MaterialTheme.typography.bodyLarge, color = Muted, textAlign = TextAlign.Center)
            Spacer(Modifier.height(20.dp))
            RowCard {
                Fact("Total hari bebas", "${summary.totalDays} hari")
                RowDivider()
                Fact("Rekor terbaik", if (summary.recordDays == 0) "–" else "${summary.recordDays} hari")
                RowDivider()
                Fact("Bunga mekar", "${summary.blooms}")
            }
            val suggestion = trigger?.let { Replacements[it] }
            if (suggestion != null) {
                Spacer(Modifier.height(14.dp))
                Surface(color = SunSoft, contentColor = OnSunSoft, shape = RoundedCornerShape(22.dp)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("${trigger.label} sering jadi pemicu", style = MaterialTheme.typography.titleLarge)
                        Text("Coba satu habit kecil: ${suggestion.text}", style = MaterialTheme.typography.bodyMedium)
                        Button(
                            onClick = onPlant, enabled = !saving, shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = OnSunSoft, contentColor = SunSoft),
                            modifier = Modifier.padding(top = 8.dp).fillMaxWidth().heightIn(min = 48.dp),
                        ) { Text("Tanam habit ini") }
                    }
                }
            }
        }
        Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            PrimaryButton("Lanjut", onContinue, enabled = !saving)
            QuietButton("Salah catat, batalkan", onUndo, enabled = !saving)
        }
    }
}

@Composable
private fun Fact(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp).semantics(mergeDescendants = true) { }, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge, color = Muted)
        Text(value, style = MaterialTheme.typography.titleMedium)
    }
}
