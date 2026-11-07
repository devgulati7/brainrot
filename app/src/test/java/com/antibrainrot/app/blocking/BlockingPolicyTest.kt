package com.antibrainrot.app.blocking

import com.antibrainrot.app.domain.model.PlatformId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class BlockingPolicyTest {

    private lateinit var blockingPolicy: BlockingPolicy

    @Before
    fun setup() {
        blockingPolicy = BlockingPolicy()
    }

    @Test
    fun testIdentifyTargetPackages() {
        assertEquals(PlatformId.YOUTUBE, blockingPolicy.identifyPlatform("com.google.android.youtube"))
        assertEquals(PlatformId.INSTAGRAM, blockingPolicy.identifyPlatform("com.instagram.android"))
        assertEquals(PlatformId.FACEBOOK, blockingPolicy.identifyPlatform("com.facebook.katana"))
        assertEquals(PlatformId.SNAPCHAT, blockingPolicy.identifyPlatform("com.snapchat.android"))

        assertNull(blockingPolicy.identifyPlatform("com.android.settings"))
        assertNull(blockingPolicy.identifyPlatform("com.whatsapp"))
        assertNull(blockingPolicy.identifyPlatform("org.mozilla.firefox"))
    }

    @Test
    fun testAllFourPlatformsBlockedWhenMasterAppBlockingEnabled() {
        val platforms = listOf(
            "com.google.android.youtube",    // YouTube
            "com.instagram.android",         // Instagram
            "com.facebook.katana",           // Facebook
            "com.snapchat.android",          // Snapchat
            "com.zhiliaoapp.musically"       // TikTok
        )

        for (pkg in platforms) {
            // Case 1: Focus Mode ON, Daily Limit BELOW
            val d1 = blockingPolicy.evaluate(
                packageName = pkg,
                isAppBlockingEnabled = true,
                isFocusModeActive = true,
                isPlatformEnabled = true,
                isDailyLimitExceeded = false
            )
            assertTrue("Platform $pkg must be blocked with Focus ON and limit below", d1.shouldBlock)
            assertEquals(BlockingReason.ALWAYS_REDIRECT_TO_CLEAN_WEB, d1.reason)
            assertTrue(blockingPolicy.shouldBlock(pkg, isAppBlockingEnabled = true, isFocusModeActive = true, isDailyLimitExceeded = false))

            // Case 2: Focus Mode ON, Daily Limit EXCEEDED
            val d2 = blockingPolicy.evaluate(
                packageName = pkg,
                isAppBlockingEnabled = true,
                isFocusModeActive = true,
                isPlatformEnabled = true,
                isDailyLimitExceeded = true
            )
            assertTrue("Platform $pkg must be blocked with Focus ON and limit exceeded", d2.shouldBlock)
            assertEquals(BlockingReason.ALWAYS_REDIRECT_TO_CLEAN_WEB, d2.reason)
            assertTrue(blockingPolicy.shouldBlock(pkg, isAppBlockingEnabled = true, isFocusModeActive = true, isDailyLimitExceeded = true))

            // Case 3: Focus Mode OFF, Daily Limit BELOW
            val d3 = blockingPolicy.evaluate(
                packageName = pkg,
                isAppBlockingEnabled = true,
                isFocusModeActive = false,
                isPlatformEnabled = true,
                isDailyLimitExceeded = false
            )
            assertTrue("Platform $pkg must be blocked with Focus OFF and limit below", d3.shouldBlock)
            assertEquals(BlockingReason.ALWAYS_REDIRECT_TO_CLEAN_WEB, d3.reason)
            assertTrue(blockingPolicy.shouldBlock(pkg, isAppBlockingEnabled = true, isFocusModeActive = false, isDailyLimitExceeded = false))

            // Case 4: Focus Mode OFF, Daily Limit EXCEEDED
            val d4 = blockingPolicy.evaluate(
                packageName = pkg,
                isAppBlockingEnabled = true,
                isFocusModeActive = false,
                isPlatformEnabled = true,
                isDailyLimitExceeded = true
            )
            assertTrue("Platform $pkg must be blocked with Focus OFF and limit exceeded", d4.shouldBlock)
            assertEquals(BlockingReason.ALWAYS_REDIRECT_TO_CLEAN_WEB, d4.reason)
            assertTrue(blockingPolicy.shouldBlock(pkg, isAppBlockingEnabled = true, isFocusModeActive = false, isDailyLimitExceeded = true))
        }
    }

    @Test
    fun testAllFourPlatformsAccessibleWhenMasterAppBlockingDisabled() {
        val platforms = listOf(
            "com.google.android.youtube",    // YouTube
            "com.instagram.android",         // Instagram
            "com.facebook.katana",           // Facebook
            "com.snapchat.android",          // Snapchat
            "com.zhiliaoapp.musically"       // TikTok
        )

        for (pkg in platforms) {
            // Case 1: Focus Mode ON, Limit BELOW -> Accessible when master blocking is OFF
            val d1 = blockingPolicy.evaluate(
                packageName = pkg,
                isAppBlockingEnabled = false,
                isFocusModeActive = true,
                isPlatformEnabled = true,
                isDailyLimitExceeded = false
            )
            assertFalse("Platform $pkg must remain accessible when app blocking is disabled", d1.shouldBlock)
            assertEquals(BlockingReason.NOT_BLOCKED_FEATURE_DISABLED, d1.reason)
            assertFalse(blockingPolicy.shouldBlock(pkg, isAppBlockingEnabled = false, isFocusModeActive = true, isDailyLimitExceeded = false))

            // Case 2: Focus Mode ON, Limit EXCEEDED -> Accessible when master blocking is OFF
            val d2 = blockingPolicy.evaluate(
                packageName = pkg,
                isAppBlockingEnabled = false,
                isFocusModeActive = true,
                isPlatformEnabled = true,
                isDailyLimitExceeded = true
            )
            assertFalse("Platform $pkg must remain accessible when app blocking is disabled", d2.shouldBlock)
            assertEquals(BlockingReason.NOT_BLOCKED_FEATURE_DISABLED, d2.reason)
            assertFalse(blockingPolicy.shouldBlock(pkg, isAppBlockingEnabled = false, isFocusModeActive = true, isDailyLimitExceeded = true))

            // Case 3: Focus Mode OFF, Limit BELOW -> Accessible when master blocking is OFF
            val d3 = blockingPolicy.evaluate(
                packageName = pkg,
                isAppBlockingEnabled = false,
                isFocusModeActive = false,
                isPlatformEnabled = true,
                isDailyLimitExceeded = false
            )
            assertFalse("Platform $pkg must remain accessible when app blocking is disabled", d3.shouldBlock)
            assertEquals(BlockingReason.NOT_BLOCKED_FEATURE_DISABLED, d3.reason)
            assertFalse(blockingPolicy.shouldBlock(pkg, isAppBlockingEnabled = false, isFocusModeActive = false, isDailyLimitExceeded = false))

            // Case 4: Focus Mode OFF, Limit EXCEEDED -> Accessible when master blocking is OFF
            val d4 = blockingPolicy.evaluate(
                packageName = pkg,
                isAppBlockingEnabled = false,
                isFocusModeActive = false,
                isPlatformEnabled = true,
                isDailyLimitExceeded = true
            )
            assertFalse("Platform $pkg must remain accessible when app blocking is disabled", d4.shouldBlock)
            assertEquals(BlockingReason.NOT_BLOCKED_FEATURE_DISABLED, d4.reason)
            assertFalse(blockingPolicy.shouldBlock(pkg, isAppBlockingEnabled = false, isFocusModeActive = false, isDailyLimitExceeded = true))
        }
    }

    @Test
    fun testFocusModeAndLimitsDoNotTriggerBlockingWhenMasterBlockingDisabled() {
        // Confirms disconnection of Focus Mode and Limits from blocking decision
        val decision = blockingPolicy.evaluate(
            packageName = "com.google.android.youtube",
            isAppBlockingEnabled = false,
            isFocusModeActive = true,
            isPlatformEnabled = true,
            isDailyLimitExceeded = true
        )
        assertFalse(decision.shouldBlock)
        assertEquals(BlockingReason.NOT_BLOCKED_FEATURE_DISABLED, decision.reason)
    }

    @Test
    fun testShouldNotBlockWhenPlatformDisabledInConfig() {
        val shouldBlock = blockingPolicy.shouldBlock(
            packageName = "com.snapchat.android",
            isAppBlockingEnabled = true,
            isFocusModeActive = true,
            isPlatformEnabled = false,
            isDailyLimitExceeded = false
        )
        assertFalse(shouldBlock)
        val decision = blockingPolicy.evaluate(
            packageName = "com.snapchat.android",
            isAppBlockingEnabled = true,
            isPlatformEnabled = false
        )
        assertEquals(BlockingReason.NOT_BLOCKED_PLATFORM_DISABLED, decision.reason)
    }

    @Test
    fun testShouldNotBlockNonTargetApp() {
        val shouldBlock = blockingPolicy.shouldBlock(
            packageName = "com.google.android.apps.maps",
            isAppBlockingEnabled = true,
            isFocusModeActive = true,
            isPlatformEnabled = true,
            isDailyLimitExceeded = true
        )
        assertFalse(shouldBlock)
    }

    @Test
    fun testIdentifyTikTokPlatform() {
        assertEquals(PlatformId.TIKTOK, blockingPolicy.identifyPlatform("com.zhiliaoapp.musically"))
        assertEquals(PlatformId.TIKTOK, blockingPolicy.identifyPlatform("com.ss.android.ugc.trill"))
        assertEquals(PlatformId.TIKTOK, blockingPolicy.identifyPlatform("com.zhiliaoapp.musically.go"))
    }

    @Test
    fun testYouTubeMusicNotIdentifiedAsTarget() {
        assertNull(blockingPolicy.identifyPlatform("com.google.android.apps.youtube.music"))
    }

    @Test
    fun testCalculateEffectiveUsageSeconds() {
        val baseline = 45L
        val startMillis = 100_000L

        // Exact start moment (0 seconds elapsed)
        assertEquals(45L, blockingPolicy.calculateEffectiveUsageSeconds(baseline, startMillis, 100_000L))

        // 14 seconds elapsed
        assertEquals(59L, blockingPolicy.calculateEffectiveUsageSeconds(baseline, startMillis, 114_500L))

        // 15 seconds elapsed
        assertEquals(60L, blockingPolicy.calculateEffectiveUsageSeconds(baseline, startMillis, 115_000L))

        // Negative elapsed (e.g. clock adjustment backwards) should not decrease baseline
        assertEquals(45L, blockingPolicy.calculateEffectiveUsageSeconds(baseline, startMillis, 90_000L))
    }

    @Test
    fun testIsLimitReachedBoundaryConditions() {
        // 1 minute limit = 60 seconds
        assertFalse(blockingPolicy.isLimitReached(usageSeconds = 59L, dailyLimitMinutes = 1))
        assertTrue(blockingPolicy.isLimitReached(usageSeconds = 60L, dailyLimitMinutes = 1))
        assertTrue(blockingPolicy.isLimitReached(usageSeconds = 61L, dailyLimitMinutes = 1))

        // 8 minute limit = 480 seconds
        assertFalse(blockingPolicy.isLimitReached(usageSeconds = 479L, dailyLimitMinutes = 8))
        assertTrue(blockingPolicy.isLimitReached(usageSeconds = 480L, dailyLimitMinutes = 8))
        assertTrue(blockingPolicy.isLimitReached(usageSeconds = 500L, dailyLimitMinutes = 8))
    }

    @Test
    fun testMasterSwitchToggleRegression_On_Off_On() {
        val priorityPlatforms = listOf(
            "com.google.android.youtube",
            "com.instagram.android",
            "com.facebook.katana",
            "com.snapchat.android"
        )

        // Phase 1: Master Switch ON -> All 4 priority platforms must block
        for (pkg in priorityPlatforms) {
            assertTrue("Platform $pkg must block when master switch is ON",
                blockingPolicy.shouldBlock(pkg, isAppBlockingEnabled = true, isFocusModeActive = false))
        }

        // Phase 2: Master Switch OFF -> All 4 priority platforms must NOT block
        for (pkg in priorityPlatforms) {
            assertFalse("Platform $pkg must NOT block when master switch is OFF",
                blockingPolicy.shouldBlock(pkg, isAppBlockingEnabled = false, isFocusModeActive = false))
        }

        // Phase 3: Master Switch re-enabled ON -> All 4 priority platforms must immediately re-arm and block
        for (pkg in priorityPlatforms) {
            assertTrue("Platform $pkg must immediately re-arm and block when master switch is re-enabled ON",
                blockingPolicy.shouldBlock(pkg, isAppBlockingEnabled = true, isFocusModeActive = false))
        }
    }

    @Test
    fun testRapidBurstLaunchesRegression() {
        val target = "com.instagram.android"
        // Simulate rapid burst calls in succession
        for (i in 1..20) {
            val decision = blockingPolicy.evaluate(
                packageName = target,
                isAppBlockingEnabled = true,
                isFocusModeActive = false,
                isPlatformEnabled = true
            )
            assertTrue("Rapid burst attempt $i must be blocked immediately", decision.shouldBlock)
            assertEquals(BlockingReason.ALWAYS_REDIRECT_TO_CLEAN_WEB, decision.reason)
        }
    }

    @Test
    fun testPlatformScopePriorityPlatformsSegregation() {
        val priorityPlatforms = mapOf(
            "com.google.android.youtube" to PlatformId.YOUTUBE,
            "com.instagram.android" to PlatformId.INSTAGRAM,
            "com.facebook.katana" to PlatformId.FACEBOOK,
            "com.snapchat.android" to PlatformId.SNAPCHAT
        )

        for ((pkg, expectedId) in priorityPlatforms) {
            val identified = blockingPolicy.identifyPlatform(pkg)
            assertEquals("Expected $expectedId for $pkg", expectedId, identified)
            assertTrue("Priority platform must be blocked",
                blockingPolicy.shouldBlock(pkg, isAppBlockingEnabled = true))
        }

        // Baseline platform (TikTok) is distinct
        val baselinePkg = "com.zhiliaoapp.musically"
        assertEquals(PlatformId.TIKTOK, blockingPolicy.identifyPlatform(baselinePkg))
    }

    @Test
    fun testStartupWithMasterSwitchOffHonoredImmediately() {
        // Simulates cold service startup where persisted master switch is OFF.
        // The policy evaluation must immediately honor the saved setting from the very first event
        // without briefly blocking an allowed app.
        val cachedAppBlockingEnabledAtStartup = false
        val priorityPlatforms = listOf(
            "com.google.android.youtube",
            "com.instagram.android",
            "com.facebook.katana",
            "com.snapchat.android"
        )

        for (pkg in priorityPlatforms) {
            val decision = blockingPolicy.evaluate(
                packageName = pkg,
                isAppBlockingEnabled = cachedAppBlockingEnabledAtStartup,
                isFocusModeActive = false,
                isPlatformEnabled = true
            )
            assertFalse("App $pkg must NOT be blocked when started with master switch OFF", decision.shouldBlock)
            assertEquals("BlockingReason must be NOT_BLOCKED_FEATURE_DISABLED",
                BlockingReason.NOT_BLOCKED_FEATURE_DISABLED, decision.reason)
        }
    }

    @Test
    fun testStartupWithIndividualPlatformDisabledHonoredImmediately() {
        // Simulates cold service startup where Master Switch is ON, but YouTube and Instagram are disabled.
        // The policy evaluation must immediately honor the disabled platforms from the very first event.
        val disabledPlatforms = setOf("com.google.android.youtube", "com.instagram.android")
        val enabledPlatforms = setOf("com.facebook.katana", "com.snapchat.android")

        for (pkg in disabledPlatforms) {
            val decision = blockingPolicy.evaluate(
                packageName = pkg,
                isAppBlockingEnabled = true,
                isFocusModeActive = false,
                isPlatformEnabled = false // Persisted as disabled
            )
            assertFalse("Platform $pkg must NOT be blocked when configured as disabled at startup", decision.shouldBlock)
            assertEquals("BlockingReason must be NOT_BLOCKED_PLATFORM_DISABLED",
                BlockingReason.NOT_BLOCKED_PLATFORM_DISABLED, decision.reason)
        }

        for (pkg in enabledPlatforms) {
            val decision = blockingPolicy.evaluate(
                packageName = pkg,
                isAppBlockingEnabled = true,
                isFocusModeActive = false,
                isPlatformEnabled = true // Persisted as enabled
            )
            assertTrue("Platform $pkg must be blocked when configured as enabled at startup", decision.shouldBlock)
            assertEquals(BlockingReason.ALWAYS_REDIRECT_TO_CLEAN_WEB, decision.reason)
        }
    }

    @Test
    fun testPreloadFailureOrTimeoutDefaultsToSafeNonBlocking() {
        // When pre-load fails or times out, the service explicitly defaults cachedAppBlockingEnabled to false
        // and missing platform entries to false. This verifies that no app is falsely blocked under timeout/failure.
        val fallbackAppBlockingEnabled = false
        val allPlatforms = listOf(
            "com.google.android.youtube",
            "com.instagram.android",
            "com.facebook.katana",
            "com.snapchat.android"
        )

        for (pkg in allPlatforms) {
            // Case A: Master fallback is false
            val decisionA = blockingPolicy.evaluate(
                packageName = pkg,
                isAppBlockingEnabled = fallbackAppBlockingEnabled,
                isFocusModeActive = false,
                isPlatformEnabled = false
            )
            assertFalse("App $pkg must NOT be blocked under preload failure/timeout fallback", decisionA.shouldBlock)
            assertEquals(BlockingReason.NOT_BLOCKED_FEATURE_DISABLED, decisionA.reason)

            // Case B: Master is enabled later by flow, but platform is unconfirmed (false)
            val decisionB = blockingPolicy.evaluate(
                packageName = pkg,
                isAppBlockingEnabled = true,
                isFocusModeActive = false,
                isPlatformEnabled = false
            )
            assertFalse("App $pkg must NOT be blocked when platform config is unconfirmed", decisionB.shouldBlock)
            assertEquals(BlockingReason.NOT_BLOCKED_PLATFORM_DISABLED, decisionB.reason)
        }
    }
}
