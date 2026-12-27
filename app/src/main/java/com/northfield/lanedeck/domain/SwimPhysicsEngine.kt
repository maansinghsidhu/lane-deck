package com.northfield.lanedeck.domain

import kotlin.math.roundToInt

object SwimPhysicsEngine {

    fun calculateCss(
        longDistanceMeters: Double,
        longTimeSeconds: Double,
        shortDistanceMeters: Double,
        shortTimeSeconds: Double,
        course: PoolCourse,
    ): CssResult? {
        val validInputs = longDistanceMeters > shortDistanceMeters &&
            longTimeSeconds > shortTimeSeconds &&
            shortTimeSeconds > 0.0
        val cssMps = if (validInputs) {
            (longDistanceMeters - shortDistanceMeters) / (longTimeSeconds - shortTimeSeconds)
        } else {
            Double.NaN
        }
        return if (!cssMps.isFinite() || cssMps <= 0.0) {
            null
        } else {
            val pace100 = (course.referenceDistance / cssMps).roundToInt().coerceIn(25, 600)
            val zonePaces = TrainingZone.entries.associateWith { zone ->
                (pace100 + zone.offsetSecondsPer100).coerceAtLeast(20)
            }
            CssResult(
                cssMetersPerSecond = cssMps,
                paceSecondsPer100 = pace100,
                formattedPace100 = formatTimeMMSS(pace100),
                zonePaces = zonePaces,
            )
        }
    }

    fun calculateSwolf(
        strokesPerLength: Int,
        secondsPerLength: Int,
        course: PoolCourse,
    ): SwolfResult? {
        if (strokesPerLength <= 0 || secondsPerLength <= 0) return null
        val score = strokesPerLength + secondsPerLength
        val velocity = course.lengthMeters / secondsPerLength.toDouble()
        val rating = when (course) {
            PoolCourse.LC_50M -> when {
                score <= 70 -> SwolfRating.ELITE
                score <= 84 -> SwolfRating.STRONG
                score <= 102 -> SwolfRating.BALANCED
                else -> SwolfRating.DEVELOPING
            }
            PoolCourse.SC_25M, PoolCourse.SC_25Y -> when {
                score <= 34 -> SwolfRating.ELITE
                score <= 42 -> SwolfRating.STRONG
                score <= 52 -> SwolfRating.BALANCED
                else -> SwolfRating.DEVELOPING
            }
        }
        return SwolfResult(
            score = score,
            strokesPerLength = strokesPerLength,
            secondsPerLength = secondsPerLength,
            velocityMetersPerSecond = velocity,
            rating = rating,
        )
    }

    fun computeSendOffSeconds(
        cssPacePer100Seconds: Int,
        repDistance: Int,
        zone: TrainingZone,
        extraRestSeconds: Int = 10,
    ): Int {
        val targetPace = (cssPacePer100Seconds + zone.offsetSecondsPer100).coerceAtLeast(20)
        val swimTime = (targetPace * (repDistance / 100.0)).roundToInt()
        val rawInterval = swimTime + extraRestSeconds.coerceAtLeast(0)
        // Round up to nearest 5-second pace-clock send-off tick
        return ((rawInterval + 4) / 5) * 5
    }

    fun generatePresetDeck(
        preset: WorkoutPresetType,
        course: PoolCourse,
        cssPacePer100: Int,
        nowEpochMs: Long,
    ): SwimSetDeck {
        val blocks = when (preset) {
            WorkoutPresetType.CSS_THRESHOLD -> buildCssThresholdBlocks(course, cssPacePer100)
            WorkoutPresetType.PYRAMID -> buildPyramidBlocks(course, cssPacePer100)
            WorkoutPresetType.LADDER -> buildLadderBlocks(course, cssPacePer100)
            WorkoutPresetType.CUSTOM -> buildCssThresholdBlocks(course, cssPacePer100).take(2)
        }
        val title = "${preset.label} (${course.shortLabel})"
        return SwimSetDeck(
            id = "preset-${preset.name.lowercase()}-$nowEpochMs",
            title = title,
            presetType = preset,
            course = course,
            blocks = blocks,
            createdAtEpochMs = nowEpochMs,
            isActive = true,
        )
    }

    private fun buildCssThresholdBlocks(course: PoolCourse, cssPace: Int): List<WorkoutBlock> {
        val unit = course.unitLabel
        return listOf(
            WorkoutBlock(
                id = "blk-wu",
                reps = 2,
                distancePerRep = 200,
                stroke = SwimStroke.FREESTYLE,
                zone = TrainingZone.AEROBIC,
                sendOffSeconds = computeSendOffSeconds(cssPace, 200, TrainingZone.AEROBIC, 15),
                restSeconds = 15,
                note = "Smooth 200$unit warm-up, long catch",
            ),
            WorkoutBlock(
                id = "blk-css-100",
                reps = 8,
                distancePerRep = 100,
                stroke = SwimStroke.FREESTYLE,
                zone = TrainingZone.CSS_THRESHOLD,
                sendOffSeconds = computeSendOffSeconds(cssPace, 100, TrainingZone.CSS_THRESHOLD, 10),
                restSeconds = 10,
                note = "Hold exact CSS target pace @ 10s rest",
            ),
            WorkoutBlock(
                id = "blk-vo2-50",
                reps = 4,
                distancePerRep = 50,
                stroke = SwimStroke.FREESTYLE,
                zone = TrainingZone.VO2_MAX,
                sendOffSeconds = computeSendOffSeconds(cssPace, 50, TrainingZone.VO2_MAX, 15),
                restSeconds = 15,
                note = "Fast turn walls & strong kick out",
            ),
            WorkoutBlock(
                id = "blk-cd",
                reps = 1,
                distancePerRep = 100,
                stroke = SwimStroke.BACKSTROKE,
                zone = TrainingZone.RECOVERY,
                sendOffSeconds = computeSendOffSeconds(cssPace, 100, TrainingZone.RECOVERY, 20),
                restSeconds = 20,
                note = "Easy backstroke flush",
            ),
        )
    }

    private fun buildPyramidBlocks(course: PoolCourse, cssPace: Int): List<WorkoutBlock> {
        val distances = listOf(50, 100, 150, 200, 150, 100, 50)
        return distances.mapIndexed { idx, dist ->
            val zone = if (dist >= 150) TrainingZone.CSS_THRESHOLD else TrainingZone.VO2_MAX
            WorkoutBlock(
                id = "pyr-$idx-$dist",
                reps = 1,
                distancePerRep = dist,
                stroke = SwimStroke.FREESTYLE,
                zone = zone,
                sendOffSeconds = computeSendOffSeconds(cssPace, dist, zone, 15),
                restSeconds = 15,
                note = "Pyramid rung ${idx + 1}: $dist${course.unitLabel}",
            )
        }
    }

    private fun buildLadderBlocks(course: PoolCourse, cssPace: Int): List<WorkoutBlock> {
        val rungs = listOf(50, 100, 200, 300, 400)
        return rungs.mapIndexed { idx, dist ->
            val zone = if (dist <= 100) TrainingZone.VO2_MAX else TrainingZone.AEROBIC
            WorkoutBlock(
                id = "lad-$idx-$dist",
                reps = 1,
                distancePerRep = dist,
                stroke = SwimStroke.FREESTYLE,
                zone = zone,
                sendOffSeconds = computeSendOffSeconds(cssPace, dist, zone, 20),
                restSeconds = 20,
                note = "Descending effort ladder ${dist}${course.unitLabel}",
            )
        }
    }

    fun formatTimeMMSS(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val mins = safe / 60
        val secs = safe % 60
        return "%d:%02d".format(mins, secs)
    }

    fun parseTimeToSeconds(raw: String): Int? {
        val trimmed = raw.trim()
        val parsed = when {
            trimmed.isEmpty() -> null
            ':' in trimmed -> parseColonSeconds(trimmed)
            else -> trimmed.toDoubleOrNull()?.roundToInt()
        }
        return parsed?.takeIf { it > 0 }
    }

    private fun parseColonSeconds(trimmed: String): Int? {
        val parts = trimmed.split(':')
        if (parts.size != 2) return null
        val mins = parts[0].toIntOrNull()
        val secsDouble = parts[1].toDoubleOrNull()
        val valid = mins != null && secsDouble != null && mins >= 0 && secsDouble in 0.0..59.99
        return if (valid) {
            mins!! * 60 + secsDouble!!.roundToInt()
        } else {
            null
        }
    }
}
