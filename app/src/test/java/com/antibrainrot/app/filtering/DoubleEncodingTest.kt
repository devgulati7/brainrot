package com.antibrainrot.app.filtering

import com.antibrainrot.app.domain.model.PlatformId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class DoubleEncodingTest {

    private lateinit var filterEngine: FilterEngine

    @Before
    fun setup() {
        filterEngine = FilterEngine()
    }

    @Test
    fun testYouTubeDoubleAndTriplePercentEncoding() {
        // %73 is 's'
        // %2573 is '%73' which decodes to 's'
        val doubleEncoded = "https://m.youtube.com/%2573horts/video123"
        val result1 = filterEngine.evaluateNavigation(PlatformId.YOUTUBE, doubleEncoded, filteringEnabled = true)
        assertTrue("Double-encoded shorts route must be blocked", result1 is FilterResult.BlockedRoute)

        // Triple-encoded
        val tripleEncoded = "https://m.youtube.com/%252573horts/video123"
        val result2 = filterEngine.evaluateNavigation(PlatformId.YOUTUBE, tripleEncoded, filteringEnabled = true)
        assertTrue("Triple-encoded shorts route must be blocked", result2 is FilterResult.BlockedRoute)
    }

    @Test
    fun testMixedCaseAndEncodedSeparators() {
        val mixedCase = "https://m.youtube.com/ShOrTs/abc123"
        val result = filterEngine.evaluateNavigation(PlatformId.YOUTUBE, mixedCase, filteringEnabled = true)
        assertTrue("Mixed-case shorts route must be blocked", result is FilterResult.BlockedRoute)
    }

    @Test
    fun testInstagramDoubleEncoding() {
        // %72 is 'r' -> %2572eels -> %72eels -> reels
        val doubleEncodedReels = "https://www.instagram.com/%2572eels/trending"
        val result = filterEngine.evaluateNavigation(PlatformId.INSTAGRAM, doubleEncodedReels, filteringEnabled = true)
        assertTrue("Double-encoded reels route must be blocked", result is FilterResult.BlockedRoute)
    }

    @Test
    fun testTikTokFeedBlockedAndUserProfileAllowed() {
        // TikTok For You feed
        val fyp = "https://www.tiktok.com/foryou"
        val resultFyp = filterEngine.evaluateNavigation(PlatformId.TIKTOK, fyp, filteringEnabled = true)
        assertTrue("TikTok For You feed must be blocked", resultFyp is FilterResult.BlockedRoute)

        // Double encoded For You
        // %66 is 'f' -> %2566oryou
        val doubleEncodedFyp = "https://www.tiktok.com/%2566oryou"
        val resultDouble = filterEngine.evaluateNavigation(PlatformId.TIKTOK, doubleEncodedFyp, filteringEnabled = true)
        assertTrue("Double-encoded TikTok route must be blocked", resultDouble is FilterResult.BlockedRoute)

        // Normal profile search
        val profile = "https://www.tiktok.com/@sciencedaily"
        val resultProfile = filterEngine.evaluateNavigation(PlatformId.TIKTOK, profile, filteringEnabled = true)
        assertEquals(FilterResult.Allowed, resultProfile)
    }

    @Test
    fun testNormalContentRemainsAllowed() {
        val ytWatch = "https://m.youtube.com/watch?v=dQw4w9WgXcQ"
        assertEquals(FilterResult.Allowed, filterEngine.evaluateNavigation(PlatformId.YOUTUBE, ytWatch, true))

        val ytChannel = "https://m.youtube.com/@mkbhd"
        assertEquals(FilterResult.Allowed, filterEngine.evaluateNavigation(PlatformId.YOUTUBE, ytChannel, true))

        val igPost = "https://www.instagram.com/p/C0xyz123/"
        assertEquals(FilterResult.Allowed, filterEngine.evaluateNavigation(PlatformId.INSTAGRAM, igPost, true))

        val fbFeed = "https://m.facebook.com/home.php"
        assertEquals(FilterResult.Allowed, filterEngine.evaluateNavigation(PlatformId.FACEBOOK, fbFeed, true))
    }
}
