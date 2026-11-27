package com.blastlabs.qrio.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blastlabs.qrio.BuildConfig
import com.blastlabs.qrio.data.ReleaseInfo
import com.blastlabs.qrio.data.SettingsStore
import com.blastlabs.qrio.data.UpdateChecker
import com.blastlabs.qrio.ui.components.AuroraBackdrop
import com.blastlabs.qrio.ui.components.GlassButton
import com.blastlabs.qrio.ui.components.GlassCard
import com.blastlabs.qrio.ui.components.GlassOutlineButton
import com.blastlabs.qrio.ui.components.GlassPill
import com.blastlabs.qrio.ui.components.HamsterMark
import com.blastlabs.qrio.ui.components.ScreenHeader
import com.blastlabs.qrio.ui.components.SectionLabel
import com.blastlabs.qrio.ui.theme.Mint
import com.blastlabs.qrio.ui.theme.Paper
import com.blastlabs.qrio.ui.theme.Subtle
import com.blastlabs.qrio.ui.theme.VioletLight
import com.blastlabs.qrio.ui.theme.Void

@Composable
fun UpdateScreen(
    settings: SettingsStore,
    checkToken: Int,
    onCheck: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var release by remember { mutableStateOf<ReleaseInfo?>(null) }
    var checking by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Checking for a newer cut") }
    var hasUpdate by remember { mutableStateOf(false) }
    var offline by remember { mutableStateOf(false) }
    var errorDetail by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(checkToken) {
        release = null
        hasUpdate = false
        errorDetail = null
        offline = false
        if (!UpdateChecker.isOnWifi(context)) {
            offline = true
            message = if (UpdateChecker.isOnline(context)) {
                "Updates travel over Wi-Fi only. Everything else still works."
            } else {
                "You are offline. Qrio still scans, saves and reads history."
            }
            return@LaunchedEffect
        }
        checking = true
        message = "Looking through the release feed"
        try {
            val found = UpdateChecker.latest(settings.updateOwner, settings.updateRepo)
            release = found
            hasUpdate = UpdateChecker.isNewer(found.version, BuildConfig.VERSION_NAME)
            message = if (hasUpdate) {
                "A newer cut is waiting for you."
            } else {
                "You are on Hamster. Nothing newer yet."
            }
        } catch (e: Exception) {
            errorDetail = e.message?.take(140) ?: "Unknown error"
            message = "The release feed could not be reached."
        } finally {
            checking = false
        }
    }

    Box(modifier.fillMaxSize().background(Void)) {
        AuroraBackdrop(Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            ScreenHeader("Updates", "New cuts, only over Wi-Fi.", onBack)

            GlassCard(accent = VioletLight) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HamsterMark(modifier = Modifier.size(92.dp))
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        SectionLabel("Installed cut")
                        Text("Hamster", color = Paper, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text("Build ${BuildConfig.VERSION_CODE} · by Blast Labs", color = Subtle, fontSize = 13.sp)
                    }
                }
                Spacer(Modifier.height(20.dp))
                GlassPill(
                    text = when {
                        hasUpdate -> "Update available"
                        release != null -> "Up to date"
                        offline -> "Wi-Fi needed"
                        errorDetail != null -> "Check failed"
                        else -> "Checking"
                    },
                    color = when {
                        hasUpdate -> VioletLight
                        release != null -> Mint
                        else -> Subtle
                    },
                )
                Spacer(Modifier.height(12.dp))
                Text(message, color = Subtle, fontSize = 15.sp, lineHeight = 22.sp)

                AnimatedVisibility(
                    visible = checking,
                    enter = fadeIn(tween(220)) + slideInVertically(tween(280)) { it / 5 },
                    exit = fadeOut(tween(180)),
                ) {
                    Row(Modifier.padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(color = VioletLight, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text("Checking the release feed", color = VioletLight, fontSize = 13.sp)
                    }
                }
                errorDetail?.let {
                    Spacer(Modifier.height(10.dp))
                    Text(it, color = Subtle, fontSize = 12.sp)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassButton(
                    label = if (checking) "Checking" else "Check now",
                    onClick = onCheck,
                    icon = Icons.Filled.Refresh,
                    enabled = !checking,
                    modifier = Modifier.weight(1f),
                )
                GlassOutlineButton(
                    label = "Releases",
                    onClick = {
                        val url = "https://github.com/${settings.updateOwner}/${settings.updateRepo}/releases"
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                        } catch (_: Exception) {
                            Toast.makeText(context, "No browser available", Toast.LENGTH_SHORT).show()
                        }
                    },
                    icon = Icons.Filled.OpenInNew,
                    modifier = Modifier.weight(0.8f),
                )
            }

            AnimatedVisibility(
                visible = release != null,
                enter = fadeIn(tween(320)) + slideInVertically(tween(400)) { it / 6 },
                exit = fadeOut(tween(180)),
            ) {
                release?.let { found ->
                    Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        SectionLabel("Latest release")
                        GlassCard(accent = Mint) {
                            Text(
                                UpdateChecker.displayName(found.version),
                                color = Paper,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            if (found.publishedAt.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(found.publishedAt, color = Subtle, fontSize = 12.sp)
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(found.title, color = VioletLight, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(12.dp))
                            Text(found.notes, color = Subtle, fontSize = 14.sp, lineHeight = 21.sp)
                            Spacer(Modifier.height(20.dp))
                            GlassButton(
                                label = if (found.assetUrl != null) "Download APK" else "Open release page",
                                enabled = hasUpdate,
                                onClick = {
                                    val url = found.assetUrl ?: found.pageUrl
                                    try {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    } catch (_: Exception) {
                                        Toast.makeText(context, "No browser available", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            Text(
                text = "Qrio checks GitHub Releases over Wi-Fi. If the API is busy, it uses the public release feed instead.",
                color = Subtle,
                fontSize = 13.sp,
                lineHeight = 20.sp,
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}
