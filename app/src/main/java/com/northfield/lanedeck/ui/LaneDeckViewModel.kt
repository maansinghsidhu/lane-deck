package com.northfield.lanedeck.ui

import android.app.Activity
import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.lanedeck.ai.WhiteboardScanResult
import com.northfield.lanedeck.ai.WhiteboardScannerService
import com.northfield.lanedeck.billing.BillingUiState
import com.northfield.lanedeck.billing.EntitlementRepository
import com.northfield.lanedeck.billing.PlayBillingEntitlementRepository
import com.northfield.lanedeck.billing.ProPlan
import com.northfield.lanedeck.data.local.CssTestEntity
import com.northfield.lanedeck.data.local.LaneDeckSettings
import com.northfield.lanedeck.data.local.SwolfLogEntity
import com.northfield.lanedeck.data.repository.LaneDeckRepository
import com.northfield.lanedeck.domain.CssResult
import com.northfield.lanedeck.domain.PoolCourse
import com.northfield.lanedeck.domain.SwimPhysicsEngine
import com.northfield.lanedeck.domain.SwimSetDeck
import com.northfield.lanedeck.domain.SwimStroke
import com.northfield.lanedeck.domain.SwolfResult
import com.northfield.lanedeck.domain.TrainingZone
import com.northfield.lanedeck.domain.WorkoutBlock
import com.northfield.lanedeck.domain.WorkoutPresetType
import com.northfield.lanedeck.service.PoolsideAudioCues
import com.northfield.lanedeck.service.SendOffTimerService
import com.northfield.lanedeck.sync.CloudSyncService
import com.northfield.lanedeck.sync.CloudUserSummary
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

enum class DeckDestination(val label: String, val testTag: String) {
    DECK("Deck", "nav_deck"),
    CSS_SWOLF("CSS & SWOLF", "nav_css_swolf"),
    BUILDER("Builder & AI", "nav_builder"),
    PRO_SYNC("Pro & Sync", "nav_pro"),
}

data class ClockState(
    val activeBlockIndex: Int = 0,
    val currentRep: Int = 1,
    val remainingSeconds: Int = 95,
    val sendOffSeconds: Int = 95,
    val isRunning: Boolean = false,
    val completedRepsTotal: Int = 0,
)

data class LaneDeckUiState(
    val destination: DeckDestination = DeckDestination.DECK,
    val settings: LaneDeckSettings = LaneDeckSettings(),
    val decks: List<SwimSetDeck> = emptyList(),
    val activeDeck: SwimSetDeck? = null,
    val cssTests: List<CssTestEntity> = emptyList(),
    val swolfLogs: List<SwolfLogEntity> = emptyList(),
    val latestCssPace100: Int = 92,
    val clock: ClockState = ClockState(),
    val billing: BillingUiState = BillingUiState(),
    val cloudUser: CloudUserSummary? = null,
    val isFirebaseConfigured: Boolean = false,
    val isScanningWhiteboard: Boolean = false,
    val lastWhiteboardSource: String? = null,
    val isSyncingCloud: Boolean = false,
    val snackbarMessage: String? = null,
    val exportedCsvText: String? = null,
    val exportedJsonText: String? = null,
    val exportedPdfFile: File? = null,
)

class LaneDeckViewModel(
    application: Application,
    private val repository: LaneDeckRepository = LaneDeckRepository(application),
    private val entitlementRepository: EntitlementRepository = PlayBillingEntitlementRepository(
        application,
        repository.preferences,
    ),
    private val whiteboardScanner: WhiteboardScannerService = WhiteboardScannerService(application),
    private val cloudSyncService: CloudSyncService = CloudSyncService(
        application,
        repository.preferences,
    ),
    private val audioCues: PoolsideAudioCues = PoolsideAudioCues(application),
) : AndroidViewModel(application) {

    private val _destination = MutableStateFlow(DeckDestination.DECK)
    private val _clock = MutableStateFlow(ClockState())
    private val _transient = MutableStateFlow(TransientUiFlags())

    private var timerJob: Job? = null

    val uiState: StateFlow<LaneDeckUiState> = combine(
        _destination,
        repository.settingsFlow,
        repository.decksFlow,
        repository.cssTestsFlow,
        repository.swolfLogsFlow,
        _clock,
        entitlementRepository.state,
        _transient,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val destination = values[0] as DeckDestination
        val settings = values[1] as LaneDeckSettings
        val decks = values[2] as List<SwimSetDeck>
        val cssTests = values[3] as List<CssTestEntity>
        val swolfLogs = values[4] as List<SwolfLogEntity>
        val clock = values[5] as ClockState
        val billing = values[6] as BillingUiState
        val transient = values[7] as TransientUiFlags
        val activeDeck = decks.firstOrNull { it.isActive } ?: decks.firstOrNull()
        val latestCss = cssTests.firstOrNull()?.paceSecondsPer100 ?: 92

        LaneDeckUiState(
            destination = destination,
            settings = settings,
            decks = decks,
            activeDeck = activeDeck,
            cssTests = cssTests,
            swolfLogs = swolfLogs,
            latestCssPace100 = latestCss,
            clock = syncClockWithDeck(clock, activeDeck),
            billing = billing,
            cloudUser = transient.cloudUser ?: cloudSyncService.currentUser(),
            isFirebaseConfigured = cloudSyncService.isFirebaseConfigured(),
            isScanningWhiteboard = transient.isScanningWhiteboard,
            lastWhiteboardSource = transient.lastWhiteboardSource,
            isSyncingCloud = transient.isSyncingCloud,
            snackbarMessage = transient.snackbarMessage ?: billing.statusMessage,
            exportedCsvText = transient.exportedCsvText,
            exportedJsonText = transient.exportedJsonText,
            exportedPdfFile = transient.exportedPdfFile,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = LaneDeckUiState(),
    )

    init {
        entitlementRepository.initialize()
        viewModelScope.launch {
            repository.seedInitialDeckIfEmpty()
        }
    }

    private fun syncClockWithDeck(clock: ClockState, deck: SwimSetDeck?): ClockState {
        if (deck == null || deck.blocks.isEmpty()) return clock
        val safeIdx = clock.activeBlockIndex.coerceIn(0, deck.blocks.lastIndex)
        val block = deck.blocks[safeIdx]
        val safeRep = clock.currentRep.coerceIn(1, block.reps.coerceAtLeast(1))
        val targetSendOff = block.sendOffSeconds.coerceAtLeast(5)
        return if (!clock.isRunning && clock.sendOffSeconds != targetSendOff) {
            clock.copy(
                activeBlockIndex = safeIdx,
                currentRep = safeRep,
                sendOffSeconds = targetSendOff,
                remainingSeconds = targetSendOff,
            )
        } else {
            clock.copy(
                activeBlockIndex = safeIdx,
                currentRep = safeRep,
                sendOffSeconds = targetSendOff,
            )
        }
    }

    fun navigateTo(destination: DeckDestination) {
        _destination.value = destination
    }

    fun onResume() {
        entitlementRepository.onResumeRefresh()
    }

    fun setCourse(course: PoolCourse) {
        viewModelScope.launch { repository.preferences.setCourse(course) }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { repository.preferences.setDynamicColor(enabled) }
    }

    fun setAudioCue(enabled: Boolean) {
        viewModelScope.launch { repository.preferences.setAudioCue(enabled) }
    }

    fun setFlashCue(enabled: Boolean) {
        viewModelScope.launch { repository.preferences.setFlashCue(enabled) }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch { repository.preferences.setKeepScreenOn(enabled) }
    }

    fun setDebugProPreview(enabled: Boolean) {
        entitlementRepository.setDebugProPreview(enabled)
    }

    fun selectBlockIndex(index: Int) {
        val deck = uiState.value.activeDeck ?: return
        if (index !in deck.blocks.indices) return
        val block = deck.blocks[index]
        _clock.update {
            it.copy(
                activeBlockIndex = index,
                currentRep = 1,
                sendOffSeconds = block.sendOffSeconds,
                remainingSeconds = block.sendOffSeconds,
            )
        }
    }

    fun toggleClockRunning() {
        val currentlyRunning = _clock.value.isRunning
        if (currentlyRunning) {
            pauseClock()
        } else {
            startClock()
        }
    }

    fun startClock() {
        if (_clock.value.isRunning) return
        val deck = uiState.value.activeDeck
        val block = deck?.blocks?.getOrNull(_clock.value.activeBlockIndex)
        val initialSendOff = block?.sendOffSeconds ?: _clock.value.sendOffSeconds
        _clock.update {
            it.copy(
                isRunning = true,
                sendOffSeconds = initialSendOff,
                remainingSeconds = it.remainingSeconds.coerceIn(1, initialSendOff),
            )
        }
        updateForegroundTimerNotification()
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_clock.value.isRunning) {
                delay(1000L)
                onClockSecondTick()
            }
        }
    }

    fun pauseClock() {
        timerJob?.cancel()
        timerJob = null
        _clock.update { it.copy(isRunning = false) }
        SendOffTimerService.stop(getApplication())
    }

    fun resetCurrentCard() {
        pauseClock()
        val deck = uiState.value.activeDeck
        val block = deck?.blocks?.getOrNull(_clock.value.activeBlockIndex)
        val sendOff = block?.sendOffSeconds ?: 95
        _clock.update {
            it.copy(
                currentRep = 1,
                sendOffSeconds = sendOff,
                remainingSeconds = sendOff,
                isRunning = false,
            )
        }
    }

    fun advanceRepOrCard() {
        val deck = uiState.value.activeDeck ?: return
        if (deck.blocks.isEmpty()) return
        val current = _clock.value
        val block = deck.blocks.getOrNull(current.activeBlockIndex) ?: return
        if (current.currentRep < block.reps) {
            _clock.update {
                it.copy(
                    currentRep = it.currentRep + 1,
                    remainingSeconds = block.sendOffSeconds,
                    sendOffSeconds = block.sendOffSeconds,
                    completedRepsTotal = it.completedRepsTotal + 1,
                )
            }
        } else {
            val nextIdx = (current.activeBlockIndex + 1) % deck.blocks.size
            val nextBlock = deck.blocks[nextIdx]
            _clock.update {
                it.copy(
                    activeBlockIndex = nextIdx,
                    currentRep = 1,
                    remainingSeconds = nextBlock.sendOffSeconds,
                    sendOffSeconds = nextBlock.sendOffSeconds,
                    completedRepsTotal = it.completedRepsTotal + 1,
                )
            }
        }
        if (_clock.value.isRunning) {
            updateForegroundTimerNotification()
        }
    }

    private fun onClockSecondTick() {
        val audioOn = uiState.value.settings.audioCueEnabled
        val nextRemaining = _clock.value.remainingSeconds - 1
        if (nextRemaining in 1..3 && audioOn) {
            audioCues.playCountdownTick()
        }
        if (nextRemaining <= 0) {
            if (audioOn) {
                audioCues.playSendOffGo()
            }
            advanceRepOrCard()
        } else {
            _clock.update { it.copy(remainingSeconds = nextRemaining) }
            updateForegroundTimerNotification()
        }
    }

    private fun updateForegroundTimerNotification() {
        val state = uiState.value
        val deckTitle = state.activeDeck?.title ?: "LaneDeck Pace Clock"
        val block = state.activeDeck?.blocks?.getOrNull(_clock.value.activeBlockIndex)
        val status = if (block != null) {
            val formatted = SwimPhysicsEngine.formatTimeMMSS(_clock.value.remainingSeconds)
            "Rep ${_clock.value.currentRep}/${block.reps} · ${block.distancePerRep}${state.settings.selectedCourse.unitLabel} · $formatted"
        } else {
            SwimPhysicsEngine.formatTimeMMSS(_clock.value.remainingSeconds)
        }
        SendOffTimerService.startOrUpdate(getApplication(), deckTitle, status)
    }

    fun calculateAndSaveCss(
        stroke: SwimStroke,
        course: PoolCourse,
        longDist: Double,
        longTimeRaw: String,
        shortDist: Double,
        shortTimeRaw: String,
    ): CssResult? {
        val tLong = SwimPhysicsEngine.parseTimeToSeconds(longTimeRaw)?.toDouble()
        val tShort = SwimPhysicsEngine.parseTimeToSeconds(shortTimeRaw)?.toDouble()
        if (tLong == null || tShort == null) {
            showMessage("Enter valid times like 6:12 and 2:54.")
            return null
        }
        val result = SwimPhysicsEngine.calculateCss(longDist, tLong, shortDist, tShort, course)
        if (result == null) {
            showMessage("Long time must be slower than short time.")
            return null
        }
        viewModelScope.launch {
            repository.recordCssTest(stroke, course, longDist, tLong, shortDist, tShort)
            showMessage("Saved CSS ${result.formattedPace100}/100${course.unitLabel}")
        }
        return result
    }

    fun calculateAndSaveSwolf(
        stroke: SwimStroke,
        course: PoolCourse,
        strokesRaw: String,
        secondsRaw: String,
    ): SwolfResult? {
        val strokes = strokesRaw.trim().toIntOrNull()
        val seconds = secondsRaw.trim().toIntOrNull()
        if (strokes == null || seconds == null || strokes <= 0 || seconds <= 0) {
            showMessage("Enter positive strokes and seconds per length.")
            return null
        }
        val result = SwimPhysicsEngine.calculateSwolf(strokes, seconds, course) ?: return null
        viewModelScope.launch {
            repository.recordSwolfLog(stroke, course, strokes, seconds)
            showMessage("Saved SWOLF ${result.score} (${result.rating.label})")
        }
        return result
    }

    fun deleteCssTest(id: String) {
        viewModelScope.launch { repository.deleteCssTest(id) }
    }

    fun deleteSwolfLog(id: String) {
        viewModelScope.launch { repository.deleteSwolfLog(id) }
    }

    fun createPresetDeck(preset: WorkoutPresetType) {
        val state = uiState.value
        val deck = SwimPhysicsEngine.generatePresetDeck(
            preset = preset,
            course = state.settings.selectedCourse,
            cssPacePer100 = state.latestCssPace100,
            nowEpochMs = System.currentTimeMillis(),
        )
        viewModelScope.launch {
            repository.saveDeck(deck, setAsActive = true)
            _clock.value = ClockState(
                activeBlockIndex = 0,
                currentRep = 1,
                remainingSeconds = deck.blocks.firstOrNull()?.sendOffSeconds ?: 95,
                sendOffSeconds = deck.blocks.firstOrNull()?.sendOffSeconds ?: 95,
                isRunning = false,
            )
            showMessage("Loaded ${deck.title} onto Poolside Deck.")
        }
    }

    fun addBlockToActiveDeck(
        reps: Int,
        distance: Int,
        stroke: SwimStroke,
        zone: TrainingZone,
        restSeconds: Int,
        note: String,
    ) {
        val active = uiState.value.activeDeck ?: return
        val sendOff = SwimPhysicsEngine.computeSendOffSeconds(
            cssPacePer100Seconds = uiState.value.latestCssPace100,
            repDistance = distance,
            zone = zone,
            extraRestSeconds = restSeconds,
        )
        val newBlock = WorkoutBlock(
            id = "blk-${System.currentTimeMillis()}",
            reps = reps.coerceIn(1, 50),
            distancePerRep = distance.coerceIn(25, 2000),
            stroke = stroke,
            zone = zone,
            sendOffSeconds = sendOff,
            restSeconds = restSeconds.coerceIn(0, 120),
            note = note.ifBlank { "${zone.label} interval" },
        )
        val updated = active.copy(blocks = active.blocks + newBlock)
        viewModelScope.launch {
            repository.saveDeck(updated, setAsActive = true)
            showMessage("Added ${newBlock.reps}x${newBlock.distancePerRep} to deck.")
        }
    }

    fun removeBlockFromActiveDeck(blockId: String) {
        val active = uiState.value.activeDeck ?: return
        if (active.blocks.size <= 1) {
            showMessage("Deck must keep at least 1 set block.")
            return
        }
        val updated = active.copy(blocks = active.blocks.filterNot { it.id == blockId })
        viewModelScope.launch {
            repository.saveDeck(updated, setAsActive = true)
        }
    }

    fun activateDeck(deckId: String) {
        viewModelScope.launch {
            repository.activateDeck(deckId)
            showMessage("Switched active poolside deck.")
        }
    }

    fun scanWhiteboard(notesText: String, bitmap: Bitmap?) {
        if (!uiState.value.billing.isPro) {
            showMessage("Unlock LaneDeck Pro to import unlimited AI Whiteboard decks.")
            navigateTo(DeckDestination.PRO_SYNC)
            return
        }
        viewModelScope.launch {
            _transient.update { it.copy(isScanningWhiteboard = true) }
            val result: WhiteboardScanResult = whiteboardScanner.parseWhiteboard(
                notesText = notesText,
                bitmap = bitmap,
                defaultCourse = uiState.value.settings.selectedCourse,
                cssPacePer100 = uiState.value.latestCssPace100,
            )
            repository.saveDeck(result.deck, setAsActive = true)
            _transient.update {
                it.copy(
                    isScanningWhiteboard = false,
                    lastWhiteboardSource = result.sourceLabel,
                    snackbarMessage = "Imported '${result.deck.title}' via ${result.sourceLabel}.",
                )
            }
        }
    }

    fun prepareCsvExport() {
        val active = uiState.value.activeDeck ?: return
        val csv = repository.exportCsv(
            deck = active,
            cssPaceSec = uiState.value.cssTests.firstOrNull()?.paceSecondsPer100,
            latestSwolf = uiState.value.swolfLogs.firstOrNull()?.swolfScore,
        )
        _transient.update { it.copy(exportedCsvText = csv, snackbarMessage = "CSV export ready.") }
    }

    fun prepareJsonExport() {
        val active = uiState.value.activeDeck ?: return
        _transient.update {
            it.copy(exportedJsonText = repository.exportJson(active), snackbarMessage = "JSON backup ready.")
        }
    }

    fun importDeckFromJson(rawJson: String) {
        viewModelScope.launch {
            val result = repository.importJsonDeck(rawJson)
            result.onSuccess {
                showMessage("Imported deck '${it.title}'.")
            }.onFailure { err ->
                showMessage(err.message ?: "Invalid deck JSON.")
            }
        }
    }

    fun exportLaminatedPdf() {
        if (!uiState.value.billing.isPro) {
            showMessage("Laminated Kickboard PDF export is a LaneDeck Pro feature.")
            navigateTo(DeckDestination.PRO_SYNC)
            return
        }
        val active = uiState.value.activeDeck ?: return
        val cssFormatted = SwimPhysicsEngine.formatTimeMMSS(uiState.value.latestCssPace100)
        val latestSwolf = uiState.value.swolfLogs.firstOrNull()?.swolfScore
        repository.exportKickboardPdf(active, cssFormatted, latestSwolf)
            .onSuccess { file ->
                _transient.update {
                    it.copy(
                        exportedPdfFile = file,
                        snackbarMessage = "Generated PDF sheet: ${file.name}",
                    )
                }
            }
            .onFailure { err ->
                showMessage(err.message ?: "PDF export failed.")
            }
    }

    fun clearExportDialogs() {
        _transient.update {
            it.copy(exportedCsvText = null, exportedJsonText = null, exportedPdfFile = null)
        }
    }

    fun launchProPurchase(activity: Activity, plan: ProPlan) {
        entitlementRepository.launchPurchase(activity, plan)
    }

    fun restorePurchases() {
        entitlementRepository.restorePurchases()
    }

    fun signInWithGoogle(activityContext: android.content.Context) {
        viewModelScope.launch {
            cloudSyncService.signInWithGoogle(activityContext)
                .onSuccess { user ->
                    _transient.update {
                        it.copy(
                            cloudUser = user,
                            snackbarMessage = "Signed in as ${user.email ?: user.uid}.",
                        )
                    }
                }
                .onFailure { err ->
                    showMessage(err.message ?: "Google sign-in canceled or unavailable.")
                }
        }
    }

    fun signOutCloud() {
        viewModelScope.launch {
            cloudSyncService.signOut()
            _transient.update { it.copy(cloudUser = null, snackbarMessage = "Signed out of cloud sync.") }
        }
    }

    fun syncToCloudNow() {
        if (!uiState.value.billing.isPro) {
            showMessage("Unlock LaneDeck Pro to sync decks across phone and tablet.")
            return
        }
        viewModelScope.launch {
            _transient.update { it.copy(isSyncingCloud = true) }
            val (decks, css, swolf) = repository.getSnapshotForSync()
            cloudSyncService.backupToCloud(decks, css, swolf)
                .onSuccess {
                    _transient.update {
                        it.copy(
                            isSyncingCloud = false,
                            snackbarMessage = "Synced ${decks.size} decks & ${css.size + swolf.size} logs to Firestore.",
                        )
                    }
                }
                .onFailure { err ->
                    _transient.update {
                        it.copy(
                            isSyncingCloud = false,
                            snackbarMessage = err.message ?: "Cloud sync failed.",
                        )
                    }
                }
        }
    }

    fun clearMessage() {
        entitlementRepository.clearStatusMessage()
        _transient.update { it.copy(snackbarMessage = null) }
    }

    private fun showMessage(message: String) {
        _transient.update { it.copy(snackbarMessage = message) }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    private data class TransientUiFlags(
        val cloudUser: CloudUserSummary? = null,
        val isScanningWhiteboard: Boolean = false,
        val lastWhiteboardSource: String? = null,
        val isSyncingCloud: Boolean = false,
        val snackbarMessage: String? = null,
        val exportedCsvText: String? = null,
        val exportedJsonText: String? = null,
        val exportedPdfFile: File? = null,
    )
}
