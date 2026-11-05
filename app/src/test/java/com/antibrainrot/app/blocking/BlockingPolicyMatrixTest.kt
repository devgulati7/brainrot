package com.antibrainrot.app.blocking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class BlockingPolicyMatrixTest {

    private lateinit var policy: BlockingPolicy
    private val targetPackage = "com.google.android.youtube"

    @Before
    fun setup() {
        policy = BlockingPolicy()
    }

    @Test
    fun testAllCombinationsMatrix() {
        val booleans = listOf(false, true)

        for (appBlocking in booleans) {
            for (focusMode in booleans) {
                for (platformEnabled in booleans) {
                    for (limitExceeded in booleans) {
                        val decisionDefault = policy.evaluate(
                            packageName = targetPackage,
                            isAppBlockingEnabled = appBlocking,
                            isFocusModeActive = focusMode,
                            isPlatformEnabled = platformEnabled,
                            isDailyLimitExceeded = limitExceeded,
                            alwaysRedirectNativeToWeb = true
                        )

                        val decisionSoft = policy.evaluate(
                            packageName = targetPackage,
                            isAppBlockingEnabled = appBlocking,
                            isFocusModeActive = focusMode,
                            isPlatformEnabled = platformEnabled,
                            isDailyLimitExceeded = limitExceeded,
                            alwaysRedirectNativeToWeb = false
                        )

                        if (!appBlocking) {
                            assertFalse("When app blocking disabled, should never block", decisionDefault.shouldBlock)
                            assertEquals(BlockingReason.NOT_BLOCKED_FEATURE_DISABLED, decisionDefault.reason)
                            assertFalse(decisionSoft.shouldBlock)
                        } else if (!platformEnabled) {
                            assertFalse("When platform toggle disabled, should not block", decisionDefault.shouldBlock)
                            assertEquals(BlockingReason.NOT_BLOCKED_PLATFORM_DISABLED, decisionDefault.reason)
                            assertFalse(decisionSoft.shouldBlock)
                        } else {
                            // Focus Mode and Daily Limits are disconnected per product requirements.
                            // When master app blocking is on, native apps are always blocked in favor of clean web.
                            assertTrue("Master app blocking must block regardless of focus mode or limits", decisionDefault.shouldBlock)
                            assertEquals(BlockingReason.ALWAYS_REDIRECT_TO_CLEAN_WEB, decisionDefault.reason)

                            assertFalse("When alwaysRedirectNativeToWeb is false and disconnected from focus/limits, allow", decisionSoft.shouldBlock)
                            assertEquals(BlockingReason.NOT_BLOCKED_WITHIN_LIMITS, decisionSoft.reason)
                        }
                    }
                }
            }
        }
    }

    @Test
    fun testUnsupportedPackageReturnsUnsupportedReason() {
        val decision = policy.evaluate(
            packageName = "com.unrelated.calculator",
            isAppBlockingEnabled = true,
            isFocusModeActive = true,
            isPlatformEnabled = true,
            isDailyLimitExceeded = true
        )
        assertFalse(decision.shouldBlock)
        assertEquals(BlockingReason.NOT_BLOCKED_UNSUPPORTED_PACKAGE, decision.reason)
    }
}
