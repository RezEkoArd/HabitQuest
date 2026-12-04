package com.rezekoard.habitquest.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rezekoard.habitquest.domain.Achievement
import com.rezekoard.habitquest.domain.Milestone
import com.rezekoard.habitquest.domain.PlantStage
import com.rezekoard.habitquest.domain.levelTitle

private val NightGarden = Color(0xFF123D29)
internal val Milestone.background: Color get() = if (this is Milestone.Level) Sun else Leaf
internal val Milestone.foreground: Color get() = if (this is Milestone.Level) OnSun else OnLeaf

/** The main button lives in the app's bottom bar, so a message with "Batalkan" can still appear above it. */
@Composable
internal fun CelebrationScreen(milestone: Milestone, xp: Int, badges: List<Achievement>, onDone: () -> Unit) {
    val badge = (milestone as? Milestone.Badge)?.let { wanted -> badges.find { it.id == wanted.id } }
    val stage = when (badge?.id) { null -> PlantStage.BUD; "first" -> PlantStage.SPROUT; "week" -> PlantStage.LEAF; else -> PlantStage.BLOOM }
    val title = if (milestone is Milestone.Level) "Level ${milestone.level}!" else if (badge?.id == "month") "Mekar!" else "${badge?.title}!"
    val text = if (milestone is Milestone.Level) {
        val newTitle = levelTitle(milestone.level).takeIf { it != levelTitle(milestone.level - 1) }
        (if (newTitle == null) "" else "Sekarang kamu $newTitle. ") + "$xp XP terkumpul dari ${xp / 20} target yang kamu selesaikan."
    } else "Badge ${badge?.title} terbuka. ${badge?.summary}."
    SystemBarIcons(darkStatusIcons = true, darkNavigationIcons = true)
    Box(Modifier.fillMaxSize().semantics { paneTitle = title }) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 72.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
        ) {
            Box(Modifier.size(248.dp).background(NightGarden, CircleShape), contentAlignment = Alignment.Center) { Plant(stage, Modifier.size(190.dp)) }
            Spacer(Modifier.height(32.dp))
            Text(title, Modifier.semantics { heading() }, style = MaterialTheme.typography.headlineLarge.copy(fontSize = 40.sp, lineHeight = 46.sp, letterSpacing = (-1.2).sp), color = milestone.foreground, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(text, Modifier.widthIn(max = 320.dp), style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp, lineHeight = 26.sp), color = milestone.foreground, textAlign = TextAlign.Center)
        }
        FilledIconButton(
            onClick = onDone, shape = RoundedCornerShape(16.dp), modifier = Modifier.align(Alignment.TopEnd).padding(top = 12.dp, end = 20.dp).size(48.dp),
            colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.White.copy(alpha = .5f), contentColor = milestone.foreground),
        ) { Icon(Icons.Outlined.Close, "Tutup") }
    }
}

@Composable
internal fun CelebrationButton(onDone: () -> Unit) {
    Button(
        onClick = onDone, shape = FieldShape, colors = ButtonDefaults.buttonColors(containerColor = NightGarden, contentColor = OnGarden),
        modifier = Modifier.navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp).fillMaxWidth().heightIn(min = 56.dp),
    ) { Text("Lanjut", style = MaterialTheme.typography.titleMedium) }
}
