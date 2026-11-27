package com.blastlabs.qrio.ui.screens

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blastlabs.qrio.BuildConfig
import com.blastlabs.qrio.data.SettingsStore
import com.blastlabs.qrio.data.UpdateChecker
import com.blastlabs.qrio.ui.components.GlowBackdrop
import com.blastlabs.qrio.ui.components.NavRow
import com.blastlabs.qrio.ui.components.QrioCard
import com.blastlabs.qrio.ui.components.QrioDivider
import com.blastlabs.qrio.ui.components.Reveal
import com.blastlabs.qrio.ui.components.ScreenHeader
import com.blastlabs.qrio.ui.components.SectionLabel
import com.blastlabs.qrio.ui.components.TinyPill
import com.blastlabs.qrio.ui.components.ToggleRow
import com.blastlabs.qrio.ui.theme.Amber
import com.blastlabs.qrio.ui.theme.Bone
import com.blastlabs.qrio.ui.theme.Ink
import com.blastlabs.qrio.ui.theme.InkCard
import com.blastlabs.qrio.ui.theme.Motion
import com.blastlabs.qrio.ui.theme.Muted
import com.blastlabs.qrio.ui.theme.QrioShape
import com.blastlabs.qrio.ui.theme.Signal

@Composable
fun SettingsScreen(
    settings: SettingsStore,
    onOpenUpdates: (force: Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var updateStatus by remember { mutableStateOf("Idle") }
    var taps by remember { mutableIntStateOf(0) }
    var lastTap by remember { mutableLongStateOf(0L) }
    var showAbout by remember { mutableStateOf(false) }

    var ownerText by remember { mutableStateOf(settings.updateOwner) }
    var repoText by remember { mutableStateOf(settings.updateRepo) }

    val fieldColors = TextFieldDefaults.colors(
        focusedTextColor = Bone,
        unfocusedTextColor = Bone,
        focusedContainerColor = InkCard,
        unfocusedContainerColor = InkCard,
        focusedIndicatorColor = Amber,
        unfocusedIndicatorColor = Muted.copy(alpha = 0.4f),
        focusedLabelColor = Amber,
        unfocusedLabelColor = Muted,
        cursorColor = Amber,
    )

    LaunchedEffect(Unit) {
        updateStatus = if (!UpdateChecker.isOnWifi(context)) {
            "Offline"
        } else {
            try {
                val release = UpdateChecker.latest(settings.updateOwner, settings.updateRepo)
                if (UpdateChecker.isNewer(release.version, BuildConfig.VERSION_NAME)) "Available" else "Current"
            } catch (_: Exception) {
                "Error"
            }
        }
    }

    Box(modifier = modifier.fillMaxSize().background(Ink)) {
        GlowBackdrop(Modifier.fillMaxSize())
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 18.dp)) {
            ScreenHeader(
                title = "Settings",
                subtitle = "Make it yours. Keep it quiet.",
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(24.dp),
            ) {
                item {
                    SectionLabel("Camera")
                    QrioCard {
                        Row(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 68.dp).padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("Start with", color = Bone, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(4.dp))
                                Text("Back or front camera", color = Muted, fontSize = 12.5.sp)
                            }
                            Row(
                                modifier = Modifier
                                    .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(QrioShape.Pill)),
                            ) {
                                Segment("Back", !settings.useFrontCamera) {
                                    settings.putUseFrontCamera(false)
                                }
                                Segment("Front", settings.useFrontCamera) {
                                    settings.putUseFrontCamera(true)
                                }
                            }
                        }
                        QrioDivider()
                        ToggleRow(
                            title = "Focus mode",
                            subtitle = "Tap the frame to focus · beta",
                            checked = settings.focusMode,
                            onCheckedChange = { settings.putFocusMode(it) },
                            icon = Icons.Filled.CameraAlt,
                        )
                    }
                }

                item {
                    SectionLabel("Sound & image")
                    QrioCard {
                        ToggleRow(
                            title = "Scan sound",
                            subtitle = "A soft click when a code is read",
                            checked = settings.scanSound,
                            onCheckedChange = { settings.putScanSound(it) },
                            icon = Icons.AutoMirrored.Filled.VolumeUp,
                        )
                        QrioDivider()
                        ToggleRow(
                            title = "Haptics",
                            subtitle = "A quiet pulse instead of noise",
                            checked = settings.haptics,
                            onCheckedChange = { settings.putHaptics(it) },
                        )
                        QrioDivider()
                        ToggleRow(
                            title = "Cinematic dim",
                            subtitle = "Softens the edges around the frame, without lag",
                            checked = settings.blurBackground,
                            onCheckedChange = { settings.putBlurBackground(it) },
                            icon = Icons.Filled.BlurOn,
                        )
                        QrioDivider()
                        ToggleRow(
                            title = "High scan quality",
                            subtitle = "Sharper detection, slightly more work",
                            checked = settings.highQuality,
                            onCheckedChange = { settings.putHighQuality(it) },
                            icon = Icons.Filled.HighQuality,
                        )
                    }
                }

                item {
                    SectionLabel("Updates")
                    QrioCard {
                        NavRow(
                            title = "Check for updates",
                            subtitle = when (updateStatus) {
                                "Available" -> "A new version is ready"
                                "Offline" -> "Connect to Wi-Fi to check"
                                "Error" -> "Could not reach the release feed"
                                "Current" -> "You are on the latest cut"
                                else -> "Checks GitHub Releases over Wi-Fi"
                            },
                            icon = Icons.Filled.SystemUpdate,
                            onClick = { onOpenUpdates(false) },
                            trailing = {
                                if (updateStatus == "Available") TinyPill("New", color = Amber)
                                else if (updateStatus == "Current") TinyPill("Current", color = Signal)
                            },
                        )
                    }
                }

                item {
                    SectionLabel("About")
                    QrioCard {
                        NavRow(
                            title = "About Qrio",
                            subtitle = "By Blast Labs · no ads, no tracking",
                            icon = Icons.Filled.Info,
                            onClick = { showAbout = true },
                            trailing = { TinyPill("Offline", color = Muted) },
                        )
                        QrioDivider()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val now = System.currentTimeMillis()
                                    taps = if (now - lastTap < 4_000L) taps + 1 else 1
                                    lastTap = now
                                    if (taps >= 5) {
                                        val turningOn = !settings.devMode
                                        settings.putDevMode(turningOn)
                                        taps = 0
                                        Toast.makeText(
                                            context,
                                            if (turningOn) "Developer mode enabled" else "Developer mode disabled",
                                            Toast.LENGTH_SHORT,
                                        ).show()
                                    }
                                }
                                .heightIn(min = 60.dp)
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("Version", color = Bone, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.weight(1f))
                            Text(
                                text = "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                                color = if (settings.devMode) Amber else Muted,
                                fontSize = 13.sp,
                            )
                        }
                    }
                }

                item {
                    Reveal(visible = settings.devMode) {
                        Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(18.dp)) {
                            SectionLabel("Developer")
                            QrioCard {
                                NavRow(
                                    title = "Developer mode",
                                    subtitle = "Tap version five times to toggle",
                                    icon = Icons.Filled.Code,
                                    onClick = { settings.putDevMode(!settings.devMode) },
                                    trailing = { TinyPill("On", color = Amber) },
                                )
                                QrioDivider()
                                OutlinedTextField(
                                    value = ownerText,
                                    onValueChange = {
                                        ownerText = it
                                        settings.putRepoOwner(it.trim())
                                    },
                                    label = { Text("GitHub owner", fontSize = 12.sp) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                                    colors = fieldColors,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                )
                                Spacer(Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = repoText,
                                    onValueChange = {
                                        repoText = it
                                        settings.putRepoName(it.trim())
                                    },
                                    label = { Text("GitHub repository", fontSize = 12.sp) },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                                    colors = fieldColors,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                                )
                                Spacer(Modifier.height(14.dp))
                                Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = { onOpenUpdates(true) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = Ink),
                                    ) { Text("Force check", fontSize = 12.sp) }
                                    OutlinedButton(onClick = {
                                        ownerText = "Jarradreg"
                                        repoText = "Qrio"
                                        settings.putRepoOwner("Jarradreg")
                                        settings.putRepoName("Qrio")
                                    }) { Text("Reset", fontSize = 12.sp) }
                                }
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = "api.github.com/repos/${settings.updateOwner}/${settings.updateRepo}/releases/latest",
                                    color = Muted,
                                    fontSize = 10.5.sp,
                                )
                                Spacer(Modifier.height(12.dp))
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Qrio scans on device. No ads, no analytics, no account. Updates check over Wi-Fi only.",
                        color = Muted,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(bottom = 18.dp),
                    )
                }
            }
        }

        if (showAbout) {
            AlertDialog(
                onDismissRequest = { showAbout = false },
                containerColor = InkCard,
                title = { Text(text = "Qrio", color = Bone, fontWeight = FontWeight.SemiBold) },
                text = {
                    Text(
                        text = "A quiet, offline-first code reader by Blast Labs. " +
                            "Reads QR codes and barcodes on your device. " +
                            "Version ${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE}).",
                        color = Muted,
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                    )
                },
                confirmButton = {
                    TextButton(onClick = { showAbout = false }) { Text("Done", color = Amber) }
                },
            )
        }
    }
}

@Composable
private fun Segment(label: String, active: Boolean, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = tween(Motion.Fast, easing = FastOutSlowInEasing),
        label = "segment-press",
    )
    val background by animateColorAsState(
        targetValue = if (active) Amber else Color.Transparent,
        animationSpec = tween(Motion.Fast),
        label = "segment-color",
    )
    Box(
        modifier = Modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .background(background, RoundedCornerShape(QrioShape.Pill))
            .padding(horizontal = 18.dp, vertical = 9.dp),
    ) {
        Text(
            text = label,
            color = if (active) Ink else Muted,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
