package com.northfield.lanedeck

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.northfield.lanedeck.ai.WhiteboardScannerService
import com.northfield.lanedeck.billing.AppTier
import com.northfield.lanedeck.billing.PlayBillingEntitlementRepository
import com.northfield.lanedeck.data.local.LaneDeckPreferences
import com.northfield.lanedeck.domain.PoolCourse
import com.northfield.lanedeck.domain.SwimStroke
import com.northfield.lanedeck.sync.CloudSyncService
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WhiteboardAndBillingTest {

    @Test
    fun `whiteboard scanner parses fenced json and heuristic coach text`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val scanner = WhiteboardScannerService(app)

        val jsonDeck = scanner.parseJsonPayloadToDeck(
            rawResponse = """
                ```json
                {"title":"Squad Threshold","course":"LC_50M","blocks":[{"reps":6,"distance":100,"stroke":"BACKSTROKE","zone":"CSS_THRESHOLD","sendOffSeconds":110,"note":"Long strokes"}]}
                ```
            """.trimIndent(),
            fallbackCourse = PoolCourse.SC_25M,
            cssPacePer100 = 90,
        )
        assertNotNull(jsonDeck)
        assertEquals("Squad Threshold", jsonDeck!!.title)
        assertEquals(PoolCourse.LC_50M, jsonDeck.course)
        assertEquals(SwimStroke.BACKSTROKE, jsonDeck.blocks.first().stroke)

        val heuristicDeck = scanner.parseTextHeuristically(
            rawText = "4x100 Free Aerobic @ 1:40\n8x50 Fly Sprint @ 1:05",
            defaultCourse = PoolCourse.SC_25M,
            cssPacePer100 = 92,
        )
        assertEquals(2, heuristicDeck.blocks.size)
        assertEquals(100, heuristicDeck.blocks[0].sendOffSeconds)
        assertEquals(SwimStroke.BUTTERFLY, heuristicDeck.blocks[1].stroke)
    }

    @Test
    fun `billing repository starts free and supports debug pro preview safely`() = runTest {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val prefs = LaneDeckPreferences(app)
        val repo = PlayBillingEntitlementRepository(app, prefs)
        repo.initialize()
        assertEquals(AppTier.FREE, repo.state.value.tier)

        repo.restorePurchases()
        repo.setDebugProPreview(true)
        // Allow coroutine in Main.immediate to complete
        assertTrue(repo.state.value.isPro)
        repo.setDebugProPreview(false)
        assertFalse(repo.state.value.isPro)
    }

    @Test
    fun `cloud sync service degrades gracefully when firebase is not configured`() = runTest {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val sync = CloudSyncService(app, LaneDeckPreferences(app))
        val signIn = sync.signInWithGoogle(app)
        val backup = sync.backupToCloud(emptyList(), emptyList(), emptyList())
        assertTrue(signIn.isFailure)
        assertTrue(backup.isFailure)
    }
}
