package com.northfield.lanedeck.service

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.ToneGenerator

class PoolsideAudioCues(context: Context) {
    private val audioManager = context.applicationContext
        .getSystemService(Context.AUDIO_SERVICE) as? AudioManager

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
        runCatching {
            if (focusRequest != null) {
                manager?.requestAudioFocus(focusRequest)
            }
            val generator = ToneGenerator(AudioManager.STREAM_MUSIC, 85)
            generator.startTone(tone, durationMs)
            generator.release()
        }
        if (focusRequest != null) {
            runCatching { manager?.abandonAudioFocusRequest(focusRequest) }
        }
    }
}
