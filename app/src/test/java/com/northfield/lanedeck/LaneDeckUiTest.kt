package com.northfield.lanedeck

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ApplicationProvider
import com.northfield.lanedeck.data.local.LaneDeckPreferences
import com.northfield.lanedeck.ui.LaneDeckApp
import com.northfield.lanedeck.ui.LaneDeckViewModel
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LaneDeckUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun resetPrefsBefore() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        runBlocking { LaneDeckPreferences(app).setDebugProPreview(false) }
    }

    @After
    fun resetPrefsAfter() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        runBlocking { LaneDeckPreferences(app).setDebugProPreview(false) }
    }

    @Test
    fun androidViewModelFactoryInstantiatesViewModel() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val factory = ViewModelProvider.AndroidViewModelFactory.getInstance(app)
        val viewModel = factory.create(LaneDeckViewModel::class.java)
        composeRule.setContent {
            LaneDeckApp(viewModel = viewModel)
        }
        composeRule.onNodeWithTag("pace_clock_canvas").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun endToEndDeckCssSwolfAndProPreviewFlow() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = LaneDeckViewModel(app)
        composeRule.setContent {
            LaneDeckApp(viewModel = viewModel)
        }

        composeRule.onNodeWithTag("pace_clock_canvas").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_start_pause_clock").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_next_rep").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_reset_clock").performScrollTo().performClick()

        // Navigate to CSS & SWOLF
        composeRule.onNodeWithTag("nav_css_swolf").performScrollTo().performClick()
        composeRule.onNodeWithTag("input_t400").performScrollTo().performTextReplacement("6:00")
        composeRule.onNodeWithTag("input_t200").performScrollTo().performTextReplacement("2:50")
        composeRule.onNodeWithTag("btn_calculate_css").performScrollTo().performClick()
        composeRule.onNodeWithTag("txt_css_result").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("txt_css_result").assertTextContains("1:35", substring = true)

        composeRule.onNodeWithTag("input_swolf_strokes").performScrollTo().performTextReplacement("15")
        composeRule.onNodeWithTag("input_swolf_seconds").performScrollTo().performTextReplacement("20")
        composeRule.onNodeWithTag("card_pro_matrix").performScrollTo()
        composeRule.onNodeWithTag("btn_calculate_swolf").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 3000L) {
            composeRule.onAllNodesWithTag("txt_swolf_result").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("txt_swolf_result").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("txt_swolf_result").assertTextContains("SWOLF 35", substring = true)

        // Enable Debug Pro Preview and verify Whiteboard AI import & CSV export
        composeRule.onNodeWithTag("nav_pro").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_google_signin").performScrollTo()
        composeRule.onNodeWithTag("switch_debug_pro_preview").performScrollTo().performClick()
        composeRule.onNodeWithTag("txt_pro_header").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("txt_pro_header").assertTextContains("LaneDeck Pro Active")

        composeRule.onNodeWithTag("nav_builder").performScrollTo().performClick()
        composeRule.onNodeWithTag("btn_preset_css_threshold").performScrollTo()
        composeRule.onNodeWithTag("btn_scan_whiteboard").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5000L) {
            composeRule.onAllNodesWithTag("txt_whiteboard_source").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("txt_whiteboard_source").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("btn_export_pdf").performScrollTo()
        composeRule.onNodeWithTag("btn_export_csv").performScrollTo().performClick()
        composeRule.onNodeWithText("Export Ready").assertIsDisplayed()
    }
}
