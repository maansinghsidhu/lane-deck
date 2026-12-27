package com.northfield.lanedeck

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.northfield.lanedeck.ui.DeckDestination
import com.northfield.lanedeck.ui.LaneDeckApp
import com.northfield.lanedeck.ui.LaneDeckViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LaneDeckViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            handleLaunchIntent(intent)
        }
        setContent {
            LaneDeckApp(viewModel = viewModel)
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.onResume()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleLaunchIntent(intent)
    }

    private fun handleLaunchIntent(launchIntent: Intent?) {
        if (launchIntent == null) return
        when (launchIntent.getStringExtra(EXTRA_DESTINATION)) {
            "css" -> viewModel.navigateTo(DeckDestination.CSS_SWOLF)
            "builder" -> viewModel.navigateTo(DeckDestination.BUILDER)
            "pro" -> viewModel.navigateTo(DeckDestination.PRO_SYNC)
        }
        if (launchIntent.getBooleanExtra(EXTRA_START_CLOCK, false)) {
            viewModel.navigateTo(DeckDestination.DECK)
            viewModel.startClock()
        }
    }

    companion object {
        const val EXTRA_START_CLOCK = "extra_start_clock"
        const val EXTRA_DESTINATION = "extra_destination"
    }
}
