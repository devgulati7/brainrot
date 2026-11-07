package com.antibrainrot.app.blocking

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import com.antibrainrot.app.AntiBrainrotApp
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.ui.blocking.BlockingActivity
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean

class AntiBrainrotAccessibilityService : AccessibilityService() {

    companion object {
        private val _isServiceRunningFlow = MutableStateFlow(false)
        val isServiceRunningFlow: StateFlow<Boolean> = _isServiceRunningFlow.asStateFlow()

        @Volatile
        var isServiceRunning: Boolean = false
            private set
    }

    private val blockingPolicy = BlockingPolicy()
    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.Default + serviceJob)

    @Volatile
    private var cachedAppBlockingEnabled: Boolean = false
    private val cachedPlatformEnabled = ConcurrentHashMap<PlatformId, Boolean>()
    @Volatile
    private var isPreloadSuccessful: Boolean = false
    @Volatile
    private var preloadDurationMillis: Long = -1L
    @Volatile
    private var lastBlockLaunchMillis = 0L

    private val isCacheInitialized = AtomicBoolean(false)
    private var preferencesCollectorJob: Job? = null
    private var platformCollectorJob: Job? = null

    @Volatile
    private var currentForegroundPackage: String? = null
    @Volatile
    private var currentForegroundPlatform: PlatformId? = null
    @Volatile
    private var foregroundSessionStartMillis: Long = 0L
    private var continuousMonitoringJob: Job? = null

    private val accumulatedSessionSeconds = ConcurrentHashMap<PlatformId, Long>()

    override fun onCreate() {
        super.onCreate()
        initCachedState()
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        isServiceRunning = true
        _isServiceRunningFlow.value = true
        initCachedState()
        Log.d("AntiBrainrotA11y", "Accessibility service connected and running.")
    }

    private fun initCachedState() {
        if (!isCacheInitialized.compareAndSet(false, true)) {
            Log.d("AntiBrainrotA11y", "initCachedState: Already initialized, skipping duplicate collector setup.")
            return
        }

        val app = applicationContext as? AntiBrainrotApp ?: return
        val startTime = System.currentTimeMillis()
        var preloadCompleted = false

        // 1. Synchronously pre-load initial values on IO thread to prevent startup races.
        // Explicitly handle timeout and failure: if pre-load times out or errors, fail open to false
        // so an allowed app (e.g. Master Switch OFF or platform disabled) is NEVER falsely blocked.
        try {
            val preloadSuccess = runBlocking(Dispatchers.IO) {
                withTimeoutOrNull(500) {
                    val initialPrefs = app.preferencesRepository.userPreferencesFlow.first()
                    cachedAppBlockingEnabled = initialPrefs.isAppBlockingEnabled

                    val initialConfigs = app.platformRepository.getAllConfigs().first()
                    initialConfigs.forEach { cfg ->
                        cachedPlatformEnabled[cfg.platformId] = cfg.enabled
                    }
                    true
                }
            }
            preloadCompleted = (preloadSuccess == true)
        } catch (e: Exception) {
            Log.e("AntiBrainrotA11y", "Pre-load failed with exception: ${e.message}", e)
            preloadCompleted = false
        }

        preloadDurationMillis = System.currentTimeMillis() - startTime
        isPreloadSuccessful = preloadCompleted

        if (preloadCompleted) {
            Log.d("AntiBrainrotA11y", "Pre-load completed in ${preloadDurationMillis}ms: isAppBlockingEnabled=$cachedAppBlockingEnabled, platformConfigs=$cachedPlatformEnabled")
        } else {
            // Explicit timeout or error fallback:
            cachedAppBlockingEnabled = false
            cachedPlatformEnabled.clear()
            Log.w("AntiBrainrotA11y", "Pre-load timed out or failed (${preloadDurationMillis}ms). Explicitly defaulted to non-blocking to prevent false blocks until live Flow updates.")
        }

        // 2. Launch persistent continuous observers for live runtime preference updates
        preferencesCollectorJob = serviceScope.launch {
            try {
                app.preferencesRepository.userPreferencesFlow.collect { prefs ->
                    cachedAppBlockingEnabled = prefs.isAppBlockingEnabled
                    Log.d("AntiBrainrotA11y", "Cached isAppBlockingEnabled updated: ${prefs.isAppBlockingEnabled}")
                }
            } catch (e: Exception) {
                if (e !is CancellationException) {
                    Log.e("AntiBrainrotA11y", "Error observing preferences", e)
                }
            }
        }
        platformCollectorJob = serviceScope.launch {
            try {
                app.platformRepository.getAllConfigs().collect { configs ->
                    configs.forEach { cfg ->
                        cachedPlatformEnabled[cfg.platformId] = cfg.enabled
                    }
                    Log.d("AntiBrainrotA11y", "Cached platform configs updated: $cachedPlatformEnabled")
                }
            } catch (e: Exception) {
                if (e !is CancellationException) {
                    Log.e("AntiBrainrotA11y", "Error observing platform configs", e)
                }
            }
        }
    }

    override fun onUnbind(intent: Intent?): Boolean {
        isServiceRunning = false
        _isServiceRunningFlow.value = false
        stopForegroundMonitoring()
        Log.d("AntiBrainrotA11y", "Accessibility service unbound.")
        return super.onUnbind(intent)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val eventType = event.eventType
        if (eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED &&
            eventType != AccessibilityEvent.TYPE_WINDOWS_CHANGED) {
            return
        }

        val packageName = event.packageName?.toString()
            ?: try { rootInActiveWindow?.packageName?.toString() } catch (e: Exception) { null }
            ?: return

        if (packageName == applicationContext.packageName) {
            // Anti-Brainrot itself is in foreground (BlockingActivity or MainActivity)
            stopForegroundMonitoring()
            return
        }

        val platformId = blockingPolicy.identifyPlatform(packageName)
        if (platformId == null) {
            // Non-supported app or launcher is in foreground
            stopForegroundMonitoring()
            return
        }

        Log.d("AntiBrainrotA11y", "Event from supported package: $packageName -> $platformId (type=$eventType)")

        // Synchronous In-Memory Policy Evaluation Fast Path:
        // Evaluates blocking policy synchronously in memory (<1ms evaluation latency) without yielding to coroutine hops or Room DB queries.
        val isBlockingEnabled = cachedAppBlockingEnabled
        val isPlatformEnabled = cachedPlatformEnabled[platformId] ?: false

        val shouldBlock = blockingPolicy.shouldBlock(
            packageName = packageName,
            isAppBlockingEnabled = isBlockingEnabled,
            isFocusModeActive = false,
            isPlatformEnabled = isPlatformEnabled,
            isDailyLimitExceeded = false
        )

        if (shouldBlock) {
            Log.d("AntiBrainrotA11y", "Instant blocking triggered for $packageName ($platformId)")
            stopForegroundMonitoring()

            // Asynchronously record blocked attempt
            val app = applicationContext as? AntiBrainrotApp
            if (app != null) {
                serviceScope.launch {
                    try {
                        app.usageRepository.recordBlockedAttempt(platformId, "Native app restricted")
                    } catch (e: Exception) {
                        Log.e("AntiBrainrotA11y", "Failed to record blocked attempt", e)
                    }
                }
            }

            launchBlockingActivity(platformId)
            return
        }

        // If not blocked (e.g. Master Switch is OFF or platform disabled), monitor usage
        handleSupportedPackageInForeground(packageName, platformId)
    }

    private fun launchBlockingActivity(platformId: PlatformId) {
        val now = System.currentTimeMillis()
        if (now - lastBlockLaunchMillis < 30L) {
            return
        }
        lastBlockLaunchMillis = now

        val intent = Intent(applicationContext, BlockingActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP or
                    Intent.FLAG_ACTIVITY_NO_ANIMATION or
                    Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
            putExtra(BlockingActivity.EXTRA_PLATFORM_ID, platformId.id)
            putExtra(BlockingActivity.EXTRA_REASON, "Native app restricted")
        }
        val options = android.app.ActivityOptions.makeCustomAnimation(applicationContext, 0, 0)
        startActivity(intent, options.toBundle())
    }

    private fun handleSupportedPackageInForeground(packageName: String, platformId: PlatformId) {
        val now = System.currentTimeMillis()
        if (currentForegroundPackage != packageName) {
            Log.d("AntiBrainrotA11y", "Switching foreground monitoring from $currentForegroundPackage to $packageName")
            stopForegroundMonitoring()
            currentForegroundPackage = packageName
            currentForegroundPlatform = platformId
            foregroundSessionStartMillis = now
            startContinuousMonitoring(packageName, platformId)
        } else {
            if (continuousMonitoringJob?.isActive != true) {
                Log.d("AntiBrainrotA11y", "Restarting inactive monitoring job for $packageName")
                startContinuousMonitoring(packageName, platformId)
            }
        }
    }

    private fun startContinuousMonitoring(packageName: String, platformId: PlatformId) {
        continuousMonitoringJob?.cancel()
        continuousMonitoringJob = serviceScope.launch {
            Log.d("AntiBrainrotA11y", "Starting continuous foreground monitoring for $packageName ($platformId)")
            try {
                val app = applicationContext as? AntiBrainrotApp ?: return@launch

                val initialUsages = app.usageRepository.getDailyUsageFlow().first()
                val nativeUsage = initialUsages.firstOrNull { it.platformId == platformId }?.usageSeconds ?: 0L
                val accumulated = accumulatedSessionSeconds[platformId] ?: 0L
                val baselineUsage = maxOf(nativeUsage, accumulated)
                val startMillis = foregroundSessionStartMillis

                while (currentForegroundPackage == packageName) {
                    val now = System.currentTimeMillis()
                    val prefs = app.preferencesRepository.userPreferencesFlow.first()
                    if (!prefs.isAppBlockingEnabled) {
                        Log.d("AntiBrainrotA11y", "Continuous monitoring: App blocking disabled")
                        break
                    }

                    val config = app.platformRepository.getConfig(platformId)
                    val isPlatformEnabled = config?.enabled ?: true
                    if (!isPlatformEnabled) {
                        Log.d("AntiBrainrotA11y", "Continuous monitoring: Platform $platformId disabled")
                        break
                    }

                    val isFocusActive = prefs.isFocusModeActive && (prefs.currentFocusEndTime > now)
                    val limitMinutes = config?.dailyLimitMinutes ?: 45
                    val effectiveUsageSeconds = blockingPolicy.calculateEffectiveUsageSeconds(
                        baselineUsageSeconds = baselineUsage,
                        foregroundSessionStartMillis = startMillis,
                        currentMillis = now
                    )
                    val isLimitExceeded = blockingPolicy.isLimitReached(effectiveUsageSeconds, limitMinutes)

                    val shouldBlock = blockingPolicy.shouldBlock(
                        packageName = packageName,
                        isAppBlockingEnabled = prefs.isAppBlockingEnabled,
                        isFocusModeActive = isFocusActive,
                        isPlatformEnabled = isPlatformEnabled,
                        isDailyLimitExceeded = isLimitExceeded
                    )

                    Log.d("AntiBrainrotA11y", "Continuous evaluation: pkg=$packageName, effectiveUsage=${effectiveUsageSeconds}s, limit=${limitMinutes * 60}s, isLimitExceeded=$isLimitExceeded, focusActive=$isFocusActive -> shouldBlock=$shouldBlock")

                    if (shouldBlock) {
                        val reason = "Native app restricted"
                        Log.d("AntiBrainrotA11y", "Continuous blocking triggered for $packageName ($reason)")
                        app.usageRepository.recordBlockedAttempt(platformId, reason)
                        launchBlockingActivity(platformId)
                        break
                    }

                    delay(1000L)
                }
            } catch (e: Exception) {
                if (e !is CancellationException) {
                    Log.e("AntiBrainrotA11y", "Error in continuous monitoring for $packageName", e)
                }
            }
        }
    }

    private fun stopForegroundMonitoring() {
        val pkg = currentForegroundPackage
        val platform = currentForegroundPlatform
        val start = foregroundSessionStartMillis
        if (pkg != null && platform != null && start > 0) {
            val sessionElapsed = maxOf(0L, (System.currentTimeMillis() - start) / 1000L)
            if (sessionElapsed > 0) {
                accumulatedSessionSeconds.compute(platform) { _, current -> (current ?: 0L) + sessionElapsed }
                Log.d("AntiBrainrotA11y", "Recorded $sessionElapsed s of continuous foreground usage for $pkg (accumulated=${accumulatedSessionSeconds[platform]}s)")
            }
        }
        currentForegroundPackage = null
        currentForegroundPlatform = null
        foregroundSessionStartMillis = 0L
        continuousMonitoringJob?.cancel()
        continuousMonitoringJob = null
    }

    override fun onDestroy() {
        super.onDestroy()
        isServiceRunning = false
        _isServiceRunningFlow.value = false
        stopForegroundMonitoring()
        preferencesCollectorJob?.cancel()
        preferencesCollectorJob = null
        platformCollectorJob?.cancel()
        platformCollectorJob = null
        isCacheInitialized.set(false)
        serviceJob.cancel()
    }

    override fun onInterrupt() {
        stopForegroundMonitoring()
    }
}
