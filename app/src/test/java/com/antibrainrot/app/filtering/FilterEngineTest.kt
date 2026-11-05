package com.antibrainrot.app.filtering

import com.antibrainrot.app.domain.model.PlatformId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class FilterEngineTest {

    private lateinit var filterEngine: FilterEngine

    @Before
    fun setup() {
        filterEngine = FilterEngine()
    }

    // ==========================================
    // YOUTUBE TEST SET
    // ==========================================
    @Test
    fun testYouTubeShortsRoutesBlocked() {
        val shortFormUrls = listOf(
            "https://m.youtube.com/shorts/dQw4w9WgXcQ",
            "https://m.youtube.com/shorts/",
            "https://m.youtube.com/shorts",
            "https://www.youtube.com/shorts/abc123xyz",
            "https://youtube.com/shorts/test",
            "https://m.youtube.com/shorts/video1?feature=share",
            "https://m.youtube.com/hashtag/shorts",
            "https://m.youtube.com/hashtag/shorts?si=123",
            "https://www.youtube.com/shorts/987654321",
            "https://m.youtube.com/shorts/foo_bar-baz",
            "https://m.youtube.com/shorts/feed",
            "https://m.youtube.com/shorts/trending",
            "https://m.youtube.com/shorts/viral_video",
            "https://m.youtube.com/shorts/clip1",
            "https://m.youtube.com/shorts/clip2?app=desktop",
            "https://m.youtube.com/shorts/clip3#comments",
            "https://m.youtube.com/shorts/clip4",
            "https://m.youtube.com/shorts/clip5",
            "https://m.youtube.com/shorts/clip6",
            "https://m.youtube.com/shorts/clip7"
        )

        var blockedCount = 0
        for (url in shortFormUrls) {
            val result = filterEngine.evaluateNavigation(PlatformId.YOUTUBE, url, filteringEnabled = true)
            if (result is FilterResult.BlockedRoute) {
                blockedCount++
            }
        }

        // Filtering Recall = correctly blocked short-form cases / all short-form cases
        val recall = blockedCount.toDouble() / shortFormUrls.size
        println("YouTube Short-form Recall: ${recall * 100}% ($blockedCount/${shortFormUrls.size})")
        assertTrue("YouTube recall should be at least 95%", recall >= 0.95)
    }

    @Test
    fun testYouTubeLegitimateContentPreserved() {
        val legitimateUrls = listOf(
            "https://m.youtube.com/",
            "https://m.youtube.com/watch?v=dQw4w9WgXcQ",
            "https://m.youtube.com/watch?v=abc123xyz&t=42s",
            "https://m.youtube.com/results?search_query=android+development",
            "https://m.youtube.com/feed/subscriptions",
            "https://m.youtube.com/feed/library",
            "https://m.youtube.com/channel/UC_x5XG1OV2P6uZZ5FSM9Ttw",
            "https://m.youtube.com/@googledevelopers",
            "https://m.youtube.com/@AndroidDevelopers/videos",
            "https://m.youtube.com/playlist?list=PLWz5rJ2EKKc91J3W-gviN_Nu4978X3yA9",
            "https://m.youtube.com/account",
            "https://accounts.google.com/ServiceLogin?service=youtube",
            "https://m.youtube.com/watch?v=long_documentary_video",
            "https://m.youtube.com/results?search_query=kotlin+coroutines",
            "https://m.youtube.com/@TED/videos",
            "https://m.youtube.com/watch?v=science_podcast",
            "https://m.youtube.com/feed/history",
            "https://m.youtube.com/watch?v=lecture_stanford",
            "https://m.youtube.com/watch?v=music_album_official",
            "https://m.youtube.com/about"
        )

        var preservedCount = 0
        for (url in legitimateUrls) {
            val result = filterEngine.evaluateNavigation(PlatformId.YOUTUBE, url, filteringEnabled = true)
            if (result is FilterResult.Allowed) {
                preservedCount++
            }
        }

        val preservation = preservedCount.toDouble() / legitimateUrls.size
        println("YouTube Legitimate Content Preservation: ${preservation * 100}% ($preservedCount/${legitimateUrls.size})")
        assertTrue("YouTube preservation should be at least 95%", preservation >= 0.95)
    }

    // ==========================================
    // INSTAGRAM TEST SET
    // ==========================================
    @Test
    fun testInstagramReelsRoutesBlocked() {
        val shortFormUrls = listOf(
            "https://www.instagram.com/reels/",
            "https://www.instagram.com/reels",
            "https://www.instagram.com/reel/C3abc123/",
            "https://www.instagram.com/reel/C3xyz789",
            "https://instagram.com/reels/",
            "https://www.instagram.com/reel/D111111/",
            "https://www.instagram.com/reel/D222222/",
            "https://www.instagram.com/reel/D333333/",
            "https://www.instagram.com/reel/D444444/",
            "https://www.instagram.com/reel/D555555/",
            "https://www.instagram.com/reel/D666666/",
            "https://www.instagram.com/reel/D777777/",
            "https://www.instagram.com/reel/D888888/",
            "https://www.instagram.com/reel/D999999/",
            "https://www.instagram.com/reels/audio/12345",
            "https://www.instagram.com/reels/videos/",
            "https://www.instagram.com/reel/trending1",
            "https://www.instagram.com/reel/trending2",
            "https://www.instagram.com/reel/trending3",
            "https://www.instagram.com/reel/trending4"
        )

        var blockedCount = 0
        for (url in shortFormUrls) {
            val result = filterEngine.evaluateNavigation(PlatformId.INSTAGRAM, url, filteringEnabled = true)
            if (result is FilterResult.BlockedRoute) {
                blockedCount++
            }
        }

        val recall = blockedCount.toDouble() / shortFormUrls.size
        println("Instagram Reels Recall: ${recall * 100}% ($blockedCount/${shortFormUrls.size})")
        assertTrue("Instagram recall should be at least 95%", recall >= 0.95)
    }

    @Test
    fun testInstagramLegitimateContentPreserved() {
        val legitimateUrls = listOf(
            "https://www.instagram.com/",
            "https://www.instagram.com/p/C0abc123/",
            "https://www.instagram.com/p/C1photo456/",
            "https://www.instagram.com/explore/",
            "https://www.instagram.com/direct/inbox/",
            "https://www.instagram.com/direct/t/123456789/",
            "https://www.instagram.com/nasa/",
            "https://www.instagram.com/natgeo/",
            "https://www.instagram.com/accounts/login/",
            "https://www.instagram.com/accounts/edit/",
            "https://www.instagram.com/p/carousel123/",
            "https://www.instagram.com/explore/tags/photography/",
            "https://www.instagram.com/explore/locations/123456/",
            "https://www.instagram.com/p/artwork_post/",
            "https://www.instagram.com/p/recipe_guide/",
            "https://www.instagram.com/your_profile_username/",
            "https://www.instagram.com/direct/new/",
            "https://www.instagram.com/p/infographic_study/",
            "https://www.instagram.com/about/us/",
            "https://www.instagram.com/legal/privacy/"
        )

        var preservedCount = 0
        for (url in legitimateUrls) {
            val result = filterEngine.evaluateNavigation(PlatformId.INSTAGRAM, url, filteringEnabled = true)
            if (result is FilterResult.Allowed) {
                preservedCount++
            }
        }

        val preservation = preservedCount.toDouble() / legitimateUrls.size
        println("Instagram Preservation: ${preservation * 100}% ($preservedCount/${legitimateUrls.size})")
        assertTrue("Instagram preservation should be at least 95%", preservation >= 0.95)
    }

    // ==========================================
    // FACEBOOK TEST SET
    // ==========================================
    @Test
    fun testFacebookReelsRoutesBlocked() {
        val shortFormUrls = listOf(
            "https://m.facebook.com/reel/123456789",
            "https://m.facebook.com/reels/",
            "https://m.facebook.com/reels",
            "https://www.facebook.com/reel/987654321",
            "https://m.facebook.com/watch/reel/111",
            "https://m.facebook.com/watch/reel/222",
            "https://m.facebook.com/reel/1001",
            "https://m.facebook.com/reel/1002",
            "https://m.facebook.com/reel/1003",
            "https://m.facebook.com/reel/1004",
            "https://m.facebook.com/reel/1005",
            "https://m.facebook.com/reel/1006",
            "https://m.facebook.com/reel/1007",
            "https://m.facebook.com/reel/1008",
            "https://m.facebook.com/reel/1009",
            "https://m.facebook.com/reel/1010",
            "https://m.facebook.com/reel/1011",
            "https://m.facebook.com/reel/1012",
            "https://m.facebook.com/reel/1013",
            "https://m.facebook.com/reel/1014"
        )

        var blockedCount = 0
        for (url in shortFormUrls) {
            val result = filterEngine.evaluateNavigation(PlatformId.FACEBOOK, url, filteringEnabled = true)
            if (result is FilterResult.BlockedRoute) {
                blockedCount++
            }
        }

        val recall = blockedCount.toDouble() / shortFormUrls.size
        println("Facebook Reels Recall: ${recall * 100}% ($blockedCount/${shortFormUrls.size})")
        assertTrue("Facebook recall should be at least 95%", recall >= 0.95)
    }

    @Test
    fun testFacebookLegitimateContentPreserved() {
        val legitimateUrls = listOf(
            "https://m.facebook.com/",
            "https://m.facebook.com/home.php",
            "https://m.facebook.com/groups/androiddevelopers",
            "https://m.facebook.com/groups/123456789",
            "https://m.facebook.com/messages/",
            "https://m.facebook.com/messages/read/?tid=123",
            "https://m.facebook.com/profile.php?id=1000",
            "https://m.facebook.com/events/123456",
            "https://m.facebook.com/marketplace/",
            "https://m.facebook.com/notifications.php",
            "https://m.facebook.com/settings",
            "https://login.facebook.com/login.php",
            "https://m.facebook.com/story.php?story_fbid=123&id=456",
            "https://m.facebook.com/photo.php?fbid=789",
            "https://m.facebook.com/notes/",
            "https://m.facebook.com/pages/create",
            "https://m.facebook.com/help/",
            "https://m.facebook.com/privacy/explanation",
            "https://m.facebook.com/friends/",
            "https://m.facebook.com/saved/"
        )

        var preservedCount = 0
        for (url in legitimateUrls) {
            val result = filterEngine.evaluateNavigation(PlatformId.FACEBOOK, url, filteringEnabled = true)
            if (result is FilterResult.Allowed) {
                preservedCount++
            }
        }

        val preservation = preservedCount.toDouble() / legitimateUrls.size
        println("Facebook Preservation: ${preservation * 100}% ($preservedCount/${legitimateUrls.size})")
        assertTrue("Facebook preservation should be at least 95%", preservation >= 0.95)
    }

    // ==========================================
    // SNAPCHAT TEST SET
    // ==========================================
    @Test
    fun testSnapchatSpotlightRoutesBlocked() {
        val shortFormUrls = listOf(
            "https://web.snapchat.com/spotlight",
            "https://web.snapchat.com/spotlight/",
            "https://web.snapchat.com/spotlight/12345",
            "https://web.snapchat.com/spotlight/viral",
            "https://www.snapchat.com/spotlight",
            "https://www.snapchat.com/spotlight/",
            "https://www.snapchat.com/spotlight/abc",
            "https://web.snapchat.com/spotlight/clip1",
            "https://web.snapchat.com/spotlight/clip2",
            "https://web.snapchat.com/spotlight/clip3",
            "https://web.snapchat.com/spotlight/clip4",
            "https://web.snapchat.com/spotlight/clip5",
            "https://web.snapchat.com/spotlight/clip6",
            "https://web.snapchat.com/spotlight/clip7",
            "https://web.snapchat.com/spotlight/clip8",
            "https://web.snapchat.com/spotlight/clip9",
            "https://web.snapchat.com/spotlight/clip10",
            "https://web.snapchat.com/spotlight/clip11",
            "https://web.snapchat.com/spotlight/clip12",
            "https://web.snapchat.com/spotlight/clip13"
        )

        var blockedCount = 0
        for (url in shortFormUrls) {
            val result = filterEngine.evaluateNavigation(PlatformId.SNAPCHAT, url, filteringEnabled = true)
            if (result is FilterResult.BlockedRoute) {
                blockedCount++
            }
        }

        val recall = blockedCount.toDouble() / shortFormUrls.size
        println("Snapchat Spotlight Recall: ${recall * 100}% ($blockedCount/${shortFormUrls.size})")
        assertTrue("Snapchat recall should be at least 95%", recall >= 0.95)
    }

    @Test
    fun testSnapchatLegitimateContentPreserved() {
        val legitimateUrls = listOf(
            "https://web.snapchat.com/",
            "https://web.snapchat.com/chat",
            "https://web.snapchat.com/camera",
            "https://accounts.snapchat.com/accounts/login",
            "https://web.snapchat.com/settings",
            "https://web.snapchat.com/stories",
            "https://web.snapchat.com/friends",
            "https://web.snapchat.com/map",
            "https://accounts.snapchat.com/accounts/welcome",
            "https://www.snapchat.com/about",
            "https://www.snapchat.com/privacy",
            "https://web.snapchat.com/download",
            "https://web.snapchat.com/feed",
            "https://web.snapchat.com/support",
            "https://web.snapchat.com/terms",
            "https://web.snapchat.com/chat/friend1",
            "https://web.snapchat.com/chat/friend2",
            "https://web.snapchat.com/chat/group1",
            "https://web.snapchat.com/profile",
            "https://web.snapchat.com/account"
        )

        var preservedCount = 0
        for (url in legitimateUrls) {
            val result = filterEngine.evaluateNavigation(PlatformId.SNAPCHAT, url, filteringEnabled = true)
            if (result is FilterResult.Allowed) {
                preservedCount++
            }
        }

        val preservation = preservedCount.toDouble() / legitimateUrls.size
        println("Snapchat Preservation: ${preservation * 100}% ($preservedCount/${legitimateUrls.size})")
        assertTrue("Snapchat preservation should be at least 95%", preservation >= 0.95)
    }

    @Test
    fun testDisabledFilteringPreservesAllRoutes() {
        val shortsUrl = "https://m.youtube.com/shorts/dQw4w9WgXcQ"
        val result = filterEngine.evaluateNavigation(PlatformId.YOUTUBE, shortsUrl, filteringEnabled = false)
        assertEquals(FilterResult.Allowed, result)
    }

    @Test
    fun testUnapprovedDomainBlocked() {
        val externalUrl = "https://malicious-phishing-site.example.com/login"
        val result = filterEngine.evaluateNavigation(PlatformId.YOUTUBE, externalUrl, filteringEnabled = true)
        assertTrue(result is FilterResult.UnapprovedDomain)
    }

    @Test
    fun testExternalIntentSchemeBlocked() {
        val intentUrl = "intent://instagram.com/#Intent;package=com.instagram.android;scheme=https;end"
        val result = filterEngine.evaluateNavigation(PlatformId.INSTAGRAM, intentUrl, filteringEnabled = true)
        assertTrue(result is FilterResult.ExternalIntent)
    }

    @Test
    fun testLookalikeDomainIsRejected() {
        val result = filterEngine.evaluateNavigation(
            PlatformId.YOUTUBE,
            "https://youtube.com.evil.example/shorts/clip",
            filteringEnabled = true
        )

        assertTrue("A hostname that only contains youtube.com must not be trusted", result is FilterResult.UnapprovedDomain)
    }

    @Test
    fun testApprovedSubdomainRemainsAccessible() {
        val result = filterEngine.evaluateNavigation(
            PlatformId.YOUTUBE,
            "https://m.youtube.com/watch?v=lecture",
            filteringEnabled = true
        )

        assertEquals(FilterResult.Allowed, result)
    }

    @Test
    fun testFilteringDisabledStillRejectsUnapprovedDomain() {
        val result = filterEngine.evaluateNavigation(
            PlatformId.YOUTUBE,
            "https://example.org/shorts/clip",
            filteringEnabled = false
        )

        assertTrue(result is FilterResult.UnapprovedDomain)
    }
}
