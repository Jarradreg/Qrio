package com.blastlabs.qrio.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

/** Deep film-stock black with warm halide highlights. */
val Ink = Color(0xFF08090B)
val InkRaised = Color(0xFF101216)
val InkCard = Color(0xFF171A1F)
val Line = Color(0xFF2C3038)

val Amber = Color(0xFFF5A623)
val Gold = Color(0xFFFFD58A)
val Bone = Color(0xFFF5F0E8)
val Muted = Color(0xFFA6A29A)
val Faint = Color(0xFF63666C)
val Signal = Color(0xFF7BE0A2)
val Danger = Color(0xFFFF8B7A)

private val QrioColors = darkColorScheme(
    primary = Amber,
    onPrimary = Ink,
    secondary = Gold,
    onSecondary = Ink,
    background = Ink,
    onBackground = Bone,
    surface = InkRaised,
    onSurface = Bone,
    surfaceVariant = InkCard,
    onSurfaceVariant = Muted,
    outline = Line,
    error = Danger,
    onError = Ink,
)

private val DisplayFont = FontFamily.Serif
private val BodyFont = FontFamily.Default

private val QrioTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 42.sp,
        letterSpacing = (-1.2).sp,
        lineHeight = 50.sp,
        color = Bone,
    ),
    displayMedium = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 34.sp,
        letterSpacing = (-0.8).sp,
        lineHeight = 42.sp,
        color = Bone,
    ),
    headlineMedium = TextStyle(
        fontFamily = DisplayFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 26.sp,
        letterSpacing = (-0.4).sp,
        lineHeight = 34.sp,
        color = Bone,
    ),
    titleLarge = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        letterSpacing = (-0.2).sp,
        color = Bone,
    ),
    titleMedium = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        color = Bone,
    ),
    bodyLarge = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        color = Bone,
    ),
    bodyMedium = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 20.sp,
        color = Muted,
    ),
    labelLarge = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        letterSpacing = 0.4.sp,
        color = Bone,
    ),
    labelSmall = TextStyle(
        fontFamily = BodyFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        letterSpacing = 1.5.sp,
        color = Muted,
    ),
)

object QrioShape {
    val Card = 20.dp
    val Control = 14.dp
    val Tile = 12.dp
    val Pill = 50.dp
}

object Motion {
    const val Fast = 180
    const val Medium = 320
    const val Slow = 520
}

@Composable
fun QrioTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.setDecorFitsSystemWindows(window, false)
            window.statusBarColor = Ink.toArgb()
            window.navigationBarColor = Ink.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
        }
    }
    MaterialTheme(colorScheme = QrioColors, typography = QrioTypography, content = content)
}
