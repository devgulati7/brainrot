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
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = Slate50
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = Slate200
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Slate900
                )
            )
        },
        containerColor = Slate900
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Intro message
            item {
                Column(modifier = Modifier.padding(bottom = 4.dp)) {
                    Text(
                        text = "Set your boundary",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = Slate50
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Anti-Brainrot redirects selected apps to their clean, short-form-free web versions so you stay in control of your attention.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate400,
                        lineHeight = 22.sp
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
                            .border(1.dp, MintBorder, RoundedCornerShape(18.dp)),
                        colors = CardDefaults.cardColors(containerColor = Slate850),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .background(MintContainer, CircleShape)
                                    .border(1.dp, MintBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Mint400,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = "Protection is Ready",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Slate50
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Your boundaries are active. YouTube, Instagram, Facebook, and Snapchat will now open through your filtered experience.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate300,
                                lineHeight = 20.sp,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(18.dp))
                            Button(
                                onClick = onNavigateBack,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Mint400,
                                    contentColor = OnMint
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = "Return to Home",
                                    fontWeight = FontWeight.Bold,
                                    color = OnMint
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
                color = if (isCompleted) MintBorder else Slate700,
                shape = RoundedCornerShape(18.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = Slate850
        ),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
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
                                color = if (isCompleted) Mint400 else Slate700,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCompleted) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = OnMint,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Text(
                                text = stepNumber,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = Slate50
                            )
                        }
                    }
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Slate50
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = Slate400
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isCompleted) MintContainer else Slate800,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isCompleted) MintBorder else Slate700
                    )
                ) {
                    Text(
                        text = badgeText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = if (isCompleted) Mint300 else Slate300
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Explanation Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Slate900, RoundedCornerShape(12.dp))
                    .border(1.dp, Slate800, RoundedCornerShape(12.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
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

            Spacer(modifier = Modifier.height(16.dp))

            if (!isCompleted) {
                Text(
                    text = instructionsText,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = Slate400,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Button(
                    onClick = onActionClick,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Mint400,
                        contentColor = OnMint
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = null,
                        tint = OnMint,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = actionButtonText,
                        fontWeight = FontWeight.Bold,
                        color = OnMint
                    )
                }
            } else {
                OutlinedButton(
                    onClick = onActionClick,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Slate300),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate700)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Mint400,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = actionButtonText,
                        color = Slate300,
                        style = MaterialTheme.typography.bodySmall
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
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            ),
            color = if (isHighlight) Mint400 else Slate400
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.sp,
                lineHeight = 17.sp
            ),
            color = if (isHighlight) Slate200 else Slate300
        )
    }
}
