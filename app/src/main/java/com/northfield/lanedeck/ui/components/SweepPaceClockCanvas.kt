package com.northfield.lanedeck.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.lanedeck.R
import com.northfield.lanedeck.domain.SwimPhysicsEngine
import com.northfield.lanedeck.ui.theme.TabularClockDisplayStyle
import com.northfield.lanedeck.ui.theme.WarnAmberClock
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom 4-color 60-second swimmer's sweep-hand pace clock with send-off sector arcs.
 */
@Composable
fun SweepPaceClockCanvas(
    remainingSeconds: Int,
    sendOffSeconds: Int,
    isRunning: Boolean,
    flashActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val safeSendOff = sendOffSeconds.coerceAtLeast(1)
    val elapsedSeconds = (safeSendOff - remainingSeconds).coerceIn(0, safeSendOff)
    val targetSweep = ((elapsedSeconds % 60).toFloat() / 60f) * 360f
    val animatedSweep by animateFloatAsState(
        targetValue = targetSweep,
        animationSpec = tween(durationMillis = if (isRunning) 250 else 120),
        label = "pace_clock_sweep",
    )

    val isDark = isSystemInDarkTheme()
    val warnColor = if (isDark) WarnAmberClock else Color(0xFFB45309)
    val progressFraction = (elapsedSeconds.toFloat() / safeSendOff.toFloat()).coerceIn(0f, 1f)
    val dialStyle = PaceDialStyle(
        ringTrackColor = MaterialTheme.colorScheme.surfaceVariant,
        tickColor = MaterialTheme.colorScheme.onSurfaceVariant,
        centerSurfaceColor = MaterialTheme.colorScheme.surface,
        primaryColor = MaterialTheme.colorScheme.primary,
        secondaryColor = MaterialTheme.colorScheme.secondary,
        tertiaryColor = MaterialTheme.colorScheme.tertiary,
        warnColor = warnColor,
        flashGlowColor = if (flashActive && remainingSeconds in 1..3) {
            MaterialTheme.colorScheme.secondary
        } else {
            Color.Transparent
        },
        sectorColor = resolveSectorColor(
            remainingSeconds = remainingSeconds,
            isRunning = isRunning,
            primary = MaterialTheme.colorScheme.primary,
            secondary = MaterialTheme.colorScheme.secondary,
            warn = warnColor,
        ),
    )
    val formattedRemaining = SwimPhysicsEngine.formatTimeMMSS(remainingSeconds)
    val clockContentDesc = stringResource(R.string.cd_pace_clock, formattedRemaining)

    Box(
        modifier = modifier
            .sizeIn(maxWidth = 260.dp, maxHeight = 260.dp)
            .fillMaxWidth()
            .aspectRatio(1f)
            .testTag("pace_clock_canvas")
            .semantics { contentDescription = clockContentDesc },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            drawPaceClockDial(
                animatedSweep = animatedSweep,
                progressFraction = progressFraction,
                style = dialStyle,
            )
        }
        CenterClockReadout(
            isRunning = isRunning,
            formattedRemaining = formattedRemaining,
            sendOffSeconds = sendOffSeconds,
        )
    }
}

private fun resolveSectorColor(
    remainingSeconds: Int,
    isRunning: Boolean,
    primary: Color,
    secondary: Color,
    warn: Color,
): Color = when {
    remainingSeconds <= 3 && isRunning -> secondary
    remainingSeconds <= 10 && isRunning -> warn
    else -> primary
}

private data class PaceDialStyle(
    val ringTrackColor: Color,
    val tickColor: Color,
    val centerSurfaceColor: Color,
    val primaryColor: Color,
    val secondaryColor: Color,
    val tertiaryColor: Color,
    val warnColor: Color,
    val flashGlowColor: Color,
    val sectorColor: Color,
)

private fun DrawScope.drawPaceClockDial(
    animatedSweep: Float,
    progressFraction: Float,
    style: PaceDialStyle,
) {
    val diameter = size.minDimension
    val radius = diameter / 2f
    val center = Offset(size.width / 2f, size.height / 2f)
    val outerStroke = diameter * 0.08f
    val arcInset = outerStroke / 2f + 6f
    val arcSize = Size(diameter - arcInset * 2f, diameter - arcInset * 2f)
    val arcTopLeft = Offset(arcInset, arcInset)

    if (style.flashGlowColor != Color.Transparent) {
        drawCircle(color = style.flashGlowColor.copy(alpha = 0.22f), radius = radius, center = center)
    }
    drawCircle(color = style.centerSurfaceColor, radius = radius - outerStroke * 0.7f, center = center)

    val quadrants = listOf(
        -90f to style.primaryColor,
        0f to style.tertiaryColor,
        90f to style.secondaryColor,
        180f to style.warnColor,
    )
    quadrants.forEach { (startAngle, color) ->
        drawArc(
            color = color.copy(alpha = 0.30f),
            startAngle = startAngle + 2f,
            sweepAngle = 86f,
            useCenter = false,
            topLeft = arcTopLeft,
            size = arcSize,
            style = Stroke(width = outerStroke * 0.55f, cap = StrokeCap.Round),
        )
    }

    val innerInset = arcInset + outerStroke * 0.75f
    val innerSize = Size(arcSize.width - outerStroke * 1.5f, arcSize.height - outerStroke * 1.5f)
    drawArc(
        color = style.ringTrackColor.copy(alpha = 0.45f),
        startAngle = -90f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = Offset(innerInset, innerInset),
        size = innerSize,
        style = Stroke(width = outerStroke * 0.38f),
    )
    drawArc(
        color = style.sectorColor,
        startAngle = -90f,
        sweepAngle = progressFraction * 360f,
        useCenter = false,
        topLeft = Offset(innerInset, innerInset),
        size = innerSize,
        style = Stroke(width = outerStroke * 0.42f, cap = StrokeCap.Round),
    )

    drawWallTicks(center, radius, outerStroke, style.tickColor, style.sectorColor)
    drawSweepHand(center, radius, outerStroke, style.secondaryColor, animatedSweep)
}

private fun DrawScope.drawWallTicks(
    center: Offset,
    radius: Float,
    outerStroke: Float,
    tickColor: Color,
    sectorColor: Color,
) {
    for (i in 0 until 12) {
        val angleRad = ((i * 30f) - 90f) * (PI / 180.0)
        val isCardinal = i % 3 == 0
        val innerR = radius - outerStroke * (if (isCardinal) 1.55f else 1.35f)
        val outerR = radius - outerStroke * 0.95f
        drawLine(
            color = if (isCardinal) sectorColor else tickColor.copy(alpha = 0.65f),
            start = Offset(
                center.x + (cos(angleRad) * innerR).toFloat(),
                center.y + (sin(angleRad) * innerR).toFloat(),
            ),
            end = Offset(
                center.x + (cos(angleRad) * outerR).toFloat(),
                center.y + (sin(angleRad) * outerR).toFloat(),
            ),
            strokeWidth = if (isCardinal) 4.dp.toPx() else 2.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawSweepHand(
    center: Offset,
    radius: Float,
    outerStroke: Float,
    handColor: Color,
    animatedSweep: Float,
) {
    val sweepRad = (animatedSweep - 90f) * (PI / 180.0)
    val handLength = radius - outerStroke * 1.45f
    drawLine(
        color = handColor,
        start = center,
        end = Offset(
            center.x + (cos(sweepRad) * handLength).toFloat(),
            center.y + (sin(sweepRad) * handLength).toFloat(),
        ),
        strokeWidth = 4.dp.toPx(),
        cap = StrokeCap.Round,
    )
    drawCircle(color = handColor, radius = 6.dp.toPx(), center = center)
}

@Composable
private fun CenterClockReadout(
    isRunning: Boolean,
    formattedRemaining: String,
    sendOffSeconds: Int,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(horizontal = 32.dp, vertical = 20.dp),
    ) {
        Text(
            text = stringResource(
                if (isRunning) R.string.clock_state_send_off else R.string.clock_state_ready,
            ),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = formattedRemaining,
            style = TabularClockDisplayStyle.copy(fontSize = 32.sp, lineHeight = 36.sp),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.testTag("pace_clock_readout"),
        )
        Text(
            text = stringResource(
                R.string.clock_interval_format,
                SwimPhysicsEngine.formatTimeMMSS(sendOffSeconds),
            ),
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
