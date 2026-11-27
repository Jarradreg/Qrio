package com.blastlabs.qrio.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blastlabs.qrio.ui.components.AuroraBackdrop
import com.blastlabs.qrio.ui.components.GlassButton
import com.blastlabs.qrio.ui.components.GlassCard
import com.blastlabs.qrio.ui.components.GlassOutlineButton
import com.blastlabs.qrio.ui.components.HamsterMark
import com.blastlabs.qrio.ui.components.ProgressDots
import com.blastlabs.qrio.ui.components.SectionLabel
import com.blastlabs.qrio.ui.theme.Paper
import com.blastlabs.qrio.ui.theme.Subtle
import com.blastlabs.qrio.ui.theme.VioletLight
import com.blastlabs.qrio.ui.theme.Void

private data class Slide(
    val label: String,
    val title: String,
    val body: String,
    val icon: ImageVector? = null,
)

private val slides = listOf(
    Slide("Welcome to Hamster", "Read anything.\nBeautifully.", "QR codes, barcodes and matrix codes. One calm camera, no clutter."),
    Slide("Made for your pocket", "Private by\ndesign.", "Every scan stays on this device. No account, no ads, no analytics."),
    Slide("Always getting better", "New cuts,\nnamed after friends.", "Updates arrive over Wi-Fi. Hamster is the first one you are meeting."),
)

@Composable
fun OnboardingScreen(onDone: () -> Unit) {
    var page by remember { mutableIntStateOf(0) }
    val slide = slides[page]

    Box(Modifier.fillMaxSize().background(Void)) {
        AuroraBackdrop(Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text(
                    text = "Skip",
                    color = Subtle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable { onDone() }.padding(12.dp),
                )
            }

            AnimatedContent(
                targetState = page,
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    (slideInHorizontally(tween(420, easing = FastOutSlowInEasing)) { it / 4 } + fadeIn(tween(320))) togetherWith
                        (slideOutHorizontally(tween(260)) { -it / 6 } + fadeOut(tween(200)))
                },
                label = "onboarding-slides",
            ) { index ->
                val current = slides[index]
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    GlassCard(modifier = Modifier.size(220.dp), accent = VioletLight) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            if (index == 0) {
                                HamsterMark(modifier = Modifier.size(150.dp))
                            } else {
                                Icon(
                                    imageVector = if (index == 1) Icons.Filled.Shield else Icons.Filled.QrCodeScanner,
                                    contentDescription = null,
                                    tint = VioletLight,
                                    modifier = Modifier.size(84.dp),
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(36.dp))
                    SectionLabel(current.label)
                    Text(
                        text = current.title,
                        color = Paper,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1.2).sp,
                        lineHeight = 44.sp,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = current.body,
                        color = Subtle,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                }
            }

            ProgressDots(count = slides.size, current = page, modifier = Modifier.padding(vertical = 24.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (page > 0) {
                    GlassOutlineButton(
                        label = "Back",
                        onClick = { page-- },
                        modifier = Modifier.weight(0.4f),
                    )
                }
                GlassButton(
                    label = if (page == slides.lastIndex) "Start scanning" else "Continue",
                    onClick = { if (page == slides.lastIndex) onDone() else page++ },
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
