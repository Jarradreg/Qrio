package com.blastlabs.qrio.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blastlabs.qrio.ui.components.AuroraBackdrop
import com.blastlabs.qrio.ui.components.GlassPill
import com.blastlabs.qrio.ui.components.HamsterMark
import com.blastlabs.qrio.ui.theme.Paper
import com.blastlabs.qrio.ui.theme.Subtle
import com.blastlabs.qrio.ui.theme.Void
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onDone: () -> Unit) {
    var shown by remember { mutableStateOf(false) }
    val mark by animateFloatAsState(
        targetValue = if (shown) 1f else 0.62f,
        animationSpec = spring(dampingRatio = 0.58f, stiffness = 190f),
        label = "splash-mark",
    )

    LaunchedEffect(Unit) {
        delay(90)
        shown = true
        delay(1_450)
        onDone()
    }

    Box(Modifier.fillMaxSize().background(Void)) {
        AuroraBackdrop(Modifier.fillMaxSize())
        Column(
            modifier = Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HamsterMark(
                modifier = Modifier
                    .size(168.dp)
                    .graphicsLayer { scaleX = mark; scaleY = mark },
                animated = true,
                bounce = 0.3f,
            )
            Spacer(Modifier.height(24.dp))
            AnimatedVisibility(
                visible = shown,
                enter = fadeIn(tween(520)) + slideInVertically(tween(520)) { it / 3 },
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "qrio",
                        color = Paper,
                        fontSize = 46.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-2).sp,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(text = "Every code, beautifully read.", color = Subtle, fontSize = 15.sp)
                    Spacer(Modifier.height(22.dp))
                    GlassPill("Hamster")
                }
            }
        }
    }
}
