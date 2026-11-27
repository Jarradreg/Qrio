package com.blastlabs.qrio.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blastlabs.qrio.BuildConfig
import com.blastlabs.qrio.data.ScanFeedback
import com.blastlabs.qrio.data.SettingsStore
import com.blastlabs.qrio.data.UpdateChecker
import com.blastlabs.qrio.ui.components.AuroraBackdrop
import com.blastlabs.qrio.ui.components.GlassButton
import com.blastlabs.qrio.ui.components.GlassCard
import com.blastlabs.qrio.ui.components.GlassNavRow
import com.blastlabs.qrio.ui.components.GlassOutlineButton
import com.blastlabs.qrio.ui.components.GlassPill
import com.blastlabs.qrio.ui.components.GlassSegmented
import com.blastlabs.qrio.ui.components.GlassSwitchRow
import com.blastlabs.qrio.ui.components.Hairline
import com.blastlabs.qrio.ui.components.HamsterMark
import com.blastlabs.qrio.ui.components.ScreenHeader
import com.blastlabs.qrio.ui.components.SectionLabel
import com.blastlabs.qrio.ui.theme.Mint
import com.blastlabs.qrio.ui.theme.Paper
import com.blastlabs.qrio.ui.theme.Subtle
import com.blastlabs.qrio.ui.theme.VioletLight
import com.blastlabs.qrio.ui.theme.Void

@Composable
fun SettingsHomeScreen(
    settings: SettingsStore,
    onCamera: () -> Unit,
    onSound: () -> Unit,
    onPrivacy: () -> Unit,
    onUpdates: () -> Unit,
    onAbout: () -> Unit,
    onQuit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var updateStatus by remember { mutableStateOf("Idle") }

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

    Box(modifier.fillMaxSize().background(Void)) {
        AuroraBackdrop(Modifier.fillMaxSize())
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            item {
                Text(
                    text = "Settings",
                    color = Paper,
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-1.1).sp,
                )
                Spacer(Modifier.height(6.dp))
                Text(text = "Make Hamster feel like yours.", color = Subtle, fontSize = 15.sp)
            }

            item {
                GlassCard(accent = VioletLight) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        HamsterMark(modifier = Modifier.size(74.dp))
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Hamster", color = Paper, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text("The first named cut of Qrio", color = Subtle, fontSize = 13.sp)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row {
                        GlassPill("Build ${BuildConfig.VERSION_CODE}")
                        Spacer(Modifier.width(8.dp))
                        GlassPill("Offline first", color = Mint)
                    }
                }
            }

            item {
                SectionLabel("Make it yours")
                GlassCard(accent = VioletLight, padded = false) {
                    Column(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                        GlassNavRow(
                            title = "Camera & scan",
                            subtitle = if (settings.useFrontCamera) "Front camera · smart focus" else "Back camera · smart focus",
                            icon = Icons.Filled.CameraAlt,
                            onClick = onCamera,
                        )
                        Hairline(Modifier.padding(start = 58.dp))
                        GlassNavRow(
                            title = "Sound & feedback",
                            subtitle = if (settings.scanSound) "Scan sound and haptics on" else "Silent scanning",
                            icon = Icons.AutoMirrored.Filled.VolumeUp,
                            onClick = onSound,
                        )
                        Hairline(Modifier.padding(start = 58.dp))
                        GlassNavRow(
                            title = "Privacy",
                            subtitle = if (settings.saveScans) "Scans stay here, on this device" else "New scans are not saved",
                            icon = Icons.Filled.Lock,
                            onClick = onPrivacy,
                        )
                    }
                }
            }

            item {
                SectionLabel("Qrio")
                GlassCard(accent = Mint, padded = false) {
                    Column(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                        GlassNavRow(
                            title = "Updates",
                            subtitle = when (updateStatus) {
                                "Available" -> "A newer cut is waiting"
                                "Offline" -> "Connect to Wi-Fi to check"
                                "Error" -> "Could not reach the release feed"
                                else -> "Checking over Wi-Fi only"
                            },
                            icon = Icons.Filled.SystemUpdate,
                            onClick = onUpdates,
                            trailing = {
                                if (updateStatus == "Available") GlassPill("New")
                                else if (updateStatus == "Current") GlassPill("Current", color = Mint)
                            },
                        )
                        Hairline(Modifier.padding(start = 58.dp))
                        GlassNavRow(
                            title = "About Qrio",
                            subtitle = "Hamster, the people behind it, and the fine print",
                            icon = Icons.Filled.Info,
                            onClick = onAbout,
                        )
                        Hairline(Modifier.padding(start = 58.dp))
                        GlassNavRow(
                            title = "Quit Qrio",
                            subtitle = "Close the app and come back whenever you like",
                            icon = Icons.Filled.Logout,
                            onClick = onQuit,
                        )
                    }
                }
            }

            item {
                Text(
                    text = "No ads. No analytics. No account. Scanning always works offline.",
                    color = Subtle,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(bottom = 24.dp),
                )
            }
        }
    }
}

@Composable
fun CameraSettingsScreen(
    settings: SettingsStore,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
            ScreenHeader("Camera & scan", "A cleaner view, tuned to you.", onBack)
            GlassCard {
                Text("Start with", color = Paper, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(12.dp))
                GlassSegmented(
                    options = listOf("Back camera", "Front camera"),
                    selected = if (settings.useFrontCamera) 1 else 0,
                    onSelect = { settings.putUseFrontCamera(it == 1) },
                )
            }
            GlassCard(accent = VioletLight, padded = false) {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                    GlassSwitchRow(
                        title = "Cinematic blur",
                        subtitle = "Softens everything outside the frame while you scan",
                        checked = settings.blurBackground,
                        onCheckedChange = { settings.putBlurBackground(it) },
                        icon = Icons.Filled.BlurOn,
                    )
                    Hairline(Modifier.padding(start = 58.dp))
                    GlassSwitchRow(
                        title = "High scan quality",
                        subtitle = "Uses a sharper camera feed for tiny or distant codes",
                        checked = settings.highQuality,
                        onCheckedChange = { settings.putHighQuality(it) },
                        icon = Icons.Filled.HighQuality,
                    )
                    Hairline(Modifier.padding(start = 58.dp))
                    GlassSwitchRow(
                        title = "Smart focus",
                        subtitle = "Tap a code on the camera to isolate it and move closer",
                        checked = settings.focusMode,
                        onCheckedChange = { settings.putFocusMode(it) },
                        icon = Icons.Filled.TouchApp,
                    )
                }
            }
            GlassCard(accent = Mint) {
                Row(verticalAlignment = Alignment.Top) {
                    GlassPill("Tip", color = Mint)
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "With Smart focus on, tap directly on a code. The area around it dims and the camera eases in for a cleaner read.",
                        color = Subtle,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                    )
                }
            }
        }
    }
}

@Composable
fun SoundSettingsScreen(
    settings: SettingsStore,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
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
            ScreenHeader("Sound & feedback", "A little confirmation, never a distraction.", onBack)
            GlassCard(accent = VioletLight, padded = false) {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                    GlassSwitchRow(
                        title = "Scan sound",
                        subtitle = "A short two-note chime when a code is read",
                        checked = settings.scanSound,
                        onCheckedChange = { settings.putScanSound(it) },
                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                    )
                    Hairline(Modifier.padding(start = 58.dp))
                    GlassSwitchRow(
                        title = "Haptics",
                        subtitle = "A gentle pulse you can feel without looking",
                        checked = settings.haptics,
                        onCheckedChange = { settings.putHaptics(it) },
                    )
                }
            }
            GlassCard(accent = Mint) {
                Text("Hear it before you trust it", color = Paper, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Play the exact feedback used when Qrio finds a code. Media volume affects the chime.",
                    color = Subtle,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                )
                Spacer(Modifier.height(16.dp))
                GlassOutlineButton(
                    label = "Play feedback",
                    onClick = {
                        ScanFeedback.play(context, settings.scanSound, settings.haptics)
                        Toast.makeText(context, "Feedback played", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
fun PrivacySettingsScreen(
    settings: SettingsStore,
    onConfirmClear: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
            ScreenHeader("Privacy", "Your scans never leave this phone.", onBack)
            GlassCard(accent = Mint, padded = false) {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                    GlassSwitchRow(
                        title = "Save scans",
                        subtitle = "Add decoded codes to your local history",
                        checked = settings.saveScans,
                        onCheckedChange = { settings.putSaveScans(it) },
                        icon = Icons.Filled.History,
                    )
                    Hairline(Modifier.padding(start = 58.dp))
                    Column(Modifier.padding(vertical = 16.dp)) {
                        Text("Delete old scans", color = Paper, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(5.dp))
                        Text("Choose how long history stays on this device.", color = Subtle, fontSize = 13.sp)
                        Spacer(Modifier.height(14.dp))
                        GlassSegmented(
                            options = listOf("Forever", "7 days", "30 days", "90 days"),
                            selected = when (settings.retentionDays) {
                                7 -> 1
                                30 -> 2
                                90 -> 3
                                else -> 0
                            },
                            onSelect = {
                                settings.putRetentionDays(when (it) { 1 -> 7; 2 -> 30; 3 -> 90; else -> 0 })
                            },
                        )
                    }
                }
            }
            GlassCard(accent = VioletLight, padded = false) {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                    GlassNavRow(
                        title = "Delete all history",
                        subtitle = "Wipe every saved scan from this device",
                        icon = Icons.Filled.DeleteSweep,
                        onClick = onConfirmClear,
                    )
                }
            }
            Text(
                text = "Qrio has no account, no analytics and no cloud sync. The internet permission is used only to check for updates over Wi-Fi.",
                color = Subtle,
                fontSize = 13.sp,
                lineHeight = 20.sp,
            )
        }
    }
}

@Composable
fun AboutScreen(
    settings: SettingsStore,
    onVersionTaps: () -> Unit,
    onJoinDeveloper: () -> Unit,
    onDeveloperTools: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var taps by remember { mutableIntStateOf(0) }
    var lastTap by remember { mutableLongStateOf(0L) }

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
            ScreenHeader("About Qrio", "The people and the thinking behind it.", onBack)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                HamsterMark(modifier = Modifier.size(150.dp))
                Spacer(Modifier.height(12.dp))
                Text("qrio", color = Paper, fontSize = 36.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp)
                Spacer(Modifier.height(8.dp))
                GlassPill("Hamster")
            }
            GlassCard(accent = VioletLight) {
                Text("A quiet code reader", color = Paper, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Qrio reads QR codes and barcodes entirely on your device. It was designed by Blast Labs to feel calm, considered and a little bit magical — premium without being loud.",
                    color = Subtle,
                    fontSize = 15.sp,
                    lineHeight = 23.sp,
                )
            }
            GlassCard(accent = Mint, padded = false) {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 74.dp)
                            .clickable {
                                val now = System.currentTimeMillis()
                                taps = if (now - lastTap < 3_500L) taps + 1 else 1
                                lastTap = now
                                if (taps >= 10) {
                                    taps = 0
                                    onVersionTaps()
                                }
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Version", color = Paper, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.weight(1f))
                        Text("Hamster · build ${BuildConfig.VERSION_CODE}", color = VioletLight, fontSize = 14.sp)
                    }
                    Hairline(Modifier.padding(start = 4.dp))
                    GlassNavRow(
                        title = "Join the development team",
                        subtitle = "Early cuts, bug reports and a say in what ships",
                        icon = Icons.Filled.Code,
                        onClick = onJoinDeveloper,
                    )
                    if (settings.devMode) {
                        Hairline(Modifier.padding(start = 4.dp))
                        GlassNavRow(
                            title = "Developer tools",
                            subtitle = "Release source and forced checks",
                            icon = Icons.Filled.SystemUpdate,
                            onClick = onDeveloperTools,
                            trailing = { GlassPill("On", color = Mint) },
                        )
                    }
                }
            }
            Text(
                text = "Made with care by Blast Labs. No ads. No tracking. No noise.",
                color = Subtle,
                fontSize = 13.sp,
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun JoinDeveloperScreen(
    settings: SettingsStore,
    onAccepted: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
            ScreenHeader("Development team", "Help shape the next cut.", onBack)
            GlassCard {
                Text("What joining means", color = Paper, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(14.dp))
                listOf(
                    "You get early access to named cuts like Hamster.",
                    "You may see unfinished features and bugs.",
                    "You can report what broke and suggest what ships next.",
                    "Nothing is shared from your device without you choosing to.",
                ).forEach { line ->
                    Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.Top) {
                        Box(
                            Modifier
                                .padding(top = 8.dp)
                                .size(6.dp)
                                .background(VioletLight, RoundedCornerShape(50)),
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(line, color = Subtle, fontSize = 15.sp, lineHeight = 22.sp)
                    }
                }
            }
            GlassCard(accent = Mint) {
                Text("Your acceptance", color = Paper, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "By continuing you accept that developer cuts are works in progress. Your scans still stay on your device.",
                    color = Subtle,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                )
                Spacer(Modifier.height(18.dp))
                GlassButton(
                    label = "I accept",
                    onClick = {
                        settings.putDevMode(true)
                        onAccepted()
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
fun DeveloperScreen(
    settings: SettingsStore,
    onForceCheck: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var ownerText by remember { mutableStateOf(settings.updateOwner) }
    var repoText by remember { mutableStateOf(settings.updateRepo) }
    val fieldColors = TextFieldDefaults.colors(
        focusedTextColor = Paper,
        unfocusedTextColor = Paper,
        focusedContainerColor = Color.White.copy(alpha = 0.06f),
        unfocusedContainerColor = Color.White.copy(alpha = 0.04f),
        focusedIndicatorColor = VioletLight,
        unfocusedIndicatorColor = Subtle.copy(alpha = 0.4f),
        focusedLabelColor = VioletLight,
        unfocusedLabelColor = Subtle,
        cursorColor = VioletLight,
    )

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
            ScreenHeader("Developer tools", "For the people who poke at things.", onBack)
            GlassCard {
                OutlinedTextField(
                    value = ownerText,
                    onValueChange = { ownerText = it; settings.putRepoOwner(it.trim()) },
                    label = { Text("GitHub owner") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = repoText,
                    onValueChange = { repoText = it; settings.putRepoName(it.trim()) },
                    label = { Text("GitHub repository") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                )
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GlassButton(
                        label = "Force check",
                        onClick = onForceCheck,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedButton(
                        onClick = {
                            ownerText = "Jarradreg"
                            repoText = "Qrio"
                            settings.putRepoOwner("Jarradreg")
                            settings.putRepoName("Qrio")
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Paper),
                        modifier = Modifier.weight(0.7f),
                    ) { Text("Reset", fontSize = 13.sp) }
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "api.github.com/repos/${settings.updateOwner}/${settings.updateRepo}/releases/latest",
                    color = Subtle,
                    fontSize = 11.sp,
                )
            }
            GlassCard(accent = Mint, padded = false) {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                    GlassSwitchRow(
                        title = "Developer mode",
                        subtitle = "Turn this off to hide these tools",
                        checked = settings.devMode,
                        onCheckedChange = { settings.putDevMode(it) },
                        icon = Icons.Filled.Code,
                    )
                }
            }
        }
    }
}
