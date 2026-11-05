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
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.antibrainrot.app.blocking.AntiBrainrotAccessibilityService
import com.antibrainrot.app.blocking.PermissionManager
import com.antibrainrot.app.ui.theme.EvergreenPrimary
import com.antibrainrot.app.ui.theme.GraySecondary
import com.antibrainrot.app.ui.theme.InkPrimary
import com.antibrainrot.app.ui.theme.IvoryBackground
import com.antibrainrot.app.ui.theme.IvoryBorder
import com.antibrainrot.app.ui.theme.IvorySurface
import com.antibrainrot.app.ui.theme.IvorySurfaceMuted
import com.antibrainrot.app.ui.theme.OnEvergreen
import com.antibrainrot.app.ui.theme.SageBackground
import com.antibrainrot.app.ui.theme.SageBorder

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
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 17.sp
                        ),
                        color = InkPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = InkPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = IvoryBackground
                )
            )
        },
        containerColor = IvoryBackground
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Intro message
            item {
                Column(modifier = Modifier.padding(bottom = 2.dp)) {
                    Text(
                        text = "Set your boundary",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = 24.sp,
                            lineHeight = 30.sp
                        ),
                        color = InkPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Anti-Brainrot redirects selected apps to their clean, short-form-free web versions so you stay in control of your attention.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.5.sp,
                            lineHeight = 19.sp
                        ),
                        color = GraySecondary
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
                    badgeText = if (isA11yActive) "Active" else "Step 1 of 2",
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
                    badgeText = if (hasUsageStats) "Active" else "Optional",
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
                            .border(1.dp, SageBorder, RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = SageBackground),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(EvergreenPrimary.copy(alpha = 0.12f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = EvergreenPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Protection is Ready",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp
                                ),
                                color = InkPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Your boundaries are active. YouTube, Instagram, Facebook, and Snapchat will now open through your filtered experience.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp
                                ),
                                color = GraySecondary,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = onNavigateBack,
                                modifier = Modifier.fillMaxWidth().height(44.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EvergreenPrimary,
                                    contentColor = OnEvergreen
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "Return to Home",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = OnEvergreen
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
    whyText: String,
    whatItEnablesText: String,
    privacyText: String,
    actionButtonText: String,
    instructionsText: String,
    onActionClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (isCompleted) SageBorder else IvoryBorder,
                shape = RoundedCornerShape(12.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = IvorySurface
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(
                                color = if (isCompleted) EvergreenPrimary else IvorySurfaceMuted,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = OnEvergreen,
                                modifier = Modifier.size(14.dp)
                            )
                        } else {
                            Text(
                                text = stepNumber,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = InkPrimary
                            )
                        }
                    }
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp
                            ),
                            color = InkPrimary
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = GraySecondary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isCompleted) SageBackground else IvorySurfaceMuted,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isCompleted) SageBorder else IvoryBorder
                    )
                ) {
                    Text(
                        text = badgeText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = if (isCompleted) EvergreenPrimary else GraySecondary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Explanation Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(IvorySurfaceMuted, RoundedCornerShape(8.dp))
                    .border(1.dp, IvoryBorder, RoundedCornerShape(8.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExplanationBullet(
                    label = "Why it's needed",
                    description = whyText
                )
                ExplanationBullet(
                    label = "What it enables",
                    description = whatItEnablesText
                )
                ExplanationBullet(
                    label = "Privacy promise",
                    description = privacyText,
                    isHighlight = true
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (!isCompleted) {
                Text(
                    text = instructionsText,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                    color = GraySecondary,
                    modifier = Modifier.padding(bottom = 10.dp)
                )

                Button(
                    onClick = onActionClick,
                    modifier = Modifier.fillMaxWidth().height(44.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EvergreenPrimary,
                        contentColor = OnEvergreen
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = null,
                        tint = OnEvergreen,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = actionButtonText,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        color = OnEvergreen
                    )
                }
            } else {
                OutlinedButton(
                    onClick = onActionClick,
                    modifier = Modifier.fillMaxWidth().height(42.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = InkPrimary),
                    border = androidx.compose.foundation.BorderStroke(1.dp, IvoryBorder)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = EvergreenPrimary,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = actionButtonText,
                        color = InkPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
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
                fontWeight = FontWeight.SemiBold
            ),
            color = if (isHighlight) EvergreenPrimary else InkPrimary
        )
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.sp,
                lineHeight = 17.sp
            ),
            color = GraySecondary
        )
    }
}
