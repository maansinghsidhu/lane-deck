package com.northfield.lanedeck.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.lanedeck.domain.SwimPhysicsEngine
import com.northfield.lanedeck.domain.SwimSetDeck
import com.northfield.lanedeck.ui.DeckDestination
import com.northfield.lanedeck.ui.LaneDeckUiState
import com.northfield.lanedeck.ui.components.PoolsideDeckCards
import com.northfield.lanedeck.ui.components.SweepPaceClockCanvas
import com.northfield.lanedeck.ui.theme.TabularMetricStyle

@Composable
fun DeckScreen(
    state: LaneDeckUiState,
    onToggleClock: () -> Unit,
    onNextRepOrCard: () -> Unit,
    onResetClock: () -> Unit,
    onSelectBlock: (Int) -> Unit,
    onToggleAudio: (Boolean) -> Unit,
    onToggleFlash: (Boolean) -> Unit,
    onNavigate: (DeckDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val activeDeck = state.activeDeck

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        DeckHeaderSummary(activeDeck = activeDeck, latestCssPace100 = state.latestCssPace100)
        Spacer(modifier = Modifier.height(14.dp))

        SweepPaceClockCanvas(
            remainingSeconds = state.clock.remainingSeconds,
            sendOffSeconds = state.clock.sendOffSeconds,
            isRunning = state.clock.isRunning,
            flashActive = state.settings.flashCueEnabled,
        )
        Spacer(modifier = Modifier.height(14.dp))

        DeckActionControls(
            isRunning = state.clock.isRunning,
            onToggleClock = onToggleClock,
            onNextRepOrCard = onNextRepOrCard,
            onResetClock = onResetClock,
        )
        Spacer(modifier = Modifier.height(14.dp))

        if (activeDeck != null && activeDeck.blocks.isNotEmpty()) {
            PoolsideDeckCards(
                blocks = activeDeck.blocks,
                course = activeDeck.course,
                activeIndex = state.clock.activeBlockIndex,
                currentRep = state.clock.currentRep,
                onBlockSelected = onSelectBlock,
            )
        } else {
            OutlinedButton(
                onClick = { onNavigate(DeckDestination.BUILDER) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            ) {
                Text("Create Your First Workout Deck")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        DeckCueToggles(
            audioEnabled = state.settings.audioCueEnabled,
            flashEnabled = state.settings.flashCueEnabled,
            onToggleAudio = onToggleAudio,
            onToggleFlash = onToggleFlash,
        )
        Spacer(modifier = Modifier.height(72.dp))
    }
}

@Composable
private fun DeckHeaderSummary(activeDeck: SwimSetDeck?, latestCssPace100: Int) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = activeDeck?.title ?: "Poolside Pace Deck",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                val subtitle = if (activeDeck != null) {
                    "${activeDeck.totalDistance}${activeDeck.course.unitLabel} total · " +
                        "${activeDeck.blocks.size} blocks"
                } else {
                    "Ready for poolside interval timing"
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "CSS ${SwimPhysicsEngine.formatTimeMMSS(latestCssPace100)}",
                style = TabularMetricStyle,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun DeckActionControls(
    isRunning: Boolean,
    onToggleClock: () -> Unit,
    onNextRepOrCard: () -> Unit,
    onResetClock: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Button(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                onToggleClock()
            },
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isRunning) {
                    MaterialTheme.colorScheme.secondary
                } else {
                    MaterialTheme.colorScheme.primary
                },
            ),
            modifier = Modifier
                .weight(1.4f)
                .heightIn(min = 58.dp)
                .testTag("btn_start_pause_clock"),
        ) {
            Icon(
                imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isRunning) "Pause clock" else "Start clock",
            )
            Spacer(modifier = Modifier.padding(horizontal = 3.dp))
            Text(
                text = if (isRunning) "PAUSE" else "START DECK",
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        FilledTonalButton(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onNextRepOrCard()
            },
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.weight(0.95f).heightIn(min = 58.dp).testTag("btn_next_rep"),
        ) {
            Icon(imageVector = Icons.Default.SkipNext, contentDescription = "Next rep")
            Text("NEXT", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }

        OutlinedButton(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onResetClock()
            },
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.heightIn(min = 58.dp).testTag("btn_reset_clock"),
        ) {
            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reset clock")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DeckCueToggles(
    audioEnabled: Boolean,
    flashEnabled: Boolean,
    onToggleAudio: (Boolean) -> Unit,
    onToggleFlash: (Boolean) -> Unit,
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        FilterChip(
            selected = audioEnabled,
            onClick = { onToggleAudio(!audioEnabled) },
            label = { Text(if (audioEnabled) "Audio Beeps ON" else "Audio Muted") },
            leadingIcon = {
                Icon(
                    imageVector = if (audioEnabled) {
                        Icons.AutoMirrored.Filled.VolumeUp
                    } else {
                        Icons.AutoMirrored.Filled.VolumeOff
                    },
                    contentDescription = null,
                )
            },
            modifier = Modifier.testTag("chip_audio_cue"),
        )
        FilterChip(
            selected = flashEnabled,
            onClick = { onToggleFlash(!flashEnabled) },
            label = { Text(if (flashEnabled) "3s Flash Cue ON" else "Flash Off") },
            modifier = Modifier.testTag("chip_flash_cue"),
        )
    }
}
