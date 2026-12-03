package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.ToneGenerator
import android.media.AudioManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEffects {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null

    fun playKeyTap(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            playToneSafe(ToneGenerator.TONE_PROP_BEEP, 28)
        }
    }

    fun playRowSolved(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            playSoftChime(doubleArrayOf(523.25, 659.25, 783.99), 110)
        }
    }

    fun playBonusReveal(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            playSoftChime(doubleArrayOf(880.0, 1046.5), 85)
        }
    }

    fun playError(enabled: Boolean) {
        if (!enabled) return
        scope.launch {
            playToneSafe(ToneGenerator.TONE_PROP_NACK, 130)
        }
    }

    fun updateMusic(enabled: Boolean) {
        if (!enabled) {
            musicJob?.cancel()
            musicJob = null
            return
        }
        if (musicJob?.isActive == true) return
        musicJob = scope.launch {
            // Subtle mugham-inspired Bayati-Shiraz pentatonic ambient shimmer
            val notes = doubleArrayOf(293.66, 329.63, 392.00, 440.00, 392.00, 349.23)
            var index = 0
            while (isActive) {
                playAmbientNote(notes[index % notes.size], 900)
                index++
                delay(2400L)
            }
        }
    }

    fun release() {
        musicJob?.cancel()
    }

    private fun playToneSafe(toneType: Int, durationMs: Int) {
        try {
            val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 35)
            tg.startTone(toneType, durationMs)
            Thread.sleep(durationMs.toLong() + 20L)
            tg.release()
        } catch (_: Throwable) {
        }
    }

    private fun playSoftChime(freqs: DoubleArray, noteMs: Int) {
        try {
            val sampleRate = 22050
            val samplesPerNote = (sampleRate * noteMs) / 1000
            val totalSamples = samplesPerNote * freqs.size
            val pcm = ShortArray(totalSamples)
            var offset = 0
            for (freq in freqs) {
                for (i in 0 until samplesPerNote) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-4.5 * t)
                    val sample = sin(2.0 * PI * freq * t) * env * 0.28
                    pcm[offset++] = (sample * Short.MAX_VALUE).toInt().toShort()
                }
            }
            writePcm(pcm, sampleRate)
        } catch (_: Throwable) {
        }
    }

    private fun playAmbientNote(freq: Double, durationMs: Int) {
        try {
            val sampleRate = 22050
            val count = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val fadeIn = (i.toDouble() / (sampleRate * 0.15)).coerceAtMost(1.0)
                val fadeOut = exp(-2.2 * t)
                val wave = sin(2.0 * PI * freq * t) * 0.08 * fadeIn * fadeOut
                pcm[i] = (wave * Short.MAX_VALUE).toInt().toShort()
            }
            writePcm(pcm, sampleRate)
        } catch (_: Throwable) {
        }
    }

    private fun writePcm(pcm: ShortArray, sampleRate: Int) {
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(pcm.size * 2)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(pcm, 0, pcm.size)
        track.play()
        Thread.sleep((pcm.size * 1000L / sampleRate) + 40L)
        track.stop()
        track.release()
    }
}
