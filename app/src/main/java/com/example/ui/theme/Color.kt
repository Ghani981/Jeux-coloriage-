package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Warm Cozy Storybook Palette
val CreamPaper = Color(0xFFFFFBF2)
val WarmParchment = Color(0xFFFFF4E0)
val SoftCardSurface = Color(0xFFFFFFFF)
val SoftBorder = Color(0xFFEEDCC4)
val WarmInk = Color(0xFF2D221E)
val WarmMutedInk = Color(0xFF6F5B52)

// Primary & Accent Brand Tokens
val CoralPrimary = Color(0xFFEF6B5A)
val CoralPrimaryDark = Color(0xFFD95342)
val CoralContainer = Color(0xFFFFDFDA)
val TealSecondary = Color(0xFF2FA499)
val TealContainer = Color(0xFFD2F3EE)
val SunnyTertiary = Color(0xFFF5B727)
val SunnyContainer = Color(0xFFFFF0C2)
val LavenderAccent = Color(0xFF8B74D6)
val LavenderContainer = Color(0xFFEBE4FF)
val SkyAccent = Color(0xFF4FA7E8)
val SkyContainer = Color(0xFFD9EEFF)
val MeadowGreen = Color(0xFF5BB96B)
val MeadowContainer = Color(0xFFD9F5DE)

// Error / Reset
val SoftError = Color(0xFFD14545)
val SoftErrorContainer = Color(0xFFFFE0E0)

// Curated 12-Color Gouache Paint Swatches
data class PaintSwatch(
    val id: String,
    val nameFr: String,
    val color: Color,
    val argb: Int
)

val GouachePalette: List<PaintSwatch> = listOf(
    PaintSwatch("coral", "Corail", Color(0xFFF26457), 0xFFF26457.toInt()),
    PaintSwatch("tangerine", "Mandarine", Color(0xFFFF9A3D), 0xFFFF9A3D.toInt()),
    PaintSwatch("sun", "Soleil", Color(0xFFFFD447), 0xFFFFD447.toInt()),
    PaintSwatch("lime", "Prairie", Color(0xFF8DD15E), 0xFF8DD15E.toInt()),
    PaintSwatch("mint", "Menthe", Color(0xFF42C4A5), 0xFF42C4A5.toInt()),
    PaintSwatch("sky", "Ciel", Color(0xFF54B6F0), 0xFF54B6F0.toInt()),
    PaintSwatch("ocean", "Océan", Color(0xFF4878D8), 0xFF4878D8.toInt()),
    PaintSwatch("lavender", "Lavande", Color(0xFF9C7CE8), 0xFF9C7CE8.toInt()),
    PaintSwatch("pink", "Rose", Color(0xFFF78AB8), 0xFFF78AB8.toInt()),
    PaintSwatch("cocoa", "Chocolat", Color(0xFF9E6B4B), 0xFF9E6B4B.toInt()),
    PaintSwatch("cream", "Crème", Color(0xFFFFF3DC), 0xFFFFF3DC.toInt()),
    PaintSwatch("slate", "Ardoise", Color(0xFF4F5563), 0xFF4F5563.toInt()),
)

val RainbowSequence: List<Color> = listOf(
    Color(0xFFF26457),
    Color(0xFFFF9A3D),
    Color(0xFFFFD447),
    Color(0xFF5BB96B),
    Color(0xFF54B6F0),
    Color(0xFF9C7CE8),
    Color(0xFFF78AB8)
)

const val UNCOLORED_ZONE_ARGB: Int = 0xFFFFFEFA.toInt()
const val OUTLINE_INK_ARGB: Int = 0xFF2D221E.toInt()
