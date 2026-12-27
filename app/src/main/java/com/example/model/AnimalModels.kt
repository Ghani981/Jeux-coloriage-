package com.example.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import android.graphics.Canvas as AndroidCanvas

enum class Habitat(val labelFr: String) {
    ALL("Tous"),
    FARM("Ferme"),
    FOREST("Forêt"),
    SAVANNA("Savane"),
    WATER("Eau")
}

enum class AnimalId(
    val id: String,
    val nameFr: String,
    val cryLabelFr: String,
    val speechPhraseFr: String,
    val habitat: Habitat
) {
    CAT("cat", "Chat", "Miaou !", "Le chat fait miaou !", Habitat.FARM),
    DOG("dog", "Chien", "Ouaf ! Ouaf !", "Le chien fait ouaf ouaf !", Habitat.FARM),
    COW("cow", "Vache", "Meuh !", "La vache fait meuh !", Habitat.FARM),
    SHEEP("sheep", "Mouton", "Bêê !", "Le mouton fait bêê !", Habitat.FARM),
    DUCK("duck", "Canard", "Coin ! Coin !", "Le canard fait coin coin !", Habitat.WATER),
    FROG("frog", "Grenouille", "Croâ !", "La grenouille fait croâ !", Habitat.WATER),
    LION("lion", "Lion", "Roar !", "Le lion rugit !", Habitat.SAVANNA),
    BIRD("bird", "Oiseau", "Cui-cui !", "L'oiseau fait cui cui !", Habitat.FOREST)
}

enum class AppTab {
    ATELIER,
    SOUNDS,
    GALLERY
}

enum class ToolMode {
    FILL,
    BRUSH
}

enum class BrushSize(val labelFr: String, val normalizedRadius: Float) {
    SMALL("Fin", 18f),
    MEDIUM("Moyen", 34f),
    LARGE("Gros", 54f)
}

enum class PaintSelectionMode {
    SOLID,
    RAINBOW,
    ERASER
}

enum class SoundMode {
    BOTH,
    SFX_ONLY,
    VOICE_ONLY
}

data class StrokePoint(
    val x: Float,
    val y: Float
)

data class BrushStroke(
    val points: List<StrokePoint>,
    val colorArgb: Int,
    val radius: Float,
    val isRainbow: Boolean = false,
    val isEraser: Boolean = false
)

data class ColoringZone(
    val id: String,
    val labelFr: String,
    val defaultArgb: Int,
    val isBackground: Boolean = false,
    val buildPath: () -> Path
)

data class AnimalDefinition(
    val animalId: AnimalId,
    val accentColor: Color,
    val cardTint: Color,
    val zones: List<ColoringZone>,
    val drawDetailsCompose: DrawScope.() -> Unit,
    val drawDetailsNative: AndroidCanvas.() -> Unit
) {
    val foregroundZoneCount: Int
        get() = zones.count { !it.isBackground }
}

data class ArtworkState(
    val animalId: AnimalId,
    val zoneColors: Map<String, Int> = emptyMap(),
    val strokes: List<BrushStroke> = emptyList(),
    val updatedAtMillis: Long = 0L,
    val celebrated: Boolean = false
) {
    val hasAnyWork: Boolean
        get() = zoneColors.isNotEmpty() || strokes.isNotEmpty()

    fun coloredForegroundCount(definition: AnimalDefinition): Int {
        return definition.zones.count { !it.isBackground && zoneColors.containsKey(it.id) }
    }

    fun isFullyColored(definition: AnimalDefinition): Boolean {
        val required = definition.foregroundZoneCount
        return required > 0 && coloredForegroundCount(definition) >= required
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val messageFr: String) : UiState<Nothing>
}
