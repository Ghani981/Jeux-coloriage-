package com.example.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AnimalSoundEngine
import com.example.data.AnimalCatalog
import com.example.data.ColoringRepository
import com.example.data.PersistedAppData
import com.example.data.PersistedSettings
import com.example.model.AnimalId
import com.example.model.AppTab
import com.example.model.ArtworkState
import com.example.model.BrushSize
import com.example.model.BrushStroke
import com.example.model.Habitat
import com.example.model.PaintSelectionMode
import com.example.model.SoundMode
import com.example.model.StrokePoint
import com.example.model.ToolMode
import com.example.ui.theme.GouachePalette
import com.example.ui.theme.RainbowSequence
import com.example.ui.theme.UNCOLORED_ZONE_ARGB
import androidx.compose.ui.graphics.toArgb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ColoringUiState(
    val currentTab: AppTab = AppTab.ATELIER,
    val selectedHabitat: Habitat = Habitat.ALL,
    val activeAnimal: AnimalId? = null,
    val artworks: Map<AnimalId, ArtworkState> = emptyMap(),
    val toolMode: ToolMode = ToolMode.FILL,
    val brushSize: BrushSize = BrushSize.MEDIUM,
    val paintMode: PaintSelectionMode = PaintSelectionMode.SOLID,
    val selectedColorArgb: Int = GouachePalette.first().argb,
    val isMuted: Boolean = false,
    val soundMode: SoundMode = SoundMode.BOTH,
    val playingAnimal: AnimalId? = null,
    val showCelebration: Boolean = false,
    val canUndo: Boolean = false,
    val activeStroke: BrushStroke? = null
) {
    val completedCount: Int
        get() = AnimalCatalog.animals.count { def ->
            val state = artworks[def.animalId]
            state != null && state.isFullyColored(def)
        }
}

class ColoringViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ColoringRepository(application)
    private val soundEngine = AnimalSoundEngine(application)

    private val _uiState = MutableStateFlow(ColoringUiState())
    val uiState: StateFlow<ColoringUiState> = _uiState.asStateFlow()

    private val undoStacks: MutableMap<AnimalId, ArrayDeque<ArtworkState>> = mutableMapOf()
    private var popStep = 0
    private var rainbowIdx = 0
    private var saveJob: Job? = null
    private var soundAnimJob: Job? = null
    private var welcomePlayed = false

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val loaded = repository.loadAll()
            soundEngine.isMuted = loaded.settings.isMuted
            soundEngine.soundMode = loaded.settings.soundMode
            _uiState.update { state ->
                state.copy(
                    artworks = loaded.artworks,
                    isMuted = loaded.settings.isMuted,
                    soundMode = loaded.settings.soundMode
                )
            }
            if (!welcomePlayed && !loaded.settings.isMuted) {
                welcomePlayed = true
                delay(280L)
                soundEngine.playWelcomeGreeting(playChime = true)
            }
        }
    }

    fun replayWelcomeGreeting() {
        if (!_uiState.value.isMuted) {
            soundEngine.playWelcomeGreeting(playChime = true)
        }
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab, activeAnimal = null, showCelebration = false) }
    }

    fun selectHabitat(habitat: Habitat) {
        _uiState.update { it.copy(selectedHabitat = habitat) }
    }

    fun openAnimal(animalId: AnimalId, playSound: Boolean = true) {
        val stackSize = undoStacks[animalId]?.size ?: 0
        _uiState.update {
            it.copy(
                activeAnimal = animalId,
                showCelebration = false,
                canUndo = stackSize > 0,
                activeStroke = null
            )
        }
        if (playSound) {
            playAnimalSound(animalId)
        }
    }

    fun closeColoring() {
        flushSave()
        _uiState.update { it.copy(activeAnimal = null, showCelebration = false, activeStroke = null) }
    }

    fun openNextAnimal() {
        val current = _uiState.value.activeAnimal ?: return
        val next = AnimalCatalog.nextOf(current).animalId
        openAnimal(next, playSound = true)
    }

    fun selectToolMode(mode: ToolMode) {
        _uiState.update { it.copy(toolMode = mode, activeStroke = null) }
        soundEngine.playPopChime(popStep++)
    }

    fun selectBrushSize(size: BrushSize) {
        _uiState.update { it.copy(brushSize = size) }
    }

    fun selectSolidColor(argb: Int) {
        _uiState.update {
            it.copy(
                paintMode = PaintSelectionMode.SOLID,
                selectedColorArgb = argb
            )
        }
        soundEngine.playPopChime(popStep++)
    }

    fun selectRainbow() {
        _uiState.update { it.copy(paintMode = PaintSelectionMode.RAINBOW) }
        soundEngine.playPopChime(popStep++)
    }

    fun selectEraser() {
        _uiState.update { it.copy(paintMode = PaintSelectionMode.ERASER) }
        soundEngine.playPopChime(popStep++)
    }

    fun toggleMute() {
        val newMuted = !_uiState.value.isMuted
        soundEngine.isMuted = newMuted
        _uiState.update { it.copy(isMuted = newMuted) }
        scheduleSave()
    }

    fun setSoundMode(mode: SoundMode) {
        soundEngine.soundMode = mode
        _uiState.update { it.copy(soundMode = mode) }
        scheduleSave()
    }

    fun playAnimalSound(animalId: AnimalId) {
        if (_uiState.value.isMuted) return
        soundAnimJob?.cancel()
        _uiState.update { it.copy(playingAnimal = animalId) }
        soundEngine.playAnimal(animalId)
        soundAnimJob = viewModelScope.launch {
            delay(900L)
            _uiState.update { state ->
                if (state.playingAnimal == animalId) state.copy(playingAnimal = null) else state
            }
        }
    }

    fun playSurpriseAnimalSound() {
        val currentPlaying = _uiState.value.playingAnimal
        val candidates = AnimalId.entries.filter { it != currentPlaying }
        val picked = candidates.randomOrNull() ?: AnimalId.CAT
        playAnimalSound(picked)
    }

    fun onZoneTapped(zoneId: String) {
        val state = _uiState.value
        val animalId = state.activeAnimal ?: return
        val definition = AnimalCatalog.get(animalId)
        val currentArtwork = state.artworks[animalId] ?: ArtworkState(animalId)

        pushUndo(animalId, currentArtwork)

        val newZones = currentArtwork.zoneColors.toMutableMap()
        when (state.paintMode) {
            PaintSelectionMode.ERASER -> newZones.remove(zoneId)
            PaintSelectionMode.RAINBOW -> {
                val color = RainbowSequence[rainbowIdx % RainbowSequence.size].toArgb()
                rainbowIdx++
                newZones[zoneId] = color
            }
            PaintSelectionMode.SOLID -> newZones[zoneId] = state.selectedColorArgb
        }

        val updatedArtwork = currentArtwork.copy(
            zoneColors = newZones,
            updatedAtMillis = System.currentTimeMillis()
        )
        val justCompleted = !currentArtwork.isFullyColored(definition) &&
            updatedArtwork.isFullyColored(definition)

        _uiState.update {
            it.copy(
                artworks = it.artworks + (animalId to updatedArtwork),
                canUndo = true,
                showCelebration = if (justCompleted && !currentArtwork.celebrated) true else it.showCelebration
            )
        }

        if (justCompleted && !currentArtwork.celebrated) {
            markCelebrated(animalId)
            soundEngine.playCelebrationChord()
            viewModelScope.launch {
                delay(450L)
                playAnimalSound(animalId)
            }
        } else {
            soundEngine.playPopChime(popStep++)
        }
        scheduleSave()
    }

    fun onBrushStart(point: StrokePoint) {
        val state = _uiState.value
        if (state.activeAnimal == null) return
        val stroke = BrushStroke(
            points = listOf(point),
            colorArgb = if (state.paintMode == PaintSelectionMode.ERASER) {
                UNCOLORED_ZONE_ARGB
            } else {
                state.selectedColorArgb
            },
            radius = state.brushSize.normalizedRadius,
            isRainbow = state.paintMode == PaintSelectionMode.RAINBOW,
            isEraser = state.paintMode == PaintSelectionMode.ERASER
        )
        _uiState.update { it.copy(activeStroke = stroke) }
    }

    fun onBrushMove(point: StrokePoint) {
        val currentStroke = _uiState.value.activeStroke ?: return
        val last = currentStroke.points.lastOrNull()
        if (last != null) {
            val dx = point.x - last.x
            val dy = point.y - last.y
            if (dx * dx + dy * dy < 16f) return
        }
        _uiState.update {
            it.copy(activeStroke = currentStroke.copy(points = currentStroke.points + point))
        }
    }

    fun onBrushEnd() {
        val state = _uiState.value
        val animalId = state.activeAnimal ?: return
        val finishedStroke = state.activeStroke ?: return
        val currentArtwork = state.artworks[animalId] ?: ArtworkState(animalId)

        pushUndo(animalId, currentArtwork)

        val updatedArtwork = currentArtwork.copy(
            strokes = currentArtwork.strokes + finishedStroke,
            updatedAtMillis = System.currentTimeMillis()
        )
        _uiState.update {
            it.copy(
                artworks = it.artworks + (animalId to updatedArtwork),
                activeStroke = null,
                canUndo = true
            )
        }
        scheduleSave()
    }

    fun undo() {
        val animalId = _uiState.value.activeAnimal ?: return
        val stack = undoStacks[animalId] ?: return
        if (stack.isEmpty()) return
        val previous = stack.removeLast()
        _uiState.update {
            it.copy(
                artworks = it.artworks + (animalId to previous),
                canUndo = stack.isNotEmpty()
            )
        }
        soundEngine.playPopChime(0)
        scheduleSave()
    }

    fun resetAnimal(animalId: AnimalId) {
        val currentArtwork = _uiState.value.artworks[animalId] ?: return
        if (animalId == _uiState.value.activeAnimal) {
            pushUndo(animalId, currentArtwork)
        }
        _uiState.update {
            it.copy(
                artworks = it.artworks - animalId,
                showCelebration = false,
                canUndo = (undoStacks[animalId]?.isNotEmpty() == true)
            )
        }
        scheduleSave()
    }

    fun triggerCelebration() {
        val animalId = _uiState.value.activeAnimal ?: return
        _uiState.update { it.copy(showCelebration = true) }
        soundEngine.playCelebrationChord()
        viewModelScope.launch {
            delay(400L)
            playAnimalSound(animalId)
        }
    }

    fun dismissCelebration() {
        _uiState.update { it.copy(showCelebration = false) }
    }

    fun buildShareIntent(
        animalId: AnimalId,
        chooserTitle: String,
        shareText: String
    ): Intent? {
        val artwork = _uiState.value.artworks[animalId] ?: ArtworkState(animalId)
        return repository.createShareIntent(animalId, artwork, chooserTitle, shareText)
    }

    private fun markCelebrated(animalId: AnimalId) {
        _uiState.update { state ->
            val current = state.artworks[animalId] ?: ArtworkState(animalId)
            state.copy(artworks = state.artworks + (animalId to current.copy(celebrated = true)))
        }
    }

    private fun pushUndo(animalId: AnimalId, snapshot: ArtworkState) {
        val stack = undoStacks.getOrPut(animalId) { ArrayDeque() }
        stack.addLast(snapshot)
        while (stack.size > 30) {
            stack.removeFirst()
        }
    }

    private fun scheduleSave() {
        saveJob?.cancel()
        saveJob = viewModelScope.launch(Dispatchers.IO) {
            delay(250L)
            val s = _uiState.value
            repository.saveAll(
                PersistedAppData(
                    artworks = s.artworks,
                    settings = PersistedSettings(isMuted = s.isMuted, soundMode = s.soundMode)
                )
            )
        }
    }

    private fun flushSave() {
        saveJob?.cancel()
        val s = _uiState.value
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveAll(
                PersistedAppData(
                    artworks = s.artworks,
                    settings = PersistedSettings(isMuted = s.isMuted, soundMode = s.soundMode)
                )
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundAnimJob?.cancel()
        soundEngine.release()
    }
}
