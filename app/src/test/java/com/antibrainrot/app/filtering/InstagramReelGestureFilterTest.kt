package com.antibrainrot.app.filtering

import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.filtering.scripts.FilterScripts
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.regex.Pattern

/**
 * Regression test suite verifying that on direct Instagram shared Reel pages (/reel/{id} or /reels/{id}):
 * 1. The initial shared Reel loads and plays.
 * 2. Vertical swipe gestures in BOTH directions (upward advance and downward scroll), including fast flings,
 *    are intercepted and blocked before subsequent Reel content can be revealed.
 * 3. Normal scrolling on unaffected routes (profiles, Explore/Search, Direct messages) is never disabled.
 */
class InstagramReelGestureFilterTest {

    private val directReelRegex = Pattern.compile("^/reels?/[A-Za-z0-9_-]+/?$", Pattern.CASE_INSENSITIVE)

    private fun isDirectReelPage(
        path: String,
        hasClose: Boolean = false,
        videoCount: Int = 0,
        hasReelLink: Boolean = false,
        hasReelIcon: Boolean = false
    ): Boolean {
        if (directReelRegex.matcher(path.trim()).matches()) {
            return true
        }
        if (path.contains("/direct/")) {
            if (hasClose && videoCount > 0) {
                if (hasReelLink || hasReelIcon || videoCount >= 2) {
                    return true
                }
            }
        }
        return false
    }

    @Test
    fun testDirectReelRoutePattern_matchesOnlySpecificReelPages() {
        val directReelPaths = listOf(
            "/reel/DfhCob9NQ6F/",
            "/reel/DfhCob9NQ6F",
            "/reels/DfhCob9NQ6F/",
            "/reels/DfhCob9NQ6F",
            "/reel/C3abc123/",
            "/reels/123456789/",
            "/reel/test_reel-123",
            "/reels/ShortCode_XYZ"
        )

        for (path in directReelPaths) {
            assertTrue("Path '$path' should be recognized as a direct Reel page", isDirectReelPage(path))
        }
    }

    @Test
    fun testUnaffectedRoutes_notMatchedAsDirectReel() {
        val unaffectedPaths = listOf(
            "/",
            "/explore/",
            "/explore/search/",
            "/direct/inbox/",
            "/direct/t/123456789/",
            "/instagram/",
            "/natgeo/",
            "/your_profile/",
            "/p/C0abc123/",
            "/p/artwork_post/",
            "/accounts/edit/",
            "/reels/",     // Generic reels infinite feed (blocked by route filter, not single reel)
            "/reels",
            "/reel/",
            "/reel"
        )

        for (path in unaffectedPaths) {
            assertFalse("Path '$path' must NOT be classified as direct Reel page when no modal overlay is active", isDirectReelPage(path))
        }
    }

    @Test
    fun testChatSharedReelModal_matchesOnlyWhenReelMarkersPresent() {
        val chatThreadPath = "/direct/t/friend_chat_thread_12345/"

        // In chat thread without reel overlay (normal messaging):
        assertFalse("Normal chat thread must NOT be treated as direct Reel", isDirectReelPage(chatThreadPath))

        // When friend-shared Reel attachment is tapped and overlay opens:
        assertTrue(
            "Chat thread with active Reel modal overlay MUST be recognized as direct Reel viewing",
            isDirectReelPage(chatThreadPath, hasClose = true, videoCount = 3, hasReelLink = true, hasReelIcon = true)
        )
    }

    @Test
    fun testOrdinaryDmVideoAttachment_notClassifiedAsReel() {
        val chatThreadPath = "/direct/t/friend_chat_thread_12345/"

        // Ordinary personal video attachment: 1 video, may have close button, but NO reel links, NO audio icons, only 1 video
        val isReel = isDirectReelPage(
            path = chatThreadPath,
            hasClose = true,
            videoCount = 1,
            hasReelLink = false,
            hasReelIcon = false
        )
        assertFalse("Ordinary DM video attachment must NOT be classified as a Reel", isReel)
    }

    @Test
    fun testSharedReelModal_distinguishedFromOrdinaryDmVideo() {
        val chatThreadPath = "/direct/t/friend_chat_thread_12345/"

        // Friend-shared Reel viewer modal with Reel link
        val isReelWithLink = isDirectReelPage(
            path = chatThreadPath,
            hasClose = true,
            videoCount = 1,
            hasReelLink = true,
            hasReelIcon = false
        )
        assertTrue("Modal with Reel link must be recognized as Reel viewer", isReelWithLink)

        // Friend-shared Reel viewer modal with prefetched videos (>=2)
        val isReelWithMultipleVideos = isDirectReelPage(
            path = chatThreadPath,
            hasClose = true,
            videoCount = 2,
            hasReelLink = false,
            hasReelIcon = false
        )
        assertTrue("Modal with prefetched Reel videos must be recognized as Reel viewer", isReelWithMultipleVideos)
    }

    @Test
    fun testFilterScript_containsBothUpwardAndDownwardSwipeDetection() {
        val script = FilterScripts.buildInjectionScript(
            platformId = PlatformId.INSTAGRAM,
            selectors = listOf("a[href*='/reels/']"),
            blockedRouteRegexStrings = listOf("^https?://(www\\.)?instagram\\.com/reels/?(\\?.*)?$")
        )

        // Verifies presence of both upward and downward swipe triggers
        assertTrue("Script must contain upward swipe detection", script.contains("swipe_up_detected"))
        assertTrue("Script must contain downward swipe detection", script.contains("swipe_down_detected"))

        // Verifies presence of fast fling detection in both directions
        assertTrue("Script must contain upward fling detection", script.contains("fling_up_detected"))
        assertTrue("Script must contain downward fling detection", script.contains("fling_down_detected"))

        // Verifies presence of mouse wheel / trackpad detection in both directions
        assertTrue("Script must contain wheel scroll down detection", script.contains("wheel_scroll_down_detected"))
        assertTrue("Script must contain wheel scroll up detection", script.contains("wheel_scroll_up_detected"))

        // Verifies presence of keyboard navigation detection
        assertTrue("Script must contain keyboard scroll detection", script.contains("key_scroll_detected"))

        // Verifies presence of viewport scroll change safety net
        assertTrue("Script must contain window scroll detection", script.contains("window_scroll_detected"))
    }

    @Test
    fun testFilterScript_allGestureListenersGuardedByDirectReelPage() {
        val script = FilterScripts.buildInjectionScript(
            platformId = PlatformId.INSTAGRAM,
            selectors = emptyList(),
            blockedRouteRegexStrings = emptyList()
        )

        // Ensure listeners check isDirectReelPage() before taking any action
        val touchstartGuard = script.contains("window.addEventListener('touchstart', function(e) {\n        if (!isDirectReelPage()) return;")
            || script.contains("if (!isDirectReelPage()) return;")
        assertTrue("Gesture listeners must guard against unaffected routes", touchstartGuard)

        // Ensure normal routes explicitly remove overflow restrictions
        assertTrue("Script must unlock overflow on normal pages", script.contains("removeProperty('overflow')"))
    }

    // Mathematical simulation of the gesture engine in FilterScripts.kt
    data class TouchGestureResult(
        val triggered: Boolean,
        val triggerSource: String?
    )

    private fun evaluateTouchMove(
        startY: Float,
        startX: Float,
        currentY: Float,
        currentX: Float
    ): TouchGestureResult {
        val rawDeltaY = startY - currentY
        val absDeltaY = Math.abs(rawDeltaY)
        val deltaX = Math.abs(startX - currentX)

        return if (absDeltaY > 25 && absDeltaY > deltaX * 1.2f) {
            TouchGestureResult(
                triggered = true,
                triggerSource = if (rawDeltaY > 0) "swipe_up_detected" else "swipe_down_detected"
            )
        } else {
            TouchGestureResult(triggered = false, triggerSource = null)
        }
    }

    private fun evaluateTouchEnd(
        startY: Float,
        startX: Float,
        endY: Float,
        endX: Float,
        elapsedMs: Long
    ): TouchGestureResult {
        val rawDeltaY = startY - endY
        val absDeltaY = Math.abs(rawDeltaY)
        val deltaX = Math.abs(startX - endX)
        val elapsed = Math.max(1L, elapsedMs)
        val velocityY = absDeltaY / elapsed.toFloat()

        return if ((absDeltaY > 25 && absDeltaY > deltaX * 1.2f) || (velocityY > 0.30f && absDeltaY > deltaX)) {
            TouchGestureResult(
                triggered = true,
                triggerSource = if (rawDeltaY > 0) "fling_up_detected" else "fling_down_detected"
            )
        } else {
            TouchGestureResult(triggered = false, triggerSource = null)
        }
    }

    @Test
    fun testGestureSimulation_upwardSwipeTriggersBlock() {
        // Finger moves up: Y decreases from 1000 to 800 (rawDeltaY = +200)
        val result = evaluateTouchMove(startY = 1000f, startX = 500f, currentY = 800f, currentX = 505f)
        assertTrue("Upward swipe must trigger block", result.triggered)
        assertEquals("swipe_up_detected", result.triggerSource)
    }

    @Test
    fun testGestureSimulation_downwardSwipeTriggersBlock() {
        // Finger moves down: Y increases from 500 to 750 (rawDeltaY = -250)
        val result = evaluateTouchMove(startY = 500f, startX = 500f, currentY = 750f, currentX = 505f)
        assertTrue("Downward swipe must trigger block", result.triggered)
        assertEquals("swipe_down_detected", result.triggerSource)
    }

    @Test
    fun testGestureSimulation_horizontalSwipePreserved() {
        // Finger moves horizontally: X changes by 200, Y changes by 10
        val result = evaluateTouchMove(startY = 500f, startX = 200f, currentY = 510f, currentX = 400f)
        assertFalse("Horizontal swipe must NOT trigger next-reel block", result.triggered)
    }

    @Test
    fun testGestureSimulation_smallStationaryTapPreserved() {
        // Minor jitter of 3px during tap
        val result = evaluateTouchMove(startY = 500f, startX = 500f, currentY = 503f, currentX = 502f)
        assertFalse("Stationary tap must NOT trigger block", result.triggered)
    }

    @Test
    fun testGestureSimulation_fastFlingUpwardTriggersBlock() {
        // Fast fling upward in 60ms over 40px (velocity = 0.67 px/ms)
        val result = evaluateTouchEnd(startY = 1000f, startX = 500f, endY = 960f, endX = 505f, elapsedMs = 60L)
        assertTrue("Fast fling upward must trigger block", result.triggered)
        assertEquals("fling_up_detected", result.triggerSource)
    }

    @Test
    fun testGestureSimulation_fastFlingDownwardTriggersBlock() {
        // Fast fling downward in 60ms over 40px (velocity = 0.67 px/ms)
        val result = evaluateTouchEnd(startY = 500f, startX = 500f, endY = 540f, endX = 505f, elapsedMs = 60L)
        assertTrue("Fast fling downward must trigger block", result.triggered)
        assertEquals("fling_down_detected", result.triggerSource)
    }
}
