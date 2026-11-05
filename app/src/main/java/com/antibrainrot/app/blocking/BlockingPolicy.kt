package com.antibrainrot.app.blocking

import com.antibrainrot.app.domain.model.PlatformCatalog
import com.antibrainrot.app.domain.model.PlatformId

enum class BlockingReason {
    FOCUS_MODE_ACTIVE,
    DAILY_LIMIT_EXCEEDED,
    ALWAYS_REDIRECT_TO_CLEAN_WEB,
    NOT_BLOCKED_FEATURE_DISABLED,
    NOT_BLOCKED_UNSUPPORTED_PACKAGE,
    NOT_BLOCKED_PLATFORM_DISABLED,
    NOT_BLOCKED_WITHIN_LIMITS
}

data class BlockingDecision(
    val shouldBlock: Boolean,
    val reason: BlockingReason
)

class BlockingPolicy {

    fun identifyPlatform(packageName: String): PlatformId? {
        return PlatformCatalog.findPlatformByPackage(packageName)
    }

    @Suppress("UNUSED_PARAMETER")
    fun evaluate(
        packageName: String,
        isAppBlockingEnabled: Boolean,
        isFocusModeActive: Boolean = false,
        isPlatformEnabled: Boolean = true,
        isDailyLimitExceeded: Boolean = false,
        alwaysRedirectNativeToWeb: Boolean = true
    ): BlockingDecision {
        if (!isAppBlockingEnabled) {
            return BlockingDecision(false, BlockingReason.NOT_BLOCKED_FEATURE_DISABLED)
        }

        if (identifyPlatform(packageName) == null) {
            return BlockingDecision(false, BlockingReason.NOT_BLOCKED_UNSUPPORTED_PACKAGE)
        }

        if (!isPlatformEnabled) {
            return BlockingDecision(false, BlockingReason.NOT_BLOCKED_PLATFORM_DISABLED)
        }

        // TODO: Focus Mode native-app blocking logic temporarily disconnected per product requirements.
        // Focus Mode may be reconsidered later; do not delete its code.
        // Session tracking, repository data, and Focus Mode UI remain intact.
        /*
        if (isFocusModeActive) {
            return BlockingDecision(true, BlockingReason.FOCUS_MODE_ACTIVE)
        }
        */

        // TODO: Daily usage limit native-app blocking logic disconnected per product requirements.
        // Usage tracking, statistics, and DailyUsage calculations remain active for user metrics,
        // but native app blocking no longer depends on whether daily limits are exceeded.
        /*
        if (isDailyLimitExceeded) {
            return BlockingDecision(true, BlockingReason.DAILY_LIMIT_EXCEEDED)
        }
        */

        // When native-app blocking (master switch) is enabled, native apps are restricted at all times in favor of clean filtered web.
        if (alwaysRedirectNativeToWeb) {
            return BlockingDecision(true, BlockingReason.ALWAYS_REDIRECT_TO_CLEAN_WEB)
        }

        return BlockingDecision(false, BlockingReason.NOT_BLOCKED_WITHIN_LIMITS)
    }

    fun shouldBlock(
        packageName: String,
        isAppBlockingEnabled: Boolean,
        isFocusModeActive: Boolean = false,
        isPlatformEnabled: Boolean = true,
        isDailyLimitExceeded: Boolean = false
    ): Boolean {
        return evaluate(
            packageName = packageName,
            isAppBlockingEnabled = isAppBlockingEnabled,
            isFocusModeActive = isFocusModeActive,
            isPlatformEnabled = isPlatformEnabled,
            isDailyLimitExceeded = isDailyLimitExceeded,
            alwaysRedirectNativeToWeb = true
        ).shouldBlock
    }

    fun calculateEffectiveUsageSeconds(
        baselineUsageSeconds: Long,
        foregroundSessionStartMillis: Long,
        currentMillis: Long
    ): Long {
        val elapsedSeconds = maxOf(0L, (currentMillis - foregroundSessionStartMillis) / 1000L)
        return baselineUsageSeconds + elapsedSeconds
    }

    fun isLimitReached(usageSeconds: Long, dailyLimitMinutes: Int): Boolean {
        val limitSeconds = dailyLimitMinutes.coerceAtLeast(1) * 60L
        return usageSeconds >= limitSeconds
    }
}
