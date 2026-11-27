package com.blastlabs.qrio.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blastlabs.qrio.ui.components.AuroraBackdrop
import com.blastlabs.qrio.ui.components.GlassButton
import com.blastlabs.qrio.ui.components.GlassCard
import com.blastlabs.qrio.ui.components.GlassOutlineButton
import com.blastlabs.qrio.ui.components.GlassPill
import com.blastlabs.qrio.ui.components.HamsterMark
import com.blastlabs.qrio.ui.components.ScreenHeader
import com.blastlabs.qrio.ui.theme.Ember
import com.blastlabs.qrio.ui.theme.Paper
import com.blastlabs.qrio.ui.theme.Peach
import com.blastlabs.qrio.ui.theme.Rose
import com.blastlabs.qrio.ui.theme.Subtle
import com.blastlabs.qrio.ui.theme.Violet
import com.blastlabs.qrio.ui.theme.VioletLight
import com.blastlabs.qrio.ui.theme.Void

@Composable
fun ExitScreen(
    onQuit: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize().background(Void)) {
        AuroraBackdrop(Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            ScreenHeader("Quit Qrio?", "Only if you are really done.", onCancel)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                HamsterMark(modifier = Modifier.size(180.dp))
                Spacer(Modifier.height(24.dp))
                Text(
                    text = "Leave the little guy waiting?",
                    color = Paper,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Your scans will still be here when you come back. Nothing is uploaded, and nothing is lost.",
                    color = Subtle,
                    fontSize = 15.sp,
                    lineHeight = 23.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 14.dp),
                )
            }
            GlassButton(
                label = "Keep scanning",
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth(),
            )
            GlassOutlineButton(
                label = "Quit Qrio",
                onClick = onQuit,
                icon = Icons.Filled.Logout,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun EasterEggScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "hamster-party")
    val bounce by infinite.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "bounce",
    )

    Box(modifier.fillMaxSize().background(Void)) {
        AuroraBackdrop(Modifier.fillMaxSize())

        Canvas(Modifier.fillMaxSize()) {
            val colors = listOf(Violet, Rose, Ember, Peach, VioletLight)
            val seeds = listOf(
                0.08f to 0.12f, 0.19f to 0.28f, 0.31f to 0.08f, 0.44f to 0.20f,
                0.57f to 0.11f, 0.69f to 0.27f, 0.81f to 0.09f, 0.92f to 0.22f,
                0.12f to 0.76f, 0.26f to 0.88f, 0.39f to 0.71f, 0.53f to 0.92f,
                0.66f to 0.75f, 0.78f to 0.89f, 0.91f to 0.68f,
            )
            seeds.forEachIndexed { index, (x, y) ->
                drawCircle(
                    color = colors[index % colors.size].copy(alpha = 0.7f),
                    radius = 5f + (index % 3) * 3f,
                    center = Offset(size.width * x, size.height * (y + bounce * 0.008f)),
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            ScreenHeader("Something small", "You found a hidden cut.", onBack)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                HamsterMark(
                    modifier = Modifier
                        .size(220.dp)
                        .graphicsLayer { translationY = bounce * 14f },
                    animated = true,
                    bounce = bounce,
                )
                Spacer(Modifier.height(20.dp))
                GlassPill("10 taps")
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "You found Hamster.",
                    color = Paper,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "The little legend behind this release. Curious hands get the best surprises.",
                    color = Subtle,
                    fontSize = 15.sp,
                    lineHeight = 23.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
            }
            GlassCard {
                Text(
                    text = "Hamster is the first named cut of Qrio. Bigger things are in the burrow.",
                    color = Subtle,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassButton("Back to Qrio", onBack, modifier = Modifier.weight(1f))
            }
        }
    }
}
