package com.blastlabs.qrio.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blastlabs.qrio.ui.theme.Amber
import com.blastlabs.qrio.ui.theme.Bone
import com.blastlabs.qrio.ui.theme.Faint
import com.blastlabs.qrio.ui.theme.Gold
import com.blastlabs.qrio.ui.theme.Ink
import com.blastlabs.qrio.ui.theme.InkCard
import com.blastlabs.qrio.ui.theme.Line
import com.blastlabs.qrio.ui.theme.Muted
import com.blastlabs.qrio.ui.theme.Motion
import com.blastlabs.qrio.ui.theme.QrioShape

/** Warm light leak, drawn once — no per-frame cost. */
@Composable
fun GlowBackdrop(modifier: Modifier = Modifier) {
    Box(modifier = modifier.background(Ink)) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp)
                .drawBehind {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(Amber.copy(alpha = 0.13f), Color.Transparent),
                            center = Offset(size.width * 0.86f, size.height * 0.10f),
                            radius = size.width * 0.95f,
                        ),
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(Gold.copy(alpha = 0.05f), Color.Transparent),
                            center = Offset(size.width * 0.05f, size.height * 0.72f),
                            radius = size.width * 0.8f,
                        ),
                    )
                }
        )
    }
}

fun DrawScope.filmHoles(
    color: Color,
    horizontal: Boolean = true,
    count: Int = 10,
    holeWidth: Float = 12f,
    holeHeight: Float = 22f,
    alpha: Float = 0.7f,
) {
    for (i in 0 until count) {
        if (horizontal) {
            val step = size.width / count
            val x = step * i + (step - holeWidth) / 2
            drawRoundRect(
                color = color.copy(alpha = alpha),
                topLeft = Offset(x, size.height / 2 - holeHeight / 2),
                size = Size(holeWidth, holeHeight),
                cornerRadius = CornerRadius(3f),
            )
        } else {
            val step = size.height / count
            val y = step * i + (step - holeWidth) / 2
            drawRoundRect(
                color = color.copy(alpha = alpha),
                topLeft = Offset(size.width / 2 - holeHeight / 2, y),
                size = Size(holeHeight, holeWidth),
                cornerRadius = CornerRadius(3f),
            )
        }
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        color = Amber,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        letterSpacing = 1.8.sp,
        modifier = modifier.padding(bottom = 12.dp),
    )
}

@Composable
fun QrioCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(QrioShape.Card))
            .background(InkCard)
            .border(1.dp, Line.copy(alpha = 0.7f), RoundedCornerShape(QrioShape.Card))
            .padding(horizontal = 18.dp, vertical = 2.dp),
    ) { content() }
}

@Composable
fun QrioDivider() {
    HorizontalDivider(
        color = Line.copy(alpha = 0.55f),
        thickness = 1.dp,
        modifier = Modifier.padding(start = 44.dp),
    )
}

@Composable
fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 66.dp)
            .clickable(enabled = enabled) { onCheckedChange(!checked) }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(QrioShape.Tile))
                    .background(if (checked) Amber.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.04f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (checked) Amber else Muted,
                    modifier = Modifier.size(19.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(text = title, color = Bone, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Spacer(Modifier.height(4.dp))
            Text(text = subtitle, color = Muted, fontSize = 12.5.sp, lineHeight = 17.sp)
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Ink,
                checkedTrackColor = Amber,
                uncheckedThumbColor = Muted,
                uncheckedTrackColor = Faint.copy(alpha = 0.5f),
                disabledCheckedTrackColor = Faint,
                disabledUncheckedTrackColor = InkCard,
            ),
        )
    }
}

@Composable
fun NavRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    trailing: @Composable (() -> Unit)? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = tween(Motion.Fast, easing = FastOutSlowInEasing),
        label = "nav-row-press",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .heightIn(min = 68.dp)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(QrioShape.Tile))
                .background(Amber.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = Amber, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(text = title, color = Bone, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Spacer(Modifier.height(4.dp))
            Text(text = subtitle, color = Muted, fontSize = 12.5.sp, lineHeight = 17.sp)
        }
        Spacer(Modifier.width(10.dp))
        if (trailing != null) trailing()
        else Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = Faint,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
fun TinyPill(text: String, color: Color = Amber) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(QrioShape.Pill))
            .background(color.copy(alpha = 0.13f))
            .border(1.dp, color.copy(alpha = 0.22f), RoundedCornerShape(QrioShape.Pill))
            .padding(horizontal = 11.dp, vertical = 5.dp),
    ) {
        Text(
            text = text.uppercase(),
            color = color,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.7.sp,
        )
    }
}

@Composable
fun IconAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    active: Boolean = false,
    enabled: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = tween(Motion.Fast, easing = FastOutSlowInEasing),
        label = "icon-press",
    )
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = onClick, enabled = enabled, interactionSource = interaction) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .graphicsLayer { scaleX = scale; scaleY = scale }
                    .clip(RoundedCornerShape(QrioShape.Control))
                    .background(
                        if (active) Amber.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.055f)
                    )
                    .border(
                        1.dp,
                        if (active) Amber.copy(alpha = 0.45f) else Line.copy(alpha = 0.6f),
                        RoundedCornerShape(QrioShape.Control),
                    )
                    .padding(13.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (active) Gold else Bone,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = label.uppercase(),
            color = if (active) Gold else Muted,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
        )
    }
}

@Composable
fun ScreenHeader(
    title: String,
    subtitle: String,
    onBack: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            IconButton(onClick = onBack) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(QrioShape.Control))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(1.dp, Line, RoundedCornerShape(QrioShape.Control)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Go back",
                        tint = Bone,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                color = Bone,
                fontWeight = FontWeight.SemiBold,
                fontSize = 29.sp,
                letterSpacing = (-0.4).sp,
            )
            Spacer(Modifier.height(5.dp))
            Text(text = subtitle, color = Muted, fontSize = 12.5.sp, lineHeight = 17.sp)
        }
        if (trailing != null) trailing()
    }
}

@Composable
fun Reveal(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(Motion.Medium)) +
            slideInVertically(tween(Motion.Medium, easing = FastOutSlowInEasing)) { it / 6 },
        exit = fadeOut(tween(Motion.Fast)) +
            slideOutVertically(tween(Motion.Fast)) { it / 8 },
    ) {
        content()
    }
}
