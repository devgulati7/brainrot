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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antibrainrot.app.MainActivity
import com.antibrainrot.app.domain.model.PlatformId
import com.antibrainrot.app.domain.model.PlatformMeta
import com.antibrainrot.app.ui.theme.AntiBrainrotTheme
import com.antibrainrot.app.ui.theme.CanvasWarm
import com.antibrainrot.app.ui.theme.EvergreenPrimary
import com.antibrainrot.app.ui.theme.InkPrimary
import com.antibrainrot.app.ui.theme.InkSecondary
import com.antibrainrot.app.ui.theme.InkTertiary
import com.antibrainrot.app.ui.theme.LineDivider
import com.antibrainrot.app.ui.theme.OnEvergreen
import com.antibrainrot.app.ui.theme.SageLine
import com.antibrainrot.app.ui.theme.SageTint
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
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = SurfaceClean),
            shape = RoundedCornerShape(14.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, LineDivider)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Calm Mindful Status Indicator
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .background(SageTint, CircleShape)
                        .border(1.dp, SageLine, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = EvergreenPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Intentional Boundary Tag
                Box(
                    modifier = Modifier
                        .background(SageTint, RoundedCornerShape(6.dp))
                        .border(1.dp, SageLine, RoundedCornerShape(6.dp))
                        .padding(horizontal = 9.dp, vertical = 2.5.dp)
                ) {
                    Text(
                        text = "Intentional Boundary Active",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                        color = EvergreenPrimary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (platformId == PlatformId.INSTAGRAM) "Instagram is blocked" else "${meta.displayName} is blocked",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Normal,
                        fontSize = 22.sp
                    ),
                    color = InkPrimary
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "You set a boundary to redirect ${meta.displayName}.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = InkPrimary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Short-form distraction feeds are filtered out so you can browse intentionally without endless scrolling.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp
                    ),
                    textAlign = TextAlign.Center,
                    color = InkSecondary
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

                // Prominent Primary Action Button: Play a 1-minute Matiks duel instead
                Button(
                    onClick = onPlayMatiks,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EvergreenPrimary,
                        contentColor = OnEvergreen
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "Play a 1-minute Matiks duel instead",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = OnEvergreen
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Secondary Action Button: Continue in Filtered Browser
                OutlinedButton(
                    onClick = onOpenFilteredWeb,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, LineDivider),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = InkPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInBrowser,
                        contentDescription = null,
                        tint = InkPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = "Continue in Filtered Browser",
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = InkPrimary
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Tertiary Action Button: Exit to Home
                OutlinedButton(
                    onClick = onClose,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, LineDivider),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = InkSecondary
                    )
                ) {
                    Text(
                        text = "Exit to Home",
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.5.sp,
                        color = InkSecondary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Protected locally on device \u2022 No data leaves your phone",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                    color = InkTertiary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
