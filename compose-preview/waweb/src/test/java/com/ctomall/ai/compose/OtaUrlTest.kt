package com.ctomall.ai.compose

import org.junit.Assert.assertEquals
import org.junit.Test

class OtaUrlTest {
    @Test
    fun addsCacheBustQueryToPlainManifestUrl() {
        assertEquals(
            "https://github.com/ctomall/ctomall-ai/releases/latest/download/update.json?cb=42",
            withManifestCacheBust(
                "https://github.com/ctomall/ctomall-ai/releases/latest/download/update.json",
                42L,
            ),
        )
    }

    @Test
    fun appendsWithAmpersandWhenQueryAlreadyExists() {
        assertEquals(
            "https://example.test/update.json?channel=latest&cb=99",
            withManifestCacheBust("https://example.test/update.json?channel=latest", 99L),
        )
    }

    @Test
    fun keepsFragmentAfterCacheBustQuery() {
        assertEquals(
            "https://example.test/update.json?cb=7#top",
            withManifestCacheBust("https://example.test/update.json#top", 7L),
        )
    }
}
