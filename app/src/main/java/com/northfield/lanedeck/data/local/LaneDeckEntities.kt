package com.northfield.lanedeck.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.northfield.lanedeck.domain.PoolCourse
import com.northfield.lanedeck.domain.SwimSetDeck
import com.northfield.lanedeck.domain.SwimStroke
import com.northfield.lanedeck.domain.WorkoutBlock
import com.northfield.lanedeck.domain.WorkoutPresetType
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(tableName = "swim_set_decks")
data class SwimSetDeckEntity(
    @PrimaryKey val id: String,
    val title: String,
    val presetType: String,
    val course: String,
    val blocksJson: String,
    val createdAtEpochMs: Long,
    val isActive: Boolean,
) {
    fun toDomain(json: Json = DEFAULT_JSON): SwimSetDeck = SwimSetDeck(
        id = id,
        title = title,
        presetType = WorkoutPresetType.entries.firstOrNull { it.name == presetType }
            ?: WorkoutPresetType.CUSTOM,
        course = PoolCourse.entries.firstOrNull { it.name == course } ?: PoolCourse.SC_25M,
        blocks = runCatching { json.decodeFromString<List<WorkoutBlock>>(blocksJson) }
            .getOrDefault(emptyList()),
        createdAtEpochMs = createdAtEpochMs,
        isActive = isActive,
    )

    companion object {
        private val DEFAULT_JSON = Json { ignoreUnknownKeys = true }

        fun fromDomain(deck: SwimSetDeck, json: Json = DEFAULT_JSON): SwimSetDeckEntity {
            return SwimSetDeckEntity(
                id = deck.id,
                title = deck.title,
                presetType = deck.presetType.name,
                course = deck.course.name,
                blocksJson = json.encodeToString(deck.blocks),
                createdAtEpochMs = deck.createdAtEpochMs,
                isActive = deck.isActive,
            )
        }
    }
}

@Entity(tableName = "css_tests")
data class CssTestEntity(
    @PrimaryKey val id: String,
    val stroke: String,
    val course: String,
    val longDistanceMeters: Double,
    val longTimeSeconds: Double,
    val shortDistanceMeters: Double,
    val shortTimeSeconds: Double,
    val cssMetersPerSecond: Double,
    val paceSecondsPer100: Int,
    val recordedAtEpochMs: Long,
) {
    val strokeEnum: SwimStroke
        get() = SwimStroke.entries.firstOrNull { it.name == stroke } ?: SwimStroke.FREESTYLE

    val courseEnum: PoolCourse
        get() = PoolCourse.entries.firstOrNull { it.name == course } ?: PoolCourse.SC_25M
}

@Entity(tableName = "swolf_logs")
data class SwolfLogEntity(
    @PrimaryKey val id: String,
    val stroke: String,
    val course: String,
    val strokesPerLength: Int,
    val secondsPerLength: Int,
    val swolfScore: Int,
    val velocityMetersPerSecond: Double,
    val recordedAtEpochMs: Long,
) {
    val strokeEnum: SwimStroke
        get() = SwimStroke.entries.firstOrNull { it.name == stroke } ?: SwimStroke.FREESTYLE

    val courseEnum: PoolCourse
        get() = PoolCourse.entries.firstOrNull { it.name == course } ?: PoolCourse.SC_25M
}
