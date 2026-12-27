package com.northfield.lanedeck.ai

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.northfield.lanedeck.domain.PoolCourse
import com.northfield.lanedeck.domain.SwimPhysicsEngine
import com.northfield.lanedeck.domain.SwimSetDeck
import com.northfield.lanedeck.domain.SwimStroke
import com.northfield.lanedeck.domain.TrainingZone
import com.northfield.lanedeck.domain.WhiteboardImportPayload
import com.northfield.lanedeck.domain.WorkoutBlock
import com.northfield.lanedeck.domain.WorkoutPresetType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

data class WhiteboardScanResult(
    val deck: SwimSetDeck,
    val sourceLabel: String,
    val usedLiveGemini: Boolean,
)

class WhiteboardScannerService(context: Context) {

    private val appContext = context.applicationContext
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun parseWhiteboard(
        notesText: String,
        bitmap: Bitmap?,
        defaultCourse: PoolCourse,
        cssPacePer100: Int,
    ): WhiteboardScanResult = withContext(Dispatchers.IO) {
        val firebaseAvailable = runCatching { FirebaseApp.getApps(appContext).isNotEmpty() }
            .getOrDefault(false)

        if (firebaseAvailable) {
            val aiAttempt = runCatching {
                val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                    .generativeModel(modelName = "gemini-2.5-flash")
                val prompt = buildStructuredPrompt(notesText, defaultCourse, cssPacePer100)
                val response = model.generateContent(
                    content {
                        if (bitmap != null) image(bitmap)
                        text(prompt)
                    },
                )
                val raw = response.text.orEmpty()
                parseJsonPayloadToDeck(raw, defaultCourse, cssPacePer100)
            }.getOrNull()

            if (aiAttempt != null) {
                return@withContext WhiteboardScanResult(
                    deck = aiAttempt,
                    sourceLabel = "Gemini 2.5 Flash Whiteboard OCR",
                    usedLiveGemini = true,
                )
            }
        }

        val offlineDeck = parseTextHeuristically(
            rawText = notesText.ifBlank { DEFAULT_SAMPLE_WHITEBOARD },
            defaultCourse = defaultCourse,
            cssPacePer100 = cssPacePer100,
        )
        WhiteboardScanResult(
            deck = offlineDeck,
            sourceLabel = "Offline Coach Board Parser",
            usedLiveGemini = false,
        )
    }

    private fun buildStructuredPrompt(
        notesText: String,
        course: PoolCourse,
        cssPacePer100: Int,
    ): String = """
        Convert this swim coach poolside whiteboard into strict JSON with NO markdown fences.
        Schema:
        {"title":"string","course":"${course.name}","blocks":[{"reps":4,"distance":100,"stroke":"FREESTYLE|BACKSTROKE|BREASTSTROKE|BUTTERFLY|INDIVIDUAL_MEDLEY","zone":"RECOVERY|AEROBIC|CSS_THRESHOLD|VO2_MAX|SPRINT","sendOffSeconds":95,"note":"string"}]}
        Athlete CSS pace per 100${course.unitLabel}: ${SwimPhysicsEngine.formatTimeMMSS(cssPacePer100)} ($cssPacePer100 sec).
        Whiteboard text/context: ${notesText.ifBlank { "Extract every set from the attached poolside board image." }}
    """.trimIndent()

    internal fun parseJsonPayloadToDeck(
        rawResponse: String,
        fallbackCourse: PoolCourse,
        cssPacePer100: Int,
    ): SwimSetDeck? {
        val cleaned = rawResponse.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val start = cleaned.indexOf('{')
        val end = cleaned.lastIndexOf('}')
        val dto = if (start >= 0 && end > start) {
            val jsonSlice = cleaned.substring(start, end + 1)
            runCatching { json.decodeFromString<WhiteboardImportPayload>(jsonSlice) }.getOrNull()
        } else {
            null
        }
        return if (dto == null || dto.blocks.isEmpty()) {
            null
        } else {
            mapDtoToDeck(dto, fallbackCourse, cssPacePer100)
        }
    }

    private fun mapDtoToDeck(
        dto: WhiteboardImportPayload,
        fallbackCourse: PoolCourse,
        cssPacePer100: Int,
    ): SwimSetDeck {
        val course = PoolCourse.entries.firstOrNull { it.name == dto.course } ?: fallbackCourse
        val now = System.currentTimeMillis()
        val blocks = dto.blocks.take(48).mapIndexed { index, b ->
            val stroke = SwimStroke.entries.firstOrNull { it.name == b.stroke.uppercase() }
                ?: SwimStroke.FREESTYLE
            val zone = TrainingZone.entries.firstOrNull { it.name == b.zone.uppercase() }
                ?: TrainingZone.CSS_THRESHOLD
            val dist = b.distance.coerceIn(25, 2000)
            val sendOff = if (b.sendOffSeconds > 10) {
                b.sendOffSeconds.coerceIn(15, 3600)
            } else {
                SwimPhysicsEngine.computeSendOffSeconds(cssPacePer100, dist, zone, 10)
            }
            WorkoutBlock(
                id = "ai-$now-$index",
                reps = b.reps.coerceIn(1, 50),
                distancePerRep = dist,
                stroke = stroke,
                zone = zone,
                sendOffSeconds = sendOff,
                restSeconds = 10,
                note = b.note.ifBlank { "AI Whiteboard import" }.take(120),
            )
        }
        return SwimSetDeck(
            id = "wb-$now",
            title = dto.title.ifBlank { "Coach Whiteboard Set" }.take(80),
            presetType = WorkoutPresetType.CUSTOM,
            course = course,
            blocks = blocks,
            createdAtEpochMs = now,
            isActive = true,
        )
    }

    internal fun parseTextHeuristically(
        rawText: String,
        defaultCourse: PoolCourse,
        cssPacePer100: Int,
    ): SwimSetDeck {
        val now = System.currentTimeMillis()
        val regex = Regex("""(\d+)\s*[xX×]\s*(\d+)\s*(m|yd)?\s*([^@\n]*)(?:@\s*(\d+:\d{2}|\d+))?""")
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val blocks = lines.mapIndexedNotNull { idx, line ->
            val match = regex.find(line) ?: return@mapIndexedNotNull null
            val reps = match.groupValues[1].toIntOrNull()?.coerceIn(1, 50) ?: 1
            val dist = match.groupValues[2].toIntOrNull()?.coerceIn(25, 2000) ?: 100
            val desc = match.groupValues[4].trim()
            val sendOffRaw = match.groupValues[5].trim()
            val stroke = detectStroke(desc)
            val zone = detectZone(desc)
            val sendOff = SwimPhysicsEngine.parseTimeToSeconds(sendOffRaw)
                ?: SwimPhysicsEngine.computeSendOffSeconds(cssPacePer100, dist, zone, 10)
            WorkoutBlock(
                id = "wb-$now-$idx",
                reps = reps,
                distancePerRep = dist,
                stroke = stroke,
                zone = zone,
                sendOffSeconds = sendOff,
                restSeconds = 10,
                note = desc.ifBlank { "Whiteboard block ${idx + 1}" }.take(120),
            )
        }

        val finalBlocks = blocks.ifEmpty {
            SwimPhysicsEngine.generatePresetDeck(
                preset = WorkoutPresetType.CSS_THRESHOLD,
                course = defaultCourse,
                cssPacePer100 = cssPacePer100,
                nowEpochMs = now,
            ).blocks
        }

        return SwimSetDeck(
            id = "wb-$now",
            title = "Whiteboard Practice (${defaultCourse.shortLabel})",
            presetType = WorkoutPresetType.CUSTOM,
            course = defaultCourse,
            blocks = finalBlocks,
            createdAtEpochMs = now,
            isActive = true,
        )
    }

    private fun detectStroke(text: String): SwimStroke {
        val lower = text.lowercase()
        return when {
            "back" in lower -> SwimStroke.BACKSTROKE
            "breast" in lower -> SwimStroke.BREASTSTROKE
            "fly" in lower || "butterfly" in lower -> SwimStroke.BUTTERFLY
            "im" in lower || "medley" in lower -> SwimStroke.INDIVIDUAL_MEDLEY
            else -> SwimStroke.FREESTYLE
        }
    }

    private fun detectZone(text: String): TrainingZone {
        val lower = text.lowercase()
        return when {
            "easy" in lower || "warm" in lower || "cool" in lower || "rec" in lower ->
                TrainingZone.RECOVERY
            "sprint" in lower || "max" in lower || "fast" in lower -> TrainingZone.SPRINT
            "vo2" in lower || "hard" in lower || "desc" in lower -> TrainingZone.VO2_MAX
            "aerobic" in lower || "cruise" in lower -> TrainingZone.AEROBIC
            else -> TrainingZone.CSS_THRESHOLD
        }
    }

    companion object {
        const val DEFAULT_SAMPLE_WHITEBOARD =
            "4x100 Free Aerobic @ 1:40\n6x100 Free CSS Threshold @ 1:35\n" +
                "4x50 Fly Sprint @ 1:05\n2x100 Back Easy Recovery @ 2:00"
    }
}
