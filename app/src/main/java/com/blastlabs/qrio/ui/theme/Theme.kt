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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

/** Hamster: deep plum glass, neon violet and warm ember light. */
val Void = Color(0xFF090614)
val Surface = Color(0xFF18102C)
val SurfaceRaised = Color(0xFF24183C)
val Edge = Color(0xFF40305F)

val Violet = Color(0xFF9B6BFF)
val VioletLight = Color(0xFFC9ADFF)
val Ember = Color(0xFFFF7A3D)
val Peach = Color(0xFFFFB486)
val Rose = Color(0xFFFF5FA2)
val Mint = Color(0xFF5FE3C0)

val Paper = Color(0xFFFCF8FF)
val Subtle = Color(0xFFBCAFD8)
val Dim = Color(0xFF776B92)

val AccentBrush = listOf(Violet, Rose, Ember)
val CalmBrush = listOf(VioletLight, Violet, Ember)

// Compatibility aliases used by shared components.
val Ink = Void
val InkRaised = Surface
val InkCard = Surface
val Line = Edge
val Amber = Ember
val Gold = Peach
val Bone = Paper
val Muted = Subtle
val Faint = Dim
val Signal = Mint
val Danger = Rose

private val QrioColors = darkColorScheme(
    primary = Violet,
    onPrimary = Void,
    secondary = Ember,
    onSecondary = Void,
    tertiary = Rose,
    background = Void,
    onBackground = Paper,
    surface = Surface,
    onSurface = Paper,
    surfaceVariant = SurfaceRaised,
    onSurfaceVariant = Subtle,
    outline = Edge,
    error = Rose,
    onError = Void,
)

private val Font = FontFamily.Default

private val QrioTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = Font, fontWeight = FontWeight.Bold,
        fontSize = 48.sp, letterSpacing = (-1.8).sp, lineHeight = 55.sp, color = Paper,
    ),
    displayMedium = TextStyle(
        fontFamily = Font, fontWeight = FontWeight.Bold,
        fontSize = 38.sp, letterSpacing = (-1.3).sp, lineHeight = 45.sp, color = Paper,
    ),
    headlineMedium = TextStyle(
        fontFamily = Font, fontWeight = FontWeight.Bold,
        fontSize = 29.sp, letterSpacing = (-0.8).sp, lineHeight = 36.sp, color = Paper,
    ),
    titleLarge = TextStyle(
        fontFamily = Font, fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp, letterSpacing = (-0.3).sp, color = Paper,
    ),
    titleMedium = TextStyle(
        fontFamily = Font, fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp, color = Paper,
    ),
    bodyLarge = TextStyle(
        fontFamily = Font, fontWeight = FontWeight.Normal,
        fontSize = 16.sp, lineHeight = 24.sp, color = Paper,
    ),
    bodyMedium = TextStyle(
        fontFamily = Font, fontWeight = FontWeight.Normal,
        fontSize = 14.sp, lineHeight = 21.sp, color = Subtle,
    ),
    labelLarge = TextStyle(
        fontFamily = Font, fontWeight = FontWeight.Bold,
        fontSize = 13.sp, letterSpacing = 0.3.sp, color = Paper,
    ),
    labelSmall = TextStyle(
        fontFamily = Font, fontWeight = FontWeight.Bold,
        fontSize = 11.sp, letterSpacing = 1.6.sp, color = Subtle,
    ),
)

object QrioShape {
    val Card = 30.dp
    val Panel = 26.dp
    val Control = 20.dp
    val Tile = 17.dp
    val Pill = 50.dp
}

object Motion {
    const val Fast = 180
    const val Medium = 360
    const val Slow = 620
}

@Composable
fun QrioTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.setDecorFitsSystemWindows(window, false)
            window.statusBarColor = Void.toArgb()
            window.navigationBarColor = Void.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = false
            controller.isAppearanceLightNavigationBars = false
        }
    }
    MaterialTheme(colorScheme = QrioColors, typography = QrioTypography, content = content)
}
