package com.blastlabs.qrio

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blastlabs.qrio.data.HistoryStore
import com.blastlabs.qrio.data.SettingsStore
import com.blastlabs.qrio.ui.screens.HistoryScreen
import com.blastlabs.qrio.ui.screens.ScanScreen
import com.blastlabs.qrio.ui.screens.SettingsScreen
import com.blastlabs.qrio.ui.screens.UpdateScreen
import com.blastlabs.qrio.ui.theme.Amber
import com.blastlabs.qrio.ui.theme.Bone
import com.blastlabs.qrio.ui.theme.Ink
import com.blastlabs.qrio.ui.theme.InkCard
import com.blastlabs.qrio.ui.theme.InkRaised
import com.blastlabs.qrio.ui.theme.Line
import com.blastlabs.qrio.ui.theme.Motion
import com.blastlabs.qrio.ui.theme.Muted
import com.blastlabs.qrio.ui.theme.QrioTheme

private sealed interface QrioRoute {
    data object Scan : QrioRoute
    data object History : QrioRoute
    data object Settings : QrioRoute
    data object Updates : QrioRoute
}

@Composable
fun QrioApp(onExit: () -> Unit) {
    val context = LocalContext.current
    val settings = remember { SettingsStore(context) }
    val history = remember { HistoryStore(context) }

    var backStack by remember { mutableStateOf<List<QrioRoute>>(listOf(QrioRoute.Scan)) }
    var direction by remember { mutableIntStateOf(1) }
    var updateToken by remember { mutableIntStateOf(0) }
    var showExit by remember { mutableStateOf(false) }

    val current = backStack.last()

    fun openTab(route: QrioRoute) {
        val existing = backStack.indexOf(route)
        direction = 1
        backStack = if (existing >= 0) backStack.take(existing + 1) else backStack + route
    }

    fun openUpdates(force: Boolean = false) {
        if (force) updateToken++
        direction = 1
        backStack = backStack + QrioRoute.Updates
    }

    fun goBack() {
        if (backStack.size > 1) {
            direction = -1
            backStack = backStack.dropLast(1)
        } else {
            showExit = true
        }
    }

    BackHandler(enabled = !showExit) { goBack() }

    QrioTheme {
        Box(modifier = Modifier.fillMaxSize().background(Ink)) {
            Scaffold(
                containerColor = Ink,
                bottomBar = {
                    if (current != QrioRoute.Updates) {
                        Column {
                            HorizontalDivider(color = Line.copy(alpha = 0.6f), thickness = 1.dp)
                            NavigationBar(
                                containerColor = InkRaised,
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
                                                tint = if (selected) Amber else Muted,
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
                                            selectedIconColor = Amber,
                                            selectedTextColor = Amber,
                                            unselectedIconColor = Muted,
                                            unselectedTextColor = Muted,
                                            indicatorColor = Amber.copy(alpha = 0.10f),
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
                        val enterSlide = tween<IntOffset>(Motion.Medium, easing = FastOutSlowInEasing)
                        val exitSlide = tween<IntOffset>(Motion.Fast, easing = FastOutSlowInEasing)
                        val enterFade = tween<Float>(Motion.Medium, easing = FastOutSlowInEasing)
                        val exitFade = tween<Float>(Motion.Fast, easing = FastOutSlowInEasing)
                        if (direction > 0) {
                            (slideInHorizontally(enterSlide) { it / 5 } + fadeIn(enterFade)) togetherWith
                                (slideOutHorizontally(exitSlide) { -it / 8 } + fadeOut(exitFade))
                        } else {
                            (slideInHorizontally(enterSlide) { -it / 5 } + fadeIn(enterFade)) togetherWith
                                (slideOutHorizontally(exitSlide) { it / 8 } + fadeOut(exitFade))
                        }
                    },
                    label = "qrio-navigation",
                ) { route ->
                    when (route) {
                        QrioRoute.Scan -> ScanScreen(settings, history)
                        QrioRoute.History -> HistoryScreen(
                            history = history,
                            onScan = { openTab(QrioRoute.Scan) },
                        )
                        QrioRoute.Settings -> SettingsScreen(
                            settings = settings,
                            onOpenUpdates = { force -> openUpdates(force) },
                        )
                        QrioRoute.Updates -> UpdateScreen(
                            settings = settings,
                            checkToken = updateToken,
                            onCheck = { updateToken++ },
                            onBack = { goBack() },
                        )
                    }
                }
            }

            if (showExit) {
                AlertDialog(
                    onDismissRequest = { showExit = false },
                    containerColor = InkCard,
                    title = { Text(text = "Close Qrio?", color = Bone, fontWeight = FontWeight.SemiBold) },
                    text = {
                        Text(
                            text = "Your scans stay on this device. Nothing is uploaded, and there are no ads.",
                            color = Muted,
                            fontSize = 13.5.sp,
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = onExit) { Text(text = "Close app", color = Amber) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showExit = false }) { Text(text = "Cancel", color = Muted) }
                    },
                )
            }
        }
    }
}
