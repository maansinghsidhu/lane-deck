package com.northfield.lanedeck.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.northfield.lanedeck.domain.SwimPhysicsEngine
import com.northfield.lanedeck.ui.theme.BuoyOrangeBright
import com.northfield.lanedeck.ui.theme.PaceCyanBright
import com.northfield.lanedeck.ui.theme.SplitEmeraldDark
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
    val secondOnSixty = (elapsedSeconds % 60).toFloat()
    val targetSweep = (secondOnSixty / 60f) * 360f
    val animatedSweep by animateFloatAsState(
        targetValue = targetSweep,
        animationSpec = tween(durationMillis = if (isRunning) 250 else 120),
        label = "pace_clock_sweep",
    )

    val progressFraction = (elapsedSeconds.toFloat() / safeSendOff.toFloat()).coerceIn(0f, 1f)
    val ringTrackColor = MaterialTheme.colorScheme.surfaceVariant
    val tickColor = MaterialTheme.colorScheme.onSurfaceVariant
    val centerSurfaceColor = MaterialTheme.colorScheme.surface
    val flashGlowColor = if (flashActive && remainingSeconds in 1..3) {
        BuoyOrangeBright
    } else {
        Color.Transparent
    }

    val formattedRemaining = SwimPhysicsEngine.formatTimeMMSS(remainingSeconds)

    Box(
        modifier = modifier
            .sizeIn(maxWidth = 300.dp, maxHeight = 300.dp)
            .fillMaxWidth()
            .aspectRatio(1f)
            .testTag("pace_clock_canvas")
            .semantics {
                contentDescription = "Poolside pace clock, $formattedRemaining remaining"
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val diameter = size.minDimension
            val radius = diameter / 2f
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerStroke = diameter * 0.085f
            val arcInset = outerStroke / 2f + 6f
            val arcSize = Size(diameter - arcInset * 2f, diameter - arcInset * 2f)
            val arcTopLeft = Offset(arcInset, arcInset)

            if (flashGlowColor != Color.Transparent) {
                drawCircle(
                    color = flashGlowColor.copy(alpha = 0.22f),
                    radius = radius,
                    center = center,
                )
            }

            drawCircle(
                color = centerSurfaceColor,
                radius = radius - outerStroke * 0.7f,
                center = center,
            )

            // 4-color 60-second swim clock quadrants (Top/Right/Bottom/Left)
            val quadrants = listOf(
                -90f to PaceCyanBright,
                0f to SplitEmeraldDark,
                90f to BuoyOrangeBright,
                180f to WarnAmberClock,
            )
            quadrants.forEach { (startAngle, color) ->
                drawArc(
                    color = color.copy(alpha = 0.24f),
                    startAngle = startAngle + 2f,
                    sweepAngle = 86f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = outerStroke * 0.55f, cap = StrokeCap.Round),
                )
            }

            // Active send-off sector arc
            drawArc(
                color = ringTrackColor.copy(alpha = 0.35f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(arcInset + outerStroke * 0.75f, arcInset + outerStroke * 0.75f),
                size = Size(
                    arcSize.width - outerStroke * 1.5f,
                    arcSize.height - outerStroke * 1.5f,
                ),
                style = Stroke(width = outerStroke * 0.38f),
            )
            val sectorColor = when {
                remainingSeconds <= 3 && isRunning -> BuoyOrangeBright
                remainingSeconds <= 10 && isRunning -> WarnAmberClock
                else -> PaceCyanBright
            }
            drawArc(
                color = sectorColor,
                startAngle = -90f,
                sweepAngle = progressFraction * 360f,
                useCenter = false,
                topLeft = Offset(arcInset + outerStroke * 0.75f, arcInset + outerStroke * 0.75f),
                size = Size(
                    arcSize.width - outerStroke * 1.5f,
                    arcSize.height - outerStroke * 1.5f,
                ),
                style = Stroke(width = outerStroke * 0.42f, cap = StrokeCap.Round),
            )

            // 12 poolside 5-second wall ticks
            for (i in 0 until 12) {
                val angleRad = ((i * 30f) - 90f) * (PI / 180.0)
                val isCardinal = i % 3 == 0
                val innerR = radius - outerStroke * (if (isCardinal) 1.55f else 1.35f)
                val outerR = radius - outerStroke * 0.95f
                drawLine(
                    color = if (isCardinal) sectorColor else tickColor.copy(alpha = 0.55f),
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

            // Sweep hand
            val sweepRad = (animatedSweep - 90f) * (PI / 180.0)
            val handLength = radius - outerStroke * 1.45f
            drawLine(
                color = BuoyOrangeBright,
                start = center,
                end = Offset(
                    center.x + (cos(sweepRad) * handLength).toFloat(),
                    center.y + (sin(sweepRad) * handLength).toFloat(),
                ),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round,
            )
            drawCircle(
                color = BuoyOrangeBright,
                radius = 6.dp.toPx(),
                center = center,
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp),
        ) {
            Text(
                text = if (isRunning) "SEND-OFF IN" else "READY",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = formattedRemaining,
                style = TabularClockDisplayStyle,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("pace_clock_readout"),
            )
            Text(
                text = "INT ${SwimPhysicsEngine.formatTimeMMSS(sendOffSeconds)}",
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp),
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
