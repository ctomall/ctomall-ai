package com.ctomall.waweb.data

import kotlin.math.PI
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/** Pure Kotlin generator for a short Demo-only voice note (16-bit mono PCM WAV, 440 Hz sine, soft envelope). */
internal fun demoVoiceNoteWavBytes(
    durationMs: Int = 1600,
    sampleRate: Int = 8000,
    frequencyHz: Double = 440.0,
): ByteArray {
    val samples = (sampleRate.toLong() * durationMs / 1000L).toInt()
    val dataSize = samples * 2
    val out = ByteArray(44 + dataSize)
    fun ascii(offset: Int, text: String) {
        text.forEachIndexed { i, c -> out[offset + i] = c.code.toByte() }
    }
    fun le16(offset: Int, value: Int) {
        out[offset] = (value and 0xff).toByte()
        out[offset + 1] = ((value shr 8) and 0xff).toByte()
    }
    fun le32(offset: Int, value: Int) {
        out[offset] = (value and 0xff).toByte()
        out[offset + 1] = ((value shr 8) and 0xff).toByte()
        out[offset + 2] = ((value shr 16) and 0xff).toByte()
        out[offset + 3] = ((value shr 24) and 0xff).toByte()
    }
    ascii(0, "RIFF")
    le32(4, 36 + dataSize)
    ascii(8, "WAVE")
    ascii(12, "fmt ")
    le32(16, 16)
    le16(20, 1)
    le16(22, 1)
    le32(24, sampleRate)
    le32(28, sampleRate * 2)
    le16(32, 2)
    le16(34, 16)
    ascii(36, "data")
    le32(40, dataSize)
    val fade = (sampleRate * 40 / 1000).coerceAtLeast(1)
    for (i in 0 until samples) {
        val envelope = min(i, samples - 1 - i).toDouble() / fade
        val gain = 0.35 * envelope.coerceIn(0.0, 1.0)
        val value = (sin(2.0 * PI * frequencyHz * i / sampleRate) * gain * 32767.0).roundToInt()
        le16(44 + i * 2, value)
    }
    return out
}
