package com.antibrainrot.app.ui.browser

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import android.view.ViewGroup
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import com.antibrainrot.app.browser.BrowserCallbacks
import com.antibrainrot.app.browser.FilteringBridgeHandler
import com.antibrainrot.app.browser.SafeWebChromeClient
import com.antibrainrot.app.browser.SafeWebViewClient
import com.antibrainrot.app.domain.model.PlatformOrigins
import com.antibrainrot.app.filtering.FilterEngine
import com.antibrainrot.app.security.WebViewSecurityConfig
import com.antibrainrot.app.ui.theme.BlueBorder
import com.antibrainrot.app.ui.theme.BlueContainer
import com.antibrainrot.app.ui.theme.BrandSky
import com.antibrainrot.app.ui.theme.CanvasWarm
import com.antibrainrot.app.ui.theme.EvergreenPrimary
import com.antibrainrot.app.ui.theme.InkPrimary
import com.antibrainrot.app.ui.theme.InkSecondary
import com.antibrainrot.app.ui.theme.InkTertiary
import com.antibrainrot.app.ui.theme.LineDivider
import com.antibrainrot.app.ui.theme.OnEvergreen
import com.antibrainrot.app.ui.theme.SageLine
import com.antibrainrot.app.ui.theme.SageTint
import com.antibrainrot.app.ui.theme.Slate700
import com.antibrainrot.app.ui.theme.Slate900
import com.antibrainrot.app.ui.theme.SurfaceClean
import com.antibrainrot.app.ui.theme.SurfaceSubtle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserScreen(
    viewModel: BrowserViewModel,
    filterEngine: FilterEngine,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Observe Activity/Screen lifecycle to pause usage tracking on backgrounding
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.onSessionResumed()
                Lifecycle.Event.ON_PAUSE -> viewModel.onSessionPaused()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.onSessionPaused()
        }
    }

    // Intercept hardware / gesture back button to navigate WebView back
    BackHandler {
        if (webViewRef?.canGoBack() == true) {
            webViewRef?.goBack()
        } else {
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = state.meta.displayName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = InkPrimary
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(
                                            color = if (state.isFilteringEnabled) EvergreenPrimary else InkTertiary,
                                            shape = CircleShape
                                        )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (state.isFilteringEnabled) {
                                        "Filtering active (${state.filterStatus.elementsHiddenCount} hidden)"
                                    } else "Filtering off",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 11.sp,
                                    color = if (state.isFilteringEnabled) EvergreenPrimary else InkSecondary
                                )
                            }
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = {
                            viewModel.recordSessionEnd()
                            onNavigateBack()
                        }) {
                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = "Dashboard",
                                tint = InkPrimary
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { webViewRef?.goBack() },
                            enabled = state.canGoBack
                        ) {
                            Icon(
                                Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = if (state.canGoBack) InkPrimary else InkTertiary
                            )
                        }
                        IconButton(
                            onClick = { webViewRef?.goForward() },
                            enabled = state.canGoForward
                        ) {
                            Icon(
                                Icons.Default.ArrowForward,
                                contentDescription = "Forward",
                                tint = if (state.canGoForward) InkPrimary else InkTertiary
                            )
                        }
                        IconButton(onClick = { webViewRef?.reload() }) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = "Reload",
                                tint = InkPrimary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = CanvasWarm
                    )
                )

                // Loading progress bar in forest evergreen
                if (state.isLoading) {
                    LinearProgressIndicator(
                        progress = state.progress / 100f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp),
                        color = EvergreenPrimary,
                        trackColor = SurfaceSubtle
                    )
                }
            }
        },
        containerColor = CanvasWarm
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Android WebView
            AndroidView(
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )

                        WebViewSecurityConfig.applySafeSettings(this, viewModel.platformId)

                        // Origin-restricted secure WebMessageListener bridge (AndroidX WebKit)
                        if (WebViewFeature.isFeatureSupported(WebViewFeature.WEB_MESSAGE_LISTENER)) {
                            val allowedOrigins = PlatformOrigins.getOriginsForPlatform(viewModel.platformId)
                            val bridgeHandler = FilteringBridgeHandler(
                                allowedOrigins = allowedOrigins,
                                onValidCountReceived = { count ->
                                    post {
                                        viewModel.onFilteringApplied(count)
                                    }
                                },
                                onBlockedRouteReceived = { feedName, _ ->
                                    post {
                                        viewModel.onRouteBlocked(feedName, viewModel.meta.startUrl)
                                    }
                                }
                            )
                            try {
                                WebViewCompat.addWebMessageListener(
                                    this,
                                    "AntiBrainrotBridge",
                                    allowedOrigins,
                                    WebViewCompat.WebMessageListener { _, message, sourceOrigin, isMainFrame, _ ->
                                        bridgeHandler.handleMessage(
                                            messageData = message.data,
                                            sourceOrigin = sourceOrigin.toString(),
                                            isMainFrame = isMainFrame
                                        )
                                    }
                                )
                                Log.d("AntiBrainrotBridge", "Registered secure WebMessageListener for ${viewModel.platformId} on origins: $allowedOrigins")
                            } catch (e: Exception) {
                                Log.e("AntiBrainrotBridge", "Failed to register WebMessageListener", e)
                            }
                        } else {
                            Log.w("AntiBrainrotBridge", "WEB_MESSAGE_LISTENER not supported on this device; diagnostics bridge disabled.")
                        }

                        webChromeClient = SafeWebChromeClient(
                            onProgressChanged = { progress ->
                                viewModel.onLoadingChanged(progress < 100, progress)
                            },
                            onTitleReceived = { title ->
                                viewModel.onTitleChanged(title)
                            }
                        )

                        webViewClient = SafeWebViewClient(
                            platformId = viewModel.platformId,
                            filterEngine = filterEngine,
                            getRules = { viewModel.rules },
                            isFilteringEnabled = { viewModel.uiState.value.isFilteringEnabled },
                            allowedDirectUrl = viewModel.initialRequestedUrl,
                            callbacks = object : BrowserCallbacks {
                                override fun onLoadingChanged(isLoading: Boolean, progress: Int) {
                                    viewModel.onLoadingChanged(isLoading, progress)
                                }

                                override fun onTitleChanged(title: String) {
                                    viewModel.onTitleChanged(title)
                                }

                                override fun onUrlChanged(url: String) {
                                    viewModel.onUrlChanged(url, canGoBack(), canGoForward())
                                }

                                override fun onRouteBlocked(feedName: String, fallbackUrl: String) {
                                    viewModel.onRouteBlocked(feedName, fallbackUrl)
                                }

                                override fun onUnapprovedDomainNavigation(url: String) {
                                    viewModel.onUnapprovedDomainNavigation(url)
                                }

                                override fun onErrorReceived(
                                    errorCode: Int,
                                    description: String,
                                    failingUrl: String
                                ) {
                                    viewModel.onErrorReceived(errorCode, description, failingUrl)
                                }

                                override fun onSslErrorReceived(errorDescription: String) {
                                    viewModel.onSslErrorReceived(errorDescription)
                                }

                                override fun onFilteringApplied(hiddenCount: Int, isDegraded: Boolean) {
                                    viewModel.onFilteringApplied(hiddenCount, isDegraded)
                                }

                                override fun onPageInteractive() {
                                    viewModel.onPageInteractive()
                                }
                            }
                        )

                        loadUrl(state.currentUrl)
                        webViewRef = this
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Blocked Route Interception Overlay (Calm Mindful Shield)
            state.blockedRouteInfo?.let { (feedName, fallbackUrl) ->
                BlockedRouteShield(
                    feedName = feedName,
                    onReturnToFeed = {
                        viewModel.dismissBlockedRoute()
                        webViewRef?.loadUrl(fallbackUrl)
                    },
                    onReturnToDashboard = {
                        viewModel.recordSessionEnd()
                        onNavigateBack()
                    },
                    onPlayMatiksClicked = {
                        viewModel.dismissBlockedRoute()
                    }
                )
            }

            // Network Error View
            state.errorMessage?.let { errorMsg ->
                ErrorStateView(
                    message = errorMsg,
                    onRetry = {
                        webViewRef?.reload()
                    },
                    onGoHome = {
                        webViewRef?.loadUrl(state.meta.startUrl)
                    }
                )
            }

            // Unapproved Domain Alert Dialog
            state.unapprovedDomainUrl?.let { unapprovedUrl ->
                AlertDialog(
                    onDismissRequest = { viewModel.dismissUnapprovedDomain() },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, contentDescription = null, tint = InkSecondary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("External Link", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = InkPrimary)
                        }
                    },
                    text = {
                        Text(
                            text = "This link leads to an external website outside of ${state.meta.displayName}:\n\n$unapprovedUrl\n\nWould you like to open it in your default system browser?",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp, lineHeight = 18.sp),
                            color = InkSecondary
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                viewModel.dismissUnapprovedDomain()
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(unapprovedUrl))
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    // Ignore if no handler
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EvergreenPrimary,
                                contentColor = OnEvergreen
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Open in Browser", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = OnEvergreen)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.dismissUnapprovedDomain() }) {
                            Text("Cancel", color = InkSecondary)
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    containerColor = SurfaceClean,
                    titleContentColor = InkPrimary,
                    textContentColor = InkSecondary
                )
            }
        }
    }
}

@Composable
fun BlockedRouteShield(
    feedName: String,
    onReturnToFeed: () -> Unit,
    onReturnToDashboard: () -> Unit,
    onPlayMatiksClicked: () -> Unit = {}
) {
    val context = LocalContext.current
    val onPlayMatiks: () -> Unit = {
        val pm = context.packageManager
        val launchIntent = (pm.getLaunchIntentForPackage("com.matiks.app")
            ?: Intent(Intent.ACTION_MAIN).apply {
                setClassName("com.matiks.app", "com.matiks.app.MainActivityDefault")
                addCategory(Intent.CATEGORY_LAUNCHER)
            }).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
        try {
            context.startActivity(launchIntent)
            onPlayMatiksClicked()
        } catch (e: Exception) {
            Log.e("BlockedRouteShield", "Failed to launch Matiks app", e)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate900.copy(alpha = 0.55f))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, LineDivider, RoundedCornerShape(20.dp)),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceClean),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(BlueContainer, CircleShape)
                        .border(1.dp, BlueBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = BrandSky,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(9999.dp),
                    color = BlueContainer,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BlueBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(BrandSky, CircleShape)
                        )
                        Text(
                            text = "Next Reel Blocked",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold),
                            color = BrandSky
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Reels are blocked",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    ),
                    color = Slate900,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "You watched your shared Reel. Endless scrolling to subsequent Reels is blocked to protect your focus.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp
                    ),
                    textAlign = TextAlign.Center,
                    color = Slate700
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Primary Button: Open Matiks (52dp height, 16dp radius, Sky 600)
                Button(
                    onClick = onPlayMatiks,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandSky,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = "Open Matiks",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Choose a 1-minute duel or math challenge",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onReturnToFeed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, LineDivider),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SurfaceClean,
                        contentColor = Slate900
                    )
                ) {
                    Text(
                        text = "Return to Platform Feed",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        color = Slate900
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onReturnToDashboard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, LineDivider),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SurfaceClean,
                        contentColor = Slate700
                    )
                ) {
                    Text(
                        text = "Back to Dashboard",
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = Slate700
                    )
                }
            }
        }
    }
}

@Composable
fun ErrorStateView(
    message: String,
    onRetry: () -> Unit,
    onGoHome: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasWarm)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceClean),
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, LineDivider)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(SurfaceSubtle, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = InkSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Connection Error",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 17.sp
                    ),
                    color = InkPrimary
                )

                Spacer(modifier = Modifier.height(5.dp))

                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp
                    ),
                    textAlign = TextAlign.Center,
                    color = InkSecondary
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onRetry,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EvergreenPrimary,
                        contentColor = OnEvergreen
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Retry", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = OnEvergreen)
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onGoHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, LineDivider),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = InkPrimary)
                ) {
                    Text("Load Home", color = InkPrimary, fontSize = 12.5.sp)
                }
            }
        }
    }
}
