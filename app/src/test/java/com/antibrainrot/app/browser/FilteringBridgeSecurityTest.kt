package com.antibrainrot.app.browser

import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.domain.model.PlatformOrigins
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class FilteringBridgeSecurityTest {

    private val instagramOrigins = PlatformOrigins.getOriginsForPlatform(PlatformId.INSTAGRAM)

    @Test
    fun testAllowedPlatformOrigin_validCount_acceptedAndDispatched() {
        var receivedCount: Int? = null
        var testTime = 1000L
        val handler = FilteringBridgeHandler(
            allowedOrigins = instagramOrigins,
            timeProvider = { testTime },
            onValidCountReceived = { receivedCount = it }
        )

        // Valid JSON payload from exact allowed origin
        val accepted1 = handler.handleMessage(
            messageData = """{"type":"hiddenCount","count":4}""",
            sourceOrigin = "https://www.instagram.com",
            isMainFrame = true
        )
        assertTrue("JSON payload with count=4 should be accepted", accepted1)
        assertEquals(4, receivedCount)

        // Advance time beyond rate-limit window
        testTime += 300L

        // Valid plain integer payload from alternate allowed origin
        val accepted2 = handler.handleMessage(
            messageData = "10",
            sourceOrigin = "https://instagram.com",
            isMainFrame = true
        )
        assertTrue("Plain string payload '10' should be accepted", accepted2)
        assertEquals(10, receivedCount)

        // Advance time beyond rate-limit window
        testTime += 300L

        // Lower boundary count (0)
        val acceptedMin = handler.handleMessage(
            messageData = "0",
            sourceOrigin = "https://www.instagram.com",
            isMainFrame = true
        )
        assertTrue("Boundary count 0 should be accepted", acceptedMin)
        assertEquals(0, receivedCount)

        // Advance time beyond rate-limit window
        testTime += 300L

        // Upper boundary count (1000)
        val acceptedMax = handler.handleMessage(
            messageData = "1000",
            sourceOrigin = "https://www.instagram.com",
            isMainFrame = true
        )
        assertTrue("Boundary count 1000 should be accepted", acceptedMax)
        assertEquals(1000, receivedCount)
    }

    @Test
    fun testUnapprovedOrigin_rejected() {
        var receivedCount: Int? = null
        val handler = FilteringBridgeHandler(
            allowedOrigins = instagramOrigins,
            onValidCountReceived = { receivedCount = it }
        )

        val unapprovedOrigins = listOf(
            "https://malicious-attacker.com",
            "https://evil.instagram.com",
            "http://www.instagram.com", // Unencrypted HTTP rejected
            "https://instagram.com.attacker.com",
            "https://m.youtube.com", // Wrong platform origin rejected
            "file:///sdcard/exploit.html",
            "",
            "   ",
            null
        )

        for (origin in unapprovedOrigins) {
            val accepted = handler.handleMessage(
                messageData = """{"count":4}""",
                sourceOrigin = origin,
                isMainFrame = true
            )
            assertFalse("Unapproved origin '$origin' must be rejected", accepted)
            assertNull("Callback must not be invoked for unapproved origin", receivedCount)
        }
    }

    @Test
    fun testCrossFrameAndSubframe_rejected() {
        var receivedCount: Int? = null
        val handler = FilteringBridgeHandler(
            allowedOrigins = instagramOrigins,
            onValidCountReceived = { receivedCount = it }
        )

        // Attempting to post from an iframe/subframe, even on an allowed domain, must be rejected
        val acceptedSubframe = handler.handleMessage(
            messageData = """{"count":4}""",
            sourceOrigin = "https://www.instagram.com",
            isMainFrame = false
        )
        assertFalse("Subframe/iframe messages must be rejected even if on allowed origin", acceptedSubframe)
        assertNull(receivedCount)

        // Subframe from untrusted origin
        val acceptedUntrustedSubframe = handler.handleMessage(
            messageData = """{"count":4}""",
            sourceOrigin = "https://ad-network.tracker.com",
            isMainFrame = false
        )
        assertFalse("Subframe from untrusted origin must be rejected", acceptedUntrustedSubframe)
        assertNull(receivedCount)
    }

    @Test
    fun testInvalidAndOutOfRangeCounts_ignored() {
        var receivedCount: Int? = null
        val handler = FilteringBridgeHandler(
            allowedOrigins = instagramOrigins,
            onValidCountReceived = { receivedCount = it }
        )

        val invalidPayloads = listOf(
            // Negative counts
            "-1",
            "-100",
            """{"count": -5}""",
            // Out-of-range counts (> 1000)
            "1001",
            "999999",
            """{"count": 5000}""",
            // Non-numeric strings
            "abc",
            "NaN",
            "undefined",
            """{"count": "fake"}""",
            // Floating point / decimal counts
            "3.14",
            """{"count": 4.5}""",
            // Malformed or empty
            "",
            "   ",
            "{}",
            "{invalid json}",
            null
        )

        for (payload in invalidPayloads) {
            val accepted = handler.handleMessage(
                messageData = payload,
                sourceOrigin = "https://www.instagram.com",
                isMainFrame = true
            )
            assertFalse("Invalid payload '$payload' must be rejected", accepted)
            assertNull(receivedCount)
        }
    }

    @Test
    fun testRepeatedMessages_rateLimited() {
        var receivedCount: Int? = null
        var simulatedTime = 1000L
        val minInterval = 250L

        val handler = FilteringBridgeHandler(
            allowedOrigins = instagramOrigins,
            minIntervalMs = minInterval,
            timeProvider = { simulatedTime },
            onValidCountReceived = { receivedCount = it }
        )

        // Message 1 at t=1000: Accepted
        val first = handler.handleMessage("4", "https://www.instagram.com", isMainFrame = true)
        assertTrue("First message should be accepted", first)
        assertEquals(4, receivedCount)

        // Message 2 at t=1050 (50ms elapsed < 250ms): Throttled
        simulatedTime = 1050L
        val throttled1 = handler.handleMessage("5", "https://www.instagram.com", isMainFrame = true)
        assertFalse("Message at 50ms must be throttled", throttled1)
        assertEquals(4, receivedCount) // Count remains 4

        // Message 3 at t=1200 (200ms elapsed < 250ms): Throttled
        simulatedTime = 1200L
        val throttled2 = handler.handleMessage("6", "https://www.instagram.com", isMainFrame = true)
        assertFalse("Message at 200ms must be throttled", throttled2)
        assertEquals(4, receivedCount)

        // Message 4 at t=1249 (249ms elapsed < 250ms): Throttled
        simulatedTime = 1249L
        val throttled3 = handler.handleMessage("7", "https://www.instagram.com", isMainFrame = true)
        assertFalse("Message at 249ms must be throttled", throttled3)
        assertEquals(4, receivedCount)

        // Message 5 at t=1251 (251ms elapsed >= 250ms): Accepted
        simulatedTime = 1251L
        val acceptedAfterCooldown = handler.handleMessage("8", "https://www.instagram.com", isMainFrame = true)
        assertTrue("Message after cooldown expires must be accepted", acceptedAfterCooldown)
        assertEquals(8, receivedCount)

        // Message 6 at t=1300 (49ms elapsed): Throttled again
        simulatedTime = 1300L
        val throttled4 = handler.handleMessage("9", "https://www.instagram.com", isMainFrame = true)
        assertFalse("Subsequent rapid message must be throttled", throttled4)
        assertEquals(8, receivedCount)

        // Message 7 at t=1600 (300ms elapsed): Accepted
        simulatedTime = 1600L
        val acceptedFinal = handler.handleMessage("12", "https://www.instagram.com", isMainFrame = true)
        assertTrue("Message after second cooldown must be accepted", acceptedFinal)
        assertEquals(12, receivedCount)
    }

    @Test
    fun testPlatformOriginsCatalogCoverage() {
        for (platformId in PlatformId.values()) {
            val origins = PlatformOrigins.getOriginsForPlatform(platformId)
            assertTrue("Platform $platformId must have at least one allowed origin", origins.isNotEmpty())
            for (origin in origins) {
                assertTrue("Origin '$origin' must start with https://", origin.startsWith("https://"))
                assertFalse("Origin '$origin' must not contain wildcard", origin.contains("*"))
                assertFalse("Origin '$origin' must not have trailing slash", origin.endsWith("/"))
                val host = origin.removePrefix("https://")
                assertTrue("Origin host must be valid", host.isNotBlank() && !host.contains("/"))
            }
        }
    }
}
