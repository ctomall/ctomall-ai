package com.ctomall.waweb.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.ByteBuffer
import java.nio.ByteOrder

class DemoVoiceNoteTest {
    @Test
    fun wavHeaderAndPcmSizeAreValid() {
        val bytes = demoVoiceNoteWavBytes(durationMs = 100, sampleRate = 8000)
        assertEquals("RIFF", String(bytes, 0, 4, Charsets.US_ASCII))
        assertEquals("WAVE", String(bytes, 8, 4, Charsets.US_ASCII))
        val dataSize = ByteBuffer.wrap(bytes, 40, 4).order(ByteOrder.LITTLE_ENDIAN).int
        assertEquals(800 * 2, dataSize)
        assertEquals(44 + dataSize, bytes.size)
        assertTrue(bytes.drop(44).any { it.toInt() != 0 })
    }
}
