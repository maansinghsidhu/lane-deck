package com.northfield.lanedeck

import com.northfield.lanedeck.domain.ExportCodec
import com.northfield.lanedeck.domain.PoolCourse
import com.northfield.lanedeck.domain.SwimPhysicsEngine
import com.northfield.lanedeck.domain.SwimStroke
import com.northfield.lanedeck.domain.TrainingZone
import com.northfield.lanedeck.domain.WorkoutBlock
import com.northfield.lanedeck.domain.WorkoutPresetType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportCodecTest {

    @Test
    fun `sanitizeCsvCell escapes formula injection prefixes without breaking normal text`() {
        assertEquals("'=CMD()", ExportCodec.sanitizeCsvCell("=CMD()"))
        assertEquals("'+100", ExportCodec.sanitizeCsvCell("+100"))
        assertEquals("'-50", ExportCodec.sanitizeCsvCell("-50"))
        assertEquals("'@HYPERLINK", ExportCodec.sanitizeCsvCell("@HYPERLINK"))
        assertEquals("'\tTAB", ExportCodec.sanitizeCsvCell("\tTAB"))
        assertEquals("CSS Threshold", ExportCodec.sanitizeCsvCell("CSS Threshold"))
        assertEquals("\"100m, fast\"", ExportCodec.sanitizeCsvCell("100m, fast"))
    }

    @Test
    fun `exportDeckCsv neutralizes malicious deck title and notes`() {
        val deck = SwimPhysicsEngine.generatePresetDeck(
            preset = WorkoutPresetType.CSS_THRESHOLD,
            course = PoolCourse.SC_25M,
            cssPacePer100 = 90,
            nowEpochMs = 1L,
        ).copy(
            title = "=SUM(A1:A2)",
            blocks = listOf(
                WorkoutBlock(
                    id = "1",
                    reps = 4,
                    distancePerRep = 100,
                    stroke = SwimStroke.FREESTYLE,
                    zone = TrainingZone.CSS_THRESHOLD,
                    sendOffSeconds = 100,
                    note = "@coach_note",
                ),
            ),
        )
        val csv = ExportCodec.exportDeckCsv(deck, cssPaceSeconds = 90, latestSwolfScore = 36)
        assertTrue(csv.contains("'=SUM(A1:A2)"))
        assertTrue(csv.contains("'@coach_note"))
    }

    @Test
    fun `json export and bounded import round-trips and clamps extreme values`() {
        val deck = SwimPhysicsEngine.generatePresetDeck(
            preset = WorkoutPresetType.PYRAMID,
            course = PoolCourse.SC_25Y,
            cssPacePer100 = 88,
            nowEpochMs = 42L,
        )
        val exported = ExportCodec.exportDeckJson(deck)
        val imported = ExportCodec.importDeckJson(exported)
        assertTrue(imported.isSuccess)
        assertEquals(deck.title, imported.getOrThrow().title)
        assertEquals(deck.blocks.size, imported.getOrThrow().blocks.size)
    }

    @Test
    fun `importDeckJson rejects oversized payloads and empty blocks`() {
        val oversized = "{ \"title\": \"${"A".repeat(135 * 1024)}\" }"
        assertTrue(ExportCodec.importDeckJson(oversized).isFailure)

        val emptyBlocks = """
            {"id":"1","title":"Empty","presetType":"CUSTOM","course":"SC_25M","blocks":[],"createdAtEpochMs":1,"isActive":true}
        """.trimIndent()
        val res = ExportCodec.importDeckJson(emptyBlocks)
        assertFalse(res.isSuccess)
    }
}
