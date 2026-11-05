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
import com.antibrainrot.app.ui.theme.Mint300
import com.antibrainrot.app.ui.theme.Mint400
import com.antibrainrot.app.ui.theme.MintBorder
import com.antibrainrot.app.ui.theme.MintContainer
import com.antibrainrot.app.ui.theme.Rose400
import com.antibrainrot.app.ui.theme.Slate200
import com.antibrainrot.app.ui.theme.Slate300
import com.antibrainrot.app.ui.theme.Slate400
import com.antibrainrot.app.ui.theme.Slate50
import com.antibrainrot.app.ui.theme.Slate700
import com.antibrainrot.app.ui.theme.Slate800
import com.antibrainrot.app.ui.theme.Slate850
import com.antibrainrot.app.ui.theme.Slate900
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
                actions = {
                    IconButton(onClick = { showClearDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Clear Statistics",
                            tint = Slate400
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Slate900)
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
            // Summary Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Slate700, RoundedCornerShape(18.dp)),
                    colors = CardDefaults.cardColors(containerColor = Slate850),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Today's Summary",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Slate50
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Filtered Web Usage",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate400
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                val totalMin = filteredDailyUsages.sumOf { it.usageMinutes }
                                Text(
                                    text = "$totalMin min",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Slate50
                                )
                            }
                            Column {
                                Text(
                                    text = "Distractions Shielded",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate400
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${state.totalBlockedAttempts}",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Mint400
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
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    ),
                    color = Slate400
                )
            }

            items(filteredDailyUsages) { usage ->
                val meta = PlatformMeta.forId(usage.platformId)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Slate700, RoundedCornerShape(14.dp)),
                    colors = CardDefaults.cardColors(containerColor = Slate850),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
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
                                    .background(Slate800, CircleShape)
                                    .border(1.dp, MintBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = meta.displayName.take(1),
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Mint300
                                )
                            }
                            Column {
                                Text(
                                    text = meta.displayName,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Slate50
                                )
                                Text(
                                    text = "${usage.usageMinutes} of ${usage.dailyLimitMinutes} min used",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Slate400
                                )
                            }
                        }
                        if (usage.blockedCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MintContainer,
                                border = androidx.compose.foundation.BorderStroke(1.dp, MintBorder)
                            ) {
                                Text(
                                    text = "${usage.blockedCount} shielded",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                    color = Mint300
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
                        text = "Recent Interceptions",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        ),
                        color = Slate400
                    )
                }

                items(filteredRecentBlocked) { attempt ->
                    val meta = PlatformMeta.forId(attempt.platformId)
                    val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                    val formattedTime = timeFormat.format(Date(attempt.timestamp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, Slate700, RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = Slate850),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .background(Slate800, CircleShape)
                                    .border(1.dp, MintBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Shield,
                                    contentDescription = null,
                                    tint = Mint400,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${meta.displayName}: ${attempt.reason}",
                                    color = Slate300,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = formattedTime,
                                    color = Slate400,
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
                        .border(1.dp, Slate700, RoundedCornerShape(14.dp)),
                    colors = CardDefaults.cardColors(containerColor = Slate850),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = Slate400,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Measurement Scope: In-app filtered browser time is measured locally with exact session precision. Original native app usage is measured if system Usage Access permission is granted. Background audio and Picture-in-Picture (PiP) cannot be distinguished by standard Android APIs.",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 12.sp,
                                lineHeight = 18.sp
                            ),
                            color = Slate400
                        )
                    }
                }
            }
        }

        if (showClearDialog) {
            AlertDialog(
                onDismissRequest = { showClearDialog = false },
                title = { Text("Clear Statistics", fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        text = "This clears your local usage logs and interception history. Your website logins and cookies will NOT be deleted.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate300
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.clearStatistics()
                            showClearDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Slate800),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Slate700),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Clear Logs", color = Rose400)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showClearDialog = false }) {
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
