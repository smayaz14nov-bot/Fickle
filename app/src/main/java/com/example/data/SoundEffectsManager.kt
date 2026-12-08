package com.example.data

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEffectsManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    @Volatile
    var enabled: Boolean = true

    fun playCorrect() {
        if (!enabled) return
        scope.launch {
            playNotes(listOf(523.25 to 90, 659.25 to 110, 783.99 to 150))
        }
    }

    fun playIncorrect() {
        if (!enabled) return
        scope.launch {
            playNotes(listOf(280.0 to 110, 210.0 to 160))
        }
    }

    fun playTick() {
        if (!enabled) return
        scope.launch {
            playNotes(listOf(880.0 to 35))
        }
    }

    fun playVictory() {
        if (!enabled) return
        scope.launch {
            playNotes(listOf(523.25 to 90, 659.25 to 90, 783.99 to 90, 1046.50 to 240))
        }
    }

    private fun playNotes(notes: List<Pair<Double, Int>>) {
        try {
            val sampleRate = 22050
            val samplesPerSegment = notes.map { (freq, ms) ->
                val count = (sampleRate * ms) / 1000
                val buffer = ShortArray(count)
                for (i in 0 until count) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-5.5 * (i.toDouble() / count))
                    val wave = sin(2.0 * PI * freq * t)
                    buffer[i] = (wave * env * 0.25 * Short.MAX_VALUE).toInt().toShort()
                }
                buffer
            }
            val totalSamples = samplesPerSegment.sumOf { it.size }
            val combined = ShortArray(totalSamples)
            var offset = 0
            for (seg in samplesPerSegment) {
                seg.copyInto(combined, offset)
                offset += seg.size
            }

            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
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
                .setBufferSizeInBytes(maxOf(minBuf, combined.size * 2))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(combined, 0, combined.size)
            track.play()
            val totalMs = notes.sumOf { it.second }.toLong() + 60L
            Thread.sleep(totalMs)
            track.stop()
            track.release()
        } catch (_: Exception) {
            // AudioTrack may fail in headless test environments; ignore safely
        }
    }
}
