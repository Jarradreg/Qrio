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
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blastlabs.qrio.BuildConfig
import com.blastlabs.qrio.data.ReleaseInfo
import com.blastlabs.qrio.data.SettingsStore
import com.blastlabs.qrio.data.UpdateChecker
import com.blastlabs.qrio.ui.components.GlowBackdrop
import com.blastlabs.qrio.ui.components.ScreenHeader
import com.blastlabs.qrio.ui.components.SectionLabel
import com.blastlabs.qrio.ui.components.TinyPill
import com.blastlabs.qrio.ui.theme.Amber
import com.blastlabs.qrio.ui.theme.Bone
import com.blastlabs.qrio.ui.theme.Gold
import com.blastlabs.qrio.ui.theme.Ink
import com.blastlabs.qrio.ui.theme.InkCard
import com.blastlabs.qrio.ui.theme.Line
import com.blastlabs.qrio.ui.theme.Motion
import com.blastlabs.qrio.ui.theme.Muted
import com.blastlabs.qrio.ui.theme.QrioShape
import com.blastlabs.qrio.ui.theme.Signal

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
    var message by remember { mutableStateOf("Checking for a new cut") }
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
                "Updates need Wi-Fi. Everything else still works."
            } else {
                "You are offline. Qrio still scans."
            }
            return@LaunchedEffect
        }
        checking = true
        message = "Checking for a new cut"
        try {
            val found = UpdateChecker.latest(settings.updateOwner, settings.updateRepo)
            release = found
            hasUpdate = UpdateChecker.isNewer(found.version, BuildConfig.VERSION_NAME)
            message = if (hasUpdate) "A new version is waiting." else "You are on the latest cut."
        } catch (e: Exception) {
            errorDetail = e.message?.take(140) ?: "Unknown error"
            message = "Could not reach the release feed."
        } finally {
            checking = false
        }
    }

    Box(modifier = modifier.fillMaxSize().background(Ink)) {
        GlowBackdrop(Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            ScreenHeader(
                title = "Updates",
                subtitle = "New cuts, only over Wi-Fi",
                onBack = onBack,
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(QrioShape.Card))
                    .background(InkCard)
                    .border(1.dp, Line, RoundedCornerShape(QrioShape.Card))
                    .padding(20.dp),
            ) {
                Column {
                    SectionLabel("Installed")
                    Text(
                        text = "v${BuildConfig.VERSION_NAME}",
                        color = Bone,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(text = "Build ${BuildConfig.VERSION_CODE}", color = Muted, fontSize = 12.5.sp)
                    Spacer(Modifier.height(18.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TinyPill(
                            text = when {
                                hasUpdate -> "Update available"
                                release != null -> "Up to date"
                                offline -> "Wi-Fi needed"
                                errorDetail != null -> "Check failed"
                                else -> "Checking"
                            },
                            color = when {
                                hasUpdate -> Amber
                                release != null -> Signal
                                else -> Muted
                            },
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(text = message, color = Muted, fontSize = 13.sp, lineHeight = 19.sp)

                    AnimatedVisibility(
                        visible = checking,
                        enter = fadeIn(tween(Motion.Fast)) + slideInVertically(tween(Motion.Fast)) { it / 4 },
                        exit = fadeOut(tween(Motion.Fast)),
                    ) {
                        Row(
                            modifier = Modifier.padding(top = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CircularProgressIndicator(
                                color = Amber,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(text = "Checking the release feed", color = Amber, fontSize = 12.5.sp)
                        }
                    }

                    if (offline) {
                        Spacer(Modifier.height(14.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Filled.Wifi,
                                contentDescription = null,
                                tint = Muted,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(text = "Scanning and history work offline", color = Muted, fontSize = 12.sp)
                        }
                    }
                    errorDetail?.let {
                        Spacer(Modifier.height(10.dp))
                        Text(text = it, color = Muted, fontSize = 11.5.sp)
                    }
                }
            }

            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onCheck,
                    enabled = !checking,
                    colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = Ink),
                ) { Text(text = if (checking) "Checking" else "Check now", fontSize = 13.sp) }
                OutlinedButton(onClick = {
                    val url = "https://github.com/${settings.updateOwner}/${settings.updateRepo}/releases"
                    try {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    } catch (_: Exception) {
                        Toast.makeText(context, "No browser available", Toast.LENGTH_SHORT).show()
                    }
                }) { Text(text = "Releases", fontSize = 13.sp) }
            }

            AnimatedVisibility(
                visible = release != null,
                enter = fadeIn(tween(Motion.Medium)) + slideInVertically(tween(Motion.Medium)) { it / 5 },
                exit = fadeOut(tween(Motion.Fast)),
            ) {
                release?.let { found ->
                    Spacer(Modifier.height(24.dp))
                    SectionLabel("Latest release")
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(QrioShape.Card))
                            .background(InkCard)
                            .border(1.dp, Line, RoundedCornerShape(QrioShape.Card))
                            .padding(20.dp),
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "v${found.version}",
                                    color = Gold,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                if (found.publishedAt.isNotBlank()) {
                                    Spacer(Modifier.width(10.dp))
                                    Text(text = found.publishedAt, color = Muted, fontSize = 11.sp)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(text = found.title, color = Bone, fontSize = 14.sp)
                            Spacer(Modifier.height(14.dp))
                            Text(text = found.notes, color = Muted, fontSize = 13.sp, lineHeight = 19.sp)
                            Spacer(Modifier.height(18.dp))
                            Button(
                                modifier = Modifier.fillMaxWidth(),
                                enabled = hasUpdate,
                                colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = Ink),
                                onClick = {
                                    val url = found.assetUrl ?: found.pageUrl
                                    try {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    } catch (_: Exception) {
                                        Toast.makeText(context, "No browser available", Toast.LENGTH_SHORT).show()
                                    }
                                },
                            ) {
                                Text(
                                    text = if (found.assetUrl != null) "Download APK" else "Open release page",
                                    fontSize = 13.sp,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
            Text(
                text = "Updates are checked from GitHub Releases over Wi-Fi. Qrio scans, saves and reads history entirely offline.",
                color = Muted,
                fontSize = 12.sp,
                lineHeight = 18.sp,
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}
