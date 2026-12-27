package com.example.data

import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Canvas as AndroidCanvas
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.ColoringZone
import com.example.ui.theme.OUTLINE_INK_ARGB
import com.example.ui.theme.UNCOLORED_ZONE_ARGB

internal fun ovalPath(cx: Float, cy: Float, rx: Float, ry: Float): Path = Path().apply {
    addOval(Rect(cx - rx, cy - ry, cx + rx, cy + ry))
}

internal fun roundRectPath(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    radius: Float
): Path = Path().apply {
    addRoundRect(
        RoundRect(
            left = left,
            top = top,
            right = right,
            bottom = bottom,
            cornerRadius = CornerRadius(radius, radius)
        )
    )
}

internal fun skyZone(defaultArgb: Int = 0xFFEAF6FF.toInt()): ColoringZone = ColoringZone(
    id = "sky",
    labelFr = "Ciel",
    defaultArgb = defaultArgb,
    isBackground = true
) {
    Path().apply {
        moveTo(0f, 0f)
        lineTo(1000f, 0f)
        lineTo(1000f, 760f)
        lineTo(0f, 760f)
        close()
    }
}

internal fun sunZone(cx: Float = 845f, cy: Float = 145f, r: Float = 82f): ColoringZone = ColoringZone(
    id = "sun",
    labelFr = "Soleil",
    defaultArgb = UNCOLORED_ZONE_ARGB,
    isBackground = true
) { ovalPath(cx, cy, r, r) }

internal fun cloudZone(
    id: String = "cloud",
    cx: Float = 190f,
    cy: Float = 150f,
    scale: Float = 1f
): ColoringZone = ColoringZone(
    id = id,
    labelFr = "Nuage",
    defaultArgb = UNCOLORED_ZONE_ARGB,
    isBackground = true
) {
    Path().apply {
        addOval(Rect(cx - 95f * scale, cy - 32f * scale, cx - 10f * scale, cy + 44f * scale))
        addOval(Rect(cx - 48f * scale, cy - 68f * scale, cx + 52f * scale, cy + 40f * scale))
        addOval(Rect(cx + 12f * scale, cy - 36f * scale, cx + 98f * scale, cy + 44f * scale))
        addRoundRect(
            RoundRect(
                left = cx - 64f * scale,
                top = cy - 4f * scale,
                right = cx + 68f * scale,
                bottom = cy + 44f * scale,
                cornerRadius = CornerRadius(24f * scale, 24f * scale)
            )
        )
    }
}

internal fun meadowZone(defaultArgb: Int = 0xFFE9F8E6.toInt(), hillY: Float = 720f): ColoringZone = ColoringZone(
    id = "meadow",
    labelFr = "Prairie",
    defaultArgb = defaultArgb,
    isBackground = true
) {
    Path().apply {
        moveTo(0f, hillY)
        cubicTo(260f, hillY - 68f, 720f, hillY + 52f, 1000f, hillY - 36f)
        lineTo(1000f, 1000f)
        lineTo(0f, 1000f)
        close()
    }
}

internal fun pondZone(defaultArgb: Int = 0xFFD9F1FF.toInt(), waterY: Float = 680f): ColoringZone = ColoringZone(
    id = "water",
    labelFr = "Mare",
    defaultArgb = defaultArgb,
    isBackground = true
) {
    Path().apply {
        moveTo(0f, waterY)
        cubicTo(250f, waterY - 34f, 520f, waterY + 34f, 760f, waterY - 22f)
        cubicTo(880f, waterY - 38f, 950f, waterY + 6f, 1000f, waterY - 10f)
        lineTo(1000f, 1000f)
        lineTo(0f, 1000f)
        close()
    }
}

internal val InkColor = Color(OUTLINE_INK_ARGB)
internal val CheekColor = Color(0xFFFFA7B5)
internal val NosePinkColor = Color(0xFFF38CA4)

internal fun DrawScope.drawHappyEyes(
    leftX: Float,
    rightX: Float,
    y: Float,
    eyeRadius: Float = 24f,
    pupilColor: Color = InkColor
) {
    listOf(leftX, rightX).forEach { ex ->
        drawCircle(pupilColor, radius = eyeRadius, center = Offset(ex, y))
        drawCircle(
            Color.White,
            radius = eyeRadius * 0.36f,
            center = Offset(ex - eyeRadius * 0.3f, y - eyeRadius * 0.32f)
        )
        drawCircle(
            Color.White.copy(alpha = 0.85f),
            radius = eyeRadius * 0.16f,
            center = Offset(ex + eyeRadius * 0.3f, y + eyeRadius * 0.25f)
        )
    }
}

internal fun DrawScope.drawRosyCheeks(leftX: Float, rightX: Float, y: Float, rx: Float = 30f, ry: Float = 18f) {
    listOf(leftX, rightX).forEach { cx ->
        drawOval(
            color = CheekColor.copy(alpha = 0.6f),
            topLeft = Offset(cx - rx, y - ry),
            size = Size(rx * 2f, ry * 2f)
        )
    }
}

internal fun DrawScope.drawCatSmile(cx: Float, mouthTopY: Float, span: Float = 44f, strokeWidth: Float = 10f) {
    val smile = Path().apply {
        moveTo(cx, mouthTopY)
        lineTo(cx, mouthTopY + 18f)
        moveTo(cx - span, mouthTopY + 22f)
        cubicTo(cx - span * 0.65f, mouthTopY + 56f, cx - span * 0.15f, mouthTopY + 48f, cx, mouthTopY + 18f)
        cubicTo(cx + span * 0.15f, mouthTopY + 48f, cx + span * 0.65f, mouthTopY + 56f, cx + span, mouthTopY + 22f)
    }
    drawPath(
        path = smile,
        color = InkColor,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

internal fun DrawScope.drawGrassTufts() {
    val style = Stroke(width = 9f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    listOf(120f to 870f, 845f to 880f, 220f to 930f, 760f to 940f).forEach { (x, y) ->
        val path = Path().apply {
            moveTo(x, y)
            quadraticTo(x - 16f, y - 34f, x - 26f, y - 40f)
            moveTo(x, y)
            quadraticTo(x + 2f, y - 44f, x + 4f, y - 54f)
            moveTo(x, y)
            quadraticTo(x + 22f, y - 28f, x + 32f, y - 36f)
        }
        drawPath(path, InkColor.copy(alpha = 0.35f), style = style)
    }
}

internal fun DrawScope.drawWaterRipples() {
    val style = Stroke(width = 8f, cap = StrokeCap.Round)
    listOf(
        Triple(110f, 785f, 110f),
        Triple(730f, 805f, 130f),
        Triple(260f, 895f, 160f),
        Triple(620f, 915f, 120f)
    ).forEach { (x, y, w) ->
        val p = Path().apply {
            moveTo(x, y)
            quadraticTo(x + w * 0.5f, y - 14f, x + w, y)
        }
        drawPath(p, Color.White.copy(alpha = 0.72f), style = style)
    }
}

// Native AndroidCanvas equivalents for PNG export sharing
internal fun AndroidCanvas.fillPaint(colorArgb: Int): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.FILL
    color = colorArgb
}

internal fun AndroidCanvas.strokePaint(colorArgb: Int = OUTLINE_INK_ARGB, width: Float = 10f): Paint =
    Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = colorArgb
        strokeWidth = width
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

internal fun AndroidCanvas.drawNativeHappyEyes(
    leftX: Float,
    rightX: Float,
    y: Float,
    eyeRadius: Float = 24f
) {
    val dark = fillPaint(OUTLINE_INK_ARGB)
    val white = fillPaint(0xFFFFFFFF.toInt())
    listOf(leftX, rightX).forEach { ex ->
        drawCircle(ex, y, eyeRadius, dark)
        drawCircle(ex - eyeRadius * 0.3f, y - eyeRadius * 0.32f, eyeRadius * 0.36f, white)
        drawCircle(ex + eyeRadius * 0.3f, y + eyeRadius * 0.25f, eyeRadius * 0.16f, white)
    }
}

internal fun AndroidCanvas.drawNativeRosyCheeks(
    leftX: Float,
    rightX: Float,
    y: Float,
    rx: Float = 30f,
    ry: Float = 18f
) {
    val p = fillPaint(0x99FFA7B5.toInt())
    listOf(leftX, rightX).forEach { cx ->
        drawOval(RectF(cx - rx, y - ry, cx + rx, y + ry), p)
    }
}

internal fun AndroidCanvas.drawNativeCatSmile(
    cx: Float,
    mouthTopY: Float,
    span: Float = 44f,
    strokeWidth: Float = 10f
) {
    val p = strokePaint(OUTLINE_INK_ARGB, strokeWidth)
    val path = android.graphics.Path().apply {
        moveTo(cx, mouthTopY)
        lineTo(cx, mouthTopY + 18f)
        moveTo(cx - span, mouthTopY + 22f)
        cubicTo(cx - span * 0.65f, mouthTopY + 56f, cx - span * 0.15f, mouthTopY + 48f, cx, mouthTopY + 18f)
        cubicTo(cx + span * 0.15f, mouthTopY + 48f, cx + span * 0.65f, mouthTopY + 56f, cx + span, mouthTopY + 22f)
    }
    drawPath(path, p)
}
