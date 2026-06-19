package com.example.ui.audio

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.sin

object MelodySynth {
    private var activeTrack: AudioTrack? = null

    suspend fun playNotes(frequencies: List<Float>) = withContext(Dispatchers.Default) {
        stop()
        if (frequencies.isEmpty()) return@withContext
        val sampleRate = 22050
        val durationPerNote = 0.35f // seconds
        val numSamplesPerNote = (sampleRate * durationPerNote).toInt()
        val totalSamples = numSamplesPerNote * frequencies.size
        val generatedSines = FloatArray(totalSamples)

        for (i in frequencies.indices) {
            val freq = frequencies[i]
            val offset = i * numSamplesPerNote
            for (j in 0 until numSamplesPerNote) {
                // Envelope decay to sound like physical strings or electric piano!
                val fraction = j.toFloat() / numSamplesPerNote
                val envelope = (1.0f - fraction) * (1.0f - fraction)
                val t = j.toDouble() / sampleRate
                generatedSines[offset + j] = (sin(2.0 * Math.PI * freq * t) * 0.4f * envelope).toFloat()
            }
        }

        // Convert floats to short PCM data
        val shortBuffer = ShortArray(totalSamples)
        for (i in generatedSines.indices) {
            shortBuffer[i] = (generatedSines[i] * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }

        try {
            val track = AudioTrack(
                AudioManager.STREAM_MUSIC,
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                shortBuffer.size * 2,
                AudioTrack.MODE_STATIC
            )
            track.write(shortBuffer, 0, shortBuffer.size)
            activeTrack = track
            track.play()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun stop() {
        try {
            activeTrack?.apply {
                if (playState == AudioTrack.PLAYSTATE_PLAYING) {
                    stop()
                }
                release()
            }
            activeTrack = null
        } catch (_: Exception) {}
    }
}
