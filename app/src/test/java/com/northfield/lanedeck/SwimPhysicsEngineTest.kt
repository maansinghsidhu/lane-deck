package com.northfield.lanedeck

import com.northfield.lanedeck.domain.PoolCourse
import com.northfield.lanedeck.domain.SwimPhysicsEngine
import com.northfield.lanedeck.domain.SwolfRating
import com.northfield.lanedeck.domain.TrainingZone
import com.northfield.lanedeck.domain.WorkoutPresetType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SwimPhysicsEngineTest {

    @Test
    fun `calculateCss computes exact 25m pace per 100m and zones`() {
        // 400m in 360s (6:00), 200m in 170s (2:50) -> CSS = 200 / 190 = 1.0526 m/s -> 95s / 100m (1:35)
        val result = SwimPhysicsEngine.calculateCss(
            longDistanceMeters = 400.0,
            longTimeSeconds = 360.0,
            shortDistanceMeters = 200.0,
            shortTimeSeconds = 170.0,
            course = PoolCourse.SC_25M,
        )
        assertNotNull(result)
        assertEquals(95, result!!.paceSecondsPer100)
        assertEquals("1:35", result.formattedPace100)
        assertEquals(95, result.zonePaces[TrainingZone.CSS_THRESHOLD])
        assertEquals(109, result.zonePaces[TrainingZone.RECOVERY])
        assertEquals(86, result.zonePaces[TrainingZone.SPRINT])
    }

    @Test
    fun `calculateCss rejects invalid non-increasing time or distance`() {
        assertNull(SwimPhysicsEngine.calculateCss(400.0, 180.0, 200.0, 180.0, PoolCourse.SC_25M))
        assertNull(SwimPhysicsEngine.calculateCss(200.0, 300.0, 400.0, 150.0, PoolCourse.SC_25M))
        assertNull(SwimPhysicsEngine.calculateCss(400.0, 300.0, 200.0, 0.0, PoolCourse.SC_25M))
    }

    @Test
    fun `calculateSwolf scores strokes plus seconds and assigns course-calibrated rating`() {
        val elite25 = SwimPhysicsEngine.calculateSwolf(14, 18, PoolCourse.SC_25M)
        assertNotNull(elite25)
        assertEquals(32, elite25!!.score)
        assertEquals(SwolfRating.ELITE, elite25.rating)

        val strong50 = SwimPhysicsEngine.calculateSwolf(34, 44, PoolCourse.LC_50M)
        assertNotNull(strong50)
        assertEquals(78, strong50!!.score)
        assertEquals(SwolfRating.STRONG, strong50.rating)
    }

    @Test
    fun `computeSendOffSeconds rounds up to nearest 5-second pace clock mark`() {
        val sendOff = SwimPhysicsEngine.computeSendOffSeconds(
            cssPacePer100Seconds = 92,
            repDistance = 100,
            zone = TrainingZone.CSS_THRESHOLD,
            extraRestSeconds = 10,
        )
        // 92 + 10 = 102 -> rounds up to 105 (1:45)
        assertEquals(105, sendOff)
    }

    @Test
    fun `preset deck builders generate non-empty blocks with valid totals`() {
        val pyramid = SwimPhysicsEngine.generatePresetDeck(
            preset = WorkoutPresetType.PYRAMID,
            course = PoolCourse.SC_25M,
            cssPacePer100 = 90,
            nowEpochMs = 1000L,
        )
        assertEquals(7, pyramid.blocks.size)
        assertEquals(800, pyramid.totalDistance)

        val ladder = SwimPhysicsEngine.generatePresetDeck(
            preset = WorkoutPresetType.LADDER,
            course = PoolCourse.LC_50M,
            cssPacePer100 = 90,
            nowEpochMs = 2000L,
        )
        assertEquals(5, ladder.blocks.size)
        assertEquals(1050, ladder.totalDistance)
        assertTrue(ladder.estimatedDurationSeconds > 0)
    }

    @Test
    fun `parseTimeToSeconds parses mmss, decimals, raw seconds, and rejects invalid`() {
        assertEquals(372, SwimPhysicsEngine.parseTimeToSeconds("6:12"))
        assertEquals(85, SwimPhysicsEngine.parseTimeToSeconds("1:24.6"))
        assertEquals(90, SwimPhysicsEngine.parseTimeToSeconds("90"))
        assertNull(SwimPhysicsEngine.parseTimeToSeconds(""))
        assertNull(SwimPhysicsEngine.parseTimeToSeconds("abc"))
        assertNull(SwimPhysicsEngine.parseTimeToSeconds("-10"))
    }
}
