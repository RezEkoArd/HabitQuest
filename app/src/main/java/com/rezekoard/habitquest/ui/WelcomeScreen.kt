package com.rezekoard.habitquest.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rezekoard.habitquest.R
import com.rezekoard.habitquest.domain.PlantStage
import com.rezekoard.habitquest.domain.weekdayLabel
import java.time.LocalTime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun WelcomeScreen(onContinue: suspend (String) -> Unit, onRestore: () -> Unit = {}) {
    var name by rememberSaveable { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    fun submit() {
        if (name.isBlank() || saving) return
        saving = true
        error = null
        scope.launch {
            try { onContinue(name.trim()) }
            catch (exception: CancellationException) { throw exception }
            catch (_: Exception) { error = "Nama belum tersimpan. Silakan coba lagi." }
            finally { saving = false }
        }
    }
    SystemBarIcons(darkStatusIcons = false, darkNavigationIcons = !LocalPalette.current.isDark)
    Column(Modifier.fillMaxSize().background(DeepForest).statusBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        // The artwork gives way when the keyboard or large text needs the room.
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.BottomCenter) {
            val height = maxHeight
            if (height > 72.dp) Row(Modifier.align(Alignment.TopCenter).padding(top = 20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(painterResource(R.drawable.ic_sprout), null, Modifier.size(26.dp), tint = Leaf)
                Text("habitquest", style = MaterialTheme.typography.titleLarge, color = OnGarden)
            }
            if (height > 230.dp) Row(Modifier.padding(bottom = 16.dp), verticalAlignment = Alignment.Bottom) {
                Plant(PlantStage.SPROUT, Modifier.size(84.dp))
                Plant(PlantStage.BUD, Modifier.size(122.dp))
                Plant(PlantStage.BLOOM, Modifier.size(146.dp))
            }
        }
        Surface(Modifier.widthIn(max = 600.dp).fillMaxWidth(), color = Canvas, shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)) {
            Column(Modifier.navigationBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 28.dp, bottom = 16.dp)) {
                Text("Tumbuhkan kebiasaan kecilmu", Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(8.dp))
                Text("Setiap habit jadi satu tanaman. Rawat sedikit demi sedikit sampai mekar.", style = MaterialTheme.typography.bodyLarge, color = Muted)
                Spacer(Modifier.height(20.dp))
                LabeledField(
                    name, { name = it.take(NAME_LIMIT); error = null }, "Nama panggilan", enabled = !saving, error = error, placeholder = "Contoh: Sari",
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done), keyboardActions = KeyboardActions(onDone = { submit() }),
                )
                Spacer(Modifier.height(16.dp))
                PrimaryButton(if (saving) "Menyimpan…" else "Mulai perjalanan", { submit() }, enabled = name.isNotBlank() && !saving)
                Spacer(Modifier.height(4.dp))
                QuietButton("Pulihkan dari backup", onRestore, enabled = !saving)
                Text("Tersimpan di perangkatmu. Tanpa akun.", Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodySmall, color = Muted, textAlign = TextAlign.Center)
            }
        }
    }
}

/** Starting point for a first habit. Nothing is created until the form is saved. */
internal data class HabitTemplate(val name: String, val category: String, val target: Int, val unit: String, val weekdays: Int, val reminder: LocalTime? = null)

internal val HabitTemplates = listOf(
    HabitTemplate("Workout pagi", "Olahraga", 30, "menit", 0b0010101),
    HabitTemplate("Baca buku", "Belajar", 15, "halaman", 127),
    HabitTemplate("Buat konten", "Kreativitas", 1, "konten", 0b0011111),
    HabitTemplate("Minum air", "Personal", 8, "gelas", 127),
)

@Composable
internal fun FirstHabitScreen(userName: String, onBack: () -> Unit, onPick: (Int) -> Unit, onBlank: () -> Unit) {
    var picked by rememberSaveable { mutableIntStateOf(1) }
    Column(Modifier.widthIn(max = 600.dp).fillMaxSize()) {
        PageHeader("Habit pertama", onBack)
        Column(Modifier.fillMaxWidth().weight(1f).verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, top = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Mau mulai dari mana, $userName?", style = MaterialTheme.typography.headlineLarge)
            Text("Pilih satu contoh. Semua isinya masih bisa kamu ubah.", Modifier.padding(bottom = 8.dp), style = MaterialTheme.typography.bodyLarge, color = Muted)
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                HabitTemplates.forEachIndexed { index, template ->
                    val style = categoryStyle(template.category)
                    val selected = index == picked
                    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(20.dp), border = BorderStroke(2.dp, if (selected) Forest else Hairline)) {
                        Row(
                            Modifier.fillMaxWidth().selectable(selected, role = Role.RadioButton) { picked = index }.heightIn(min = 80.dp).padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(Modifier.size(48.dp).background(style.tint, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) { Icon(painterResource(style.icon), null, Modifier.size(26.dp), tint = style.color) }
                            Column(Modifier.weight(1f)) {
                                Text(template.name, style = MaterialTheme.typography.titleMedium)
                                Text("${template.target} ${template.unit} · ${weekdayLabel(template.weekdays).replace(" · ", ", ")}", style = MaterialTheme.typography.bodyMedium, color = Muted)
                            }
                            RadioButton(selected, onClick = null)
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            PrimaryButton("Atur habit ini", { onPick(picked) })
            QuietButton("Buat sendiri dari awal", onBlank)
        }
    }
}

@Composable
fun StartupScreen(error: String? = null, onRetry: () -> Unit = {}) {
    Column(Modifier.fillMaxSize().background(Canvas).safeDrawingPadding().padding(28.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        if (error == null) {
            Icon(painterResource(R.drawable.ic_sprout), null, Modifier.size(48.dp), tint = Forest)
            Spacer(Modifier.height(20.dp))
            CircularProgressIndicator(Modifier.size(28.dp), color = Forest)
        } else {
            Text("Data belum bisa dibuka", Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(error, style = MaterialTheme.typography.bodyLarge, color = Muted, textAlign = TextAlign.Center)
            Spacer(Modifier.height(20.dp))
            PrimaryButton("Coba lagi", onRetry, Modifier.widthIn(max = 360.dp))
        }
    }
}
