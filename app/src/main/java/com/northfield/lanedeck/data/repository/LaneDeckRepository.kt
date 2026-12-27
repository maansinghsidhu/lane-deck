package com.northfield.lanedeck.data.repository

import android.content.Context
import com.northfield.lanedeck.data.local.CssTestEntity
import com.northfield.lanedeck.data.local.LaneDeckDao
import com.northfield.lanedeck.data.local.LaneDeckDatabase
import com.northfield.lanedeck.data.local.LaneDeckPreferences
import com.northfield.lanedeck.data.local.LaneDeckSettings
import com.northfield.lanedeck.data.local.SwimSetDeckEntity
import com.northfield.lanedeck.data.local.SwolfLogEntity
import com.northfield.lanedeck.domain.ExportCodec
import com.northfield.lanedeck.domain.PoolCourse
import com.northfield.lanedeck.domain.SwimPhysicsEngine
import com.northfield.lanedeck.domain.SwimSetDeck
import com.northfield.lanedeck.domain.SwimStroke
import com.northfield.lanedeck.domain.WorkoutPresetType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.File

class LaneDeckRepository(
    private val context: Context,
    private val dao: LaneDeckDao = LaneDeckDatabase.getInstance(context).dao(),
    val preferences: LaneDeckPreferences = LaneDeckPreferences(context),
) {
    val settingsFlow: Flow<LaneDeckSettings> = preferences.settingsFlow

    val decksFlow: Flow<List<SwimSetDeck>> = dao.observeDecks().map { list ->
        list.map { it.toDomain() }
    }

    val cssTestsFlow: Flow<List<CssTestEntity>> = dao.observeCssTests()

    val swolfLogsFlow: Flow<List<SwolfLogEntity>> = dao.observeSwolfLogs()

    suspend fun seedInitialDeckIfEmpty() {
        if (dao.countDecks() == 0) {
            val now = System.currentTimeMillis()
            val defaultCss = 92 // 1:32 / 100m starter pace
            val starterDeck = SwimPhysicsEngine.generatePresetDeck(
                preset = WorkoutPresetType.CSS_THRESHOLD,
                course = PoolCourse.SC_25M,
                cssPacePer100 = defaultCss,
                nowEpochMs = now,
            )
            dao.upsertDeck(SwimSetDeckEntity.fromDomain(starterDeck))
        }
    }

    suspend fun saveDeck(deck: SwimSetDeck, setAsActive: Boolean = true) {
        if (setAsActive) {
            dao.clearActiveDecks()
        }
        dao.upsertDeck(SwimSetDeckEntity.fromDomain(deck.copy(isActive = setAsActive)))
    }

    suspend fun activateDeck(deckId: String) {
        dao.setActiveDeck(deckId)
    }

    suspend fun deleteDeck(deckId: String) {
        dao.deleteDeck(deckId)
        val remaining = dao.getAllDecks()
        if (remaining.isNotEmpty() && remaining.none { it.isActive }) {
            dao.setActiveDeck(remaining.first().id)
        }
    }

    suspend fun recordCssTest(
        stroke: SwimStroke,
        course: PoolCourse,
        longDistanceMeters: Double,
        longTimeSeconds: Double,
        shortDistanceMeters: Double,
        shortTimeSeconds: Double,
    ): CssTestEntity? {
        val result = SwimPhysicsEngine.calculateCss(
            longDistanceMeters = longDistanceMeters,
            longTimeSeconds = longTimeSeconds,
            shortDistanceMeters = shortDistanceMeters,
            shortTimeSeconds = shortTimeSeconds,
            course = course,
        ) ?: return null

        val entity = CssTestEntity(
            id = "css-${System.currentTimeMillis()}",
            stroke = stroke.name,
            course = course.name,
            longDistanceMeters = longDistanceMeters,
            longTimeSeconds = longTimeSeconds,
            shortDistanceMeters = shortDistanceMeters,
            shortTimeSeconds = shortTimeSeconds,
            cssMetersPerSecond = result.cssMetersPerSecond,
            paceSecondsPer100 = result.paceSecondsPer100,
            recordedAtEpochMs = System.currentTimeMillis(),
        )
        dao.insertCssTest(entity)
        return entity
    }

    suspend fun deleteCssTest(id: String) = dao.deleteCssTest(id)

    suspend fun recordSwolfLog(
        stroke: SwimStroke,
        course: PoolCourse,
        strokesPerLength: Int,
        secondsPerLength: Int,
    ): SwolfLogEntity? {
        val result = SwimPhysicsEngine.calculateSwolf(
            strokesPerLength = strokesPerLength,
            secondsPerLength = secondsPerLength,
            course = course,
        ) ?: return null

        val entity = SwolfLogEntity(
            id = "swolf-${System.currentTimeMillis()}",
            stroke = stroke.name,
            course = course.name,
            strokesPerLength = result.strokesPerLength,
            secondsPerLength = result.secondsPerLength,
            swolfScore = result.score,
            velocityMetersPerSecond = result.velocityMetersPerSecond,
            recordedAtEpochMs = System.currentTimeMillis(),
        )
        dao.insertSwolfLog(entity)
        return entity
    }

    suspend fun deleteSwolfLog(id: String) = dao.deleteSwolfLog(id)

    suspend fun getSnapshotForSync(): Triple<List<SwimSetDeck>, List<CssTestEntity>, List<SwolfLogEntity>> {
        val decks = dao.getAllDecks().map { it.toDomain() }
        val css = dao.getAllCssTests()
        val swolf = dao.getAllSwolfLogs()
        return Triple(decks, css, swolf)
    }

    suspend fun mergeSyncedSnapshot(
        decks: List<SwimSetDeck>,
        cssTests: List<CssTestEntity>,
        swolfLogs: List<SwolfLogEntity>,
    ) {
        decks.forEach { dao.upsertDeck(SwimSetDeckEntity.fromDomain(it)) }
        cssTests.forEach { dao.insertCssTest(it) }
        swolfLogs.forEach { dao.insertSwolfLog(it) }
    }

    fun exportCsv(deck: SwimSetDeck, cssPaceSec: Int?, latestSwolf: Int?): String =
        ExportCodec.exportDeckCsv(deck, cssPaceSec, latestSwolf)

    fun exportJson(deck: SwimSetDeck): String = ExportCodec.exportDeckJson(deck)

    suspend fun importJsonDeck(rawJson: String): Result<SwimSetDeck> {
        val result = ExportCodec.importDeckJson(rawJson)
        result.onSuccess { deck ->
            saveDeck(deck, setAsActive = true)
        }
        return result
    }

    fun exportKickboardPdf(deck: SwimSetDeck, cssPace100: String?, latestSwolf: Int?): Result<File> =
        ExportCodec.exportLaminatedKickboardPdf(context, deck, cssPace100, latestSwolf)
}
