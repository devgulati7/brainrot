package com.antibrainrot.app.domain.model

/**
 * Defines the strict, exact HTTPS origins authorized to communicate with
 * the native application via WebMessageListener.
 *
 * Security Requirements:
 * 1. Strict HTTPS scheme only (no unencrypted HTTP).
 * 2. Exact platform hosts only (no wildcards, no path components).
 * 3. Third-party trackers, external auth providers, and ad domains are excluded.
 */
object PlatformOrigins {

    fun getOriginsForPlatform(platformId: PlatformId): Set<String> {
        return when (platformId) {
            PlatformId.INSTAGRAM -> setOf(
                "https://www.instagram.com",
                "https://instagram.com"
            )
            PlatformId.YOUTUBE -> setOf(
                "https://m.youtube.com",
                "https://www.youtube.com",
                "https://youtube.com"
            )
            PlatformId.FACEBOOK -> setOf(
                "https://m.facebook.com",
                "https://www.facebook.com",
                "https://facebook.com"
            )
            PlatformId.SNAPCHAT -> setOf(
                "https://web.snapchat.com",
                "https://www.snapchat.com",
                "https://snapchat.com"
            )
            PlatformId.TIKTOK -> setOf(
                "https://www.tiktok.com",
                "https://m.tiktok.com",
                "https://tiktok.com"
            )
        }
    }
}
