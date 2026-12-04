package com.rezekoard.habitquest.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rezekoard.habitquest.R
import com.rezekoard.habitquest.domain.Achievement
import com.rezekoard.habitquest.domain.achievementsFor
import com.rezekoard.habitquest.domain.levelTitle
import com.rezekoard.habitquest.domain.summarizeProfile

@Composable
fun ProfileScreen(state: HabitUiState, onSettings: () -> Unit = {}, onManageHabits: () -> Unit = {}, onCounter: () -> Unit = {}) {
    val summary = remember(state.habits, state.history, state.date) { summarizeProfile(state.habits, state.history, state.date) }
    val badges = remember(summary) { achievementsFor(summary) }
    var openBadge by rememberSaveable { mutableStateOf<String?>(null) }

    LazyColumn(
        Modifier.widthIn(max = 600.dp).fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item(key = "name") {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(state.userName, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.headlineLarge)
                FilledIconButton(
                    onClick = onSettings, shape = RoundedCornerShape(16.dp), modifier = Modifier.size(48.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = Ink),
                ) { Icon(painterResource(R.drawable.ic_settings), "Pengaturan") }
            }
        }
        item(key = "level") { LevelPanel(state.level, state.xp) }
        item(key = "stats") {
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                val modifier = Modifier.weight(1f).fillMaxHeight()
                Stat("${summary.activeDaysThisMonth}", "Hari aktif bulan ini", modifier)
                Stat("${summary.longestHabitStreak}", "Streak terbaik", modifier)
                Stat("${summary.habitCount}", "Habit aktif", modifier)
            }
        }
        item(key = "badges") {
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Badge", Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleLarge)
                Text("${badges.count { it.isUnlocked }} dari ${badges.size} terbuka", style = MaterialTheme.typography.bodyMedium, color = Muted)
            }
        }
        items(badges, key = { it.id }) { badge -> BadgeRow(badge) { openBadge = badge.id } }
        item(key = "manage") { ProfileLink(R.drawable.ic_sprout, "Kelola habit dan arsip", locked = false, onManageHabits) }
        // Always reachable here, even when its card on Today is turned off.
        state.counter?.let { counter -> item(key = "counter") { ProfileLink(R.drawable.ic_shield, counter.alias, counter.locked && LocalContext.current.hasDeviceLock(), onCounter) } }
        item(key = "kind") { Text("Melewatkan hari tidak mengurangi XP.", Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodyMedium, color = Muted, textAlign = TextAlign.Center) }
    }

    badges.find { it.id == openBadge }?.let { badge ->
        HabitSheet(badge.title, if (badge.isUnlocked) "Badge terbuka" else "Badge terkunci", onDismiss = { openBadge = null }) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                BadgeMedal(badge, 64.dp)
                Text(badge.description, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            }
            BadgeProgress(badge, 12.dp)
            Text("${badge.displayedProgress} dari ${badge.target} ${badge.unit}", style = MaterialTheme.typography.labelLarge)
            PrimaryButton("Tutup", { openBadge = null })
        }
    }
}

@Composable
private fun ProfileLink(icon: Int, text: String, locked: Boolean, onClick: () -> Unit) {
    RowCard {
        Row(
            Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onClick).heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Icon(painterResource(icon), null, Modifier.size(24.dp), tint = Forest)
            Text(text, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            if (locked) Icon(Icons.Outlined.Lock, "Terkunci", Modifier.size(18.dp), tint = Muted)
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, null, tint = Muted)
        }
    }
}

@Composable
private fun LevelPanel(level: Int, xp: Int) {
    Surface(color = DeepForest, contentColor = OnGarden, shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(Modifier.semantics(mergeDescendants = true) { }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.size(76.dp).background(Sun, RoundedCornerShape(26.dp)), contentAlignment = Alignment.Center) {
                    val size = with(LocalDensity.current) { (if (level < 100) 36.dp else 28.dp).toSp() }
                    Text("$level", Modifier.semantics { contentDescription = "Level $level" }, style = MaterialTheme.typography.headlineLarge.copy(fontSize = size, lineHeight = size * 1.2f), color = OnSun)
                }
                Column(Modifier.weight(1f)) {
                    Text(levelTitle(level), style = MaterialTheme.typography.headlineSmall)
                    Text("$xp XP terkumpul", style = MaterialTheme.typography.bodyLarge, color = GardenMuted)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LinearProgressIndicator(
                    progress = { (xp % 100) / 100f }, modifier = Modifier.fillMaxWidth().height(12.dp).clearAndSetSemantics { },
                    color = Sun, trackColor = GardenSoil, gapSize = 0.dp, drawStopIndicator = {},
                )
                Text("${100 - xp % 100} XP lagi ke level ${level + 1}", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun BadgeRow(badge: Achievement, onClick: () -> Unit) {
    Surface(onClick = onClick, color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, Hairline)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 88.dp).padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            BadgeMedal(badge, 56.dp)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(badge.title, style = MaterialTheme.typography.titleMedium)
                if (!badge.isUnlocked) BadgeProgress(badge, 8.dp)
                Text(if (badge.isUnlocked) badge.summary else "${badge.displayedProgress} dari ${badge.target} ${badge.unit}", style = MaterialTheme.typography.bodyMedium, color = Muted)
            }
        }
    }
}

@Composable
private fun BadgeProgress(badge: Achievement, height: Dp) = LinearProgressIndicator(
    progress = { badge.displayedProgress.toFloat() / badge.target }, modifier = Modifier.fillMaxWidth().height(height).clearAndSetSemantics { },
    color = Forest, trackColor = Hairline, gapSize = 0.dp, drawStopIndicator = {},
)

@Composable
private fun BadgeMedal(badge: Achievement, size: Dp) {
    Box(Modifier.size(size).background(if (badge.isUnlocked) Sun else ArchivedTint, CircleShape), contentAlignment = Alignment.Center) {
        val icon = when {
            !badge.isUnlocked -> rememberVectorPainter(Icons.Outlined.Lock)
            badge.id == "first" -> painterResource(R.drawable.ic_sprout)
            badge.id == "week" -> painterResource(R.drawable.ic_flame)
            else -> rememberVectorPainter(Icons.Outlined.Star)
        }
        Icon(icon, null, Modifier.size(size / 2), tint = if (badge.isUnlocked) OnSun else Muted)
    }
}

@Preview(showBackground = true, widthDp = 393, heightDp = 852)
@Composable
private fun ProfilePreview() {
    HabitQuestTheme { ProfileScreen(HabitUiState(userName = "Sari")) }
}
