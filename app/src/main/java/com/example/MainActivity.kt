package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.rounded.Collections
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AnimalId
import com.example.model.AppTab
import com.example.ui.ColoringViewModel
import com.example.ui.screens.ColoringScreen
import com.example.ui.screens.GalleryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SoundsScreen
import com.example.ui.theme.ColoriAnimauxTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ColoriAnimauxTheme {
                ColoriAnimauxApp()
            }
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val NavDestinations = listOf(
    NavDestination(
        tab = AppTab.ATELIER,
        labelRes = R.string.nav_gallery,
        selectedIcon = Icons.Rounded.Palette,
        unselectedIcon = Icons.Outlined.Palette,
        testTag = "nav_tab_atelier"
    ),
    NavDestination(
        tab = AppTab.SOUNDS,
        labelRes = R.string.nav_sounds,
        selectedIcon = Icons.Rounded.MusicNote,
        unselectedIcon = Icons.Outlined.MusicNote,
        testTag = "nav_tab_sounds"
    ),
    NavDestination(
        tab = AppTab.GALLERY,
        labelRes = R.string.nav_artworks,
        selectedIcon = Icons.Rounded.Collections,
        unselectedIcon = Icons.Outlined.Collections,
        testTag = "nav_tab_gallery"
    )
)

@Composable
fun ColoriAnimauxApp(
    viewModel: ColoringViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val shareErrorMsg = stringResource(R.string.share_error)
    val shareChooserTitle = stringResource(R.string.share_chooser_title)

    val shareArtwork: (AnimalId) -> Unit = { animalId ->
        val shareText = context.getString(R.string.share_text, animalId.nameFr)
        val intent = viewModel.buildShareIntent(animalId, shareChooserTitle, shareText)
        if (intent != null) {
            runCatching { context.startActivity(intent) }
                .onFailure {
                    scope.launch { snackbarHostState.showSnackbar(shareErrorMsg) }
                }
        } else {
            scope.launch { snackbarHostState.showSnackbar(shareErrorMsg) }
        }
    }

    val activeAnimal = uiState.activeAnimal
    if (activeAnimal != null) {
        ColoringScreen(
            uiState = uiState,
            animalId = activeAnimal,
            onBack = viewModel::closeColoring,
            onPlaySound = viewModel::playAnimalSound,
            onZoneTapped = viewModel::onZoneTapped,
            onBrushStart = viewModel::onBrushStart,
            onBrushMove = viewModel::onBrushMove,
            onBrushEnd = viewModel::onBrushEnd,
            onSelectToolMode = viewModel::selectToolMode,
            onSelectBrushSize = viewModel::selectBrushSize,
            onSelectSolidColor = viewModel::selectSolidColor,
            onSelectRainbow = viewModel::selectRainbow,
            onSelectEraser = viewModel::selectEraser,
            onUndo = viewModel::undo,
            onReset = { viewModel.resetAnimal(activeAnimal) },
            onShare = { shareArtwork(activeAnimal) },
            onComplete = viewModel::triggerCelebration,
            onDismissCelebration = viewModel::dismissCelebration,
            onNextAnimal = viewModel::openNextAnimal
        )
    } else {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            val useRail = maxWidth >= 700.dp

            if (useRail) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                ) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        Spacer(modifier = Modifier.weight(1f))
                        NavDestinations.forEach { dest ->
                            val selected = uiState.currentTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    Scaffold(
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        containerColor = MaterialTheme.colorScheme.background,
                        modifier = Modifier.weight(1f)
                    ) { innerPadding ->
                        TabContent(
                            uiState = uiState,
                            viewModel = viewModel,
                            onShareArtwork = shareArtwork,
                            modifier = Modifier.padding(innerPadding)
                        )
                    }
                }
            } else {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            tonalElevation = 3.dp
                        ) {
                            NavDestinations.forEach { dest ->
                                val selected = uiState.currentTab == dest.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    TabContent(
                        uiState = uiState,
                        viewModel = viewModel,
                        onShareArtwork = shareArtwork,
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
private fun TabContent(
    uiState: com.example.ui.ColoringUiState,
    viewModel: ColoringViewModel,
    onShareArtwork: (AnimalId) -> Unit,
    modifier: Modifier = Modifier
) {
    Crossfade(
        targetState = uiState.currentTab,
        label = "tabCrossfade",
        modifier = modifier
    ) { tab ->
        when (tab) {
            AppTab.ATELIER -> HomeScreen(
                uiState = uiState,
                onSelectHabitat = viewModel::selectHabitat,
                onOpenAnimal = { animalId -> viewModel.openAnimal(animalId, playSound = true) },
                onPlaySound = viewModel::playAnimalSound,
                onReplayWelcome = viewModel::replayWelcomeGreeting,
                onToggleMute = viewModel::toggleMute
            )
            AppTab.SOUNDS -> SoundsScreen(
                uiState = uiState,
                onPlaySound = viewModel::playAnimalSound,
                onSurpriseSound = viewModel::playSurpriseAnimalSound,
                onSetSoundMode = viewModel::setSoundMode,
                onToggleMute = viewModel::toggleMute
            )
            AppTab.GALLERY -> GalleryScreen(
                uiState = uiState,
                onOpenAnimal = { animalId -> viewModel.openAnimal(animalId, playSound = false) },
                onShareAnimal = onShareArtwork,
                onResetAnimal = viewModel::resetAnimal,
                onExploreAtelier = { viewModel.selectTab(AppTab.ATELIER) }
            )
        }
    }
}
