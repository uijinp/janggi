package com.janggi.game.sound

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

internal object WaveSynth {
    fun pluck(sampleRate: Int, frequency: Double, durationMs: Int, volume: Float): ShortArray {
        val numSamples = (sampleRate * durationMs / 1000.0).toInt()
        return ShortArray(numSamples) { i ->
            val t = i.toDouble() / sampleRate
            val envelope = exp(-t * 8.0).toFloat()
            val base = sin(2.0 * PI * frequency * t)
            val oct = sin(2.0 * PI * frequency * 2 * t) * 0.3
            val fifth = sin(2.0 * PI * frequency * 1.5 * t) * 0.15
            val sample = (base + oct + fifth) / 1.45
            ((sample * volume * envelope * Short.MAX_VALUE).toInt())
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
    }

    fun woodHit(sampleRate: Int, frequency: Double, durationMs: Int, volume: Float): ShortArray {
        val numSamples = (sampleRate * durationMs / 1000.0).toInt()
        return ShortArray(numSamples) { i ->
            val t = i.toDouble() / sampleRate
            val envelope = exp(-t * 12.0).toFloat()
            val base = sin(2.0 * PI * frequency * t)
            val sub = sin(2.0 * PI * frequency * 0.5 * t) * 0.5
            val harm = sin(2.0 * PI * frequency * 2.7 * t) * 0.2
            val click = sin(2.0 * PI * frequency * 5.3 * t) * 0.1 * exp(-t * 40.0)
            val sample = (base + sub + harm + click) / 1.8
            ((sample * volume * envelope * Short.MAX_VALUE).toInt())
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
    }

    fun bell(sampleRate: Int, frequency: Double, durationMs: Int, volume: Float): ShortArray {
        val numSamples = (sampleRate * durationMs / 1000.0).toInt()
        return ShortArray(numSamples) { i ->
            val t = i.toDouble() / sampleRate
            val envelope = exp(-t * 2.0).toFloat()
            val f1 = sin(2.0 * PI * frequency * t)
            val f2 = sin(2.0 * PI * frequency * 2.0 * t) * 0.6
            val f3 = sin(2.0 * PI * frequency * 3.0 * t) * 0.4
            val f4 = sin(2.0 * PI * frequency * 4.2 * t) * 0.25
            val f5 = sin(2.0 * PI * frequency * 5.4 * t) * 0.15
            val sample = (f1 + f2 + f3 + f4 + f5) / 2.4
            ((sample * volume * envelope * Short.MAX_VALUE).toInt())
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
    }

    fun bgmNote(sampleRate: Int, frequency: Double, durationMs: Int, volume: Float): ShortArray {
        val numSamples = (sampleRate * durationMs / 1000.0).toInt()
        return ShortArray(numSamples) { i ->
            val t = i.toDouble() / sampleRate
            val attack = (numSamples * 0.05).toInt().coerceAtLeast(1)
            val release = (numSamples * 0.15).toInt().coerceAtLeast(1)
            val envelope = when {
                i < attack -> i.toFloat() / attack
                i > numSamples - release -> (numSamples - i).toFloat() / release
                else -> 1f
            } * exp(-t * 1.2).toFloat()
            val base = sin(2.0 * PI * frequency * t)
            val oct = sin(2.0 * PI * frequency * 2 * t) * 0.25
            val fifth = sin(2.0 * PI * frequency * 1.5 * t) * 0.12
            val vib = sin(2.0 * PI * 5.0 * t) * 0.005
            val sample = (base + oct + fifth) / 1.37 * (1 + vib)
            ((sample * volume * envelope * Short.MAX_VALUE).toInt())
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
    }

    fun createTrack(sampleRate: Int, numSamples: Int): AudioTrack? {
        return try {
            val bufSize = (numSamples * 2).coerceAtLeast(
                AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
            )
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .build()
                )
                .setBufferSizeInBytes(bufSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
        } catch (_: Exception) {
            null
        }
    }
}
