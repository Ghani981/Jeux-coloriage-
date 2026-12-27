package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AnimalCatalog
import com.example.model.AnimalId
import com.example.ui.ColoringUiState
import com.example.ui.components.AnimalCanvas
import com.example.ui.theme.SunnyTertiary
import com.example.ui.theme.WarmInk

@Composable
fun GalleryScreen(
    uiState: ColoringUiState,
    onOpenAnimal: (AnimalId) -> Unit,
    onShareAnimal: (AnimalId) -> Unit,
    onResetAnimal: (AnimalId) -> Unit,
    onExploreAtelier: () -> Unit,
    modifier: Modifier = Modifier
) {
    val savedEntries = remember(uiState.artworks) {
        AnimalCatalog.animals
            .mapNotNull { def ->
                val artwork = uiState.artworks[def.animalId]
                if (artwork != null && artwork.hasAnyWork) def to artwork else null
            }
            .sortedByDescending { it.second.updatedAtMillis }
    }

    var pendingDeleteId by remember { mutableStateOf<AnimalId?>(null) }

    if (savedEntries.isEmpty()) {
        EmptyGalleryState(
            onExploreAtelier = onExploreAtelier,
            modifier = modifier
        )
    } else {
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
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = stringResource(R.string.gallery_title),
                            style = MaterialTheme.typography.headlineMedium,
                            color = WarmInk
                        )
                        Text(
                            text = stringResource(R.string.gallery_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                items(savedEntries, key = { it.first.animalId.id }) { (definition, artwork) ->
                    val completed = artwork.isFullyColored(definition)
                    Card(
                        onClick = { onOpenAnimal(definition.animalId) },
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = definition.cardTint),
                        border = BorderStroke(
                            width = if (completed) 2.dp else 1.5.dp,
                            color = if (completed) SunnyTertiary else definition.accentColor.copy(alpha = 0.35f)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("saved_artwork_${definition.animalId.id}")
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
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (completed) SunnyTertiary else Color.White.copy(alpha = 0.92f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        if (completed) {
                                            Icon(
                                                imageVector = Icons.Rounded.Star,
                                                contentDescription = null,
                                                tint = WarmInk,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                        Text(
                                            text = stringResource(
                                                if (completed) R.string.status_completed else R.string.status_in_progress
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = WarmInk
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = definition.animalId.nameFr,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = WarmInk,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(start = 4.dp)
                                )
                                Row {
                                    IconButton(
                                        onClick = { onShareAnimal(definition.animalId) },
                                        colors = IconButtonDefaults.iconButtonColors(
                                            containerColor = Color.White,
                                            contentColor = MaterialTheme.colorScheme.secondary
                                        ),
                                        modifier = Modifier.testTag("gallery_share_${definition.animalId.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Share,
                                            contentDescription = stringResource(R.string.action_share),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { pendingDeleteId = definition.animalId },
                                        colors = IconButtonDefaults.iconButtonColors(
                                            containerColor = Color.White,
                                            contentColor = MaterialTheme.colorScheme.error
                                        ),
                                        modifier = Modifier.testTag("gallery_delete_${definition.animalId.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = stringResource(R.string.action_reset),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val deleteTarget = pendingDeleteId
    if (deleteTarget != null) {
        AlertDialog(
            onDismissRequest = { pendingDeleteId = null },
            title = {
                Text(
                    text = stringResource(R.string.reset_dialog_title),
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.reset_dialog_message, deleteTarget.nameFr),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingDeleteId = null
                        onResetAnimal(deleteTarget)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.action_confirm_reset))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteId = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun EmptyGalleryState(
    onExploreAtelier: () -> Unit,
    modifier: Modifier = Modifier
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_empty_gallery)
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.widthIn(max = 380.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AsyncImage(
                model = R.drawable.img_empty_gallery,
                contentDescription = stringResource(R.string.cd_empty_gallery),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(28.dp))
            )
            Text(
                text = stringResource(R.string.gallery_empty_title),
                style = MaterialTheme.typography.headlineSmall,
                color = WarmInk,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.gallery_empty_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onExploreAtelier,
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .height(52.dp)
                    .testTag("empty_gallery_cta_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Brush,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.action_start_coloring),
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}
