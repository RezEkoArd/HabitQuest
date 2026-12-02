package com.rezekoard.habitquest.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import com.rezekoard.habitquest.domain.PlantStage

private val Stem = Color(0xFF5E9E4A)
private val ShadedLeaf = Color(0xFF7DBB58)
private val FlowerCore = Color(0xFF8A4B12)

private fun path(data: String) = PathParser().parsePathString(data).toPath()
private val LowerLeft = path("M50,76C36,76 27,68 26,55C41,55 50,64 50,76Z")
private val LowerRight = path("M50,71C50,59 59,50 74,50C73,63 64,71 50,71Z")
private val UpperLeft = path("M50,57C39,57 32,50 31,39C43,39 50,46 50,57Z")
private val UpperRight = path("M50,51C50,41 57,34 69,34C68,45 61,51 50,51Z")
private val BudBase = path("M42,29C42,38 58,38 58,29C54,33 46,33 42,29Z")
private val Petals = listOf(Offset(50f, 13f), Offset(61f, 21f), Offset(57f, 33f), Offset(43f, 33f), Offset(39f, 21f))

/** Decorative; callers describe the plant in their own semantics. [bright] shows that the habit is done for the day. */
@Composable
internal fun Plant(stage: PlantStage, modifier: Modifier = Modifier, bright: Boolean = true) {
    val strength by animateFloatAsState(if (bright) 1f else .5f, label = "plant strength")
    Box(modifier) {
        Spacer(Modifier.fillMaxSize().drawBehind {
            onPlantGrid { drawOval(GardenSoil, topLeft = Offset(18f, 84f), size = Size(64f, 14f)) }
        })
        // A layer fades the plant as one shape, so overlapping leaves do not show through each other.
        Spacer(Modifier.fillMaxSize().graphicsLayer { alpha = strength }.drawBehind { onPlantGrid { drawPlant(stage) } })
    }
}

/** Plant artwork is drawn on a 100 × 100 grid. */
private inline fun DrawScope.onPlantGrid(crossinline draw: DrawScope.() -> Unit) =
    scale(size.minDimension / 100f, pivot = Offset.Zero) { draw() }

private fun DrawScope.drawPlant(stage: PlantStage) {
    val top = when (stage) { PlantStage.SPROUT -> 68f; PlantStage.LEAF -> 48f; else -> 34f }
    drawLine(Stem, Offset(50f, 90f), Offset(50f, top), strokeWidth = 4f, cap = StrokeCap.Round)
    drawPath(LowerLeft, ShadedLeaf)
    drawPath(LowerRight, Leaf)
    if (stage == PlantStage.SPROUT) return
    drawPath(UpperLeft, ShadedLeaf)
    drawPath(UpperRight, Leaf)
    if (stage == PlantStage.BUD) {
        drawOval(Sun, topLeft = Offset(42f, 14f), size = Size(16f, 22f))
        drawPath(BudBase, Stem)
    }
    if (stage == PlantStage.BLOOM) {
        Petals.forEach { drawCircle(Sun, radius = 8f, center = it) }
        drawCircle(FlowerCore, radius = 7f, center = Offset(50f, 24f))
    }
}
