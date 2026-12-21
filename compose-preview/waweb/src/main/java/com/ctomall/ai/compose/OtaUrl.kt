package com.ctomall.ai.compose

/**
 * GitHub `releases/latest/download/update.json` is briefly CDN-cached after
 * publishing a new release. Add a per-check nonce so the manifest request
 * bypasses that stale entry and immediately sees the new release.
 */
internal fun withManifestCacheBust(manifestUrl: String, nonce: Long): String {
    val hashIndex = manifestUrl.indexOf('#')
    val base = if (hashIndex >= 0) manifestUrl.substring(0, hashIndex) else manifestUrl
    val fragment = if (hashIndex >= 0) manifestUrl.substring(hashIndex) else ""
    val separator = if (base.contains('?')) "&" else "?"
    return "$base${separator}cb=$nonce$fragment"
}
