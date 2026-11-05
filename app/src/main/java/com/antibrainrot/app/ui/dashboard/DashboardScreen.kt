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
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.domain.model.PlatformMeta
import com.antibrainrot.app.ui.theme.CanvasWarm
import com.antibrainrot.app.ui.theme.EvergreenPrimary
import com.antibrainrot.app.ui.theme.InkPrimary
import com.antibrainrot.app.ui.theme.InkSecondary
import com.antibrainrot.app.ui.theme.InkTertiary
import com.antibrainrot.app.ui.theme.LineBorder
import com.antibrainrot.app.ui.theme.LineDivider
import com.antibrainrot.app.ui.theme.OchreAlert
import com.antibrainrot.app.ui.theme.OnEvergreen
import com.antibrainrot.app.ui.theme.SageLine
import com.antibrainrot.app.ui.theme.SageTint
import com.antibrainrot.app.ui.theme.SurfaceClean
import com.antibrainrot.app.ui.theme.SurfaceSubtle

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
                        Icon(
                            imageVector = Icons.Default.Shield,
                            contentDescription = null,
                            tint = EvergreenPrimary,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Anti-Brainrot",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp
                            ),
                            color = InkPrimary
                        )
                    }
                },
                actions = {
                    if (!state.isAccessibilityActive) {
                        IconButton(onClick = onNavigateToPermissions) {
                            Icon(
                                imageVector = Icons.Default.Security,
                                contentDescription = "Setup Permissions",
                                tint = OchreAlert,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    IconButton(onClick = onNavigateToStatistics) {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = "Usage Statistics",
                            tint = InkSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = InkSecondary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CanvasWarm
                )
            )
        },
        containerColor = CanvasWarm
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // 1. Editorial Welcome Statement (open layout, no boxed card)
            item {
                Column(modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)) {
                    Text(
                        text = "Make room for what matters.",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = 24.sp,
                            lineHeight = 30.sp
                        ),
                        color = InkPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Anti-Brainrot redirects short-form feeds so you can browse intentionally.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.5.sp,
                            lineHeight = 19.sp
                        ),
                        color = InkSecondary
                    )
                }
            }

            // 2. Compact Protection Status and Control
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
                                    text = "Redirect Distraction Apps",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.5.sp
                                    ),
                                    color = InkPrimary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                // Real current status clearly stated
                                Text(
                                    text = when {
                                        state.isProtectionActive -> "Protection is on"
                                        !state.userPreferences.isAppBlockingEnabled -> "Protection is off"
                                        else -> "Setup needed"
                                    },
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = when {
                                        state.isProtectionActive -> EvergreenPrimary
                                        !state.userPreferences.isAppBlockingEnabled -> InkSecondary
                                        else -> OchreAlert
                                    }
                                )
                            }
                            Switch(
                                checked = state.userPreferences.isAppBlockingEnabled,
                                onCheckedChange = { enabled ->
                                    viewModel.toggleAppBlocking(enabled)
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = EvergreenPrimary,
                                    uncheckedThumbColor = InkTertiary,
                                    uncheckedTrackColor = SurfaceSubtle
                                )
                            )
                        }

                        // Detailed status banner when active or action needed
                        if (state.isProtectionActive) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SageTint, RoundedCornerShape(8.dp))
                                    .border(1.dp, SageLine, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(EvergreenPrimary, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Active: covered apps are redirected to clean web.",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.sp
                                    ),
                                    color = EvergreenPrimary
                                )
                            }
                        } else if (!state.isAccessibilityActive) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SurfaceSubtle, RoundedCornerShape(8.dp))
                                    .border(1.dp, LineDivider, RoundedCornerShape(8.dp))
                                    .clickable(onClick = onNavigateToPermissions)
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Accessibility service required for redirection",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 11.5.sp
                                        ),
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "Tap to open setup",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                        color = EvergreenPrimary
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.ArrowForward,
                                    contentDescription = "Setup",
                                    tint = EvergreenPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Turn on switch to resume native-app redirection.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp
                                ),
                                color = InkSecondary
                            )
                        }
                    }
                }
            }

            // 3. Today Section (Real available values only, calm intentional empty state)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Today",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp
                        ),
                        color = InkPrimary
                    )

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, LineDivider, RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = SurfaceClean),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (state.totalBlockedCountToday > 0) {
                            // Active day with real redirection data
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${state.totalBlockedCountToday}",
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 26.sp
                                        ),
                                        color = EvergreenPrimary
                                    )
                                    Text(
                                        text = "Distractions redirected today",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                        color = InkSecondary
                                    )
                                }
                                if (state.totalUsageMinutesToday > 0) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "${state.totalUsageMinutesToday}m",
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 20.sp
                                            ),
                                            color = InkPrimary
                                        )
                                        Text(
                                            text = "Filtered web usage",
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                            color = InkSecondary
                                        )
                                    }
                                }
                            }
                        } else {
                            // Calm, intentional empty state (no fake progress, no estimated time saved)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .background(SageTint, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Shield,
                                            contentDescription = null,
                                            tint = EvergreenPrimary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = "Nothing redirected today",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.5.sp
                                            ),
                                            color = InkPrimary
                                        )
                                        Text(
                                            text = "Your boundary is ready when you need it.",
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                            color = InkSecondary
                                        )
                                    }
                                }
                                if (state.totalUsageMinutesToday > 0) {
                                    Divider(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        color = LineDivider
                                    )
                                    Text(
                                        text = "Filtered browser usage today: ${state.totalUsageMinutesToday} min",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                        color = InkSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Protected Apps (Compact restrained list with clear global scope)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Protected Apps",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            ),
                            color = InkPrimary
                        )
                        // Make global scope clear: native redirection is a global switch
                        Text(
                            text = "Global scope",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = InkSecondary
                        )
                    }

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, LineDivider, RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = SurfaceClean),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column {
                            val coveredList = listOf(
                                PlatformId.YOUTUBE,
                                PlatformId.INSTAGRAM,
                                PlatformId.FACEBOOK,
                                PlatformId.SNAPCHAT
                            )

                            coveredList.forEachIndexed { index, platformId ->
                                val meta = PlatformMeta.forId(platformId)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onNavigateToBrowser(platformId) }
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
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
                                                    fontSize = 11.5.sp
                                                ),
                                                color = InkPrimary
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = meta.displayName,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 13.5.sp
                                            ),
                                            color = InkPrimary
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        // Accurately show global status: covered under global policy
                                        Text(
                                            text = if (state.isProtectionActive) "Covered" else "Paused",
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                            color = if (state.isProtectionActive) EvergreenPrimary else InkSecondary
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            imageVector = Icons.Default.OpenInBrowser,
                                            contentDescription = "Open clean web",
                                            tint = InkTertiary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }

                                if (index < coveredList.lastIndex) {
                                    Divider(
                                        color = LineDivider,
                                        modifier = Modifier.padding(horizontal = 14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Filtered Browser Action (Single clear primary action)
            item {
                Button(
                    onClick = { onNavigateToBrowser(PlatformId.YOUTUBE) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EvergreenPrimary,
                        contentColor = OnEvergreen
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInBrowser,
                        contentDescription = null,
                        tint = OnEvergreen,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Open Filtered Browser",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = OnEvergreen
                    )
                }
            }

            // 6. Secondary Wellbeing (Lower on screen, labeled as separate from app redirection)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Personal Wellbeing",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            ),
                            color = InkPrimary
                        )
                        Text(
                            text = "Separate from redirection",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = InkSecondary
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Focus Mode
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, LineDivider, RoundedCornerShape(10.dp))
                                .clickable(onClick = onNavigateToFocus),
                            colors = CardDefaults.cardColors(containerColor = SurfaceClean),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Focus Mode",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = InkSecondary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (state.isFocusActive) "In Session" else "Ready",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    ),
                                    color = if (state.isFocusActive) EvergreenPrimary else InkPrimary
                                )
                            }
                        }

                        // Usage Statistics
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, LineDivider, RoundedCornerShape(10.dp))
                                .clickable(onClick = onNavigateToStatistics),
                            colors = CardDefaults.cardColors(containerColor = SurfaceClean),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Usage History",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = InkSecondary
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${state.totalUsageMinutesToday}m tracked",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    ),
                                    color = InkPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
