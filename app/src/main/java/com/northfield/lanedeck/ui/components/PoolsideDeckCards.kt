package com.northfield.lanedeck.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.lanedeck.R
import com.northfield.lanedeck.domain.PoolCourse
import com.northfield.lanedeck.domain.SwimPhysicsEngine
import com.northfield.lanedeck.domain.WorkoutBlock
import com.northfield.lanedeck.ui.theme.TabularMetricStyle

@Composable
fun PoolsideDeckCards(
    blocks: List<WorkoutBlock>,
    course: PoolCourse,
    activeIndex: Int,
    currentRep: Int,
    onBlockSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (blocks.isEmpty()) return
    val pagerState = rememberPagerState(
        initialPage = activeIndex.coerceIn(0, blocks.lastIndex),
        pageCount = { blocks.size },
    )
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(activeIndex) {
        val target = activeIndex.coerceIn(0, blocks.lastIndex)
        if (pagerState.currentPage != target) {
            pagerState.animateScrollToPage(target)
        }
    }

    LaunchedEffect(pagerState.settledPage) {
        if (pagerState.settledPage != activeIndex) {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            onBlockSelected(pagerState.settledPage)
        }
    }

    HorizontalPager(
        state = pagerState,
        contentPadding = PaddingValues(horizontal = 4.dp),
        pageSpacing = 12.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("poolside_card_pager"),
    ) { page ->
        DeckBlockCard(
            block = blocks[page],
            page = page,
            totalBlocks = blocks.size,
            course = course,
            isCurrent = page == activeIndex,
            currentRep = currentRep,
        )
    }
}

@Composable
private fun DeckBlockCard(
    block: WorkoutBlock,
    page: Int,
    totalBlocks: Int,
    course: PoolCourse,
    isCurrent: Boolean,
    currentRep: Int,
) {
    val borderColor = if (isCurrent) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    }
    Card(
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(if (isCurrent) 2.dp else 1.dp, borderColor),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth().testTag("deck_card_$page"),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = stringResource(
                            R.string.card_badge_format,
                            page + 1,
                            totalBlocks,
                            block.zone.label.uppercase(),
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
                Text(
                    text = if (isCurrent) {
                        stringResource(R.string.card_rep_current_format, currentRep, block.reps)
                    } else {
                        stringResource(R.string.card_reps_format, block.reps)
                    },
                    style = TabularMetricStyle,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "${block.reps} × ${block.distancePerRep}${course.unitLabel} ${block.stroke.label}",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(
                        R.string.card_send_off_format,
                        SwimPhysicsEngine.formatTimeMMSS(block.sendOffSeconds),
                    ),
                    style = TabularMetricStyle,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = stringResource(R.string.card_rest_format, block.restSeconds),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (block.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = block.note,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
