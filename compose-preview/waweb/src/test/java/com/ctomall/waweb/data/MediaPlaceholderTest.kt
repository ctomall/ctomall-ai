package com.ctomall.waweb.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MediaPlaceholderTest {
    @Test
    fun imageAndVideoBecomePlaceholderText() {
        assertEquals("📷 图片", mediaPlaceholderFor("IMAGE"))
        assertEquals("📷 图片 · holiday.jpg", mediaPlaceholderFor("image", "holiday.jpg"))
        assertEquals("🎥 视频 · clip.mp4", mediaPlaceholderFor("VIDEO", "clip.mp4"))
    }

    @Test
    fun voiceAndAudioIncludeDuration() {
        assertEquals("🎤 语音 · 12s", mediaPlaceholderFor("PTT", "", 12))
        assertEquals("🎤 语音", mediaPlaceholderFor("AUDIO"))
    }

    @Test
    fun stickerAndDocumentPlaceholders() {
        assertEquals("📌 贴纸", mediaPlaceholderFor("STICKER"))
        assertEquals("📄 文件 · quote.pdf", mediaPlaceholderFor("DOCUMENT", "quote.pdf"))
        assertEquals("📄 文件", mediaPlaceholderFor("DOCUMENT"))
    }

    @Test
    fun protocolAndEmptyTextStillSkip() {
        assertNull(mediaPlaceholderFor("UNKNOWN"))
        assertNull(mediaPlaceholderFor("TEXT"))
        assertNull(mediaPlaceholderFor(""))
    }

    @Test
    fun mediaRulesDistinguishDownloadableAndImageTypes() {
        assertTrue(isMediaMessageType("IMAGE"))
        assertTrue(isMediaMessageType("ptt"))
        assertTrue(isMediaMessageType("DOCUMENT"))
        assertFalse(isMediaMessageType("TEXT"))
        assertFalse(isMediaMessageType("UNKNOWN"))
        assertTrue(isImageMediaType("IMAGE"))
        assertTrue(isImageMediaType("sticker"))
        assertFalse(isImageMediaType("PTT"))
        assertTrue(isAudioMediaType("PTT"))
        assertTrue(isAudioMediaType("audio"))
        assertFalse(isAudioMediaType("IMAGE"))
    }
}
