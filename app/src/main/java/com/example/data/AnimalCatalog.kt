package com.example.data

import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Region
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Path as AndroidPath
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import com.example.model.AnimalDefinition
import com.example.model.AnimalId
import com.example.model.ArtworkState
import com.example.ui.theme.OUTLINE_INK_ARGB
import com.example.ui.theme.RainbowSequence
import com.example.ui.theme.UNCOLORED_ZONE_ARGB
import androidx.compose.ui.graphics.toArgb

object AnimalCatalog {

    const val LOGICAL_SIZE = 1000f

    val animals: List<AnimalDefinition> = listOf(
        buildCatDefinition(),
        buildDogDefinition(),
        buildCowDefinition(),
        buildSheepDefinition(),
        buildDuckDefinition(),
        buildFrogDefinition(),
        buildLionDefinition(),
        buildBirdDefinition()
    )

    private val byId: Map<AnimalId, AnimalDefinition> = animals.associateBy { it.animalId }

    fun get(animalId: AnimalId): AnimalDefinition = byId.getValue(animalId)

    fun nextOf(animalId: AnimalId): AnimalDefinition {
        val idx = animals.indexOfFirst { it.animalId == animalId }
        val nextIdx = (idx + 1) % animals.size
        return animals[nextIdx]
    }

    /**
     * Exact top-most region hit-test on normalized 0..1000 coordinates.
     * Iterates in reverse z-order so foreground ears/muzzles/spots beat background sky/body.
     */
    fun hitTestZone(definition: AnimalDefinition, x: Float, y: Float): String? {
        val px = x.toInt().coerceIn(0, 999)
        val py = y.toInt().coerceIn(0, 999)
        val clip = Region(0, 0, 1000, 1000)
        val region = Region()
        for (i in definition.zones.lastIndex downTo 0) {
            val zone = definition.zones[i]
            val composePath: Path = zone.buildPath()
            val androidPath: AndroidPath = composePath.asAndroidPath()
            region.setPath(androidPath, clip)
            if (region.contains(px, py)) {
                return zone.id
            }
        }
        return null
    }

    /**
     * Renders the current artwork into a high-resolution PNG Bitmap for sharing.
     */
    fun renderArtworkBitmap(
        definition: AnimalDefinition,
        artwork: ArtworkState,
        sizePx: Int = 1080
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bitmap)
        val scale = sizePx / LOGICAL_SIZE
        canvas.drawColor(UNCOLORED_ZONE_ARGB)
        canvas.save()
        canvas.scale(scale, scale)

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = OUTLINE_INK_ARGB
            strokeWidth = 10f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        // 1. Filled zones
        definition.zones.forEach { zone ->
            val path = zone.buildPath().asAndroidPath()
            fillPaint.color = artwork.zoneColors[zone.id] ?: zone.defaultArgb
            canvas.drawPath(path, fillPaint)
        }

        // 2. Freehand brush strokes clipped under crisp ink outlines
        val brushPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        artwork.strokes.forEach { stroke ->
            if (stroke.points.isEmpty()) return@forEach
            brushPaint.strokeWidth = stroke.radius * 2f
            if (stroke.points.size == 1) {
                val p = stroke.points.first()
                fillPaint.color = when {
                    stroke.isEraser -> UNCOLORED_ZONE_ARGB
                    stroke.isRainbow -> RainbowSequence.first().toArgb()
                    else -> stroke.colorArgb
                }
                canvas.drawCircle(p.x, p.y, stroke.radius, fillPaint)
            } else {
                for (i in 0 until stroke.points.lastIndex) {
                    val a = stroke.points[i]
                    val b = stroke.points[i + 1]
                    brushPaint.color = when {
                        stroke.isEraser -> UNCOLORED_ZONE_ARGB
                        stroke.isRainbow -> RainbowSequence[i % RainbowSequence.size].toArgb()
                        else -> stroke.colorArgb
                    }
                    canvas.drawLine(a.x, a.y, b.x, b.y, brushPaint)
                }
            }
        }

        // 3. Crisp dark ink outlines on top
        definition.zones.forEach { zone ->
            if (!zone.isBackground || zone.id != "sky") {
                val path = zone.buildPath().asAndroidPath()
                strokePaint.strokeWidth = if (zone.isBackground) 6f else 11f
                strokePaint.color = if (zone.isBackground) 0x552D221E else OUTLINE_INK_ARGB
                canvas.drawPath(path, strokePaint)
            }
        }

        // 4. Expressive face & decorative details
        definition.drawDetailsNative(canvas)

        canvas.restore()
        return bitmap
    }
}
