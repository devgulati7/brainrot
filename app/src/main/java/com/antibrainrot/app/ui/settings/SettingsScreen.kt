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
import com.antibrainrot.app.ui.theme.StatusRedBg
import com.antibrainrot.app.ui.theme.StatusRedBorder
import com.antibrainrot.app.ui.theme.StatusRedText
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
    onNavigateToPermissions: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var isA11yActive by remember {
        mutableStateOf(PermissionManager.isAccessibilityServiceEnabled(context, AntiBrainrotAccessibilityService::class.java))
    }
    var hasUsageStats by remember {
        mutableStateOf(PermissionManager.hasUsageStatsPermission(context))
    }
    var showClearDialog by remember { mutableStateOf(false) }

    // Re-check permissions when returning from system settings screens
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
                        text = "Settings",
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
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CanvasSlate)
            )
        },
        containerColor = CanvasSlate
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // SECTION 1: NATIVE APP REDIRECTION (Master Switch + Covered Apps)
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
                        .border(1.dp, LineDivider, RoundedCornerShape(20.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceClean),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        // Master Redirection Switch
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Redirect Distraction Apps",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    ),
                                    color = Slate900
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Opens covered apps through your clean web experience",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    color = Slate700
                                )
                            }
                            Switch(
                                checked = state.preferences.isAppBlockingEnabled,
                                onCheckedChange = { viewModel.toggleGlobalAppBlocking(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = BrandSky,
                                    uncheckedThumbColor = Slate400,
                                    uncheckedTrackColor = SurfaceSubtle
                                )
                            )
                        }

                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = LineDivider)

                        // Covered Apps Header
                        Text(
                            text = "Covered Apps",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            ),
                            color = Slate500
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        val isBlockingEnabled = state.preferences.isAppBlockingEnabled
                        val badgeInfo = when {
                            !isBlockingEnabled -> SettingsBadgeInfo("Paused", Slate500, SurfaceSubtle, LineDivider, Slate400)
                            isA11yActive -> SettingsBadgeInfo("Protected", StatusGreenText, StatusGreenBg, StatusGreenBorder, StatusGreenText)
                            else -> SettingsBadgeInfo("Setup needed", StatusAmberText, StatusAmberBg, StatusAmberBorder, StatusAmberText)
                        }

                        COVERED_PLATFORMS.forEach { platformId ->
                            val meta = PlatformMeta.forId(platformId)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .background(BlueContainer, CircleShape)
                                            .border(1.dp, BlueBorder, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = meta.displayName.take(1),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            ),
                                            color = BrandSky
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = meta.displayName,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp
                                        ),
                                        color = Slate900
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(9999.dp),
                                    color = badgeInfo.bgColor,
                                    border = androidx.compose.foundation.BorderStroke(1.dp, badgeInfo.borderColor)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .background(badgeInfo.dotColor, CircleShape)
                                        )
                                        Text(
                                            text = badgeInfo.label,
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = badgeInfo.textColor
                                        )
                                    }
                                }
                            }
                        }

                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = LineDivider)

                        // Accessibility Permission Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onNavigateToPermissions)
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Accessibility Permission",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.5.sp
                                    ),
                                    color = Slate900
                                )
                                Text(
                                    text = if (isA11yActive) "Enabled · Ready to detect and redirect" else "Action needed · Tap to open guided setup",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                    color = if (isA11yActive) StatusGreenText else StatusAmberText
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                tint = if (isA11yActive) Slate500 else StatusAmberText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // SECTION 2: FILTERED IN-APP BROWSING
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
                        .border(1.dp, LineDivider, RoundedCornerShape(20.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceClean),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Global Feed Filtering",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.5.sp
                                    ),
                                    color = Slate900
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Strip infinite feeds and algorithmic reels",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    color = Slate700
                                )
                            }
                            Switch(
                                checked = state.preferences.isGlobalFilteringEnabled,
                                onCheckedChange = { viewModel.toggleGlobalFiltering(it) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = BrandSky,
                                    uncheckedThumbColor = Slate400,
                                    uncheckedTrackColor = SurfaceSubtle
                                )
                            )
                        }

                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = LineDivider)

                        Text(
                            text = "Platform Filter Rules",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp
                            ),
                            color = Slate500
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        COVERED_PLATFORMS.forEach { platformId ->
                            val meta = PlatformMeta.forId(platformId)
                            val isFilterEnabled = state.configs[platformId]?.filteringEnabled ?: true
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = meta.displayName,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.5.sp
                                        ),
                                        color = Slate900
                                    )
                                    Text(
                                        text = "Filter out ${meta.displayName} ${if (platformId == PlatformId.YOUTUBE) "Shorts" else "Reels"}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                        color = Slate500
                                    )
                                }
                                Switch(
                                    checked = isFilterEnabled,
                                    onCheckedChange = { viewModel.togglePlatformFiltering(platformId, it) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = BrandSky,
                                        uncheckedThumbColor = Slate400,
                                        uncheckedTrackColor = SurfaceSubtle
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // SECTION 3: FOCUS & WELLBEING (Secondary)
            item {
                SettingsSectionHeader(
                    title = "Focus & Wellbeing",
                    subtitle = "Session defaults and device usage records (Independent of redirection)"
                )
            }

            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, LineDivider, RoundedCornerShape(20.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceClean),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Default Focus Duration",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.5.sp
                                    ),
                                    color = Slate900
                                )
                                Text(
                                    text = "${state.preferences.focusSessionDurationMinutes} minutes per session",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                    color = Slate500
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.HourglassBottom,
                                contentDescription = null,
                                tint = BrandSky,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Slider(
                            value = state.preferences.focusSessionDurationMinutes.toFloat(),
                            onValueChange = { viewModel.setFocusDuration(it.toInt()) },
                            valueRange = 5f..120f,
                            steps = 22,
                            modifier = Modifier.padding(top = 8.dp),
                            colors = SliderDefaults.colors(
                                thumbColor = BrandSky,
                                activeTrackColor = BrandSky,
                                inactiveTrackColor = LineDivider
                            )
                        )

                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = LineDivider)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showClearDialog = true }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Clear Local Usage History",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.5.sp
                                    ),
                                    color = StatusRedText
                                )
                                Text(
                                    text = "Resets local minutes and distraction records",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                    color = Slate500
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                tint = StatusRedText,
                                modifier = Modifier.size(16.dp)
                            )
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
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                },
                text = {
                    Text(
                        text = "Clear locally recorded usage minutes and interception logs? Website login cookies and your redirection preferences will NOT be affected.",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 18.5.sp),
                        color = Slate700
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.clearLocalStatistics()
                            showClearDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = StatusRedBg),
                        border = androidx.compose.foundation.BorderStroke(1.dp, StatusRedBorder),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Clear History", color = StatusRedText, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearDialog = false }) {
                        Text("Cancel", color = Slate700)
                    }
                },
                shape = RoundedCornerShape(20.dp),
                containerColor = SurfaceClean,
                titleContentColor = Slate900,
                textContentColor = Slate700
            )
        }
    }
}

@Composable
private fun SettingsSectionHeader(
    title: String,
    subtitle: String
) {
    Column(modifier = Modifier.padding(top = 4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            ),
            color = Slate900
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = Slate500
        )
    }
}

private data class SettingsBadgeInfo(
    val label: String,
    val textColor: Color,
    val bgColor: Color,
    val borderColor: Color,
    val dotColor: Color
)
