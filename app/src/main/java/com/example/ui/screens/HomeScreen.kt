package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AnimalCatalog
import com.example.model.AnimalDefinition
import com.example.model.AnimalId
import com.example.model.ArtworkState
import com.example.model.Habitat
import com.example.ui.ColoringUiState
import com.example.ui.components.AnimalCanvas
import com.example.ui.theme.SunnyTertiary
import com.example.ui.theme.WarmInk

@Composable
fun HomeScreen(
    uiState: ColoringUiState,
    onSelectHabitat: (Habitat) -> Unit,
    onOpenAnimal: (AnimalId) -> Unit,
    onPlaySound: (AnimalId) -> Unit,
    onReplayWelcome: () -> Unit,
    onToggleMute: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredAnimals = if (uiState.selectedHabitat == Habitat.ALL) {
        AnimalCatalog.animals
    } else {
        AnimalCatalog.animals.filter { it.animalId.habitat == uiState.selectedHabitat }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val columns = when {
            maxWidth >= 900.dp -> 4
            maxWidth >= 600.dp -> 3
            else -> 2
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = 28.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top app bar header
            item(span = { GridItemSpan(maxLineSpan) }) {
                AtelierHeader(
                    completedCount = uiState.completedCount,
                    totalCount = AnimalCatalog.animals.size,
                    isMuted = uiState.isMuted,
                    onToggleMute = onToggleMute
                )
            }

            // Hero banner card with generated gouache artwork
            item(span = { GridItemSpan(maxLineSpan) }) {
                HeroStudioBanner(onReplayWelcome = onReplayWelcome)
            }

            // Habitat Filter Chips
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Habitat.entries.forEach { habitat ->
                        val selected = uiState.selectedHabitat == habitat
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectHabitat(habitat) },
                            label = {
                                Text(
                                    text = habitat.labelFr,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                labelColor = MaterialTheme.colorScheme.onSurface
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("filter_chip_${habitat.name.lowercase()}")
                        )
                    }
                }
            }

            // Animal coloring cards
            items(filteredAnimals, key = { it.animalId.id }) { definition ->
                val artwork = uiState.artworks[definition.animalId]
                    ?: ArtworkState(definition.animalId)
                val isPlaying = uiState.playingAnimal == definition.animalId

                AnimalGalleryCard(
                    definition = definition,
                    artwork = artwork,
                    isPlaying = isPlaying,
                    onClick = { onOpenAnimal(definition.animalId) },
                    onPlaySound = { onPlaySound(definition.animalId) }
                )
            }
        }
    }
}

@Composable
private fun AtelierHeader(
    completedCount: Int,
    totalCount: Int,
    isMuted: Boolean,
    onToggleMute: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Brush,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.progress_label, completedCount, totalCount),
                        style = MaterialTheme.typography.labelMedium,
                        color = WarmInk
                    )
                }
            }

            IconButton(
                onClick = onToggleMute,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = if (isMuted) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.secondaryContainer
                    },
                    contentColor = if (isMuted) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.secondary
                    }
                ),
                modifier = Modifier.testTag("home_mute_button")
            ) {
                Icon(
                    imageVector = if (isMuted) {
                        Icons.AutoMirrored.Rounded.VolumeOff
                    } else {
                        Icons.AutoMirrored.Rounded.VolumeUp
                    },
                    contentDescription = stringResource(
                        if (isMuted) R.string.sound_muted else R.string.sound_on
                    ),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun HeroStudioBanner(
    onReplayWelcome: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_hero_studio)
    } else {
        null
    }

    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 8.1f)
        ) {
            AsyncImage(
                model = R.drawable.img_hero_studio,
                contentDescription = stringResource(R.string.cd_hero_banner),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xD82D221E),
                                Color(0x882D221E),
                                Color(0x112D221E)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .fillMaxWidth(0.76f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Surface(
                    onClick = onReplayWelcome,
                    shape = RoundedCornerShape(16.dp),
                    color = SunnyTertiary,
                    modifier = Modifier.testTag("welcome_greeting_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = stringResource(R.string.cd_replay_welcome),
                            tint = WarmInk,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = stringResource(R.string.welcome_greeting),
                            style = MaterialTheme.typography.labelMedium,
                            color = WarmInk
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.hero_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.hero_description),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.92f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AnimalGalleryCard(
    definition: AnimalDefinition,
    artwork: ArtworkState,
    isPlaying: Boolean,
    onClick: () -> Unit,
    onPlaySound: () -> Unit
) {
    val isCompleted = artwork.isFullyColored(definition)
    val coloredCount = artwork.coloredForegroundCount(definition)
    val speakerScale by animateFloatAsState(
        targetValue = if (isPlaying) 1.18f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "speakerScale"
    )
    val speakerBg by animateColorAsState(
        targetValue = if (isPlaying) definition.accentColor else Color.White,
        label = "speakerBg"
    )
    val speakerTint by animateColorAsState(
        targetValue = if (isPlaying) Color.White else definition.accentColor,
        label = "speakerTint"
    )

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = definition.cardTint),
        border = BorderStroke(
            width = if (isCompleted) 2.dp else 1.5.dp,
            color = if (isCompleted) SunnyTertiary else definition.accentColor.copy(alpha = 0.35f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("animal_card_${definition.animalId.id}")
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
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

                // Top-right badge for completed / in-progress state
                if (isCompleted) {
                    Surface(
                        shape = CircleShape,
                        color = SunnyTertiary,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = stringResource(R.string.status_completed),
                                tint = WarmInk,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                } else if (coloredCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.92f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = stringResource(
                                R.string.zones_label,
                                coloredCount,
                                definition.foregroundZoneCount
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = WarmInk,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f).padding(start = 4.dp)) {
                    Text(
                        text = definition.animalId.nameFr,
                        style = MaterialTheme.typography.titleMedium,
                        color = WarmInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = definition.animalId.habitat.labelFr,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }

                IconButton(
                    onClick = onPlaySound,
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = speakerBg,
                        contentColor = speakerTint
                    ),
                    modifier = Modifier
                        .scale(speakerScale)
                        .testTag("sound_btn_${definition.animalId.id}")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = stringResource(R.string.action_play_sound),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
