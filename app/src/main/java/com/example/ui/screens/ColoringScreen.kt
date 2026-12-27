package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.NavigateNext
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AnimalCatalog
import com.example.model.AnimalId
import com.example.model.ArtworkState
import com.example.model.BrushSize
import com.example.model.BrushStroke
import com.example.model.PaintSelectionMode
import com.example.model.StrokePoint
import com.example.model.ToolMode
import com.example.ui.ColoringUiState
import com.example.ui.components.AnimalCanvas
import com.example.ui.components.ConfettiOverlay
import com.example.ui.theme.GouachePalette
import com.example.ui.theme.RainbowSequence
import com.example.ui.theme.SunnyTertiary
import com.example.ui.theme.WarmInk

@Composable
fun ColoringScreen(
    uiState: ColoringUiState,
    animalId: AnimalId,
    onBack: () -> Unit,
    onPlaySound: (AnimalId) -> Unit,
    onZoneTapped: (String) -> Unit,
    onBrushStart: (StrokePoint) -> Unit,
    onBrushMove: (StrokePoint) -> Unit,
    onBrushEnd: () -> Unit,
    onSelectToolMode: (ToolMode) -> Unit,
    onSelectBrushSize: (BrushSize) -> Unit,
    onSelectSolidColor: (Int) -> Unit,
    onSelectRainbow: () -> Unit,
    onSelectEraser: () -> Unit,
    onUndo: () -> Unit,
    onReset: () -> Unit,
    onShare: () -> Unit,
    onComplete: () -> Unit,
    onDismissCelebration: () -> Unit,
    onNextAnimal: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    val definition = remember(animalId) { AnimalCatalog.get(animalId) }
    val artwork = uiState.artworks[animalId] ?: ArtworkState(animalId)
    val isPlaying = uiState.playingAnimal == animalId
    var showResetDialog by remember { mutableStateOf(false) }

    val splashColor = when (uiState.paintMode) {
        PaintSelectionMode.SOLID -> Color(uiState.selectedColorArgb)
        PaintSelectionMode.RAINBOW -> RainbowSequence.first()
        PaintSelectionMode.ERASER -> Color.White
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(definition.cardTint, MaterialTheme.colorScheme.background)
                )
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 720.dp

            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ColoringTopBar(
                            animalName = definition.animalId.nameFr,
                            cryLabel = definition.animalId.cryLabelFr,
                            accentColor = definition.accentColor,
                            coloredCount = artwork.coloredForegroundCount(definition),
                            totalCount = definition.foregroundZoneCount,
                            canUndo = uiState.canUndo,
                            hasWork = artwork.hasAnyWork,
                            isPlaying = isPlaying,
                            onBack = onBack,
                            onPlaySound = { onPlaySound(animalId) },
                            onUndo = onUndo,
                            onResetClick = { showResetDialog = true },
                            onShare = onShare,
                            onComplete = onComplete
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            CanvasCardFrame(
                                definition = definition,
                                artwork = artwork,
                                toolMode = uiState.toolMode,
                                activeStroke = uiState.activeStroke,
                                splashColor = splashColor,
                                onZoneTapped = onZoneTapped,
                                onBrushStart = onBrushStart,
                                onBrushMove = onBrushMove,
                                onBrushEnd = onBrushEnd
                            )
                        }
                    }

                    // Side palette panel for tablets / landscape
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .width(230.dp)
                            .fillMaxHeight()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            ToolModeSelector(
                                toolMode = uiState.toolMode,
                                brushSize = uiState.brushSize,
                                onSelectToolMode = onSelectToolMode,
                                onSelectBrushSize = onSelectBrushSize,
                                vertical = true
                            )
                            PaletteVerticalGrid(
                                paintMode = uiState.paintMode,
                                selectedColorArgb = uiState.selectedColorArgb,
                                onSelectSolidColor = onSelectSolidColor,
                                onSelectRainbow = onSelectRainbow,
                                onSelectEraser = onSelectEraser
                            )
                        }
                    }
                }
            } else {
                // Phone portrait layout
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ColoringTopBar(
                        animalName = definition.animalId.nameFr,
                        cryLabel = definition.animalId.cryLabelFr,
                        accentColor = definition.accentColor,
                        coloredCount = artwork.coloredForegroundCount(definition),
                        totalCount = definition.foregroundZoneCount,
                        canUndo = uiState.canUndo,
                        hasWork = artwork.hasAnyWork,
                        isPlaying = isPlaying,
                        onBack = onBack,
                        onPlaySound = { onPlaySound(animalId) },
                        onUndo = onUndo,
                        onResetClick = { showResetDialog = true },
                        onShare = onShare,
                        onComplete = onComplete
                    )

                    // Center canvas + sound pill
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CanvasCardFrame(
                            definition = definition,
                            artwork = artwork,
                            toolMode = uiState.toolMode,
                            activeStroke = uiState.activeStroke,
                            splashColor = splashColor,
                            onZoneTapped = onZoneTapped,
                            onBrushStart = onBrushStart,
                            onBrushMove = onBrushMove,
                            onBrushEnd = onBrushEnd
                        )
                    }

                    // Bottom Palette & Tool Dock
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                        shadowElevation = 5.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ToolModeSelector(
                                toolMode = uiState.toolMode,
                                brushSize = uiState.brushSize,
                                onSelectToolMode = onSelectToolMode,
                                onSelectBrushSize = onSelectBrushSize,
                                vertical = false
                            )
                            PaletteHorizontalRow(
                                paintMode = uiState.paintMode,
                                selectedColorArgb = uiState.selectedColorArgb,
                                onSelectSolidColor = onSelectSolidColor,
                                onSelectRainbow = onSelectRainbow,
                                onSelectEraser = onSelectEraser
                            )
                        }
                    }
                }
            }
        }

        // Confetti Celebration Burst
        ConfettiOverlay(visible = uiState.showCelebration)

        // Reset Confirmation Dialog
        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                title = {
                    Text(
                        text = stringResource(R.string.reset_dialog_title),
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                text = {
                    Text(
                        text = stringResource(R.string.reset_dialog_message, definition.animalId.nameFr),
                        style = MaterialTheme.typography.bodyMedium
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showResetDialog = false
                            onReset()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error
                        ),
                        modifier = Modifier.testTag("confirm_reset_button")
                    ) {
                        Text(stringResource(R.string.action_confirm_reset))
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showResetDialog = false },
                        modifier = Modifier.testTag("cancel_reset_button")
                    ) {
                        Text(stringResource(R.string.action_cancel))
                    }
                }
            )
        }

        // Celebration Modal Dialog
        if (uiState.showCelebration) {
            CelebrationDialog(
                animalName = definition.animalId.nameFr,
                cryLabel = definition.animalId.cryLabelFr,
                accentColor = definition.accentColor,
                onPlaySound = { onPlaySound(animalId) },
                onShare = onShare,
                onContinue = onDismissCelebration,
                onNextAnimal = onNextAnimal
            )
        }
    }
}

@Composable
private fun ColoringTopBar(
    animalName: String,
    cryLabel: String,
    accentColor: Color,
    coloredCount: Int,
    totalCount: Int,
    canUndo: Boolean,
    hasWork: Boolean,
    isPlaying: Boolean,
    onBack: () -> Unit,
    onPlaySound: () -> Unit,
    onUndo: () -> Unit,
    onResetClick: () -> Unit,
    onShare: () -> Unit,
    onComplete: () -> Unit
) {
    val soundScale by animateFloatAsState(
        targetValue = if (isPlaying) 1.1f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "coloringSoundScale"
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                FilledTonalIconButton(
                    onClick = onBack,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    modifier = Modifier.testTag("coloring_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = WarmInk
                    )
                }

                Column {
                    Text(
                        text = animalName,
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.zones_label, coloredCount, totalCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                FilledTonalIconButton(
                    onClick = onUndo,
                    enabled = canUndo,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    modifier = Modifier.testTag("coloring_undo_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Undo,
                        contentDescription = stringResource(R.string.action_undo),
                        modifier = Modifier.size(21.dp)
                    )
                }
                FilledTonalIconButton(
                    onClick = onResetClick,
                    enabled = hasWork,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    modifier = Modifier.testTag("coloring_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.action_reset),
                        modifier = Modifier.size(21.dp)
                    )
                }
                FilledTonalIconButton(
                    onClick = onShare,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    modifier = Modifier.testTag("coloring_share_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = stringResource(R.string.action_share),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Big friendly Sound + Complete row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onPlaySound,
                shape = RoundedCornerShape(24.dp),
                color = if (isPlaying) accentColor else MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.5.dp, accentColor),
                shadowElevation = if (isPlaying) 6.dp else 2.dp,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .scale(soundScale)
                    .testTag("coloring_play_sound_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = if (isPlaying) Color.White else accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = cryLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isPlaying) Color.White else WarmInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                onClick = onComplete,
                shape = RoundedCornerShape(24.dp),
                color = SunnyTertiary,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("coloring_complete_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = WarmInk,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.action_complete),
                        style = MaterialTheme.typography.labelLarge,
                        color = WarmInk
                    )
                }
            }
        }
    }
}

@Composable
private fun CanvasCardFrame(
    definition: com.example.model.AnimalDefinition,
    artwork: ArtworkState,
    toolMode: ToolMode,
    activeStroke: BrushStroke?,
    splashColor: Color,
    onZoneTapped: (String) -> Unit,
    onBrushStart: (StrokePoint) -> Unit,
    onBrushMove: (StrokePoint) -> Unit,
    onBrushEnd: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(3.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .widthIn(max = 560.dp)
            .padding(4.dp)
            .testTag("coloring_canvas_card")
    ) {
        AnimalCanvas(
            definition = definition,
            artwork = artwork,
            interactive = true,
            toolMode = toolMode,
            activeStroke = activeStroke,
            splashColor = splashColor,
            onZoneTapped = onZoneTapped,
            onBrushStart = onBrushStart,
            onBrushMove = onBrushMove,
            onBrushEnd = onBrushEnd,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(25.dp))
        )
    }
}

@Composable
private fun ToolModeSelector(
    toolMode: ToolMode,
    brushSize: BrushSize,
    onSelectToolMode: (ToolMode) -> Unit,
    onSelectBrushSize: (BrushSize) -> Unit,
    vertical: Boolean
) {
    val toggleRow: @Composable () -> Unit = {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ToolPill(
                label = stringResource(R.string.mode_fill),
                icon = Icons.Rounded.FormatColorFill,
                selected = toolMode == ToolMode.FILL,
                onClick = { onSelectToolMode(ToolMode.FILL) },
                testTag = "tool_mode_fill",
                modifier = if (vertical) Modifier.weight(1f) else Modifier
            )
            ToolPill(
                label = stringResource(R.string.mode_brush),
                icon = Icons.Rounded.Brush,
                selected = toolMode == ToolMode.BRUSH,
                onClick = { onSelectToolMode(ToolMode.BRUSH) },
                testTag = "tool_mode_brush",
                modifier = if (vertical) Modifier.weight(1f) else Modifier
            )
        }
    }

    val brushSizes: @Composable () -> Unit = {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BrushSize.entries.forEach { size ->
                val selected = brushSize == size
                val dotSize = when (size) {
                    BrushSize.SMALL -> 10.dp
                    BrushSize.MEDIUM -> 16.dp
                    BrushSize.LARGE -> 24.dp
                }
                Surface(
                    onClick = { onSelectBrushSize(size) },
                    shape = CircleShape,
                    color = if (selected) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
                    border = BorderStroke(
                        width = if (selected) 2.dp else 1.dp,
                        color = if (selected) {
                            MaterialTheme.colorScheme.secondary
                        } else {
                            MaterialTheme.colorScheme.outline
                        }
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .testTag("brush_size_${size.name.lowercase()}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(dotSize)
                                .clip(CircleShape)
                                .background(WarmInk)
                        )
                    }
                }
            }
        }
    }

    if (vertical) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            toggleRow()
            if (toolMode == ToolMode.BRUSH) {
                brushSizes()
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            toggleRow()
            if (toolMode == ToolMode.BRUSH) {
                brushSizes()
            }
        }
    }
}

@Composable
private fun ToolPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer,
        label = "toolPillBg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) Color.White else WarmInk,
        label = "toolPillFg"
    )
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = bg,
        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
        modifier = modifier
            .height(48.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = fg, modifier = Modifier.size(19.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = label, style = MaterialTheme.typography.labelLarge, color = fg, maxLines = 1)
        }
    }
}

@Composable
private fun PaletteHorizontalRow(
    paintMode: PaintSelectionMode,
    selectedColorArgb: Int,
    onSelectSolidColor: (Int) -> Unit,
    onSelectRainbow: () -> Unit,
    onSelectEraser: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RainbowSwatch(
            selected = paintMode == PaintSelectionMode.RAINBOW,
            onClick = onSelectRainbow
        )
        GouachePalette.forEach { swatch ->
            ColorSwatchDot(
                color = swatch.color,
                contentDesc = swatch.nameFr,
                selected = paintMode == PaintSelectionMode.SOLID && selectedColorArgb == swatch.argb,
                onClick = { onSelectSolidColor(swatch.argb) },
                testTag = "color_swatch_${swatch.id}"
            )
        }
        EraserSwatch(
            selected = paintMode == PaintSelectionMode.ERASER,
            onClick = onSelectEraser
        )
    }
}

@Composable
private fun PaletteVerticalGrid(
    paintMode: PaintSelectionMode,
    selectedColorArgb: Int,
    onSelectSolidColor: (Int) -> Unit,
    onSelectRainbow: () -> Unit,
    onSelectEraser: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            RainbowSwatch(
                selected = paintMode == PaintSelectionMode.RAINBOW,
                onClick = onSelectRainbow
            )
            EraserSwatch(
                selected = paintMode == PaintSelectionMode.ERASER,
                onClick = onSelectEraser
            )
        }
        GouachePalette.chunked(3).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowItems.forEach { swatch ->
                    ColorSwatchDot(
                        color = swatch.color,
                        contentDesc = swatch.nameFr,
                        selected = paintMode == PaintSelectionMode.SOLID && selectedColorArgb == swatch.argb,
                        onClick = { onSelectSolidColor(swatch.argb) },
                        testTag = "color_swatch_${swatch.id}"
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorSwatchDot(
    color: Color,
    contentDesc: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.12f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "swatchScale"
    )
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(50.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (selected) 3.5.dp else 1.5.dp,
                color = if (selected) WarmInk else WarmInk.copy(alpha = 0.22f),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = contentDesc,
                tint = if (color.luminanceApprox() > 0.65f) WarmInk else Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun RainbowSwatch(
    selected: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.12f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "rainbowScale"
    )
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(50.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(Brush.sweepGradient(RainbowSequence + RainbowSequence.first()))
            .border(
                width = if (selected) 3.5.dp else 1.5.dp,
                color = if (selected) WarmInk else Color.White,
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .testTag("color_swatch_rainbow"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.AutoAwesome,
            contentDescription = stringResource(R.string.color_rainbow),
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun EraserSwatch(
    selected: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.12f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "eraserScale"
    )
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(50.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(Color(0xFFF6ECE6))
            .border(
                width = if (selected) 3.5.dp else 1.5.dp,
                color = if (selected) WarmInk else WarmInk.copy(alpha = 0.28f),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .testTag("color_swatch_eraser"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.CleaningServices,
            contentDescription = stringResource(R.string.color_eraser),
            tint = WarmInk,
            modifier = Modifier.size(22.dp)
        )
    }
}

@Composable
private fun CelebrationDialog(
    animalName: String,
    cryLabel: String,
    accentColor: Color,
    onPlaySound: () -> Unit,
    onShare: () -> Unit,
    onContinue: () -> Unit,
    onNextAnimal: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onContinue,
        containerColor = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(30.dp),
        icon = {
            Surface(
                shape = CircleShape,
                color = SunnyTertiary,
                modifier = Modifier.size(64.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = WarmInk,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        },
        title = {
            Text(
                text = stringResource(R.string.celebration_title),
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                color = WarmInk
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.celebration_subtitle, animalName),
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onPlaySound,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.5.dp, accentColor),
                        modifier = Modifier.testTag("celebration_sound_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = cryLabel, color = WarmInk)
                    }
                    OutlinedButton(
                        onClick = onShare,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.testTag("celebration_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = stringResource(R.string.action_share))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onNextAnimal,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.testTag("celebration_next_button")
            ) {
                Text(text = stringResource(R.string.action_next_animal))
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.NavigateNext,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onContinue,
                modifier = Modifier.testTag("celebration_continue_button")
            ) {
                Text(text = stringResource(R.string.action_continue_painting))
            }
        }
    )
}

private fun Color.luminanceApprox(): Float = 0.299f * red + 0.587f * green + 0.114f * blue
