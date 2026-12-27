package com.northfield.lanedeck.service

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper

class PoolsideAudioCues(context: Context) {
    private val audioManager = context.applicationContext
        .getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val mainHandler = Handler(Looper.getMainLooper())

    fun playCountdownTick() {
        playToneWithDucking(tone = ToneGenerator.TONE_PROP_BEEP, durationMs = 120)
    }

    fun playSendOffGo() {
        playToneWithDucking(tone = ToneGenerator.TONE_PROP_BEEP2, durationMs = 280)
    }

    private fun playToneWithDucking(tone: Int, durationMs: Int) {
        val manager = audioManager
        val focusRequest = if (manager != null) {
            AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .build()
        } else {
            null
        }
        val generator = runCatching {
            if (focusRequest != null) {
                manager?.requestAudioFocus(focusRequest)
            }
            ToneGenerator(AudioManager.STREAM_MUSIC, 85).also {
                it.startTone(tone, durationMs)
            }
        }.getOrNull()

        mainHandler.postDelayed(
            {
                runCatching { generator?.release() }
                if (focusRequest != null) {
                    runCatching { manager?.abandonAudioFocusRequest(focusRequest) }
                }
            },
            durationMs.toLong() + 80L,
        )
    }
}
