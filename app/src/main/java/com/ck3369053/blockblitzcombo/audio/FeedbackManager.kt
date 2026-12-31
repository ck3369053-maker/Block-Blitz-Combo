package com.ck3369053.blockblitzcombo.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Lightweight synthesized arcade SFX and safe haptic feedback with zero external audio files.
 */
class FeedbackManager(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var vibrationEnabled: Boolean = true

    private val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        manager?.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    fun onPickup() {
        if (soundEnabled) playTone(380.0, 520.0, 45, 0.16)
        vibrate(14L, 55)
    }

    fun onPlace() {
        if (soundEnabled) playTone(240.0, 180.0, 70, 0.24)
        vibrate(22L, 90)
    }

    fun onInvalid() {
        if (soundEnabled) playTone(180.0, 115.0, 95, 0.18)
        vibrate(30L, 65)
    }

    fun onLineClear(linesCleared: Int) {
        if (soundEnabled) {
            scope.launch {
                val base = 523.25
                val notes = when {
                    linesCleared >= 3 -> listOf(base, base * 1.25, base * 1.5, base * 2.0)
                    linesCleared == 2 -> listOf(base, base * 1.25, base * 1.5)
                    else -> listOf(base, base * 1.25)
                }
                notes.forEachIndexed { idx, freq ->
                    playToneSync(freq, freq * 1.06, if (idx == notes.lastIndex) 130 else 75, 0.22)
                }
            }
        }
        vibrate(if (linesCleared >= 2) 55L else 38L, if (linesCleared >= 2) 190 else 135)
    }

    fun onBomb() {
        if (soundEnabled) playTone(160.0, 52.0, 220, 0.30)
        vibrate(95L, 240)
    }

    fun onRainbow() {
        if (soundEnabled) {
            scope.launch {
                listOf(523.25, 659.25, 783.99, 1046.5, 1318.5).forEach { freq ->
                    playToneSync(freq, freq * 1.05, 60, 0.20)
                }
            }
        }
        vibrate(55L, 180)
    }

    fun onMystery() {
        if (soundEnabled) {
            scope.launch {
                listOf(587.33, 880.0, 1174.66).forEach { freq ->
                    playToneSync(freq, freq * 1.08, 75, 0.22)
                }
            }
        }
        vibrate(60L, 175)
    }

    fun onCelebration() {
        if (soundEnabled) {
            scope.launch {
                listOf(523.25, 659.25, 783.99, 1046.5, 1318.5).forEach { freq ->
                    playToneSync(freq, freq * 1.02, 100, 0.24)
                }
            }
        }
        vibrate(110L, 210)
    }

    fun onGameOver() {
        if (soundEnabled) {
            scope.launch {
                listOf(349.23, 293.66, 220.0).forEach { freq ->
                    playToneSync(freq, freq * 0.94, 120, 0.18)
                }
            }
        }
        vibrate(70L, 130)
    }

    fun onShuffle() {
        if (soundEnabled) {
            scope.launch {
                listOf(440.0, 554.37, 659.25).forEach { freq ->
                    playToneSync(freq, freq * 1.15, 55, 0.18)
                }
            }
        }
        vibrate(32L, 110)
    }

    private fun playTone(freqStart: Double, freqEnd: Double, durationMs: Int, volume: Double) {
        scope.launch { playToneSync(freqStart, freqEnd, durationMs, volume) }
    }

    private fun playToneSync(freqStart: Double, freqEnd: Double, durationMs: Int, volume: Double) {
        try {
            val sampleRate = 22050
            val count = (sampleRate * durationMs / 1000).coerceAtLeast(1)
            val samples = ShortArray(count)
            var phase = 0.0
            for (i in 0 until count) {
                val t = i.toDouble() / count
                val freq = freqStart + (freqEnd - freqStart) * t
                phase += 2.0 * PI * freq / sampleRate
                val env = exp(-t * 3.8) * (1.0 - if (t < 0.05) (0.05 - t) / 0.05 else 0.0)
                val value = (sin(phase) * env * volume * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                samples[i] = value.toShort()
            }
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 18L)
            track.release()
        } catch (_: Throwable) {
            // AudioTrack may fail in headless environments; fail silently.
        }
    }

    private fun vibrate(durationMs: Long, amplitude: Int) {
        if (!vibrationEnabled) return
        try {
            val vib = vibrator ?: return
            if (!vib.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(
                    VibrationEffect.createOneShot(durationMs, amplitude.coerceIn(1, 255))
                )
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(durationMs)
            }
        } catch (_: Throwable) {
            // Ignore hardware vibration restrictions.
        }
    }
}
