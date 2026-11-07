package com.antibrainrot.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.antibrainrot.app.blocking.AntiBrainrotAccessibilityService
import com.antibrainrot.app.blocking.PermissionManager
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.domain.model.PlatformMeta
import com.antibrainrot.app.ui.theme.BlueBorder
import com.antibrainrot.app.ui.theme.BlueContainer
import com.antibrainrot.app.ui.theme.CanvasWarm
import com.antibrainrot.app.ui.theme.EvergreenPrimary
import com.antibrainrot.app.ui.theme.InkPrimary
import com.antibrainrot.app.ui.theme.InkSecondary
import com.antibrainrot.app.ui.theme.InkTertiary
import com.antibrainrot.app.ui.theme.LineDivider
import com.antibrainrot.app.ui.theme.OchreAlert
import com.antibrainrot.app.ui.theme.OchreTint
import com.antibrainrot.app.ui.theme.PrimaryBlue
import com.antibrainrot.app.ui.theme.RustMuted
import com.antibrainrot.app.ui.theme.RustTint
import com.antibrainrot.app.ui.theme.SageLine
import com.antibrainrot.app.ui.theme.SageTint
import com.antibrainrot.app.ui.theme.SurfaceClean
import com.antibrainrot.app.ui.theme.SurfaceSubtle

// Exact 4 covered apps displayed in the UI per product requirement
private val COVERED_PLATFORMS = listOf(
    PlatformId.YOUTUBE,
    PlatformId.INSTAGRAM,
    PlatformId.FACEBOOK,
    PlatformId.SNAPCHAT
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToPermissions: () -> Unit = {}
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var showClearDialog by remember { mutableStateOf(false) }

    var isA11yActive by remember {
        mutableStateOf(PermissionManager.isAccessibilityServiceEnabled(context, AntiBrainrotAccessibilityService::class.java))
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                isA11yActive = PermissionManager.isAccessibilityServiceEnabled(context, AntiBrainrotAccessibilityService::class.java)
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
                        text = "Settings",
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CanvasWarm)
            )
        },
        containerColor = CanvasWarm
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            // ==========================================
            // GROUP 1: App Redirection
            // ==========================================
            item {
                SettingsSectionHeader(
                    title = "App Redirection",
                    subtitle = "Control automatic interception of native distraction apps"
                )
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, LineDivider, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceClean),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        // Master Switch
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Redirect Distraction Apps",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.5.sp
                                    ),
                                    color = InkPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Opens covered apps through your clean web experience",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    color = InkSecondary
                                )
                            }
                            Switch(
                                checked = state.preferences.isAppBlockingEnabled,
                                onCheckedChange = { viewModel.toggleGlobalAppBlocking(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = if (isA11yActive) PrimaryBlue else OchreAlert,
                                    uncheckedThumbColor = InkTertiary,
                                    uncheckedTrackColor = SurfaceSubtle
                                )
                            )
                        }

                        Divider(modifier = Modifier.padding(vertical = 11.dp), color = LineDivider)

                        // Covered Apps Header
                        Text(
                            text = "Covered Apps",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            ),
                            color = InkSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        val isBlockingEnabled = state.preferences.isAppBlockingEnabled
                        val badgeText = when {
                            !isBlockingEnabled -> "Paused"
                            isA11yActive -> "Protected"
                            else -> "Setup needed"
                        }
                        val badgeTextColor = when {
                            !isBlockingEnabled -> InkSecondary
                            isA11yActive -> PrimaryBlue
                            else -> OchreAlert
                        }
                        val badgeBgColor = when {
                            !isBlockingEnabled -> SurfaceSubtle
                            isA11yActive -> BlueContainer
                            else -> OchreTint
                        }
                        val badgeBorderColor = when {
                            !isBlockingEnabled -> LineDivider
                            isA11yActive -> BlueBorder
                            else -> LineDivider
                        }

                        COVERED_PLATFORMS.forEach { platformId ->
                            val meta = PlatformMeta.forId(platformId)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .background(SurfaceSubtle, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = meta.displayName.take(1),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp
                                            ),
                                            color = InkPrimary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = meta.displayName,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 13.5.sp
                                        ),
                                        color = InkPrimary
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = badgeBgColor,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, badgeBorderColor)
                                ) {
                                    Text(
                                        text = badgeText,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                        color = badgeTextColor
                                    )
                                }
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 11.dp), color = LineDivider)

                        // Permission Status Link
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onNavigateToPermissions),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Accessibility Permission",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.5.sp
                                    ),
                                    color = InkPrimary
                                )
                                Text(
                                    text = if (isA11yActive) "Active • Real-time detection operational" else "Action needed • Tap to open guided setup",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                    color = if (isA11yActive) PrimaryBlue else OchreAlert
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = "Setup",
                                tint = InkTertiary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }

            // ==========================================
            // GROUP 2: Filtered Browsing
            // ==========================================
            item {
                SettingsSectionHeader(
                    title = "Filtered Browsing",
                    subtitle = "Preferences for short-form feed removal inside clean web"
                )
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, LineDivider, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceClean),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Global Feed Filtering",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.5.sp
                                    ),
                                    color = InkPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Strip infinite feeds and algorithmic reels",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    color = InkSecondary
                                )
                            }
                            Switch(
                                checked = state.preferences.isGlobalFilteringEnabled,
                                onCheckedChange = { viewModel.toggleGlobalFiltering(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = EvergreenPrimary,
                                    uncheckedThumbColor = InkTertiary,
                                    uncheckedTrackColor = SurfaceSubtle
                                )
                            )
                        }

                        Divider(modifier = Modifier.padding(vertical = 11.dp), color = LineDivider)

                        Text(
                            text = "Platform Filter Rules",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.5.sp
                            ),
                            color = InkSecondary
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        COVERED_PLATFORMS.forEach { platformId ->
                            val meta = PlatformMeta.forId(platformId)
                            val config = state.configs[platformId]
                            val isEnabled = config?.filteringEnabled ?: true

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = meta.displayName,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 13.5.sp
                                        ),
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "Filter out ${meta.shortFormFeedName}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                        color = InkSecondary
                                    )
                                }
                                Switch(
                                    checked = isEnabled,
                                    onCheckedChange = { viewModel.togglePlatformFiltering(platformId, it) },
                                    enabled = state.preferences.isGlobalFilteringEnabled,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = EvergreenPrimary,
                                        uncheckedThumbColor = InkTertiary,
                                        uncheckedTrackColor = SurfaceSubtle
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // ==========================================
            // GROUP 3: Your Data & Privacy
            // ==========================================
            item {
                SettingsSectionHeader(
                    title = "Your Data & Privacy",
                    subtitle = "100% on-device local storage and privacy commitments"
                )
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, LineDivider, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceClean),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .background(SageTint, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = null,
                                    tint = EvergreenPrimary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "100% On-Device & Private",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.5.sp
                                ),
                                color = InkPrimary
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Anti-Brainrot does not transmit your passwords, account credentials, browsing history, or page contents to any remote server. All filtering and detection happens strictly inside your local device.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.5.sp,
                                lineHeight = 18.sp
                            ),
                            color = InkSecondary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = { showClearDialog = true },
                            modifier = Modifier.fillMaxWidth().height(40.dp),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, LineDivider),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = InkPrimary)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                tint = InkSecondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Clear Stored Local Usage History",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.5.sp
                                ),
                                color = InkPrimary
                            )
                        }
                    }
                }
            }

            // ==========================================
            // GROUP 4: Diagnostic Limits (Awareness)
            // ==========================================
            item {
                SettingsSectionHeader(
                    title = "Awareness Thresholds",
                    subtitle = "Diagnostic limits for personal awareness — does not affect app redirection"
                )
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, LineDivider, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceClean),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .background(SurfaceSubtle, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.HourglassBottom,
                                    contentDescription = null,
                                    tint = InkSecondary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Daily Platform Thresholds",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.5.sp
                                    ),
                                    color = InkPrimary
                                )
                                Text(
                                    text = "Diagnostic limits for personal awareness only",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = InkSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        COVERED_PLATFORMS.forEach { platformId ->
                            val meta = PlatformMeta.forId(platformId)
                            val config = state.configs[platformId]
                            val limit = config?.dailyLimitMinutes ?: 45

                            Column(modifier = Modifier.padding(vertical = 3.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = meta.displayName,
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "$limit min/day",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        ),
                                        color = EvergreenPrimary
                                    )
                                }
                                Slider(
                                    value = limit.toFloat(),
                                    onValueChange = { viewModel.updatePlatformDailyLimit(platformId, it.toInt()) },
                                    valueRange = 15f..180f,
                                    steps = 10,
                                    colors = SliderDefaults.colors(
                                        thumbColor = EvergreenPrimary,
                                        activeTrackColor = EvergreenPrimary,
                                        inactiveTrackColor = LineDivider
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showClearDialog) {
            AlertDialog(
                onDismissRequest = { showClearDialog = false },
                title = {
                    Text(
                        text = "Clear Local Usage History",
                        fontWeight = FontWeight.SemiBold,
                        color = InkPrimary
                    )
                },
                text = {
                    Text(
                        text = "Clear locally recorded usage minutes and interception logs? Website login cookies and your redirection preferences will NOT be affected.",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 18.sp),
                        color = InkSecondary
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.clearLocalStatistics()
                            showClearDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RustTint),
                        border = androidx.compose.foundation.BorderStroke(1.dp, LineDivider),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Clear History", color = RustMuted, fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearDialog = false }) {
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

@Composable
private fun SettingsSectionHeader(
    title: String,
    subtitle: String
) {
    Column(modifier = Modifier.padding(top = 2.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.5.sp
            ),
            color = InkPrimary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
            color = InkSecondary
        )
    }
}
