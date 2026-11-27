package com.blastlabs.qrio

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blastlabs.qrio.data.HistoryStore
import com.blastlabs.qrio.data.SettingsStore
import com.blastlabs.qrio.ui.screens.AboutScreen
import com.blastlabs.qrio.ui.screens.CameraSettingsScreen
import com.blastlabs.qrio.ui.screens.ConfirmClearScreen
import com.blastlabs.qrio.ui.screens.DecodedScreen
import com.blastlabs.qrio.ui.screens.DeveloperScreen
import com.blastlabs.qrio.ui.screens.EasterEggScreen
import com.blastlabs.qrio.ui.screens.ExitScreen
import com.blastlabs.qrio.ui.screens.HistoryScreen
import com.blastlabs.qrio.ui.screens.JoinDeveloperScreen
import com.blastlabs.qrio.ui.screens.OnboardingScreen
import com.blastlabs.qrio.ui.screens.PrivacySettingsScreen
import com.blastlabs.qrio.ui.screens.ScanScreen
import com.blastlabs.qrio.ui.screens.SettingsHomeScreen
import com.blastlabs.qrio.ui.screens.SoundSettingsScreen
import com.blastlabs.qrio.ui.screens.SplashScreen
import com.blastlabs.qrio.ui.screens.UpdateScreen
import com.blastlabs.qrio.ui.theme.Motion
import com.blastlabs.qrio.ui.theme.Paper
import com.blastlabs.qrio.ui.theme.QrioTheme
import com.blastlabs.qrio.ui.theme.Subtle
import com.blastlabs.qrio.ui.theme.Violet
import com.blastlabs.qrio.ui.theme.VioletLight
import com.blastlabs.qrio.ui.theme.Void
import com.google.mlkit.vision.barcode.common.Barcode

private sealed interface QrioRoute {
    data object Onboarding : QrioRoute
    data object Scan : QrioRoute
    data object History : QrioRoute
    data object Settings : QrioRoute
    data object Updates : QrioRoute
    data object CameraSettings : QrioRoute
    data object SoundSettings : QrioRoute
    data object Privacy : QrioRoute
    data object About : QrioRoute
    data object JoinDeveloper : QrioRoute
    data object Developer : QrioRoute
    data object EasterEgg : QrioRoute
    data object Exit : QrioRoute
    data object ClearHistory : QrioRoute
    data class Result(val barcode: Barcode) : QrioRoute
}

private val tabs = listOf(QrioRoute.Scan, QrioRoute.History, QrioRoute.Settings)

@Composable
fun QrioApp(onExit: () -> Unit) {
    val context = LocalContext.current
    val settings = remember { SettingsStore(context) }
    val history = remember { HistoryStore(context) }

    var showSplash by remember { mutableStateOf(true) }
    var backStack by remember {
        mutableStateOf<List<QrioRoute>>(
            listOf(if (settings.onboardingDone) QrioRoute.Scan else QrioRoute.Onboarding),
        )
    }
    var direction by remember { mutableIntStateOf(1) }
    var updateToken by remember { mutableIntStateOf(0) }

    val current = backStack.last()

    LaunchedEffect(Unit) {
        history.prune(settings.retentionDays)
    }

    fun openTab(route: QrioRoute) {
        val existing = backStack.indexOf(route)
        direction = 1
        backStack = if (existing >= 0) backStack.take(existing + 1) else backStack + route
    }

    fun push(route: QrioRoute) {
        direction = 1
        backStack = backStack + route
    }

    fun goBack() {
        if (backStack.size > 1) {
            direction = -1
            backStack = backStack.dropLast(1)
        } else if (current != QrioRoute.Scan) {
            direction = -1
            backStack = listOf(QrioRoute.Scan)
        } else {
            direction = 1
            backStack = backStack + QrioRoute.Exit
        }
    }

    fun finishOnboarding() {
        settings.putOnboardingDone(true)
        direction = -1
        backStack = listOf(QrioRoute.Scan)
    }

    BackHandler(enabled = !showSplash && current != QrioRoute.Onboarding) { goBack() }

    QrioTheme {
        Box(modifier = Modifier.fillMaxSize().background(Void)) {
            if (showSplash) {
                SplashScreen(onDone = { showSplash = false })
            } else {
                Scaffold(
                    containerColor = Void,
                    bottomBar = {
                        if (current in tabs) {
                            Column {
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(Violet.copy(alpha = 0.16f)),
                                )
                                NavigationBar(
                                    containerColor = Color(0xE618102C),
                                    tonalElevation = 0.dp,
                                ) {
                                    val items = listOf(
                                        Triple("Scan", Icons.Filled.QrCodeScanner, QrioRoute.Scan),
                                        Triple("History", Icons.Filled.History, QrioRoute.History),
                                        Triple("Settings", Icons.Filled.Settings, QrioRoute.Settings),
                                    )
                                    items.forEach { (label, icon, route) ->
                                        val selected = current == route
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { openTab(route) },
                                            icon = {
                                                Icon(
                                                    imageVector = icon,
                                                    contentDescription = label,
                                                    modifier = Modifier.padding(bottom = 2.dp),
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = label,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                )
                                            },
                                            colors = NavigationBarItemDefaults.colors(
                                                selectedIconColor = Paper,
                                                selectedTextColor = VioletLight,
                                                unselectedIconColor = Subtle,
                                                unselectedTextColor = Subtle,
                                                indicatorColor = Violet.copy(alpha = 0.22f),
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                    },
                ) { inner ->
                    AnimatedContent(
                        targetState = current,
                        modifier = Modifier.padding(inner),
                        transitionSpec = {
                            val enter = tween<IntOffset>(Motion.Medium, easing = FastOutSlowInEasing)
                            val exit = tween<IntOffset>(Motion.Fast, easing = FastOutSlowInEasing)
                            val fadeEnter = tween<Float>(Motion.Medium)
                            val fadeExit = tween<Float>(Motion.Fast)
                            if (direction > 0) {
                                (
                                    fadeIn(fadeEnter) +
                                        slideInHorizontally(enter) { it / 6 } +
                                        scaleIn(initialScale = 0.97f, animationSpec = tween(Motion.Medium))
                                    ) togetherWith (
                                    fadeOut(fadeExit) +
                                        slideOutHorizontally(exit) { -it / 10 } +
                                        scaleOut(targetScale = 0.985f, animationSpec = tween(Motion.Fast))
                                    )
                            } else {
                                (
                                    fadeIn(fadeEnter) +
                                        slideInHorizontally(enter) { -it / 6 } +
                                        scaleIn(initialScale = 0.97f, animationSpec = tween(Motion.Medium))
                                    ) togetherWith (
                                    fadeOut(fadeExit) +
                                        slideOutHorizontally(exit) { it / 10 } +
                                        scaleOut(targetScale = 0.985f, animationSpec = tween(Motion.Fast))
                                    )
                            }
                        },
                        label = "qrio-pages",
                    ) { route ->
                        when (route) {
                            QrioRoute.Onboarding -> OnboardingScreen(onDone = { finishOnboarding() })
                            QrioRoute.Scan -> ScanScreen(
                                settings = settings,
                                history = history,
                                onResult = { barcode -> push(QrioRoute.Result(barcode)) },
                            )
                            QrioRoute.History -> HistoryScreen(
                                history = history,
                                onScan = { openTab(QrioRoute.Scan) },
                                onClearRequest = { push(QrioRoute.ClearHistory) },
                            )
                            QrioRoute.Settings -> SettingsHomeScreen(
                                settings = settings,
                                onCamera = { push(QrioRoute.CameraSettings) },
                                onSound = { push(QrioRoute.SoundSettings) },
                                onPrivacy = { push(QrioRoute.Privacy) },
                                onUpdates = { push(QrioRoute.Updates) },
                                onAbout = { push(QrioRoute.About) },
                                onQuit = { push(QrioRoute.Exit) },
                            )
                            QrioRoute.CameraSettings -> CameraSettingsScreen(settings = settings, onBack = { goBack() })
                            QrioRoute.SoundSettings -> SoundSettingsScreen(settings = settings, onBack = { goBack() })
                            QrioRoute.Privacy -> PrivacySettingsScreen(
                                settings = settings,
                                onConfirmClear = { push(QrioRoute.ClearHistory) },
                                onBack = { goBack() },
                            )
                            QrioRoute.About -> AboutScreen(
                                settings = settings,
                                onVersionTaps = { push(QrioRoute.EasterEgg) },
                                onJoinDeveloper = { push(QrioRoute.JoinDeveloper) },
                                onDeveloperTools = { push(QrioRoute.Developer) },
                                onBack = { goBack() },
                            )
                            QrioRoute.JoinDeveloper -> JoinDeveloperScreen(
                                settings = settings,
                                onAccepted = {
                                    settings.putDevMode(true)
                                    push(QrioRoute.Developer)
                                },
                                onBack = { goBack() },
                            )
                            QrioRoute.Developer -> DeveloperScreen(
                                settings = settings,
                                onForceCheck = {
                                    updateToken++
                                    push(QrioRoute.Updates)
                                },
                                onBack = { goBack() },
                            )
                            QrioRoute.EasterEgg -> EasterEggScreen(onBack = { goBack() })
                            QrioRoute.Updates -> UpdateScreen(
                                settings = settings,
                                checkToken = updateToken,
                                onCheck = { updateToken++ },
                                onBack = { goBack() },
                            )
                            QrioRoute.ClearHistory -> ConfirmClearScreen(
                                count = history.records.size,
                                onConfirm = {
                                    history.clear()
                                    goBack()
                                },
                                onCancel = { goBack() },
                            )
                            QrioRoute.Exit -> ExitScreen(
                                onQuit = onExit,
                                onCancel = { goBack() },
                            )
                            is QrioRoute.Result -> DecodedScreen(
                                barcode = route.barcode,
                                onBack = { goBack() },
                            )
                        }
                    }
                }
            }
        }
    }
}
