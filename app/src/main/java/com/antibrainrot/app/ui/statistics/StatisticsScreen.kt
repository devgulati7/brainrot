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
import com.antibrainrot.app.ui.theme.BrandSky
import com.antibrainrot.app.ui.theme.CanvasSlate
import com.antibrainrot.app.ui.theme.LineDivider
import com.antibrainrot.app.ui.theme.Slate400
import com.antibrainrot.app.ui.theme.Slate500
import com.antibrainrot.app.ui.theme.Slate700
import com.antibrainrot.app.ui.theme.Slate900
import com.antibrainrot.app.ui.theme.StatusGreenText
import com.antibrainrot.app.ui.theme.StatusRedBg
import com.antibrainrot.app.ui.theme.StatusRedBorder
import com.antibrainrot.app.ui.theme.StatusRedText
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
                actions = {
                    IconButton(onClick = { showClearDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Clear Statistics",
                            tint = Slate500,
                            modifier = Modifier.size(20.dp)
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
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Today's Summary Bento Card (20dp corner radius, 1px #E2E8F0 border, 2-column mobile layout)
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, LineDivider, RoundedCornerShape(20.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceClean),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Today's Summary",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            ),
                            color = Slate900
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Column 1: Filtered Web Usage
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(CanvasSlate, RoundedCornerShape(14.dp))
                                    .border(1.dp, LineDivider, RoundedCornerShape(14.dp))
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "FILTERED USAGE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Slate500
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                val totalMin = filteredDailyUsages.sumOf { it.usageMinutes }
                                Text(
                                    text = "$totalMin min",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Slate900
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "across 4 apps",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                    color = Slate400
                                )
                            }

                            // Column 2: Distractions Shielded
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(CanvasSlate, RoundedCornerShape(14.dp))
                                    .border(1.dp, LineDivider, RoundedCornerShape(14.dp))
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "SHIELDED",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = Slate500
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${state.totalBlockedAttempts}",
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = StatusGreenText
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "distractions averted",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                                    color = Slate400
                                )
                            }
                        }
                    }
                }
            }

            // Platform Breakdowns Section
            item {
                Text(
                    text = "Usage Breakdown by Platform",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    ),
                    color = Slate900,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(filteredDailyUsages) { usage ->
                val meta = PlatformMeta.forId(usage.platformId)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, LineDivider, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceClean),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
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
                            Column {
                                Text(
                                    text = meta.displayName,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.5.sp,
                                    color = Slate900
                                )
                                Text(
                                    text = "${usage.usageMinutes} of ${usage.dailyLimitMinutes} min used",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                    color = Slate500
                                )
                            }
                        }
                        if (usage.blockedCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(9999.dp),
                                color = BlueContainer,
                                border = androidx.compose.foundation.BorderStroke(1.dp, BlueBorder)
                            ) {
                                Text(
                                    text = "${usage.blockedCount} SHIELDED",
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = BrandSky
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
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ),
                        color = Slate900,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(filteredRecentBlocked) { attempt ->
                    val meta = PlatformMeta.forId(attempt.platformId)
                    val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                    val formattedTime = timeFormat.format(Date(attempt.timestamp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, LineDivider, RoundedCornerShape(16.dp)),
                        colors = CardDefaults.cardColors(containerColor = SurfaceClean),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .background(BlueContainer, CircleShape)
                                    .border(1.dp, BlueBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = BrandSky,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${meta.displayName}: ${attempt.reason}",
                                    color = Slate900,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = formattedTime,
                                    color = Slate500,
                                    fontSize = 11.5.sp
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
                        .border(1.dp, LineDivider, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = SurfaceClean),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = Slate500,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Measurement Scope: In-app filtered browser time is measured locally with exact session precision. Original native app usage is measured if system Usage Access permission is granted. Background audio and Picture-in-Picture (PiP) cannot be distinguished by standard Android APIs.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                lineHeight = 17.5.sp
                            ),
                            color = Slate700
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
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                },
                text = {
                    Text(
                        text = "This clears your local usage logs and interception history. Your website logins and cookies will NOT be deleted.",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp, lineHeight = 18.5.sp),
                        color = Slate700
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.clearStatistics()
                            showClearDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = StatusRedBg),
                        border = androidx.compose.foundation.BorderStroke(1.dp, StatusRedBorder),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Clear Logs", color = StatusRedText, fontWeight = FontWeight.Bold)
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
