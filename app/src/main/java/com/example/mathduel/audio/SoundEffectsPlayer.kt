package com.example.mathduel.audio

import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object SoundEffectsPlayer {
    private var toneGenerator: ToneGenerator? = null
    var enabled: Boolean = true

    init {
        try {
            // Initialize with normal volume (85%)
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 85)
        } catch (e: Exception) {
            toneGenerator = null
        }
    }

    private val scope = CoroutineScope(Dispatchers.Default)

    fun playCorrect() {
        if (!enabled) return
        scope.launch {
            try {
                // High-pitched success indicator
                toneGenerator?.startTone(ToneGenerator.TONE_CDMA_PIP, 120)
            } catch (e: Exception) {
                // Ignore fails on emulators/unsupported systems
            }
        }
    }

    fun playWrong() {
        if (!enabled) return
        scope.launch {
            try {
                // Lower error buzzer tone
                toneGenerator?.startTone(ToneGenerator.TONE_SUP_ERROR, 200)
            } catch (e: Exception) {
                // Safe ignore
            }
        }
    }

    fun playTick() {
        if (!enabled) return
        scope.launch {
            try {
                // Short click tick
                toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 50)
            } catch (e: Exception) {
                // Safe ignore
            }
        }
    }

    fun playWin() {
        if (!enabled) return
        scope.launch {
            try {
                // Victory fanfares
                toneGenerator?.startTone(ToneGenerator.TONE_CDMA_HIGH_L, 120)
                Thread.sleep(180)
                toneGenerator?.startTone(ToneGenerator.TONE_CDMA_HIGH_L, 300)
            } catch (e: Exception) {
                // Safe ignore
            }
        }
    }

    fun release() {
        try {
            toneGenerator?.release()
        } catch (e: Exception) {
            // Safe ignore
        }
    }
}
