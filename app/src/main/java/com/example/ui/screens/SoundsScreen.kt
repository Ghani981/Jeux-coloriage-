package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AnimalCatalog
import com.example.model.AnimalDefinition
import com.example.model.AnimalId
import com.example.model.ArtworkState
import com.example.model.SoundMode
import com.example.ui.ColoringUiState
import com.example.ui.components.AnimalCanvas
import com.example.ui.theme.WarmInk

@Composable
fun SoundsScreen(
    uiState: ColoringUiState,
    onPlaySound: (AnimalId) -> Unit,
    onSurpriseSound: () -> Unit,
    onSetSoundMode: (SoundMode) -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = when {
            maxWidth >= 900.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 28.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.sounds_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = WarmInk
                        )
                        Text(
                            text = stringResource(R.string.sounds_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onToggleMute,
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = if (uiState.isMuted) {
                                MaterialTheme.colorScheme.errorContainer
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            },
                            contentColor = if (uiState.isMuted) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.secondary
                            }
                        ),
                        modifier = Modifier.testTag("sounds_mute_button")
                    ) {
                        Icon(
                            imageVector = if (uiState.isMuted) {
                                Icons.AutoMirrored.Rounded.VolumeOff
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            },
                            contentDescription = stringResource(
                                if (uiState.isMuted) R.string.sound_muted else R.string.sound_on
                            )
                        )
                    }
                }
            }

            // Sound mode chips + surprise button
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SoundModeChip(
                            label = stringResource(R.string.sound_mode_both),
                            selected = uiState.soundMode == SoundMode.BOTH,
                            onClick = { onSetSoundMode(SoundMode.BOTH) },
                            testTag = "sound_mode_both"
                        )
                        SoundModeChip(
                            label = stringResource(R.string.sound_mode_sfx),
                            selected = uiState.soundMode == SoundMode.SFX_ONLY,
                            onClick = { onSetSoundMode(SoundMode.SFX_ONLY) },
                            testTag = "sound_mode_sfx"
                        )
                        SoundModeChip(
                            label = stringResource(R.string.sound_mode_voice),
                            selected = uiState.soundMode == SoundMode.VOICE_ONLY,
                            onClick = { onSetSoundMode(SoundMode.VOICE_ONLY) },
                            testTag = "sound_mode_voice"
                        )
                    }

                    Button(
                        onClick = onSurpriseSound,
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("surprise_sound_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Casino,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_surprise_sound),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }

            items(AnimalCatalog.animals, key = { it.animalId.id }) { definition ->
                val artwork = uiState.artworks[definition.animalId]
                    ?: ArtworkState(definition.animalId)
                val isPlaying = uiState.playingAnimal == definition.animalId
                SoundBoardCard(
                    definition = definition,
                    artwork = artwork,
                    isPlaying = isPlaying,
                    onClick = { onPlaySound(definition.animalId) }
                )
            }
        }
    }
}

@Composable
private fun SoundModeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text = label, style = MaterialTheme.typography.labelLarge) },
        shape = RoundedCornerShape(20.dp),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.secondary,
            selectedLabelColor = Color.White,
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        ),
        modifier = Modifier
            .height(48.dp)
            .testTag(testTag)
    )
}

@Composable
private fun SoundBoardCard(
    definition: AnimalDefinition,
    artwork: ArtworkState,
    isPlaying: Boolean,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isPlaying) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "soundCardScale"
    )
    val borderColor by animateColorAsState(
        targetValue = if (isPlaying) definition.accentColor else definition.accentColor.copy(alpha = 0.35f),
        label = "soundCardBorder"
    )

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPlaying) definition.accentColor.copy(alpha = 0.16f) else definition.cardTint
        ),
        border = BorderStroke(if (isPlaying) 3.dp else 1.5.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isPlaying) 5.dp else 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .testTag("soundboard_card_${definition.animalId.id}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
            ) {
                AnimalCanvas(
                    definition = definition,
                    artwork = artwork,
                    interactive = false,
                    modifier = Modifier.fillMaxWidth()
                )
                if (isPlaying) {
                    Surface(
                        shape = CircleShape,
                        color = definition.accentColor,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = definition.animalId.nameFr,
                        style = MaterialTheme.typography.titleMedium,
                        color = WarmInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = definition.animalId.cryLabelFr,
                        style = MaterialTheme.typography.labelLarge,
                        color = definition.accentColor,
                        maxLines = 1
                    )
                }

                if (isPlaying) {
                    SoundWaveIndicator(color = definition.accentColor)
                } else {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = stringResource(R.string.action_play_sound),
                                tint = definition.accentColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SoundWaveIndicator(color: Color) {
    val transition = rememberInfiniteTransition(label = "wave")
    val h1 by transition.animateFloat(
        initialValue = 8f,
        targetValue = 26f,
        animationSpec = infiniteRepeatable(tween(260), RepeatMode.Reverse),
        label = "h1"
    )
    val h2 by transition.animateFloat(
        initialValue = 22f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(tween(320), RepeatMode.Reverse),
        label = "h2"
    )
    val h3 by transition.animateFloat(
        initialValue = 12f,
        targetValue = 28f,
        animationSpec = infiniteRepeatable(tween(240), RepeatMode.Reverse),
        label = "h3"
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .height(30.dp)
            .padding(horizontal = 4.dp)
    ) {
        listOf(h1, h2, h3).forEach { h ->
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .height(h.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
            )
        }
    }
}
