package com.example.game

import android.media.AudioManager
import android.media.ToneGenerator

class SoundEffects {
    private var toneGenerator: ToneGenerator? = null

    private fun getToneGenerator(): ToneGenerator? {
        if (toneGenerator == null) {
            toneGenerator = try {
                ToneGenerator(AudioManager.STREAM_MUSIC, 45)
            } catch (_: Throwable) {
                null
            }
        }
        return toneGenerator
    }

    fun playDiceTick() {
        try {
            getToneGenerator()?.startTone(ToneGenerator.TONE_PROP_BEEP, 35)
        } catch (_: Throwable) {
        }
    }

    fun playHop() {
        try {
            getToneGenerator()?.startTone(ToneGenerator.TONE_PROP_ACK, 40)
        } catch (_: Throwable) {
        }
    }

    fun playCapture() {
        try {
            getToneGenerator()?.startTone(ToneGenerator.TONE_PROP_NACK, 150)
        } catch (_: Throwable) {
        }
    }

    fun playHomeOrBonus() {
        try {
            getToneGenerator()?.startTone(ToneGenerator.TONE_PROP_BEEP2, 140)
        } catch (_: Throwable) {
        }
    }

    fun playWin() {
        try {
            getToneGenerator()?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 300)
        } catch (_: Throwable) {
        }
    }

    fun release() {
        try {
            toneGenerator?.release()
        } catch (_: Throwable) {
        } finally {
            toneGenerator = null
        }
    }
}
