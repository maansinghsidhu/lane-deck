package com.northfield.lanedeck.ui

import android.app.Activity
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.lanedeck.R
import com.northfield.lanedeck.domain.PoolCourse
import com.northfield.lanedeck.ui.screens.BuilderWhiteboardScreen
import com.northfield.lanedeck.ui.screens.CssSwolfScreen
import com.northfield.lanedeck.ui.screens.DeckScreen
import com.northfield.lanedeck.ui.screens.ProSyncScreen
import com.northfield.lanedeck.ui.theme.LaneDeckTheme

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun LaneDeckApp(viewModel: LaneDeckViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val currentView = LocalView.current

    DisposableEffect(state.settings.keepScreenOn, state.clock.isRunning) {
        currentView.keepScreenOn = state.settings.keepScreenOn && state.clock.isRunning
        onDispose { currentView.keepScreenOn = false }
    }

    LaunchedEffect(state.destination) {
        snackbarHostState.currentSnackbarData?.dismiss()
    }

    LaunchedEffect(state.snackbarMessage) {
        val message = state.snackbarMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message, duration = SnackbarDuration.Short)
            viewModel.clearMessage()
        }
    }

    LaneDeckTheme(dynamicColor = state.settings.dynamicColorEnabled) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
        ) {
            Scaffold(
                modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    PoolsideDeckTopBar(
                        selectedDestination = state.destination,
                        selectedCourse = state.settings.selectedCourse,
                        isPro = state.billing.isPro,
                        onSelectDestination = viewModel::navigateTo,
                        onSelectCourse = viewModel::setCourse,
                    )
                },
            ) { innerPadding ->
                val contentModifier = Modifier.fillMaxSize().padding(innerPadding)
                when (state.destination) {
                    DeckDestination.DECK -> DeckScreen(
                        state = state,
                        onToggleClock = viewModel::toggleClockRunning,
                        onNextRepOrCard = viewModel::advanceRepOrCard,
                        onResetClock = viewModel::resetCurrentCard,
                        onSelectBlock = viewModel::selectBlockIndex,
                        onToggleAudio = viewModel::setAudioCue,
                        onToggleFlash = viewModel::setFlashCue,
                        onNavigate = viewModel::navigateTo,
                        modifier = contentModifier,
                    )
                    DeckDestination.CSS_SWOLF -> CssSwolfScreen(
                        state = state,
                        onCalculateCss = viewModel::calculateAndSaveCss,
                        onCalculateSwolf = viewModel::calculateAndSaveSwolf,
                        onDeleteCss = viewModel::deleteCssTest,
                        onDeleteSwolf = viewModel::deleteSwolfLog,
                        onOpenPro = { viewModel.navigateTo(DeckDestination.PRO_SYNC) },
                        modifier = contentModifier,
                    )
                    DeckDestination.BUILDER -> BuilderWhiteboardScreen(
                        state = state,
                        onCreatePreset = viewModel::createPresetDeck,
                        onAddBlock = viewModel::addBlockToActiveDeck,
                        onRemoveBlock = viewModel::removeBlockFromActiveDeck,
                        onActivateDeck = viewModel::activateDeck,
                        onScanWhiteboard = viewModel::scanWhiteboard,
                        onExportCsv = viewModel::prepareCsvExport,
                        onExportJson = viewModel::prepareJsonExport,
                        onImportJson = viewModel::importDeckFromJson,
                        onExportPdf = viewModel::exportLaminatedPdf,
                        onDismissExport = viewModel::clearExportDialogs,
                        onOpenPro = { viewModel.navigateTo(DeckDestination.PRO_SYNC) },
                        modifier = contentModifier,
                    )
                    DeckDestination.PRO_SYNC -> ProSyncScreen(
                        state = state,
                        onPurchasePlan = { activity: Activity, plan -> viewModel.launchProPurchase(activity, plan) },
                        onRestorePurchases = viewModel::restorePurchases,
                        onToggleDebugPro = viewModel::setDebugProPreview,
                        onGoogleSignIn = viewModel::signInWithGoogle,
                        onSignOut = viewModel::signOutCloud,
                        onSyncNow = viewModel::syncToCloudNow,
                        onToggleDynamicColor = viewModel::setDynamicColor,
                        onToggleKeepScreenOn = viewModel::setKeepScreenOn,
                        modifier = contentModifier,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PoolsideDeckTopBar(
    selectedDestination: DeckDestination,
    selectedCourse: PoolCourse,
    isPro: Boolean,
    onSelectDestination: (DeckDestination) -> Unit,
    onSelectCourse: (PoolCourse) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.brand_lanedeck),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (isPro) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(8.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.badge_pro),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    PoolCourse.entries.forEach { course ->
                        FilterChip(
                            selected = selectedCourse == course,
                            onClick = { onSelectCourse(course) },
                            label = { Text(course.shortLabel, maxLines = 1) },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("course_${course.shortLabel}"),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DeckDestination.entries.forEach { dest ->
                    FilterChip(
                        selected = selectedDestination == dest,
                        onClick = { onSelectDestination(dest) },
                        label = { Text(dest.label) },
                        modifier = Modifier.heightIn(min = 48.dp).testTag(dest.testTag),
                    )
                }
            }
        }
    }
}
