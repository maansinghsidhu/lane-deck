package com.northfield.lanedeck.domain

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream

object ExportCodec {

    private const val MAX_IMPORT_BYTES = 128 * 1024
    private const val MAX_IMPORT_BLOCKS = 64
    private const val MAX_TITLE_LENGTH = 120
    private val FORMULA_PREFIXES = charArrayOf('=', '+', '-', '@', '\t', '\r')

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun sanitizeCsvCell(raw: String): String {
        val neutralized = if (raw.isNotEmpty() && raw[0] in FORMULA_PREFIXES) {
            "'$raw"
        } else {
            raw
        }
        val needsQuotes = neutralized.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (needsQuotes) {
            "\"${neutralized.replace("\"", "\"\"")}\""
        } else {
            neutralized
        }
    }

    fun exportDeckCsv(
        deck: SwimSetDeck,
        cssPaceSeconds: Int?,
        latestSwolfScore: Int?,
    ): String {
        val sb = StringBuilder()
        sb.appendLine(
            "Deck,Course,BlockOrder,Reps,Distance,Stroke,Zone,SendOffSec,RestSec,Notes,CssPaceSec,LatestSwolf",
        )
        deck.blocks.forEachIndexed { index, block ->
            val row = listOf(
                deck.title,
                deck.course.shortLabel,
                (index + 1).toString(),
                block.reps.toString(),
                block.distancePerRep.toString(),
                block.stroke.label,
                block.zone.label,
                block.sendOffSeconds.toString(),
                block.restSeconds.toString(),
                block.note,
                cssPaceSeconds?.toString().orEmpty(),
                latestSwolfScore?.toString().orEmpty(),
            ).joinToString(",") { sanitizeCsvCell(it) }
            sb.appendLine(row)
        }
        return sb.toString()
    }

    fun exportDeckJson(deck: SwimSetDeck): String = json.encodeToString(deck)

    fun importDeckJson(rawJson: String): Result<SwimSetDeck> {
        val bytes = rawJson.toByteArray(Charsets.UTF_8)
        if (bytes.size > MAX_IMPORT_BYTES) {
            return Result.failure(IllegalArgumentException("Deck JSON exceeds 128 KB import limit."))
        }
        return runCatching {
            val parsed = json.decodeFromString<SwimSetDeck>(rawJson)
            require(parsed.blocks.isNotEmpty()) { "Deck must contain at least 1 workout block." }
            require(parsed.blocks.size <= MAX_IMPORT_BLOCKS) {
                "Deck exceeds maximum of $MAX_IMPORT_BLOCKS blocks."
            }
            val boundedBlocks = parsed.blocks.mapIndexed { idx, block ->
                block.copy(
                    id = block.id.ifBlank { "imp-$idx" }.take(64),
                    reps = block.reps.coerceIn(1, 100),
                    distancePerRep = block.distancePerRep.coerceIn(10, 5000),
                    sendOffSeconds = block.sendOffSeconds.coerceIn(5, 3600),
                    restSeconds = block.restSeconds.coerceIn(0, 600),
                    note = block.note.take(240),
                )
            }
            parsed.copy(
                title = parsed.title.ifBlank { "Imported Set" }.take(MAX_TITLE_LENGTH),
                blocks = boundedBlocks,
            )
        }
    }

    fun exportLaminatedKickboardPdf(
        context: Context,
        deck: SwimSetDeck,
        cssPace100: String?,
        latestSwolf: Int?,
    ): Result<File> = runCatching {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        val headerPaint = Paint().apply {
            color = Color.parseColor("#06141B")
            textSize = 22f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subPaint = Paint().apply {
            color = Color.parseColor("#00668E")
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val monoPaint = Paint().apply {
            color = Color.parseColor("#071923")
            textSize = 12f
            typeface = Typeface.MONOSPACE
        }

        canvas.drawText("LANEDECK POOLSIDE SHEET", 40f, 54f, subPaint)
        canvas.drawText(deck.title.take(44), 40f, 82f, headerPaint)
        val summary = "Course: ${deck.course.shortLabel} | Total: ${deck.totalDistance}${deck.course.unitLabel} | " +
            "CSS: ${cssPace100 ?: "--:--"} | SWOLF: ${latestSwolf ?: "--"}"
        canvas.drawText(summary, 40f, 108f, monoPaint)

        var y = 148f
        deck.blocks.take(24).forEachIndexed { idx, block ->
            val sendOff = SwimPhysicsEngine.formatTimeMMSS(block.sendOffSeconds)
            val line = "${idx + 1}. ${block.reps} x ${block.distancePerRep}${deck.course.unitLabel} " +
                "${block.stroke.code} [${block.zone.label}] @ $sendOff"
            canvas.drawText(line, 40f, y, monoPaint)
            y += 20f
            if (block.note.isNotBlank()) {
                canvas.drawText("   ${block.note.take(70)}", 40f, y, subPaint)
                y += 18f
            }
            y += 6f
        }
        doc.finishPage(page)

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, "lanedeck-${deck.id.take(24)}.pdf")
        FileOutputStream(file).use { out -> doc.writeTo(out) }
        doc.close()
        file
    }
}
