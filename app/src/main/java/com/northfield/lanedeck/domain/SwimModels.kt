package com.northfield.lanedeck.domain

import kotlinx.serialization.Serializable

@Serializable
enum class PoolCourse(
    val lengthMeters: Double,
    val referenceDistance: Double,
    val unitLabel: String,
    val shortLabel: String,
) {
    SC_25M(lengthMeters = 25.0, referenceDistance = 100.0, unitLabel = "m", shortLabel = "25m"),
    SC_25Y(lengthMeters = 22.86, referenceDistance = 91.44, unitLabel = "yd", shortLabel = "25yd"),
    LC_50M(lengthMeters = 50.0, referenceDistance = 100.0, unitLabel = "m", shortLabel = "50m"),
}

@Serializable
enum class SwimStroke(val label: String, val code: String) {
    FREESTYLE("Freestyle", "FREE"),
    BACKSTROKE("Backstroke", "BACK"),
    BREASTSTROKE("Breaststroke", "BREAST"),
    BUTTERFLY("Butterfly", "FLY"),
    INDIVIDUAL_MEDLEY("IM", "IM"),
}

@Serializable
enum class TrainingZone(
    val label: String,
    val offsetSecondsPer100: Int,
    val description: String,
) {
    RECOVERY("Recovery", +14, "Easy flush & drill catch"),
    AEROBIC("Aerobic", +6, "Steady endurance cruising"),
    CSS_THRESHOLD("CSS Threshold", 0, "Race-pace aerobic threshold"),
    VO2_MAX("VO2 Max", -4, "High-output lactate tolerance"),
    SPRINT("Sprint", -9, "Max speed & neural power"),
}

@Serializable
enum class WorkoutPresetType(val label: String) {
    CSS_THRESHOLD("CSS Threshold"),
    PYRAMID("Pyramid"),
    LADDER("Ladder"),
    CUSTOM("Custom"),
}

enum class SwolfRating(val label: String) {
    ELITE("Elite"),
    STRONG("Strong"),
    BALANCED("Balanced"),
    DEVELOPING("Developing"),
}

data class CssResult(
    val cssMetersPerSecond: Double,
    val paceSecondsPer100: Int,
    val formattedPace100: String,
    val zonePaces: Map<TrainingZone, Int>,
)

data class SwolfResult(
    val score: Int,
    val strokesPerLength: Int,
    val secondsPerLength: Int,
    val velocityMetersPerSecond: Double,
    val rating: SwolfRating,
)

@Serializable
data class WorkoutBlock(
    val id: String,
    val reps: Int,
    val distancePerRep: Int,
    val stroke: SwimStroke,
    val zone: TrainingZone,
    val sendOffSeconds: Int,
    val restSeconds: Int = 10,
    val note: String = "",
) {
    val totalDistance: Int get() = reps * distancePerRep
}

@Serializable
data class SwimSetDeck(
    val id: String,
    val title: String,
    val presetType: WorkoutPresetType,
    val course: PoolCourse,
    val blocks: List<WorkoutBlock>,
    val createdAtEpochMs: Long,
    val isActive: Boolean = false,
) {
    val totalDistance: Int get() = blocks.sumOf { it.totalDistance }
    val estimatedDurationSeconds: Int get() = blocks.sumOf { it.reps * it.sendOffSeconds }
}

@Serializable
data class WhiteboardImportPayload(
    val title: String = "Scanned Coach Set",
    val course: String = "SC_25M",
    val blocks: List<WhiteboardBlockDto> = emptyList(),
)

@Serializable
data class WhiteboardBlockDto(
    val reps: Int = 4,
    val distance: Int = 100,
    val stroke: String = "FREESTYLE",
    val zone: String = "CSS_THRESHOLD",
    val sendOffSeconds: Int = 95,
    val note: String = "",
)

data class CssTestInput(
    val stroke: SwimStroke,
    val course: PoolCourse,
    val longDistanceMeters: Double,
    val longTimeRaw: String,
    val shortDistanceMeters: Double,
    val shortTimeRaw: String,
)

data class WorkoutBlockInput(
    val reps: Int,
    val distance: Int,
    val stroke: SwimStroke,
    val zone: TrainingZone,
    val restSeconds: Int,
    val note: String,
)
