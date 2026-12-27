package com.example.data

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.AnimalDefinition
import com.example.model.AnimalId
import com.example.model.ColoringZone
import com.example.ui.theme.OUTLINE_INK_ARGB
import com.example.ui.theme.UNCOLORED_ZONE_ARGB
import android.graphics.Path as AndroidPath
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun buildDuckDefinition(): AnimalDefinition = AnimalDefinition(
    animalId = AnimalId.DUCK,
    accentColor = Color(0xFFF5B727),
    cardTint = Color(0xFFFFF7DC),
    zones = listOf(
        skyZone(),
        sunZone(835f, 150f, 78f),
        cloudZone("cloud", 190f, 145f, 0.95f),
        pondZone(waterY = 710f),
        ColoringZone("tail", "Queue", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                moveTo(295f, 600f)
                quadraticTo(175f, 540f, 195f, 470f)
                quadraticTo(245f, 480f, 315f, 540f)
                close()
            }
        },
        ColoringZone("body", "Corps", UNCOLORED_ZONE_ARGB) {
            ovalPath(490f, 650f, 240f, 170f)
        },
        ColoringZone("wing", "Aile", UNCOLORED_ZONE_ARGB) {
            ovalPath(435f, 655f, 128f, 84f)
        },
        ColoringZone("head", "Tête", UNCOLORED_ZONE_ARGB) {
            ovalPath(585f, 365f, 165f, 152f)
        },
        ColoringZone("tuft", "Plume", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                moveTo(548f, 228f)
                quadraticTo(530f, 140f, 588f, 155f)
                quadraticTo(620f, 165f, 605f, 225f)
                close()
            }
        },
        ColoringZone("beak", "Bec", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                moveTo(718f, 355f)
                cubicTo(855f, 355f, 868f, 425f, 795f, 442f)
                cubicTo(745f, 452f, 710f, 422f, 718f, 355f)
                close()
            }
        },
        ColoringZone("lilypad", "Nénuphar", UNCOLORED_ZONE_ARGB) {
            ovalPath(225f, 825f, 118f, 40f)
        }
    ),
    drawDetailsCompose = {
        drawWaterRipples()
        drawCircle(InkColor, radius = 25f, center = Offset(632f, 338f))
        drawCircle(Color.White, radius = 9f, center = Offset(624f, 330f))
        drawOval(CheekColor.copy(alpha = 0.65f), topLeft = Offset(555f, 385f), size = Size(54f, 32f))
        // Beak smile line
        val beakLine = Path().apply {
            moveTo(725f, 405f)
            quadraticTo(778f, 418f, 826f, 400f)
        }
        drawPath(beakLine, InkColor, style = Stroke(8f, cap = StrokeCap.Round))
        // Wing feather arc
        val feather = Path().apply {
            moveTo(355f, 650f)
            quadraticTo(425f, 695f, 520f, 655f)
        }
        drawPath(feather, InkColor.copy(alpha = 0.3f), style = Stroke(8f, cap = StrokeCap.Round))
    },
    drawDetailsNative = {
        drawCircle(632f, 338f, 25f, fillPaint(OUTLINE_INK_ARGB))
        drawCircle(624f, 330f, 9f, fillPaint(0xFFFFFFFF.toInt()))
        drawOval(android.graphics.RectF(555f, 385f, 609f, 417f), fillPaint(0x99FFA7B5.toInt()))
        drawPath(AndroidPath().apply {
            moveTo(725f, 405f); quadTo(778f, 418f, 826f, 400f)
        }, strokePaint(OUTLINE_INK_ARGB, 8f))
    }
)

internal fun buildFrogDefinition(): AnimalDefinition = AnimalDefinition(
    animalId = AnimalId.FROG,
    accentColor = Color(0xFF42C4A5),
    cardTint = Color(0xFFDDF7EF),
    zones = listOf(
        skyZone(),
        sunZone(165f, 145f, 74f),
        cloudZone("cloud", 805f, 145f, 0.90f),
        pondZone(waterY = 675f),
        ColoringZone("lilypad", "Nénuphar", UNCOLORED_ZONE_ARGB) {
            ovalPath(500f, 805f, 330f, 98f)
        },
        ColoringZone("leg_left", "Patte gauche", UNCOLORED_ZONE_ARGB) {
            ovalPath(275f, 725f, 92f, 64f)
        },
        ColoringZone("leg_right", "Patte droite", UNCOLORED_ZONE_ARGB) {
            ovalPath(725f, 725f, 92f, 64f)
        },
        ColoringZone("body", "Corps", UNCOLORED_ZONE_ARGB) {
            ovalPath(500f, 665f, 185f, 142f)
        },
        ColoringZone("belly", "Ventre", UNCOLORED_ZONE_ARGB) {
            ovalPath(500f, 695f, 118f, 96f)
        },
        ColoringZone("eye_bump_left", "Œil gauche", UNCOLORED_ZONE_ARGB) {
            ovalPath(375f, 295f, 82f, 82f)
        },
        ColoringZone("eye_bump_right", "Œil droit", UNCOLORED_ZONE_ARGB) {
            ovalPath(625f, 295f, 82f, 82f)
        },
        ColoringZone("head", "Tête", UNCOLORED_ZONE_ARGB) {
            ovalPath(500f, 445f, 215f, 152f)
        },
        ColoringZone("lotus", "Fleur", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                addOval(Rect(720f, 745f, 835f, 825f))
                addOval(Rect(748f, 720f, 807f, 800f))
            }
        }
    ),
    drawDetailsCompose = {
        drawWaterRipples()
        // Big happy frog eyes inside bumps
        drawCircle(Color.White, radius = 52f, center = Offset(375f, 295f))
        drawCircle(Color.White, radius = 52f, center = Offset(625f, 295f))
        drawCircle(InkColor, radius = 52f, center = Offset(375f, 295f), style = Stroke(8f))
        drawCircle(InkColor, radius = 52f, center = Offset(625f, 295f), style = Stroke(8f))
        drawHappyEyes(375f, 625f, 295f, eyeRadius = 26f)
        drawRosyCheeks(355f, 645f, 470f, rx = 32f, ry = 18f)
        // Nostrils
        drawCircle(InkColor, radius = 7f, center = Offset(472f, 412f))
        drawCircle(InkColor, radius = 7f, center = Offset(528f, 412f))
        // Big cheerful smile
        val smile = Path().apply {
            moveTo(395f, 495f)
            quadraticTo(500f, 565f, 605f, 495f)
        }
        drawPath(smile, InkColor, style = Stroke(11f, cap = StrokeCap.Round))
    },
    drawDetailsNative = {
        val white = fillPaint(0xFFFFFFFF.toInt())
        val stroke = strokePaint(OUTLINE_INK_ARGB, 8f)
        drawCircle(375f, 295f, 52f, white)
        drawCircle(625f, 295f, 52f, white)
        drawCircle(375f, 295f, 52f, stroke)
        drawCircle(625f, 295f, 52f, stroke)
        drawNativeHappyEyes(375f, 625f, 295f, 26f)
        drawNativeRosyCheeks(355f, 645f, 470f, 32f, 18f)
        drawCircle(472f, 412f, 7f, fillPaint(OUTLINE_INK_ARGB))
        drawCircle(528f, 412f, 7f, fillPaint(OUTLINE_INK_ARGB))
        drawPath(AndroidPath().apply {
            moveTo(395f, 495f); quadTo(500f, 565f, 605f, 495f)
        }, strokePaint(OUTLINE_INK_ARGB, 11f))
    }
)

internal fun buildLionDefinition(): AnimalDefinition = AnimalDefinition(
    animalId = AnimalId.LION,
    accentColor = Color(0xFFEF6B5A),
    cardTint = Color(0xFFFFEAE4),
    zones = listOf(
        skyZone(0xFFFFF2DB.toInt()),
        sunZone(835f, 150f, 82f),
        cloudZone("cloud", 185f, 145f, 0.92f),
        meadowZone(defaultArgb = 0xFFF5E6B8.toInt(), hillY = 745f),
        ColoringZone("tail", "Queue", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                moveTo(645f, 745f)
                cubicTo(790f, 735f, 835f, 605f, 785f, 560f)
                cubicTo(750f, 528f, 725f, 568f, 742f, 602f)
                cubicTo(760f, 645f, 735f, 690f, 645f, 695f)
                close()
            }
        },
        ColoringZone("body", "Corps", UNCOLORED_ZONE_ARGB) {
            ovalPath(500f, 725f, 175f, 150f)
        },
        ColoringZone("belly", "Ventre", UNCOLORED_ZONE_ARGB) {
            ovalPath(500f, 745f, 102f, 106f)
        },
        ColoringZone("paws", "Pattes", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                addOval(Rect(352f, 808f, 466f, 882f))
                addOval(Rect(534f, 808f, 648f, 882f))
            }
        },
        ColoringZone("mane", "Crinière", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                val cx = 500f
                val cy = 395f
                val petals = 12
                for (i in 0 until petals) {
                    val angle = (i * 2.0 * PI) / petals
                    val px = cx + (cos(angle) * 195f).toFloat()
                    val py = cy + (sin(angle) * 188f).toFloat()
                    addOval(Rect(px - 76f, py - 76f, px + 76f, py + 76f))
                }
                addOval(Rect(cx - 200f, cy - 195f, cx + 200f, cy + 195f))
            }
        },
        ColoringZone("ear_left", "Oreille gauche", UNCOLORED_ZONE_ARGB) {
            ovalPath(358f, 255f, 52f, 52f)
        },
        ColoringZone("ear_right", "Oreille droite", UNCOLORED_ZONE_ARGB) {
            ovalPath(642f, 255f, 52f, 52f)
        },
        ColoringZone("head", "Tête", UNCOLORED_ZONE_ARGB) {
            ovalPath(500f, 405f, 165f, 152f)
        },
        ColoringZone("muzzle", "Museau", UNCOLORED_ZONE_ARGB) {
            ovalPath(500f, 462f, 82f, 56f)
        }
    ),
    drawDetailsCompose = {
        drawGrassTufts()
        drawRosyCheeks(392f, 608f, 442f, rx = 25f, ry = 15f)
        drawHappyEyes(430f, 570f, 382f, eyeRadius = 22f)
        // Triangle nose
        drawPath(Path().apply {
            moveTo(476f, 428f); quadraticTo(500f, 412f, 524f, 428f)
            quadraticTo(500f, 458f, 476f, 428f); close()
        }, InkColor)
        drawCatSmile(500f, 448f, span = 38f, strokeWidth = 9f)
        // Whiskers
        drawLine(InkColor, Offset(382f, 452f), Offset(312f, 442f), strokeWidth = 6f, cap = StrokeCap.Round)
        drawLine(InkColor, Offset(382f, 472f), Offset(312f, 482f), strokeWidth = 6f, cap = StrokeCap.Round)
        drawLine(InkColor, Offset(618f, 452f), Offset(688f, 442f), strokeWidth = 6f, cap = StrokeCap.Round)
        drawLine(InkColor, Offset(618f, 472f), Offset(688f, 482f), strokeWidth = 6f, cap = StrokeCap.Round)
    },
    drawDetailsNative = {
        drawNativeRosyCheeks(392f, 608f, 442f, 25f, 15f)
        drawNativeHappyEyes(430f, 570f, 382f, 22f)
        drawPath(AndroidPath().apply {
            moveTo(476f, 428f); quadTo(500f, 412f, 524f, 428f)
            quadTo(500f, 458f, 476f, 428f); close()
        }, fillPaint(OUTLINE_INK_ARGB))
        drawNativeCatSmile(500f, 448f, 38f, 9f)
    }
)

internal fun buildBirdDefinition(): AnimalDefinition = AnimalDefinition(
    animalId = AnimalId.BIRD,
    accentColor = Color(0xFF4FA7E8),
    cardTint = Color(0xFFE3F2FF),
    zones = listOf(
        skyZone(),
        sunZone(835f, 145f, 76f),
        cloudZone("cloud", 185f, 165f, 0.96f),
        ColoringZone("branch", "Branche", UNCOLORED_ZONE_ARGB, isBackground = true) {
            Path().apply {
                moveTo(0f, 760f)
                cubicTo(320f, 725f, 680f, 785f, 1000f, 720f)
                lineTo(1000f, 790f)
                cubicTo(680f, 855f, 320f, 795f, 0f, 825f)
                close()
            }
        },
        ColoringZone("leaf_left", "Feuille gauche", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                moveTo(195f, 755f)
                quadraticTo(130f, 610f, 245f, 585f)
                quadraticTo(285f, 685f, 195f, 755f)
                close()
            }
        },
        ColoringZone("leaf_right", "Feuille droite", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                moveTo(815f, 755f)
                quadraticTo(820f, 620f, 925f, 615f)
                quadraticTo(925f, 720f, 815f, 755f)
                close()
            }
        },
        ColoringZone("tail", "Queue", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                moveTo(318f, 515f)
                lineTo(160f, 415f)
                quadraticTo(132f, 455f, 175f, 505f)
                lineTo(145f, 540f)
                quadraticTo(185f, 595f, 325f, 575f)
                close()
            }
        },
        ColoringZone("crest", "Houppe", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                moveTo(490f, 265f)
                quadraticTo(455f, 160f, 520f, 178f)
                quadraticTo(555f, 128f, 585f, 198f)
                quadraticTo(625f, 178f, 605f, 275f)
                close()
            }
        },
        ColoringZone("body", "Corps", UNCOLORED_ZONE_ARGB) {
            ovalPath(520f, 500f, 222f, 228f)
        },
        ColoringZone("belly", "Ventre", UNCOLORED_ZONE_ARGB) {
            ovalPath(565f, 565f, 145f, 138f)
        },
        ColoringZone("wing", "Aile", UNCOLORED_ZONE_ARGB) {
            ovalPath(445f, 515f, 132f, 96f)
        },
        ColoringZone("beak", "Bec", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                moveTo(715f, 378f)
                lineTo(838f, 422f)
                lineTo(715f, 466f)
                close()
            }
        }
    ),
    drawDetailsCompose = {
        // Bird feet on branch
        val footStyle = Stroke(12f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        drawPath(Path().apply {
            moveTo(465f, 708f); lineTo(465f, 765f)
            moveTo(435f, 765f); lineTo(495f, 765f)
            moveTo(575f, 708f); lineTo(575f, 765f)
            moveTo(545f, 765f); lineTo(605f, 765f)
        }, InkColor, style = footStyle)
        // Friendly eye and rosy cheek
        drawCircle(InkColor, radius = 26f, center = Offset(628f, 392f))
        drawCircle(Color.White, radius = 10f, center = Offset(620f, 383f))
        drawOval(CheekColor.copy(alpha = 0.65f), topLeft = Offset(558f, 435f), size = Size(58f, 34f))
        // Cute musical notes floating near beak
        val noteColor = Color(0xFF2FA499)
        drawCircle(noteColor, radius = 16f, center = Offset(865f, 330f))
        drawLine(noteColor, Offset(880f, 330f), Offset(880f, 255f), strokeWidth = 10f, cap = StrokeCap.Round)
        drawLine(noteColor, Offset(880f, 255f), Offset(918f, 272f), strokeWidth = 10f, cap = StrokeCap.Round)
    },
    drawDetailsNative = {
        val fp = strokePaint(OUTLINE_INK_ARGB, 12f)
        drawLine(465f, 708f, 465f, 765f, fp)
        drawLine(435f, 765f, 495f, 765f, fp)
        drawLine(575f, 708f, 575f, 765f, fp)
        drawLine(545f, 765f, 605f, 765f, fp)
        drawCircle(628f, 392f, 26f, fillPaint(OUTLINE_INK_ARGB))
        drawCircle(620f, 383f, 10f, fillPaint(0xFFFFFFFF.toInt()))
        drawOval(android.graphics.RectF(558f, 435f, 616f, 469f), fillPaint(0x99FFA7B5.toInt()))
    }
)
