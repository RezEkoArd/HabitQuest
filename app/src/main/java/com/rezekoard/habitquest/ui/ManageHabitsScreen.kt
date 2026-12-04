package com.rezekoard.habitquest.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.rezekoard.habitquest.R
import com.rezekoard.habitquest.domain.Habit
import com.rezekoard.habitquest.domain.weekdayLabel

/** [onReorder] receives the new order of active habits and a callback that puts the old order back if saving fails. */
@Composable
internal fun ManageHabitsScreen(
    habits: List<Habit>, saving: Boolean, onBack: () -> Unit, onOpen: (Habit) -> Unit, onRestore: (Habit) -> Unit, onCreate: () -> Unit,
    onReorder: (List<Long>, () -> Unit) -> Unit,
) {
    var showArchive by rememberSaveable { mutableStateOf(false) }
    val (archived, active) = habits.partition { it.isArchived }
    Column(Modifier.widthIn(max = 600.dp).fillMaxSize()) {
        PageHeader("Kelola habit", onBack)
        Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SegmentedChoice(listOf("Aktif (${active.size})", "Arsip (${archived.size})"), if (showArchive) 1 else 0) { showArchive = it == 1 }
            Text(
                when {
                    showArchive && archived.isEmpty() -> "Belum ada habit di arsip."
                    showArchive -> "Riwayat dan XP tetap tersimpan. Habit yang dipulihkan aktif mulai besok."
                    active.isEmpty() -> "Belum ada habit aktif."
                    active.size == 1 -> "Tekan habit untuk membuka detailnya."
                    else -> "Geser atau pakai panah untuk mengatur urutan. Tekan habit untuk membuka detailnya."
                },
                style = MaterialTheme.typography.bodyMedium, color = Muted,
            )
        }
        if (showArchive) LazyColumn(Modifier.fillMaxWidth().weight(1f), contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(archived, key = { it.id }) { habit ->
                HabitRow(habit, onOpen = { onOpen(habit) }, leading = { Spacer(Modifier.width(16.dp)) }) {
                    Button(
                        onClick = { onRestore(habit) }, enabled = !saving, shape = RoundedCornerShape(14.dp), contentPadding = PaddingValues(horizontal = 16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SoftGreen, contentColor = OnSoftGreen), modifier = Modifier.padding(end = 8.dp).heightIn(min = 48.dp),
                    ) { Text("Pulihkan") }
                }
            }
        }
        else ActiveHabits(active, !saving, Modifier.fillMaxWidth().weight(1f), onOpen, onReorder)
        PrimaryButton("Tambah habit", onCreate, Modifier.padding(horizontal = 20.dp, vertical = 12.dp))
    }
}

@Composable
private fun ActiveHabits(active: List<Habit>, enabled: Boolean, modifier: Modifier, onOpen: (Habit) -> Unit, onReorder: (List<Long>, () -> Unit) -> Unit) {
    val listState = rememberLazyListState()
    val saved = active.map { it.id }
    val byId = active.associateBy { it.id }
    var order by remember(saved) { mutableStateOf(saved) }
    var dragged by remember { mutableStateOf<Long?>(null) }
    var draggedTop by remember { mutableFloatStateOf(0f) }
    val edge = with(LocalDensity.current) { 48.dp.toPx() }

    fun apply(next: List<Long>) {
        order = next
        if (next != saved) onReorder(next) { order = saved }
    }
    fun move(index: Int, by: Int) = apply(order.toMutableList().apply { add(index + by, removeAt(index)) })
    fun followFinger() {
        val visible = listState.layoutInfo.visibleItemsInfo
        val item = visible.find { it.key == dragged } ?: return
        // The layout is one frame behind a swap; acting on the old positions would swap straight back.
        if (visible.map { it.key } != order.filter { id -> visible.any { it.key == id } }) return
        val center = draggedTop + item.size / 2f
        val target = visible.find { it.key != dragged && center >= it.offset && center < it.offset + it.size } ?: return
        val from = order.indexOf(item.key)
        val to = order.indexOf(target.key)
        val middle = target.offset + target.size / 2f
        if (if (to > from) center < middle else center > middle) return
        // Keep the scroll position instead of following the first visible row to its new place.
        listState.requestScrollToItem(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset)
        order = order.toMutableList().apply { add(to, removeAt(from)) }
    }
    LaunchedEffect(dragged, saved) {
        if (dragged == null) return@LaunchedEffect
        while (true) {
            withFrameNanos { }
            val info = listState.layoutInfo
            val size = info.visibleItemsInfo.find { it.key == dragged }?.size ?: continue
            val step = if (draggedTop < info.viewportStartOffset) -edge / 6 else if (draggedTop + size > info.viewportEndOffset) edge / 6 else 0f
            if (step != 0f && listState.scrollBy(step) != 0f) followFinger()
        }
    }

    LazyColumn(modifier, listState, contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(order.mapNotNull(byId::get), key = { it.id }) { habit ->
            val index = order.indexOf(habit.id)
            val isDragged = habit.id == dragged
            val placement = if (isDragged) Modifier.zIndex(1f).graphicsLayer {
                translationY = draggedTop - (listState.layoutInfo.visibleItemsInfo.find { it.key == habit.id }?.offset?.toFloat() ?: draggedTop)
            } else Modifier.animateItem()
            HabitRow(habit, onOpen = { onOpen(habit) }, modifier = placement, highlighted = isDragged, leading = {
                // Dragging is for touch; the arrows do the same for everyone else.
                Box(
                    Modifier.size(width = 48.dp, height = 56.dp).pointerInput(habit.id, saved, enabled) {
                        if (enabled) detectDragGestures(
                            onDragStart = {
                                listState.layoutInfo.visibleItemsInfo.find { it.key == habit.id }?.let { draggedTop = it.offset.toFloat(); dragged = habit.id }
                            },
                            onDrag = { change, amount -> change.consume(); draggedTop += amount.y; followFinger() },
                            onDragEnd = { dragged = null; apply(order) },
                            onDragCancel = { dragged = null; order = saved },
                        )
                    },
                    contentAlignment = Alignment.Center,
                ) { Icon(painterResource(R.drawable.ic_drag), null, tint = Muted) }
            }) {
                IconButton(onClick = { move(index, -1) }, enabled = enabled && index > 0, modifier = Modifier.size(48.dp)) { Icon(Icons.Outlined.KeyboardArrowUp, "Naikkan ${habit.name}") }
                IconButton(onClick = { move(index, 1) }, enabled = enabled && index < order.lastIndex, modifier = Modifier.size(48.dp)) { Icon(Icons.Outlined.KeyboardArrowDown, "Turunkan ${habit.name}") }
            }
        }
    }
}

@Composable
private fun HabitRow(
    habit: Habit, onOpen: () -> Unit, modifier: Modifier = Modifier, highlighted: Boolean = false,
    leading: @Composable () -> Unit, trailing: @Composable RowScope.() -> Unit,
) {
    Surface(
        modifier, color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(20.dp),
        border = BorderStroke(if (highlighted) 2.dp else 1.dp, if (highlighted) Forest else Hairline), shadowElevation = if (highlighted) 6.dp else 0.dp,
    ) {
        Row(Modifier.fillMaxWidth().padding(end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            leading()
            Column(Modifier.weight(1f).clickable(onClickLabel = "Buka detail", onClick = onOpen).heightIn(min = 72.dp).padding(vertical = 12.dp), verticalArrangement = Arrangement.Center) {
                Text(habit.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text("${habit.configuredTarget} ${habit.unit} · ${weekdayLabel(habit.configuredWeekdays)}", style = MaterialTheme.typography.bodySmall, color = Muted)
            }
            trailing()
        }
    }
}
