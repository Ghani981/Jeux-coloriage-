package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import com.example.data.AnimalCatalog
import com.example.model.AnimalDefinition
import com.example.model.ArtworkState
import com.example.model.BrushStroke
import com.example.model.StrokePoint
import com.example.model.ToolMode
import com.example.ui.theme.OUTLINE_INK_ARGB
import com.example.ui.theme.RainbowSequence
import com.example.ui.theme.UNCOLORED_ZONE_ARGB
import kotlinx.coroutines.launch

@Composable
fun AnimalCanvas(
    definition: AnimalDefinition,
    artwork: ArtworkState,
    modifier: Modifier = Modifier,
    interactive: Boolean = false,
    toolMode: ToolMode = ToolMode.FILL,
    activeStroke: BrushStroke? = null,
    splashColor: Color = Color.White,
    onZoneTapped: (String) -> Unit = {},
    onBrushStart: (StrokePoint) -> Unit = {},
    onBrushMove: (StrokePoint) -> Unit = {},
    onBrushEnd: () -> Unit = {}
) {
    val cachedPaths = remember(definition.animalId) {
        definition.zones.map { zone -> zone to zone.buildPath() }
    }

    val scope = rememberCoroutineScope()
    var splashOrigin by remember { mutableStateOf<Offset?>(null) }
    var activeSplashColor by remember { mutableStateOf(splashColor) }
    val splashProgress = remember { Animatable(0f) }

    val latestToolMode by rememberUpdatedState(toolMode)
    val latestSplashColor by rememberUpdatedState(splashColor)
    val latestOnZoneTapped by rememberUpdatedState(onZoneTapped)
    val latestOnBrushStart by rememberUpdatedState(onBrushStart)
    val latestOnBrushMove by rememberUpdatedState(onBrushMove)
    val latestOnBrushEnd by rememberUpdatedState(onBrushEnd)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .background(Color(UNCOLORED_ZONE_ARGB))
    ) {
        val gestureModifier = if (interactive) {
            Modifier
                .fillMaxSize()
                .pointerInput(definition.animalId, latestToolMode) {
                    if (latestToolMode == ToolMode.FILL) {
                        detectTapGestures { offset ->
                            val scale = minOf(size.width, size.height) / AnimalCatalog.LOGICAL_SIZE
                            val ox = (size.width - AnimalCatalog.LOGICAL_SIZE * scale) / 2f
                            val oy = (size.height - AnimalCatalog.LOGICAL_SIZE * scale) / 2f
                            val lx = ((offset.x - ox) / scale).coerceIn(0f, 999f)
                            val ly = ((offset.y - oy) / scale).coerceIn(0f, 999f)
                            val hitZone = AnimalCatalog.hitTestZone(definition, lx, ly)
                            if (hitZone != null) {
                                latestOnZoneTapped(hitZone)
                                splashOrigin = Offset(lx, ly)
                                activeSplashColor = latestSplashColor
                                scope.launch {
                                    splashProgress.snapTo(0f)
                                    splashProgress.animateTo(
                                        targetValue = 1f,
                                        animationSpec = tween(380, easing = FastOutSlowInEasing)
                                    )
                                    splashOrigin = null
                                }
                            }
                        }
                    } else {
                        detectDragGestures(
                            onDragStart = { offset ->
                                val scale = minOf(size.width, size.height) / AnimalCatalog.LOGICAL_SIZE
                                val ox = (size.width - AnimalCatalog.LOGICAL_SIZE * scale) / 2f
                                val oy = (size.height - AnimalCatalog.LOGICAL_SIZE * scale) / 2f
                                latestOnBrushStart(
                                    StrokePoint(
                                        x = ((offset.x - ox) / scale).coerceIn(0f, 1000f),
                                        y = ((offset.y - oy) / scale).coerceIn(0f, 1000f)
                                    )
                                )
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val scale = minOf(size.width, size.height) / AnimalCatalog.LOGICAL_SIZE
                                val ox = (size.width - AnimalCatalog.LOGICAL_SIZE * scale) / 2f
                                val oy = (size.height - AnimalCatalog.LOGICAL_SIZE * scale) / 2f
                                latestOnBrushMove(
                                    StrokePoint(
                                        x = ((change.position.x - ox) / scale).coerceIn(0f, 1000f),
                                        y = ((change.position.y - oy) / scale).coerceIn(0f, 1000f)
                                    )
                                )
                            },
                            onDragEnd = { latestOnBrushEnd() },
                            onDragCancel = { latestOnBrushEnd() }
                        )
                    }
                }
        } else {
            Modifier.fillMaxSize()
        }

        Canvas(modifier = gestureModifier) {
            val scale = minOf(size.width, size.height) / AnimalCatalog.LOGICAL_SIZE
            val ox = (size.width - AnimalCatalog.LOGICAL_SIZE * scale) / 2f
            val oy = (size.height - AnimalCatalog.LOGICAL_SIZE * scale) / 2f

            withTransform({
                translate(left = ox, top = oy)
                scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
            }) {
                // 1. Draw colored zones
                cachedPaths.forEach { (zone, path) ->
                    val colorArgb = artwork.zoneColors[zone.id] ?: zone.defaultArgb
                    drawPath(path = path, color = Color(colorArgb))
                }

                // 2. Draw gentle paint-splash ripple after tap fill
                val origin = splashOrigin
                if (origin != null && splashProgress.value < 1f) {
                    val p = splashProgress.value
                    drawCircle(
                        color = activeSplashColor.copy(alpha = (1f - p) * 0.45f),
                        radius = 24f + p * 170f,
                        center = origin
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = (1f - p) * 0.6f),
                        radius = 16f + p * 120f,
                        center = origin,
                        style = Stroke(width = 8f * (1f - p))
                    )
                }

                // 3. Draw freehand brush strokes beneath crisp outlines
                artwork.strokes.forEach { stroke -> drawBrushStroke(stroke) }
                if (activeStroke != null) {
                    drawBrushStroke(activeStroke)
                }

                // 4. Draw bold storybook ink outlines
                cachedPaths.forEach { (zone, path) ->
                    if (!zone.isBackground || zone.id != "sky") {
                        drawPath(
                            path = path,
                            color = if (zone.isBackground) {
                                Color(OUTLINE_INK_ARGB).copy(alpha = 0.34f)
                            } else {
                                Color(OUTLINE_INK_ARGB)
                            },
                            style = Stroke(
                                width = if (zone.isBackground) 6f else 11f,
                                cap = StrokeCap.Round,
                                join = StrokeJoin.Round
                            )
                        )
                    }
                }

                // 5. Draw cute face details & decorations
                definition.drawDetailsCompose(this)
            }
        }
    }
}

private fun DrawScope.drawBrushStroke(stroke: BrushStroke) {
    if (stroke.points.isEmpty()) return
    if (stroke.points.size == 1) {
        val pt = stroke.points.first()
        val color = when {
            stroke.isEraser -> Color(UNCOLORED_ZONE_ARGB)
            stroke.isRainbow -> RainbowSequence.first()
            else -> Color(stroke.colorArgb)
        }
        drawCircle(color = color, radius = stroke.radius, center = Offset(pt.x, pt.y))
        return
    }
    for (i in 0 until stroke.points.lastIndex) {
        val a = stroke.points[i]
        val b = stroke.points[i + 1]
        val color = when {
            stroke.isEraser -> Color(UNCOLORED_ZONE_ARGB)
            stroke.isRainbow -> RainbowSequence[i % RainbowSequence.size]
            else -> Color(stroke.colorArgb)
        }
        drawLine(
            color = color,
            start = Offset(a.x, a.y),
            end = Offset(b.x, b.y),
            strokeWidth = stroke.radius * 2f,
            cap = StrokeCap.Round
        )
    }
}
