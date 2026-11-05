package com.antibrainrot.app.data.system

import android.app.usage.UsageStatsManager
import android.content.Context
import com.antibrainrot.app.domain.diagnostics.AppDiagnostics
import com.antibrainrot.app.domain.diagnostics.DiagnosticEvent
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.domain.model.PlatformMeta

interface NativeUsageProvider {
    fun isAvailable(): Boolean
    fun queryUsageSeconds(startOfDayMillis: Long, endOfDayMillis: Long): Map<PlatformId, Long>
}

class AndroidNativeUsageProvider(
    private val context: Context,
    private val diagnostics: AppDiagnostics = AppDiagnostics.instance
) : NativeUsageProvider {

    override fun isAvailable(): Boolean {
        val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
        if (usageStatsManager == null) {
            diagnostics.record(DiagnosticEvent.NativeUsageUnavailable("UsageStatsManager system service null"))
            return false
        }
        val now = System.currentTimeMillis()
        val stats = try {
            usageStatsManager.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, now - 60_000L, now)
        } catch (e: Exception) {
            diagnostics.record(DiagnosticEvent.NativeUsageUnavailable("queryUsageStats failed: ${e.message}"))
            null
        }
        return !stats.isNullOrEmpty()
    }

    override fun queryUsageSeconds(startOfDayMillis: Long, endOfDayMillis: Long): Map<PlatformId, Long> {
        val result = mutableMapOf<PlatformId, Long>()
        try {
            val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            if (usageStatsManager == null) {
                diagnostics.record(DiagnosticEvent.NativeUsageUnavailable("UsageStatsManager not found"))
                return result
            }

            val stats = usageStatsManager.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY,
                startOfDayMillis,
                endOfDayMillis
            )
            if (stats.isNullOrEmpty()) {
                diagnostics.record(DiagnosticEvent.NativeUsageUnavailable("No usage stats returned for day range"))
                return result
            }

            for (platformId in PlatformId.values()) {
                val meta = PlatformMeta.forId(platformId)
                val platformStats = stats.filter { meta.allPackageNames.contains(it.packageName) }
                if (platformStats.isNotEmpty()) {
                    val totalTimeInForegroundSeconds = platformStats.sumOf { it.totalTimeInForeground / 1000L }
                    result[platformId] = totalTimeInForegroundSeconds
                }
            }
        } catch (e: Exception) {
            diagnostics.record(DiagnosticEvent.NativeUsageUnavailable("Exception while reading usage stats: ${e.message}"))
        }
        return result
    }
}
