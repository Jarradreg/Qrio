package com.blastlabs.qrio.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blastlabs.qrio.ui.theme.CalmBrush
import com.blastlabs.qrio.ui.theme.Dim
import com.blastlabs.qrio.ui.theme.Edge
import com.blastlabs.qrio.ui.theme.Ember
import com.blastlabs.qrio.ui.theme.Motion
import com.blastlabs.qrio.ui.theme.Paper
import com.blastlabs.qrio.ui.theme.Peach
import com.blastlabs.qrio.ui.theme.QrioShape
import com.blastlabs.qrio.ui.theme.Rose
import com.blastlabs.qrio.ui.theme.Subtle
import com.blastlabs.qrio.ui.theme.Void
import com.blastlabs.qrio.ui.theme.Violet
import com.blastlabs.qrio.ui.theme.VioletLight

/** Static aurora wash. No per-frame work — just soft colour fields. */
@Composable
fun AuroraBackdrop(modifier: Modifier = Modifier) {
    Box(modifier = modifier.background(Void)) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(620.dp)
                .drawBehind {
                    drawRect(
                        Brush.radialGradient(
                            colors = listOf(Violet.copy(alpha = 0.28f), Color.Transparent),
                            center = Offset(size.width * 0.82f, size.height * 0.08f),
                            radius = size.width * 1.05f,
                        ),
                    )
                    drawRect(
                        Brush.radialGradient(
                            colors = listOf(Ember.copy(alpha = 0.18f), Color.Transparent),
                            center = Offset(size.width * 0.02f, size.height * 0.62f),
                            radius = size.width * 0.9f,
                        ),
                    )
                    drawRect(
                        Brush.radialGradient(
                            colors = listOf(Rose.copy(alpha = 0.12f), Color.Transparent),
                            center = Offset(size.width * 0.55f, size.height * 0.95f),
                            radius = size.width * 0.8f,
                        ),
                    )
                }
        )
    }
}

/** Frosted panel with a lit top edge, soft coloured shadow and a curved specular sweep. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    accent: Color = Violet,
    padded: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(QrioShape.Card)
    Column(
        modifier = modifier
            .shadow(28.dp, shape, ambientColor = accent.copy(alpha = 0.34f), spotColor = accent.copy(alpha = 0.20f))
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color.White.copy(alpha = 0.115f), Color.White.copy(alpha = 0.028f)),
                    start = Offset(0f, 0f),
                    end = Offset(0f, 400f),
                )
            )
            .drawBehind {
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.34f), Color.White.copy(alpha = 0f)),
                        start = Offset(0f, 0f),
                        end = Offset(size.width * 0.85f, size.height * 0.35f),
                    ),
                    cornerRadius = CornerRadius(QrioShape.Card.toPx()),
                    style = Stroke(width = 1.6.dp.toPx()),
                )
            }
            .border(
                1.dp,
                Brush.linearGradient(
                    colors = listOf(Color.White.copy(alpha = 0.38f), Color.White.copy(alpha = 0.04f), accent.copy(alpha = 0.34f)),
                    start = Offset(0f, 0f),
                    end = Offset(Float.MAX_VALUE, Float.MAX_VALUE),
                ),
                shape,
            )
            .then(if (padded) Modifier.padding(20.dp) else Modifier),
        content = content,
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GlassButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    gradient: List<Color> = CalmBrush,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.965f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = 420f),
        label = "glass-button-press",
    )
    val shape = RoundedCornerShape(QrioShape.Control)
    Row(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(20.dp, shape, ambientColor = gradient.first().copy(alpha = 0.44f), spotColor = gradient.last().copy(alpha = 0.32f))
            .clip(shape)
            .background(Brush.linearGradient(gradient, start = Offset(0f, 0f), end = Offset(Float.MAX_VALUE, Float.MAX_VALUE)))
            .drawBehind {
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.40f), Color.White.copy(alpha = 0f)),
                        startY = 0f,
                        endY = size.height * 0.6f,
                    ),
                    cornerRadius = CornerRadius(QrioShape.Control.toPx()),
                    style = Stroke(1.4.dp.toPx()),
                )
            }
            .heightIn(min = 56.dp)
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .padding(horizontal = 22.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = Void, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(label, color = Void, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun GlassOutlineButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
) {
    val shape = RoundedCornerShape(QrioShape.Control)
    Row(
        modifier = modifier
            .clip(shape)
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(0.32f), Violet.copy(0.28f))), shape)
            .heightIn(min = 56.dp)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = VioletLight, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(label, color = Paper, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GlassIconButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    active: Boolean = false,
    size: Dp = 56.dp,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
        label = "glass-icon-press",
    )
    val shape = RoundedCornerShape(QrioShape.Control)
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .graphicsLayer { scaleX = scale; scaleY = scale }
                .shadow(16.dp, shape, ambientColor = (if (active) Ember else Violet).copy(alpha = 0.34f), spotColor = Color.Transparent)
                .clip(shape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            if (active) Ember.copy(alpha = 0.42f) else Color.White.copy(alpha = 0.16f),
                            if (active) Rose.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.045f),
                        ),
                    ),
                )
                .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(0.42f), Color.White.copy(0.05f))), shape)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = null,
                    onClick = onClick,
                    onLongClick = onLongClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Paper else VioletLight,
                modifier = Modifier.size(24.dp),
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label.uppercase(),
            color = if (active) Paper else Subtle,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
        )
    }
}

@Composable
fun GlassSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 76.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            GlassTile(icon = icon, active = checked)
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, color = Paper, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(5.dp))
            Text(subtitle, color = Subtle, fontSize = 13.sp, lineHeight = 19.sp)
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Void,
                checkedTrackColor = Violet,
                uncheckedThumbColor = Subtle,
                uncheckedTrackColor = Edge,
                disabledCheckedTrackColor = Dim,
                disabledUncheckedTrackColor = Edge,
            ),
        )
    }
}

@Composable
fun GlassNavRow(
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
        label = "glass-row-press",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .heightIn(min = 78.dp)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlassTile(icon = icon, active = true)
        Spacer(Modifier.width(15.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Paper, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(5.dp))
            Text(subtitle, color = Subtle, fontSize = 13.sp, lineHeight = 19.sp)
        }
        Spacer(Modifier.width(10.dp))
        if (trailing != null) trailing()
        else Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Dim, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun GlassTile(icon: ImageVector, active: Boolean) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(QrioShape.Tile))
            .background(
                Brush.linearGradient(
                    listOf(
                        if (active) Violet.copy(alpha = 0.34f) else Color.White.copy(alpha = 0.10f),
                        if (active) Rose.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.03f),
                    ),
                ),
            )
            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(QrioShape.Tile)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = if (active) Paper else Subtle, modifier = Modifier.size(21.dp))
    }
}

@Composable
fun GlassSegmented(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(QrioShape.Pill)
    Row(
        modifier = modifier
            .clip(shape)
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
            .padding(4.dp),
    ) {
        options.forEachIndexed { index, label ->
            val active = index == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(QrioShape.Pill))
                    .background(
                        if (active) Brush.linearGradient(listOf(Violet, Rose)) else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent)),
                    )
                    .clickable { onSelect(index) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    color = if (active) Void else Subtle,
                    fontSize = 13.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
fun GlassPill(text: String, color: Color = Violet, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(QrioShape.Pill)
    Box(
        modifier = modifier
            .clip(shape)
            .background(Brush.linearGradient(listOf(color.copy(alpha = 0.30f), color.copy(alpha = 0.10f))))
            .border(1.dp, color.copy(alpha = 0.45f), shape)
            .padding(horizontal = 13.dp, vertical = 6.dp),
    ) {
        Text(text.uppercase(), color = Paper, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        color = VioletLight,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.8.sp,
        modifier = modifier.padding(bottom = 14.dp),
    )
}

@Composable
fun ScreenHeader(
    title: String,
    subtitle: String,
    onBack: (() -> Unit)? = null,
    trailing: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 28.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (onBack != null) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(QrioShape.Control))
                    .background(Color.White.copy(alpha = 0.08f))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(QrioShape.Control))
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Go back", tint = Paper, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, color = Paper, fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.7).sp)
            Spacer(Modifier.height(6.dp))
            Text(subtitle, color = Subtle, fontSize = 14.sp, lineHeight = 20.sp)
        }
        if (trailing != null) trailing()
    }
}

@Composable
fun Reveal(visible: Boolean, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(Motion.Medium)) + slideInVertically(tween(Motion.Medium, easing = FastOutSlowInEasing)) { it / 5 },
        exit = fadeOut(tween(Motion.Fast)) + slideOutVertically(tween(Motion.Fast)) { it / 7 },
    ) {
        content()
    }
}

@Composable
fun ProgressDots(count: Int, current: Int, modifier: Modifier = Modifier) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.Center) {
        repeat(count) { index ->
            val active = index == current
            val width by animateFloatAsState(if (active) 26f else 8f, spring(dampingRatio = 0.6f, stiffness = 360f), label = "dot-width")
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.dp)
                    .clip(CircleShape)
                    .background(if (active) Brush.linearGradient(listOf(Violet, Ember)) else Brush.linearGradient(listOf(Edge, Edge)))
                    .size(width.dp, 8.dp),
            )
        }
    }
}

/** The Qrio mark: a hamster tucked into a QR frame. Used on splash,About and the easter egg. */
@Composable
fun HamsterMark(modifier: Modifier = Modifier, animated: Boolean = false, bounce: Float = 0f) {
    val scale by animateFloatAsState(
        targetValue = if (animated) 1f + bounce * 0.06f else 1f,
        animationSpec = spring(dampingRatio = 0.45f, stiffness = 240f),
        label = "hamster-scale",
    )
    androidx.compose.foundation.Canvas(
        modifier = modifier.graphicsLayer { scaleX = scale; scaleY = scale },
    ) {
        val unit = size.minDimension
        val cx = size.width / 2
        val cy = size.height / 2
        val r = unit * 0.43f

        drawCircle(
            brush = Brush.linearGradient(listOf(Violet.copy(alpha = 0.42f), Rose.copy(alpha = 0.20f), Ember.copy(alpha = 0.16f))),
            radius = r,
            center = Offset(cx, cy),
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.48f),
            radius = r,
            center = Offset(cx, cy),
            style = Stroke(2.dp.toPx()),
        )

        val finder = unit * 0.13f
        val corner = r * 0.62f
        listOf(
            Offset(cx - corner, cy - corner),
            Offset(cx + corner, cy - corner),
            Offset(cx - corner, cy + corner),
        ).forEach { c ->
            drawRoundRect(
                color = VioletLight.copy(alpha = 0.85f),
                topLeft = Offset(c.x - finder / 2, c.y - finder / 2),
                size = Size(finder, finder),
                cornerRadius = CornerRadius(finder * 0.3f),
                style = Stroke(2.4.dp.toPx()),
            )
        }

        val body = unit * 0.20f
        drawOval(
            brush = Brush.linearGradient(listOf(Paper, Peach)),
            topLeft = Offset(cx - body, cy - body * 0.82f),
            size = Size(body * 2, body * 1.95f),
        )
        val ear = body * 0.46f
        listOf(Offset(cx - body * 0.70f, cy - body * 0.72f), Offset(cx + body * 0.70f, cy - body * 0.72f)).forEach { e ->
            drawCircle(VioletLight, radius = ear, center = e)
            drawCircle(Rose.copy(alpha = 0.75f), radius = ear * 0.58f, center = e)
        }
        drawCircle(Void, radius = body * 0.105f, center = Offset(cx - body * 0.38f, cy - body * 0.18f))
        drawCircle(Void, radius = body * 0.105f, center = Offset(cx + body * 0.38f, cy - body * 0.18f))
        drawCircle(Ember, radius = body * 0.13f, center = Offset(cx, cy + body * 0.06f))
        drawCircle(Rose.copy(alpha = 0.45f), radius = body * 0.20f, center = Offset(cx - body * 0.72f, cy + body * 0.16f))
        drawCircle(Rose.copy(alpha = 0.45f), radius = body * 0.20f, center = Offset(cx + body * 0.72f, cy + body * 0.16f))
    }
}

@Composable
fun Hairline(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(
                Brush.linearGradient(
                    listOf(Color.Transparent, Color.White.copy(alpha = 0.16f), Color.Transparent),
                ),
            ),
    )
}
