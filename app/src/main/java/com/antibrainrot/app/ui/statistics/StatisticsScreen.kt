package com.antibrainrot.app.ui.statistics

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.domain.model.PlatformMeta
import com.antibrainrot.app.ui.theme.BlueBorder
import com.antibrainrot.app.ui.theme.BlueContainer
import com.antibrainrot.app.ui.theme.CanvasWarm
import com.antibrainrot.app.ui.theme.InkPrimary
import com.antibrainrot.app.ui.theme.InkSecondary
import com.antibrainrot.app.ui.theme.InkTertiary
import com.antibrainrot.app.ui.theme.LineDivider
import com.antibrainrot.app.ui.theme.PrimaryBlue
import com.antibrainrot.app.ui.theme.RustMuted
import com.antibrainrot.app.ui.theme.RustTint
import com.antibrainrot.app.ui.theme.SurfaceClean
import com.antibrainrot.app.ui.theme.SurfaceSubtle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Exact 4 covered apps displayed in the UI per product requirement
private val COVERED_PLATFORMS = listOf(
    PlatformId.YOUTUBE,
    PlatformId.INSTAGRAM,
    PlatformId.FACEBOOK,
    PlatformId.SNAPCHAT
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(
    viewModel: StatisticsViewModel,
    onNavigateBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    var showClearDialog by remember { mutableStateOf(false) }

    val filteredDailyUsages = state.dailyUsages.filter { it.platformId in COVERED_PLATFORMS }
    val filteredRecentBlocked = state.recentBlockedList.filter { it.platformId in COVERED_PLATFORMS }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Usage & Distractions",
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
                actions = {
                    IconButton(onClick = { showClearDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Clear Statistics",
                            tint = InkSecondary,
                            modifier = Modifier.size(20.dp)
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Summary Card (Restrained, grounded, no fake charts)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, LineDivider, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceClean),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Today's Summary",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.5.sp
                            ),
                            color = InkPrimary
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "Filtered web usage",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp
                                    ),
                                    color = InkSecondary,
                                    maxLines = 2
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                val totalMin = filteredDailyUsages.sumOf { it.usageMinutes }
                                Text(
                                    text = "$totalMin min",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkPrimary
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "Distractions shielded",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp
                                    ),
                                    color = InkSecondary,
                                    maxLines = 2
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${state.totalBlockedAttempts}",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PrimaryBlue
                                )
                            }
                        }
                    }
                }
            }

            // Platform Breakdowns
            item {
                Text(
                    text = "Usage Breakdown by Platform",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp
                    ),
                    color = InkPrimary
                )
            }

            items(filteredDailyUsages) { usage ->
                val meta = PlatformMeta.forId(usage.platformId)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, LineDivider, RoundedCornerShape(10.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceClean),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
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
                            Column {
                                Text(
                                    text = meta.displayName,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.5.sp,
                                    color = InkPrimary
                                )
                                Text(
                                    text = "${usage.usageMinutes} of ${usage.dailyLimitMinutes} min used",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = InkSecondary
                                )
                            }
                        }
                        if (usage.blockedCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = BlueContainer,
                                border = androidx.compose.foundation.BorderStroke(1.dp, BlueBorder)
                            ) {
                                Text(
                                    text = "${usage.blockedCount} shielded",
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                    color = PrimaryBlue
                                )
                            }
                        }
                    }
                }
            }

            // Recent Blocked Interceptions
            if (filteredRecentBlocked.isNotEmpty()) {
                item {
                    Text(
                        text = "Recent Activity",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp
                        ),
                        color = InkPrimary
                    )
                }

                items(filteredRecentBlocked) { attempt ->
                    val meta = PlatformMeta.forId(attempt.platformId)
                    val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                    val formattedTime = timeFormat.format(Date(attempt.timestamp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, LineDivider, RoundedCornerShape(10.dp)),
                        colors = CardDefaults.cardColors(containerColor = SurfaceClean),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(BlueContainer, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = PrimaryBlue,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${meta.displayName}: ${attempt.reason}",
                                    color = InkPrimary,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = formattedTime,
                                    color = InkTertiary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            // Measurement Limitations Note
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, LineDivider, RoundedCornerShape(10.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceSubtle),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = InkSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Measurement Scope: In-app filtered browser time is measured locally with exact session precision. Original native app usage is measured if system Usage Access permission is granted. Background audio and Picture-in-Picture (PiP) cannot be distinguished by standard Android APIs.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.5.sp,
                                lineHeight = 16.5.sp
                            ),
                            color = InkSecondary
                        )
                    }
                }
            }
        }

        if (showClearDialog) {
            AlertDialog(
                onDismissRequest = { showClearDialog = false },
                title = {
                    Text(
                        text = "Clear Statistics",
                        fontWeight = FontWeight.SemiBold,
                        color = InkPrimary
                    )
                },
                text = {
                    Text(
                        text = "This clears your local usage logs and interception history. Your website logins and cookies will NOT be deleted.",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 18.sp),
                        color = InkSecondary
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.clearStatistics()
                            showClearDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RustTint),
                        border = androidx.compose.foundation.BorderStroke(1.dp, LineDivider),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Clear Logs", color = RustMuted, fontWeight = FontWeight.SemiBold)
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
