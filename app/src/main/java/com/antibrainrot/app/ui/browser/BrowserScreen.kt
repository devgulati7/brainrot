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
import com.antibrainrot.app.ui.theme.Mint300
import com.antibrainrot.app.ui.theme.Mint400
import com.antibrainrot.app.ui.theme.MintBorder
import com.antibrainrot.app.ui.theme.MintContainer
import com.antibrainrot.app.ui.theme.OnMint
import com.antibrainrot.app.ui.theme.Slate200
import com.antibrainrot.app.ui.theme.Slate300
import com.antibrainrot.app.ui.theme.Slate400
import com.antibrainrot.app.ui.theme.Slate50
import com.antibrainrot.app.ui.theme.Slate700
import com.antibrainrot.app.ui.theme.Slate800
import com.antibrainrot.app.ui.theme.Slate850
import com.antibrainrot.app.ui.theme.Slate900
import com.antibrainrot.app.ui.theme.Slate950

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
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = Slate50
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(
                                            color = if (state.isFilteringEnabled) Mint400 else Slate400,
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
                                    color = if (state.isFilteringEnabled) Mint300 else Slate400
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
                                tint = Slate200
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
                                tint = if (state.canGoBack) Slate200 else Slate700
                            )
                        }
                        IconButton(
                            onClick = { webViewRef?.goForward() },
                            enabled = state.canGoForward
                        ) {
                            Icon(
                                Icons.Default.ArrowForward,
                                contentDescription = "Forward",
                                tint = if (state.canGoForward) Slate200 else Slate700
                            )
                        }
                        IconButton(onClick = { webViewRef?.reload() }) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = "Reload",
                                tint = Slate200
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Slate900
                    )
                )

                // Loading progress bar in soft signature mint
                if (state.isLoading) {
                    LinearProgressIndicator(
                        progress = state.progress / 100f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp),
                        color = Mint400,
                        trackColor = Slate800
                    )
                }
            }
        },
        containerColor = Slate900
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
                            Icon(Icons.Default.Warning, contentDescription = null, tint = Slate400)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("External Link", fontWeight = FontWeight.Bold, color = Slate50)
                        }
                    },
                    text = {
                        Text(
                            text = "This link leads to an external website outside of ${state.meta.displayName}:\n\n$unapprovedUrl\n\nWould you like to open it in your default system browser?",
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                            color = Slate300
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
                                containerColor = Mint400,
                                contentColor = OnMint
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Open in Browser", fontWeight = FontWeight.Bold, color = OnMint)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.dismissUnapprovedDomain() }) {
                            Text("Cancel", color = Slate400)
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    containerColor = Slate850,
                    titleContentColor = Slate50,
                    textContentColor = Slate300
                )
            }
        }
    }
}

@Composable
fun BlockedRouteShield(
    feedName: String,
    onReturnToFeed: () -> Unit,
    onReturnToDashboard: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Slate950.copy(alpha = 0.94f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Slate850),
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Slate700)
        ) {
            Column(
                modifier = Modifier.padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(MintContainer, CircleShape)
                        .border(1.dp, MintBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = Mint400,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .background(MintContainer, RoundedCornerShape(8.dp))
                        .border(1.dp, MintBorder, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Distraction Feed Shielded",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Mint300
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Feed Intercepted",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Slate50
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "$feedName feed was filtered out to protect your attention. You can return to the platform home to browse normal posts, search, and videos intentionally.",
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                    textAlign = TextAlign.Center,
                    color = Slate300
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onReturnToFeed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Mint400,
                        contentColor = OnMint
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Return to Platform Feed", fontWeight = FontWeight.Bold, color = OnMint)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onReturnToDashboard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate700),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Slate300)
                ) {
                    Text("Back to Dashboard", color = Slate300)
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
            .background(Slate900)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Slate850),
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Slate700)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(26.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(Slate800, CircleShape)
                        .border(1.dp, Slate700, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = Slate400,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Connection Error",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Slate50
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                    textAlign = TextAlign.Center,
                    color = Slate400
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onRetry,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Mint400,
                        contentColor = OnMint
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Retry", fontWeight = FontWeight.Bold, color = OnMint)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onGoHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate700),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Slate300)
                ) {
                    Text("Load Home", color = Slate300)
                }
            }
        }
    }
}
