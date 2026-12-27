package com.northfield.lanedeck.ui

import android.app.Activity
import android.app.Application
import android.content.Context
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
import com.northfield.lanedeck.domain.CssTestInput
import com.northfield.lanedeck.domain.PoolCourse
import com.northfield.lanedeck.domain.SwimPhysicsEngine
import com.northfield.lanedeck.domain.SwimSetDeck
import com.northfield.lanedeck.domain.SwimStroke
import com.northfield.lanedeck.domain.SwolfResult
import com.northfield.lanedeck.domain.WorkoutBlock
import com.northfield.lanedeck.domain.WorkoutBlockInput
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

    // Required by AndroidViewModelFactory reflection on single-arg (Application) launch.
    constructor(application: Application) : this(
        application = application,
        repository = LaneDeckRepository(application),
    )

    private val destinationFlow = MutableStateFlow(DeckDestination.DECK)
    private val clockFlow = MutableStateFlow(ClockState())
    private val transientFlow = MutableStateFlow(TransientUiFlags())

    private var timerJob: Job? = null

    val uiState: StateFlow<LaneDeckUiState> = combine(
        destinationFlow,
        repository.settingsFlow,
        repository.decksFlow,
        repository.cssTestsFlow,
        repository.swolfLogsFlow,
        clockFlow,
        entitlementRepository.state,
        transientFlow,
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
        viewModelScope.launch {
            SendOffTimerService.stopEvents.collect {
                pauseClock()
            }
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
        destinationFlow.value = destination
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
        clockFlow.update {
            it.copy(
                activeBlockIndex = index,
                currentRep = 1,
                sendOffSeconds = block.sendOffSeconds,
                remainingSeconds = block.sendOffSeconds,
            )
        }
    }

    fun toggleClockRunning() {
        if (clockFlow.value.isRunning) pauseClock() else startClock()
    }

    fun startClock() {
        if (clockFlow.value.isRunning) return
        val deck = uiState.value.activeDeck
        val block = deck?.blocks?.getOrNull(clockFlow.value.activeBlockIndex)
        val initialSendOff = block?.sendOffSeconds ?: clockFlow.value.sendOffSeconds
        clockFlow.update {
            it.copy(
                isRunning = true,
                sendOffSeconds = initialSendOff,
                remainingSeconds = it.remainingSeconds.coerceIn(1, initialSendOff),
            )
        }
        updateForegroundTimerNotification()
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (clockFlow.value.isRunning) {
                delay(1000L)
                onClockSecondTick()
            }
        }
    }

    fun pauseClock() {
        timerJob?.cancel()
        timerJob = null
        clockFlow.update { it.copy(isRunning = false) }
        SendOffTimerService.stop(getApplication())
    }

    fun resetCurrentCard() {
        pauseClock()
        val deck = uiState.value.activeDeck
        val block = deck?.blocks?.getOrNull(clockFlow.value.activeBlockIndex)
        val sendOff = block?.sendOffSeconds ?: 95
        clockFlow.update {
            it.copy(
                currentRep = 1,
                sendOffSeconds = sendOff,
                remainingSeconds = sendOff,
                isRunning = false,
            )
        }
    }

    fun advanceRepOrCard() {
        val deck = uiState.value.activeDeck
        val blocks = deck?.blocks.orEmpty()
        val current = clockFlow.value
        val block = blocks.getOrNull(current.activeBlockIndex)
        if (block != null) {
            if (current.currentRep < block.reps) {
                clockFlow.update {
                    it.copy(
                        currentRep = it.currentRep + 1,
                        remainingSeconds = block.sendOffSeconds,
                        sendOffSeconds = block.sendOffSeconds,
                        completedRepsTotal = it.completedRepsTotal + 1,
                    )
                }
            } else {
                val nextIdx = (current.activeBlockIndex + 1) % blocks.size
                val nextBlock = blocks[nextIdx]
                clockFlow.update {
                    it.copy(
                        activeBlockIndex = nextIdx,
                        currentRep = 1,
                        remainingSeconds = nextBlock.sendOffSeconds,
                        sendOffSeconds = nextBlock.sendOffSeconds,
                        completedRepsTotal = it.completedRepsTotal + 1,
                    )
                }
            }
            if (clockFlow.value.isRunning) {
                updateForegroundTimerNotification()
            }
        }
    }

    private fun onClockSecondTick() {
        val audioOn = uiState.value.settings.audioCueEnabled
        val nextRemaining = clockFlow.value.remainingSeconds - 1
        if (nextRemaining in 1..3 && audioOn) {
            audioCues.playCountdownTick()
        }
        if (nextRemaining <= 0) {
            if (audioOn) audioCues.playSendOffGo()
            advanceRepOrCard()
        } else {
            clockFlow.update { it.copy(remainingSeconds = nextRemaining) }
            updateForegroundTimerNotification()
        }
    }

    private fun updateForegroundTimerNotification() {
        val state = uiState.value
        val deckTitle = state.activeDeck?.title ?: "LaneDeck Pace Clock"
        val block = state.activeDeck?.blocks?.getOrNull(clockFlow.value.activeBlockIndex)
        val status = if (block != null) {
            val formatted = SwimPhysicsEngine.formatTimeMMSS(clockFlow.value.remainingSeconds)
            val rep = clockFlow.value.currentRep
            val unit = state.settings.selectedCourse.unitLabel
            "Rep $rep/${block.reps} · ${block.distancePerRep}$unit · $formatted"
        } else {
            SwimPhysicsEngine.formatTimeMMSS(clockFlow.value.remainingSeconds)
        }
        SendOffTimerService.startOrUpdate(getApplication(), deckTitle, status)
    }

    fun calculateAndSaveCss(input: CssTestInput): CssResult? {
        val tLong = SwimPhysicsEngine.parseTimeToSeconds(input.longTimeRaw)?.toDouble()
        val tShort = SwimPhysicsEngine.parseTimeToSeconds(input.shortTimeRaw)?.toDouble()
        val result = if (tLong != null && tShort != null) {
            SwimPhysicsEngine.calculateCss(
                longDistanceMeters = input.longDistanceMeters,
                longTimeSeconds = tLong,
                shortDistanceMeters = input.shortDistanceMeters,
                shortTimeSeconds = tShort,
                course = input.course,
            )
        } else {
            null
        }
        if (result != null && tLong != null && tShort != null) {
            viewModelScope.launch {
                repository.recordCssTest(
                    input = input,
                    longTimeSeconds = tLong,
                    shortTimeSeconds = tShort,
                    result = result,
                )
                showMessage("Saved CSS ${result.formattedPace100}/100${input.course.unitLabel}")
            }
        } else {
            val msg = if (tLong == null || tShort == null) {
                "Enter valid times like 6:12 and 2:54."
            } else {
                "Long time must be slower than short time."
            }
            showMessage(msg)
        }
        return result
    }

    fun calculateAndSaveSwolf(
        stroke: SwimStroke,
        course: PoolCourse,
        strokesRaw: String,
        secondsRaw: String,
    ): SwolfResult? {
        val strokes = strokesRaw.trim().toIntOrNull()?.takeIf { it > 0 }
        val seconds = secondsRaw.trim().toIntOrNull()?.takeIf { it > 0 }
        val result = if (strokes != null && seconds != null) {
            SwimPhysicsEngine.calculateSwolf(strokes, seconds, course)
        } else {
            null
        }
        if (result != null && strokes != null && seconds != null) {
            viewModelScope.launch {
                repository.recordSwolfLog(stroke, course, strokes, seconds)
                showMessage("Saved SWOLF ${result.score} (${result.rating.label})")
            }
        } else {
            showMessage("Enter positive strokes and seconds per length.")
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
            val firstSendOff = deck.blocks.firstOrNull()?.sendOffSeconds ?: 95
            clockFlow.value = ClockState(
                activeBlockIndex = 0,
                currentRep = 1,
                remainingSeconds = firstSendOff,
                sendOffSeconds = firstSendOff,
                isRunning = false,
            )
            showMessage("Loaded ${deck.title} onto Poolside Deck.")
        }
    }

    fun addBlockToActiveDeck(input: WorkoutBlockInput) {
        val active = uiState.value.activeDeck ?: return
        val sendOff = SwimPhysicsEngine.computeSendOffSeconds(
            cssPacePer100Seconds = uiState.value.latestCssPace100,
            repDistance = input.distance,
            zone = input.zone,
            extraRestSeconds = input.restSeconds,
        )
        val newBlock = WorkoutBlock(
            id = "blk-${System.currentTimeMillis()}",
            reps = input.reps.coerceIn(1, 50),
            distancePerRep = input.distance.coerceIn(25, 2000),
            stroke = input.stroke,
            zone = input.zone,
            sendOffSeconds = sendOff,
            restSeconds = input.restSeconds.coerceIn(0, 120),
            note = input.note.ifBlank { "${input.zone.label} interval" },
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
            transientFlow.update { it.copy(isScanningWhiteboard = true) }
            val result: WhiteboardScanResult = whiteboardScanner.parseWhiteboard(
                notesText = notesText,
                bitmap = bitmap,
                defaultCourse = uiState.value.settings.selectedCourse,
                cssPacePer100 = uiState.value.latestCssPace100,
            )
            repository.saveDeck(result.deck, setAsActive = true)
            transientFlow.update {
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
        transientFlow.update { it.copy(exportedCsvText = csv, snackbarMessage = "CSV export ready.") }
    }

    fun prepareJsonExport() {
        val active = uiState.value.activeDeck ?: return
        transientFlow.update {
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
                transientFlow.update {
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
        transientFlow.update {
            it.copy(exportedCsvText = null, exportedJsonText = null, exportedPdfFile = null)
        }
    }

    fun launchProPurchase(activity: Activity, plan: ProPlan) {
        entitlementRepository.launchPurchase(activity, plan)
    }

    fun restorePurchases() {
        entitlementRepository.restorePurchases()
    }

    fun signInWithGoogle(activityContext: Context) {
        viewModelScope.launch {
            cloudSyncService.signInWithGoogle(activityContext)
                .onSuccess { user ->
                    transientFlow.update {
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
            transientFlow.update { it.copy(cloudUser = null, snackbarMessage = "Signed out of cloud sync.") }
        }
    }

    fun syncToCloudNow() {
        if (!uiState.value.billing.isPro) {
            showMessage("Unlock LaneDeck Pro to sync decks across phone and tablet.")
            return
        }
        viewModelScope.launch {
            transientFlow.update { it.copy(isSyncingCloud = true) }
            val (decks, css, swolf) = repository.getSnapshotForSync()
            cloudSyncService.backupToCloud(decks, css, swolf)
                .onSuccess {
                    val totalLogs = css.size + swolf.size
                    val msg = "Synced ${decks.size} decks & $totalLogs logs to Firestore."
                    transientFlow.update { it.copy(isSyncingCloud = false, snackbarMessage = msg) }
                }
                .onFailure { err ->
                    transientFlow.update {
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
        transientFlow.update { it.copy(snackbarMessage = null) }
    }

    private fun showMessage(message: String) {
        transientFlow.update { it.copy(snackbarMessage = message) }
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
