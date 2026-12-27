package com.example.data

import androidx.compose.ui.geometry.Offset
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

internal fun buildCatDefinition(): AnimalDefinition = AnimalDefinition(
    animalId = AnimalId.CAT,
    accentColor = Color(0xFFFF9A3D),
    cardTint = Color(0xFFFFF0DD),
    zones = listOf(
        skyZone(),
        sunZone(845f, 145f, 76f),
        cloudZone("cloud", 190f, 140f, 0.95f),
        meadowZone(hillY = 745f),
        ColoringZone("tail", "Queue", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                moveTo(645f, 735f)
                cubicTo(815f, 735f, 845f, 560f, 770f, 505f)
                cubicTo(730f, 475f, 690f, 515f, 712f, 558f)
                cubicTo(745f, 615f, 720f, 670f, 635f, 675f)
                close()
            }
        },
        ColoringZone("body", "Corps", UNCOLORED_ZONE_ARGB) {
            ovalPath(500f, 695f, 180f, 165f)
        },
        ColoringZone("belly", "Ventre", UNCOLORED_ZONE_ARGB) {
            ovalPath(500f, 725f, 108f, 118f)
        },
        ColoringZone("paws", "Pattes", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(355f, 800f, 470f, 875f))
                addOval(androidx.compose.ui.geometry.Rect(530f, 800f, 645f, 875f))
            }
        },
        ColoringZone("ear_left", "Oreille gauche", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                moveTo(318f, 365f)
                lineTo(298f, 168f)
                quadraticTo(310f, 142f, 338f, 158f)
                lineTo(445f, 245f)
                close()
            }
        },
        ColoringZone("ear_right", "Oreille droite", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                moveTo(682f, 365f)
                lineTo(702f, 168f)
                quadraticTo(690f, 142f, 662f, 158f)
                lineTo(555f, 245f)
                close()
            }
        },
        ColoringZone("head", "Tête", UNCOLORED_ZONE_ARGB) {
            ovalPath(500f, 405f, 210f, 175f)
        },
        ColoringZone("collar", "Collier", UNCOLORED_ZONE_ARGB) {
            roundRectPath(375f, 540f, 625f, 595f, 28f)
        },
        ColoringZone("nose", "Museau", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                moveTo(472f, 422f)
                quadraticTo(500f, 405f, 528f, 422f)
                quadraticTo(500f, 456f, 472f, 422f)
                close()
            }
        }
    ),
    drawDetailsCompose = {
        drawGrassTufts()
        // Inner pink ears
        drawPath(Path().apply {
            moveTo(340f, 315f); lineTo(328f, 204f); lineTo(408f, 258f); close()
        }, CheekColor.copy(alpha = 0.65f))
        drawPath(Path().apply {
            moveTo(660f, 315f); lineTo(672f, 204f); lineTo(592f, 258f); close()
        }, CheekColor.copy(alpha = 0.65f))
        // Bell on collar
        drawCircle(Color(0xFFFFD447), radius = 24f, center = Offset(500f, 588f))
        drawCircle(InkColor, radius = 24f, center = Offset(500f, 588f), style = Stroke(8f))
        drawCircle(InkColor, radius = 5f, center = Offset(500f, 591f))
        // Eyes, cheeks, smile
        drawRosyCheeks(378f, 622f, 448f)
        drawHappyEyes(418f, 582f, 385f, eyeRadius = 24f)
        drawCatSmile(500f, 442f, span = 44f, strokeWidth = 10f)
        // Whiskers
        val whiskerStyle = Stroke(width = 7f, cap = StrokeCap.Round)
        drawLine(InkColor, Offset(355f, 438f), Offset(255f, 418f), strokeWidth = 7f, cap = StrokeCap.Round)
        drawLine(InkColor, Offset(355f, 462f), Offset(248f, 470f), strokeWidth = 7f, cap = StrokeCap.Round)
        drawLine(InkColor, Offset(645f, 438f), Offset(745f, 418f), strokeWidth = 7f, cap = StrokeCap.Round)
        drawLine(InkColor, Offset(645f, 462f), Offset(752f, 470f), strokeWidth = 7f, cap = StrokeCap.Round)
        // Forehead stripes
        val stripePath = Path().apply {
            moveTo(465f, 240f); lineTo(475f, 290f)
            moveTo(500f, 232f); lineTo(500f, 292f)
            moveTo(535f, 240f); lineTo(525f, 290f)
        }
        drawPath(stripePath, InkColor.copy(alpha = 0.25f), style = whiskerStyle)
    },
    drawDetailsNative = {
        val pink = fillPaint(0xFFA8A7B5.toInt().let { 0xAAEBA0B2.toInt() })
        drawPath(AndroidPath().apply {
            moveTo(340f, 315f); lineTo(328f, 204f); lineTo(408f, 258f); close()
        }, pink)
        drawPath(AndroidPath().apply {
            moveTo(660f, 315f); lineTo(672f, 204f); lineTo(592f, 258f); close()
        }, pink)
        drawCircle(500f, 588f, 24f, fillPaint(0xFFFFD447.toInt()))
        drawCircle(500f, 588f, 24f, strokePaint(OUTLINE_INK_ARGB, 8f))
        drawNativeRosyCheeks(378f, 622f, 448f)
        drawNativeHappyEyes(418f, 582f, 385f, 24f)
        drawNativeCatSmile(500f, 442f, 44f, 10f)
        val wp = strokePaint(OUTLINE_INK_ARGB, 7f)
        drawLine(355f, 438f, 255f, 418f, wp)
        drawLine(355f, 462f, 248f, 470f, wp)
        drawLine(645f, 438f, 745f, 418f, wp)
        drawLine(645f, 462f, 752f, 470f, wp)
    }
)

internal fun buildDogDefinition(): AnimalDefinition = AnimalDefinition(
    animalId = AnimalId.DOG,
    accentColor = Color(0xFF9E6B4B),
    cardTint = Color(0xFFF6EADB),
    zones = listOf(
        skyZone(),
        sunZone(165f, 150f, 76f),
        cloudZone("cloud", 800f, 155f, 0.92f),
        meadowZone(hillY = 740f),
        ColoringZone("tail", "Queue", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                moveTo(660f, 710f)
                cubicTo(780f, 665f, 835f, 575f, 795f, 535f)
                cubicTo(758f, 498f, 715f, 565f, 645f, 655f)
                close()
            }
        },
        ColoringZone("body", "Corps", UNCOLORED_ZONE_ARGB) {
            ovalPath(500f, 705f, 190f, 165f)
        },
        ColoringZone("belly", "Ventre", UNCOLORED_ZONE_ARGB) {
            ovalPath(500f, 735f, 108f, 118f)
        },
        ColoringZone("paws", "Pattes", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(348f, 804f, 468f, 880f))
                addOval(androidx.compose.ui.geometry.Rect(532f, 804f, 652f, 880f))
            }
        },
        ColoringZone("ear_left", "Oreille gauche", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                moveTo(328f, 290f)
                cubicTo(205f, 315f, 185f, 520f, 260f, 558f)
                cubicTo(320f, 588f, 355f, 480f, 355f, 365f)
                close()
            }
        },
        ColoringZone("ear_right", "Oreille droite", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                moveTo(672f, 290f)
                cubicTo(795f, 315f, 815f, 520f, 740f, 558f)
                cubicTo(680f, 588f, 645f, 480f, 645f, 365f)
                close()
            }
        },
        ColoringZone("head", "Tête", UNCOLORED_ZONE_ARGB) {
            ovalPath(500f, 395f, 200f, 178f)
        },
        ColoringZone("spot", "Tache", UNCOLORED_ZONE_ARGB) {
            ovalPath(585f, 360f, 72f, 68f)
        },
        ColoringZone("muzzle", "Museau", UNCOLORED_ZONE_ARGB) {
            ovalPath(500f, 455f, 92f, 64f)
        },
        ColoringZone("collar", "Collier", UNCOLORED_ZONE_ARGB) {
            roundRectPath(375f, 545f, 625f, 600f, 28f)
        }
    ),
    drawDetailsCompose = {
        drawGrassTufts()
        drawRosyCheeks(372f, 628f, 440f)
        drawHappyEyes(418f, 582f, 365f, eyeRadius = 24f)
        // Tongue
        drawPath(
            Path().apply {
                moveTo(480f, 480f)
                lineTo(480f, 512f)
                quadraticTo(500f, 544f, 520f, 512f)
                lineTo(520f, 480f)
                close()
            },
            color = Color(0xFFF3758E)
        )
        drawPath(
            Path().apply {
                moveTo(480f, 480f)
                lineTo(480f, 512f)
                quadraticTo(500f, 544f, 520f, 512f)
                lineTo(520f, 480f)
            },
            color = InkColor,
            style = Stroke(7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Dog nose
        drawOval(InkColor, topLeft = Offset(468f, 412f), size = Size(64f, 44f))
        drawOval(Color.White.copy(alpha = 0.6f), topLeft = Offset(480f, 418f), size = Size(20f, 11f))
        drawCatSmile(500f, 452f, span = 38f, strokeWidth = 9f)
        // Heart tag
        drawCircle(Color(0xFF42C4A5), radius = 22f, center = Offset(500f, 594f))
        drawCircle(InkColor, radius = 22f, center = Offset(500f, 594f), style = Stroke(8f))
    },
    drawDetailsNative = {
        drawNativeRosyCheeks(372f, 628f, 440f)
        drawNativeHappyEyes(418f, 582f, 365f, 24f)
        val tongue = AndroidPath().apply {
            moveTo(480f, 480f); lineTo(480f, 512f)
            quadTo(500f, 544f, 520f, 512f); lineTo(520f, 480f); close()
        }
        drawPath(tongue, fillPaint(0xFFF3758E.toInt()))
        drawPath(tongue, strokePaint(OUTLINE_INK_ARGB, 7f))
        drawOval(android.graphics.RectF(468f, 412f, 532f, 456f), fillPaint(OUTLINE_INK_ARGB))
        drawNativeCatSmile(500f, 452f, 38f, 9f)
        drawCircle(500f, 594f, 22f, fillPaint(0xFF42C4A5.toInt()))
        drawCircle(500f, 594f, 22f, strokePaint(OUTLINE_INK_ARGB, 8f))
    }
)

internal fun buildCowDefinition(): AnimalDefinition = AnimalDefinition(
    animalId = AnimalId.COW,
    accentColor = Color(0xFF5BB96B),
    cardTint = Color(0xFFEAF7E8),
    zones = listOf(
        skyZone(),
        sunZone(845f, 145f, 76f),
        cloudZone("cloud", 195f, 145f, 0.95f),
        meadowZone(hillY = 735f),
        ColoringZone("body", "Corps", UNCOLORED_ZONE_ARGB) {
            ovalPath(500f, 715f, 230f, 160f)
        },
        ColoringZone("body_spot_1", "Tache gauche", UNCOLORED_ZONE_ARGB) {
            ovalPath(390f, 710f, 76f, 62f)
        },
        ColoringZone("body_spot_2", "Tache droite", UNCOLORED_ZONE_ARGB) {
            ovalPath(625f, 735f, 68f, 58f)
        },
        ColoringZone("horns", "Cornes", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                moveTo(355f, 285f)
                quadraticTo(335f, 165f, 398f, 185f)
                quadraticTo(385f, 230f, 405f, 265f)
                close()
                moveTo(645f, 285f)
                quadraticTo(665f, 165f, 602f, 185f)
                quadraticTo(615f, 230f, 595f, 265f)
                close()
            }
        },
        ColoringZone("ears", "Oreilles", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(195f, 295f, 360f, 385f))
                addOval(androidx.compose.ui.geometry.Rect(640f, 295f, 805f, 385f))
            }
        },
        ColoringZone("head", "Tête", UNCOLORED_ZONE_ARGB) {
            ovalPath(500f, 415f, 195f, 175f)
        },
        ColoringZone("head_spot", "Tache front", UNCOLORED_ZONE_ARGB) {
            ovalPath(432f, 315f, 66f, 50f)
        },
        ColoringZone("muzzle", "Museau", UNCOLORED_ZONE_ARGB) {
            ovalPath(500f, 495f, 138f, 82f)
        },
        ColoringZone("bell", "Cloche", UNCOLORED_ZONE_ARGB) {
            roundRectPath(455f, 595f, 545f, 675f, 24f)
        }
    ),
    drawDetailsCompose = {
        drawGrassTufts()
        drawHappyEyes(415f, 585f, 378f, eyeRadius = 22f)
        drawRosyCheeks(360f, 640f, 438f, rx = 24f, ry = 14f)
        // Nostrils
        drawOval(InkColor, topLeft = Offset(440f, 470f), size = Size(28f, 34f))
        drawOval(InkColor, topLeft = Offset(532f, 470f), size = Size(28f, 34f))
        // Gentle wide smile
        val smile = Path().apply {
            moveTo(458f, 528f)
            quadraticTo(500f, 558f, 542f, 528f)
        }
        drawPath(smile, InkColor, style = Stroke(8f, cap = StrokeCap.Round))
    },
    drawDetailsNative = {
        drawNativeHappyEyes(415f, 585f, 378f, 22f)
        drawNativeRosyCheeks(360f, 640f, 438f, 24f, 14f)
        drawOval(android.graphics.RectF(440f, 470f, 468f, 504f), fillPaint(OUTLINE_INK_ARGB))
        drawOval(android.graphics.RectF(532f, 470f, 560f, 504f), fillPaint(OUTLINE_INK_ARGB))
        val smile = AndroidPath().apply {
            moveTo(458f, 528f); quadTo(500f, 558f, 542f, 528f)
        }
        drawPath(smile, strokePaint(OUTLINE_INK_ARGB, 8f))
    }
)

internal fun buildSheepDefinition(): AnimalDefinition = AnimalDefinition(
    animalId = AnimalId.SHEEP,
    accentColor = Color(0xFF9C7CE8),
    cardTint = Color(0xFFF3EEFF),
    zones = listOf(
        skyZone(),
        sunZone(165f, 145f, 74f),
        cloudZone("cloud", 790f, 145f, 0.92f),
        meadowZone(hillY = 735f),
        ColoringZone("legs", "Pattes", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                addRoundRect(androidx.compose.ui.geometry.RoundRect(365f, 725f, 435f, 882f, androidx.compose.ui.geometry.CornerRadius(28f, 28f)))
                addRoundRect(androidx.compose.ui.geometry.RoundRect(565f, 725f, 635f, 882f, androidx.compose.ui.geometry.CornerRadius(28f, 28f)))
            }
        },
        ColoringZone("wool", "Laine", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(275f, 445f, 475f, 645f))
                addOval(androidx.compose.ui.geometry.Rect(525f, 445f, 725f, 645f))
                addOval(androidx.compose.ui.geometry.Rect(235f, 545f, 445f, 755f))
                addOval(androidx.compose.ui.geometry.Rect(555f, 545f, 765f, 755f))
                addOval(androidx.compose.ui.geometry.Rect(340f, 595f, 550f, 795f))
                addOval(androidx.compose.ui.geometry.Rect(450f, 595f, 660f, 795f))
                addOval(androidx.compose.ui.geometry.Rect(335f, 435f, 665f, 735f))
            }
        },
        ColoringZone("ear_left", "Oreille gauche", UNCOLORED_ZONE_ARGB) {
            ovalPath(295f, 385f, 78f, 36f)
        },
        ColoringZone("ear_right", "Oreille droite", UNCOLORED_ZONE_ARGB) {
            ovalPath(705f, 385f, 78f, 36f)
        },
        ColoringZone("head", "Visage", UNCOLORED_ZONE_ARGB) {
            ovalPath(500f, 425f, 152f, 138f)
        },
        ColoringZone("tuft", "Touffe", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(390f, 240f, 510f, 350f))
                addOval(androidx.compose.ui.geometry.Rect(455f, 215f, 575f, 330f))
                addOval(androidx.compose.ui.geometry.Rect(510f, 245f, 625f, 355f))
            }
        },
        ColoringZone("bow", "Nœud", UNCOLORED_ZONE_ARGB) {
            Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(435f, 540f, 495f, 590f))
                addOval(androidx.compose.ui.geometry.Rect(505f, 540f, 565f, 590f))
                addOval(androidx.compose.ui.geometry.Rect(482f, 548f, 518f, 582f))
            }
        }
    ),
    drawDetailsCompose = {
        drawGrassTufts()
        drawRosyCheeks(400f, 600f, 452f, rx = 26f, ry = 16f)
        drawHappyEyes(435f, 565f, 405f, eyeRadius = 21f)
        // Little smiling mouth
        drawCircle(InkColor, radius = 12f, center = Offset(500f, 448f))
        drawCatSmile(500f, 452f, span = 30f, strokeWidth = 8f)
    },
    drawDetailsNative = {
        drawNativeRosyCheeks(400f, 600f, 452f, 26f, 16f)
        drawNativeHappyEyes(435f, 565f, 405f, 21f)
        drawCircle(500f, 448f, 12f, fillPaint(OUTLINE_INK_ARGB))
        drawNativeCatSmile(500f, 452f, 30f, 8f)
    }
)
