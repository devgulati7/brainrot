package com.antibrainrot.app.ui.blocking

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import com.antibrainrot.app.ui.theme.Mint300
import com.antibrainrot.app.ui.theme.Mint400
import com.antibrainrot.app.ui.theme.MintBorder
import com.antibrainrot.app.ui.theme.MintContainer
import com.antibrainrot.app.ui.theme.OnMint
import com.antibrainrot.app.ui.theme.Slate300
import com.antibrainrot.app.ui.theme.Slate400
import com.antibrainrot.app.ui.theme.Slate50
import com.antibrainrot.app.ui.theme.Slate700
import com.antibrainrot.app.ui.theme.Slate850
import com.antibrainrot.app.ui.theme.Slate900
import com.antibrainrot.app.ui.theme.Slate950

class BlockingActivity : ComponentActivity() {

    companion object {
        const val EXTRA_PLATFORM_ID = "extra_platform_id"
        const val EXTRA_REASON = "extra_reason"
    }

    private val currentPlatformId = mutableStateOf(PlatformId.YOUTUBE)
    private val currentReason = mutableStateOf("Redirection active")

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        updateFromIntent(intent)
    }

    private fun updateFromIntent(intent: Intent?) {
        val platformIdStr = intent?.getStringExtra(EXTRA_PLATFORM_ID) ?: PlatformId.YOUTUBE.id
        currentReason.value = intent?.getStringExtra(EXTRA_REASON) ?: "Redirection active"
        currentPlatformId.value = PlatformId.fromId(platformIdStr) ?: PlatformId.YOUTUBE
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        updateFromIntent(intent)

        setContent {
            AntiBrainrotTheme(darkTheme = true) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Slate950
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
                            val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                                addCategory(Intent.CATEGORY_HOME)
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            startActivity(homeIntent)
                            finish()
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
            colors = CardDefaults.cardColors(containerColor = Slate900),
            shape = RoundedCornerShape(20.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Slate700)
        ) {
            Column(
                modifier = Modifier.padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Calm Mindful Status Indicator
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .background(MintContainer, CircleShape)
                        .border(1.dp, MintBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = null,
                        tint = Mint400,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Intentional Boundary Tag
                Box(
                    modifier = Modifier
                        .background(MintContainer, RoundedCornerShape(8.dp))
                        .border(1.dp, MintBorder, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Intentional Boundary Active",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = Mint300
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "A Mindful Pause",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = Slate50
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "You set a boundary to redirect ${meta.displayName}.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = Slate300,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Short-form distraction feeds are filtered out so you can browse intentionally without endless scrolling.",
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                    textAlign = TextAlign.Center,
                    color = Slate400
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Primary Button: Continue in Filtered Browser
                Button(
                    onClick = onOpenFilteredWeb,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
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
                        text = "Continue in Filtered Browser",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = OnMint
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Secondary Button: Go Back / Exit
                OutlinedButton(
                    onClick = onClose,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate700),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Slate300
                    )
                ) {
                    Text(
                        text = "Go Back",
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = Slate300
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Protected locally on device \u2022 No data leaves your phone",
                    style = MaterialTheme.typography.labelSmall,
                    color = Slate400,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
