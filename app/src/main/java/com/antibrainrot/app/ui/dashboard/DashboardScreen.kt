package com.antibrainrot.app.ui.dashboard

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
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.domain.model.PlatformMeta
import com.antibrainrot.app.ui.theme.Amber400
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
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateToBrowser: (PlatformId) -> Unit,
    onNavigateToFocus: () -> Unit,
    onNavigateToStatistics: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToPermissions: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val lifecycleOwner = LocalLifecycleOwner.current

    // Refresh permission statuses on resume (e.g. after returning from Android Settings)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions()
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(
                                    color = if (state.isProtectionActive) MintContainer else Slate800,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (state.isProtectionActive) MintBorder else Slate700,
                                    shape = RoundedCornerShape(10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = if (state.isProtectionActive) Mint400 else Slate400,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Anti-Brainrot",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                ),
                                color = Slate50
                            )
                            Text(
                                text = if (state.isProtectionActive) "Distraction boundaries active" else "Protection paused",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = if (state.isProtectionActive) Mint300 else Slate400
                            )
                        }
                    }
                },
                actions = {
                    // Quick setup icon if permission is missing
                    if (!state.isAccessibilityActive) {
                        IconButton(onClick = onNavigateToPermissions) {
                            Box(contentAlignment = Alignment.TopEnd) {
                                Icon(
                                    imageVector = Icons.Default.Security,
                                    contentDescription = "Setup Permissions",
                                    tint = Amber400
                                )
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(Amber400, CircleShape)
                                )
                            }
                        }
                    }
                    IconButton(onClick = onNavigateToStatistics) {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = "Usage Statistics",
                            tint = Slate300
                        )
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = Slate300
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

            // 1. Prominent Status Area (Hero): "Are my distraction apps being redirected right now?"
            item {
                StatusHeroCard(
                    isProtectionActive = state.isProtectionActive,
                    isAppBlockingSwitchOn = state.userPreferences.isAppBlockingEnabled,
                    isAccessibilityRunning = state.isAccessibilityActive,
                    onToggleSwitch = { enabled ->
                        viewModel.toggleAppBlocking(enabled)
                    },
                    onOpenSetup = onNavigateToPermissions
                )
            }

            // 2. Covered Apps (4 Compact Badges / Rows: exactly YouTube, Instagram, Facebook, Snapchat)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Covered Apps",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            ),
                            color = Slate400
                        )
                        Text(
                            text = if (state.isProtectionActive) "All 4 Redirected" else "Direct Launch",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = if (state.isProtectionActive) Mint400 else Slate400
                        )
                    }

                    // 4 Compact Cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CompactAppTile(
                            platformId = PlatformId.YOUTUBE,
                            isRedirected = state.isProtectionActive,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigateToBrowser(PlatformId.YOUTUBE) }
                        )
                        CompactAppTile(
                            platformId = PlatformId.INSTAGRAM,
                            isRedirected = state.isProtectionActive,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigateToBrowser(PlatformId.INSTAGRAM) }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CompactAppTile(
                            platformId = PlatformId.FACEBOOK,
                            isRedirected = state.isProtectionActive,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigateToBrowser(PlatformId.FACEBOOK) }
                        )
                        CompactAppTile(
                            platformId = PlatformId.SNAPCHAT,
                            isRedirected = state.isProtectionActive,
                            modifier = Modifier.weight(1f),
                            onClick = { onNavigateToBrowser(PlatformId.SNAPCHAT) }
                        )
                    }
                }
            }

            // 3. Simple Route into Filtered Browser
            item {
                FilteredBrowserHeroCard(
                    onOpenBrowser = {
                        onNavigateToBrowser(PlatformId.YOUTUBE)
                    }
                )
            }

            // 4. Secondary Supporting Section: Quiet Wellbeing Insights & Focus
            item {
                SecondaryWellbeingSection(
                    totalMinutesToday = state.totalUsageMinutesToday,
                    isFocusActive = state.isFocusActive,
                    onOpenStatistics = onNavigateToStatistics,
                    onOpenFocus = onNavigateToFocus
                )
            }
        }
    }
}

/**
 * Prominent Status Area that immediately answers:
 * "Are my distraction apps being redirected right now?"
 */
@Composable
private fun StatusHeroCard(
    isProtectionActive: Boolean,
    isAppBlockingSwitchOn: Boolean,
    isAccessibilityRunning: Boolean,
    onToggleSwitch: (Boolean) -> Unit,
    onOpenSetup: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (isProtectionActive) MintBorder else Slate700,
                shape = RoundedCornerShape(20.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = Slate850
        ),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(22.dp)
        ) {
            // Top Row: Status Headline & Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .background(
                                    color = if (isProtectionActive) Mint400 else Slate400,
                                    shape = CircleShape
                                )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isProtectionActive) "PROTECTION ON" else "PROTECTION OFF",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            ),
                            color = if (isProtectionActive) Mint400 else Slate400
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (isProtectionActive) "Active Boundary" else "Redirection Paused",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        ),
                        color = Slate50
                    )
                }

                Switch(
                    checked = isAppBlockingSwitchOn,
                    onCheckedChange = onToggleSwitch,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = OnMint,
                        checkedTrackColor = Mint400,
                        uncheckedThumbColor = Slate400,
                        uncheckedTrackColor = Slate700
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Concise Core Explanation
            Text(
                text = "YouTube, Instagram, Facebook, and Snapchat open through your filtered experience.",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    lineHeight = 21.sp
                ),
                color = Slate300
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Reassuring confirmation or clear next action
            if (isProtectionActive) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MintContainer,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MintBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Mint300,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Distraction feeds are blocked. Clean web is ready.",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                            color = Mint300
                        )
                    }
                }
            } else if (!isAccessibilityRunning) {
                // If switch is ON or OFF but Accessibility is inactive, show calm setup action
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Slate800,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate700),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenSetup)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Accessibility service required",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = Slate50
                            )
                            Text(
                                text = "Set up permission to enable seamless redirection",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = Slate400
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ArrowForward,
                            contentDescription = "Setup",
                            tint = Mint400,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            } else {
                // Switch is simply OFF
                Text(
                    text = "Turn on Redirect Distraction Apps to resume automatic redirection.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                    color = Slate400
                )
            }
        }
    }
}

/**
 * Compact App Row / Tile for each covered application.
 * Restrained, recognizable, non-distracting styling.
 */
@Composable
private fun CompactAppTile(
    platformId: PlatformId,
    isRedirected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val meta = PlatformMeta.forId(platformId)

    Card(
        modifier = modifier
            .border(1.dp, Slate700, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Slate850),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(Slate800, CircleShape)
                    .border(1.dp, if (isRedirected) MintBorder else Slate700, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = meta.displayName.take(1),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    ),
                    color = if (isRedirected) Mint300 else Slate400
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = meta.displayName,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    ),
                    color = Slate50
                )
                Text(
                    text = if (isRedirected) "Redirected" else "Unfiltered",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    color = if (isRedirected) Mint400 else Slate400
                )
            }

            Icon(
                imageVector = Icons.Default.OpenInBrowser,
                contentDescription = "Open clean web",
                tint = Slate400,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Direct route into the filtered web experience.
 */
@Composable
private fun FilteredBrowserHeroCard(
    onOpenBrowser: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Slate700, RoundedCornerShape(18.dp)),
        colors = CardDefaults.cardColors(containerColor = Slate850),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Filtered Web Experience",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = Slate50
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Browse YouTube, Instagram, Facebook, and Snapchat with shorts, reels, and infinite feeds cleanly removed.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            lineHeight = 18.sp
                        ),
                        color = Slate400
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onOpenBrowser,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Mint400,
                    contentColor = OnMint
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.OpenInBrowser,
                    contentDescription = null,
                    tint = OnMint,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Open Filtered Browser",
                    fontWeight = FontWeight.Bold,
                    color = OnMint
                )
            }
        }
    }
}

/**
 * Secondary Section keeping Focus Mode and Time Insights accessible
 * while remaining secondary in the blocking hierarchy.
 */
@Composable
private fun SecondaryWellbeingSection(
    totalMinutesToday: Int,
    isFocusActive: Boolean,
    onOpenStatistics: () -> Unit,
    onOpenFocus: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Personal Wellbeing Insights",
            style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            ),
            color = Slate400
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Time Tracked
            Card(
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, Slate700, RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenStatistics),
                colors = CardDefaults.cardColors(containerColor = Slate850),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Time Tracked",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = Slate400
                        )
                        Icon(
                            imageVector = Icons.Default.HourglassBottom,
                            contentDescription = null,
                            tint = Slate400,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$totalMinutesToday min",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = Slate50
                    )
                }
            }

            // Focus Mode Entry (Quiet, non-dominant)
            Card(
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, Slate700, RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenFocus),
                colors = CardDefaults.cardColors(containerColor = Slate850),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Focus Mode",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = Slate400
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(
                                    color = if (isFocusActive) Mint400 else Slate700,
                                    shape = CircleShape
                                )
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isFocusActive) "In Session" else "Ready",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (isFocusActive) Mint300 else Slate50
                    )
                }
            }
        }
    }
}
