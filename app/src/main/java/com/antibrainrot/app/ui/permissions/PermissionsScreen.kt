package com.antibrainrot.app.ui.permissions

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.antibrainrot.app.blocking.AntiBrainrotAccessibilityService
import com.antibrainrot.app.blocking.PermissionManager
import com.antibrainrot.app.ui.theme.BlueBorder
import com.antibrainrot.app.ui.theme.BlueContainer
import com.antibrainrot.app.ui.theme.BrandSky
import com.antibrainrot.app.ui.theme.CanvasSlate
import com.antibrainrot.app.ui.theme.LineDivider
import com.antibrainrot.app.ui.theme.Slate400
import com.antibrainrot.app.ui.theme.Slate500
import com.antibrainrot.app.ui.theme.Slate700
import com.antibrainrot.app.ui.theme.Slate900
import com.antibrainrot.app.ui.theme.StatusAmberBg
import com.antibrainrot.app.ui.theme.StatusAmberBorder
import com.antibrainrot.app.ui.theme.StatusAmberText
import com.antibrainrot.app.ui.theme.StatusGreenBg
import com.antibrainrot.app.ui.theme.StatusGreenBorder
import com.antibrainrot.app.ui.theme.StatusGreenText
import com.antibrainrot.app.ui.theme.SurfaceClean
import com.antibrainrot.app.ui.theme.SurfaceSubtle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionsScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var isA11yActive by remember {
        mutableStateOf(PermissionManager.isAccessibilityServiceEnabled(context, AntiBrainrotAccessibilityService::class.java))
    }
    var hasUsageStats by remember {
        mutableStateOf(PermissionManager.hasUsageStatsPermission(context))
    }

    // Refresh permission statuses when returning from system settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isA11yActive = PermissionManager.isAccessibilityServiceEnabled(context, AntiBrainrotAccessibilityService::class.java)
                hasUsageStats = PermissionManager.hasUsageStatsPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Protection Setup",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        ),
                        color = Slate900
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Slate900
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CanvasSlate
                )
            )
        },
        containerColor = CanvasSlate
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Intro message (Clear hierarchy, 24sp bold title, Slate 700 body)
            item {
                Column(modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)) {
                    Text(
                        text = "Set your boundary",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            lineHeight = 30.sp
                        ),
                        color = Slate900
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Anti-Brainrot redirects selected apps to their clean, short-form-free web versions so you stay in control of your attention.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        ),
                        color = Slate700
                    )
                }
            }

            // Step 1: Accessibility Service (Essential for App Redirection)
            item {
                PermissionStepCard(
                    stepNumber = "1",
                    title = "App Redirection",
                    subtitle = "Required to detect and redirect apps",
                    isCompleted = isA11yActive,
                    badgeText = if (isA11yActive) "ACTIVE" else "STEP 1 OF 2",
                    isBadgePending = !isA11yActive,
                    whyText = "When you tap an app like Instagram or YouTube, this service seamlessly opens its clean web version instead.",
                    whatItEnablesText = "Real-time redirection without deleting or disabling your apps.",
                    privacyText = "Detects only the foreground app package name to trigger redirection. All processing stays strictly on-device—no screen content or personal data is collected or transmitted.",
                    actionButtonText = if (isA11yActive) "Configured in Settings" else "Turn On in Accessibility Settings",
                    instructionsText = "Settings > Accessibility > Downloaded Apps > Anti-Brainrot > Toggle ON",
                    onActionClick = {
                        context.startActivity(PermissionManager.getAccessibilitySettingsIntent())
                    }
                )
            }

            // Step 2: Usage Access (Insights & Awareness)
            item {
                PermissionStepCard(
                    stepNumber = "2",
                    title = "Time Insights",
                    subtitle = "Optional awareness metrics",
                    isCompleted = hasUsageStats,
                    badgeText = if (hasUsageStats) "ACTIVE" else "OPTIONAL",
                    isBadgePending = false,
                    whyText = "Records daily time spent across platforms so you can see your focus trends and celebrate your progress.",
                    whatItEnablesText = "Daily usage statistics and time-saved insights.",
                    privacyText = "Calculated strictly on-device using Android's system usage stats.",
                    actionButtonText = if (hasUsageStats) "Usage Access Granted" else "Enable Usage Access",
                    instructionsText = "Settings > Apps > Special app access > Usage access > Anti-Brainrot > Allow",
                    onActionClick = {
                        context.startActivity(PermissionManager.getUsageStatsSettingsIntent())
                    }
                )
            }

            // Ready Confirmation Banner (When Accessibility is Enabled)
            if (isA11yActive) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BlueBorder, RoundedCornerShape(20.dp)),
                        colors = CardDefaults.cardColors(containerColor = BlueContainer),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(SurfaceClean, CircleShape)
                                    .border(1.dp, BlueBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = BrandSky,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Protection is Ready",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp
                                ),
                                color = Slate900
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Your boundaries are active. YouTube, Instagram, Facebook, and Snapchat will now open through your filtered experience.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp
                                ),
                                color = Slate700,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = onNavigateBack,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = BrandSky,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = "Return to Home",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionStepCard(
    stepNumber: String,
    title: String,
    subtitle: String,
    isCompleted: Boolean,
    badgeText: String,
    isBadgePending: Boolean,
    whyText: String,
    whatItEnablesText: String,
    privacyText: String,
    actionButtonText: String,
    instructionsText: String,
    onActionClick: () -> Unit
) {
    // Bento card: 20dp corner radius, pure white #FFFFFF, 1px solid #E2E8F0, 18dp padding
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = LineDivider,
                shape = RoundedCornerShape(20.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = SurfaceClean
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(
                                color = if (isCompleted) StatusGreenBg else SurfaceSubtle,
                                shape = CircleShape
                            )
                            .border(
                                width = 1.dp,
                                color = if (isCompleted) StatusGreenBorder else LineDivider,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = StatusGreenText,
                                modifier = Modifier.size(15.dp)
                            )
                        } else {
                            Text(
                                text = stepNumber,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                ),
                                color = Slate700
                            )
                        }
                    }
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            ),
                            color = Slate900
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp
                            ),
                            color = Slate500
                        )
                    }
                }

                // Capsule Pill Badge with 6px Dot
                val (badgeBg, badgeBorder, badgeTextColor, dotColor) = when {
                    isCompleted -> StepBadgeColors(StatusGreenBg, StatusGreenBorder, StatusGreenText, StatusGreenText)
                    isBadgePending -> StepBadgeColors(StatusAmberBg, StatusAmberBorder, StatusAmberText, StatusAmberText)
                    else -> StepBadgeColors(SurfaceSubtle, LineDivider, Slate500, Slate400)
                }

                Surface(
                    shape = RoundedCornerShape(9999.dp),
                    color = badgeBg,
                    border = androidx.compose.foundation.BorderStroke(1.dp, badgeBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(dotColor, CircleShape)
                        )
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = badgeTextColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Explanation Bento Box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CanvasSlate, RoundedCornerShape(14.dp))
                    .border(1.dp, LineDivider, RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExplanationBullet(
                    label = "WHY IT'S NEEDED",
                    description = whyText
                )
                ExplanationBullet(
                    label = "WHAT IT ENABLES",
                    description = whatItEnablesText
                )
                ExplanationBullet(
                    label = "PRIVACY PROMISE",
                    description = privacyText,
                    isHighlight = true
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (!isCompleted) {
                // Settings Breadcrumb guide
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceSubtle, RoundedCornerShape(10.dp))
                        .border(1.dp, LineDivider, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = instructionsText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = Slate500
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Primary CTA (52dp height, 16dp radius, Sky 600, 15sp Bold white text, 8dp gap)
                Button(
                    onClick = onActionClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandSky,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = actionButtonText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                }
            } else {
                // Completed State Container (52dp height, 16dp radius, clean status green tint)
                Surface(
                    onClick = onActionClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = StatusGreenBg,
                    border = androidx.compose.foundation.BorderStroke(1.dp, StatusGreenBorder)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = StatusGreenText,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = actionButtonText,
                            color = StatusGreenText,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExplanationBullet(
    label: String,
    description: String,
    isHighlight: Boolean = false
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            ),
            color = if (isHighlight) BrandSky else Slate500
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 13.sp,
                lineHeight = 18.5.sp
            ),
            color = Slate700
        )
    }
}

private data class StepBadgeColors(
    val bg: Color,
    val border: Color,
    val text: Color,
    val dot: Color
)
