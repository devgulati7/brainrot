package com.antibrainrot.app.ui.blocking

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.compose.ui.platform.LocalContext
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antibrainrot.app.MainActivity
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.domain.model.PlatformMeta
import com.antibrainrot.app.ui.theme.AntiBrainrotTheme
import com.antibrainrot.app.ui.theme.BlueBorder
import com.antibrainrot.app.ui.theme.BlueContainer
import com.antibrainrot.app.ui.theme.BrandSky
import com.antibrainrot.app.ui.theme.CanvasSlate
import com.antibrainrot.app.ui.theme.CanvasWarm
import com.antibrainrot.app.ui.theme.EvergreenPrimary
import com.antibrainrot.app.ui.theme.InkPrimary
import com.antibrainrot.app.ui.theme.InkSecondary
import com.antibrainrot.app.ui.theme.InkTertiary
import com.antibrainrot.app.ui.theme.LineDivider
import com.antibrainrot.app.ui.theme.OnEvergreen
import com.antibrainrot.app.ui.theme.SageLine
import com.antibrainrot.app.ui.theme.SageTint
import com.antibrainrot.app.ui.theme.Slate400
import com.antibrainrot.app.ui.theme.Slate700
import com.antibrainrot.app.ui.theme.Slate900
import com.antibrainrot.app.ui.theme.SurfaceClean

class BlockingActivity : ComponentActivity() {

    companion object {
        const val EXTRA_PLATFORM_ID = "extra_platform_id"
        const val EXTRA_REASON = "extra_reason"
    }

    private val currentPlatformId = mutableStateOf(PlatformId.YOUTUBE)
    private val currentReason = mutableStateOf("Redirection active")

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        overridePendingTransition(0, 0)
        setIntent(intent)
        updateFromIntent(intent)
    }

    private fun updateFromIntent(intent: Intent?) {
        val platformIdStr = intent?.getStringExtra(EXTRA_PLATFORM_ID) ?: PlatformId.YOUTUBE.id
        currentReason.value = intent?.getStringExtra(EXTRA_REASON) ?: "Redirection active"
        currentPlatformId.value = PlatformId.fromId(platformIdStr) ?: PlatformId.YOUTUBE
    }

    private fun returnToHome() {
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(homeIntent)
        finishAndRemoveTask()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        overridePendingTransition(0, 0)
        updateFromIntent(intent)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                returnToHome()
            }
        })

        setContent {
            AntiBrainrotTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = CanvasWarm
                ) {
                    val platformId by currentPlatformId
                    val reason by currentReason
                    BlockingShieldContent(
                        platformId = platformId,
                        reason = reason,
                        onOpenFilteredWeb = {
                            val intent = Intent(this, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                                putExtra(MainActivity.EXTRA_OPEN_PLATFORM, platformId.id)
                            }
                            startActivity(intent)
                            finish()
                        },
                        onClose = {
                            returnToHome()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun BlockingShieldContent(
    platformId: PlatformId,
    reason: String,
    onOpenFilteredWeb: () -> Unit,
    onClose: () -> Unit
) {
    val meta = PlatformMeta.forId(platformId)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasSlate)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, LineDivider, RoundedCornerShape(20.dp)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceClean),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Calm Mindful Status Indicator
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(BlueContainer, CircleShape)
                        .border(1.dp, BlueBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = BrandSky,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Intentional Boundary Tag
                Surface(
                    shape = RoundedCornerShape(9999.dp),
                    color = BlueContainer,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BlueBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(BrandSky, CircleShape)
                        )
                        Text(
                            text = "Intentional Boundary Active",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold),
                            color = BrandSky
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (platformId == PlatformId.INSTAGRAM) "Instagram is blocked" else "${meta.displayName} is blocked",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    ),
                    color = Slate900,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "You set a boundary to redirect ${meta.displayName}.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = Slate900,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Short-form distraction feeds are filtered out so you can browse intentionally without endless scrolling.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    ),
                    textAlign = TextAlign.Center,
                    color = Slate700
                )

                Spacer(modifier = Modifier.height(20.dp))

                val context = LocalContext.current
                val onPlayMatiks: () -> Unit = {
                    val pm = context.packageManager
                    val launchIntent = (pm.getLaunchIntentForPackage("com.matiks.app")
                        ?: Intent(Intent.ACTION_MAIN).apply {
                            setClassName("com.matiks.app", "com.matiks.app.MainActivityDefault")
                            addCategory(Intent.CATEGORY_LAUNCHER)
                        }).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                        }
                    try {
                        context.startActivity(launchIntent)
                        (context as? android.app.Activity)?.finish()
                    } catch (e: Exception) {
                        Log.e("BlockingActivity", "Failed to launch Matiks app", e)
                    }
                }

                // Primary Action Button: Open Matiks (52dp height, 16dp corners, Sky 600)
                Button(
                    onClick = onPlayMatiks,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BrandSky,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = "Open Matiks",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Choose a 1-minute duel or math challenge",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Secondary Action Button: Continue in Filtered Browser
                OutlinedButton(
                    onClick = onOpenFilteredWeb,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, LineDivider),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SurfaceClean,
                        contentColor = Slate900
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInBrowser,
                        contentDescription = null,
                        tint = Slate900,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Continue in Filtered Browser",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        color = Slate900
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Tertiary Action Button: Exit to Home
                OutlinedButton(
                    onClick = onClose,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, LineDivider),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = SurfaceClean,
                        contentColor = Slate700
                    )
                ) {
                    Text(
                        text = "Exit to Home",
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = Slate700
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "Protected locally on device \u2022 No data leaves your phone",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                    color = Slate400,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
