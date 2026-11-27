package com.blastlabs.qrio.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blastlabs.qrio.data.HistoryStore
import com.blastlabs.qrio.data.ScanRecord
import com.blastlabs.qrio.ui.components.AuroraBackdrop
import com.blastlabs.qrio.ui.components.GlassButton
import com.blastlabs.qrio.ui.components.GlassCard
import com.blastlabs.qrio.ui.components.GlassPill
import com.blastlabs.qrio.ui.components.HamsterMark
import com.blastlabs.qrio.ui.components.Hairline
import com.blastlabs.qrio.ui.components.ScreenHeader
import com.blastlabs.qrio.ui.theme.Mint
import com.blastlabs.qrio.ui.theme.Motion
import com.blastlabs.qrio.ui.theme.Paper
import com.blastlabs.qrio.ui.theme.Rose
import com.blastlabs.qrio.ui.theme.Subtle
import com.blastlabs.qrio.ui.theme.Violet
import com.blastlabs.qrio.ui.theme.VioletLight
import com.blastlabs.qrio.ui.theme.Void
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private fun timeLabel(timestamp: Long): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(timestamp))

private fun dayLabel(timestamp: Long): String {
    val date = Calendar.getInstance().apply { timeInMillis = timestamp }
    val today = Calendar.getInstance()
    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    return when {
        date.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
            date.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR) -> "Today"
        date.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) &&
            date.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR) -> "Yesterday"
        else -> SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(timestamp))
    }
}

@Composable
fun HistoryScreen(
    history: HistoryStore,
    onScan: () -> Unit,
    onClearRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var deleted by remember { mutableStateOf<ScanRecord?>(null) }

    LaunchedEffect(deleted) {
        if (deleted != null) {
            delay(4_000)
            deleted = null
        }
    }

    val filtered = history.records.filter { record ->
        query.isBlank() ||
            record.value.contains(query, ignoreCase = true) ||
            record.format.contains(query, ignoreCase = true)
    }
    val groups = filtered.groupBy { dayLabel(it.timestamp) }

    Box(modifier.fillMaxSize().background(Void)) {
        AuroraBackdrop(Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            ScreenHeader(
                title = "History",
                subtitle = "Everything you decoded, kept on this device",
                trailing = {
                    if (history.records.isNotEmpty()) {
                        Text(
                            text = "Clear all",
                            color = Rose,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable { onClearRequest() }.padding(10.dp),
                        )
                    }
                },
            )

            if (history.records.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        GlassCard(modifier = Modifier.size(190.dp), accent = VioletLight) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                HamsterMark(modifier = Modifier.size(140.dp))
                            }
                        }
                        Spacer(Modifier.height(28.dp))
                        Text(
                            text = "Nothing here yet",
                            color = Paper,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "Scan a code and it will appear here. Your history never leaves this phone.",
                            color = Subtle,
                            fontSize = 15.sp,
                            lineHeight = 23.sp,
                            modifier = Modifier.padding(horizontal = 24.dp),
                        )
                        Spacer(Modifier.height(26.dp))
                        GlassButton(
                            label = "Open scanner",
                            onClick = onScan,
                            icon = Icons.Filled.QrCodeScanner,
                        )
                    }
                }
            } else {
                GlassCard(accent = Mint, padded = false) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "${history.records.size} saved ${if (history.records.size == 1) "scan" else "scans"}",
                                color = Paper,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(Modifier.height(3.dp))
                            Text("Stored privately on this device", color = Subtle, fontSize = 12.sp)
                        }
                        GlassPill("Offline", color = Mint)
                    }
                }
                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = VioletLight, modifier = Modifier.size(20.dp))
                    },
                    placeholder = { Text("Search codes or formats", color = Subtle, fontSize = 14.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Paper,
                        unfocusedTextColor = Paper,
                        focusedContainerColor = Color.White.copy(alpha = 0.06f),
                        unfocusedContainerColor = Color.White.copy(alpha = 0.04f),
                        focusedIndicatorColor = VioletLight,
                        unfocusedIndicatorColor = Color.White.copy(alpha = 0.12f),
                        focusedPlaceholderColor = Subtle,
                        unfocusedPlaceholderColor = Subtle,
                        cursorColor = VioletLight,
                    ),
                )
                Spacer(Modifier.height(16.dp))

                if (filtered.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("No matching scans", color = Paper, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(6.dp))
                            Text("Try a different word or format.", color = Subtle, fontSize = 14.sp)
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        groups.forEach { (label, records) ->
                            item(key = "header-$label") {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = label.uppercase(),
                                        color = VioletLight,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 1.8.sp,
                                    )
                                    Spacer(Modifier.weight(1f))
                                    Text(
                                        text = "${records.size}",
                                        color = Subtle,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                            items(records, key = { it.id }) { record ->
                                HistoryRow(
                                    record = record,
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("Qrio", record.value))
                                        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                                    },
                                    onOpen = {
                                        if (record.value.startsWith("http://") || record.value.startsWith("https://")) {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(record.value)))
                                        } else {
                                            val share = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, record.value)
                                            }
                                            context.startActivity(Intent.createChooser(share, "Share code"))
                                        }
                                    },
                                    onDelete = {
                                        deleted = record
                                        history.remove(record.id)
                                    },
                                )
                            }
                        }
                        item { Spacer(Modifier.height(20.dp)) }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = deleted != null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(18.dp),
            enter = fadeIn(tween(Motion.Fast)) + slideInVertically(tween(Motion.Medium)) { it / 3 },
            exit = fadeOut(tween(Motion.Fast)) + slideOutVertically(tween(Motion.Fast)) { it / 4 },
        ) {
            deleted?.let { record ->
                GlassCard(accent = Violet, padded = false) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Scan removed", color = Paper, fontSize = 14.sp, modifier = Modifier.weight(1f))
                        Text(
                            text = "UNDO",
                            color = VioletLight,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.clickable {
                                history.add(record.value, record.format)
                                deleted = null
                            }.padding(10.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryRow(
    record: ScanRecord,
    onClick: () -> Unit,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = tween(Motion.Fast, easing = FastOutSlowInEasing),
        label = "history-row-press",
    )
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        accent = Violet,
        padded = false,
    ) {
        Row(
            modifier = Modifier.heightIn(min = 84.dp).padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(listOf(Violet.copy(alpha = 0.36f), Rose.copy(alpha = 0.18f))),
                        RoundedCornerShape(16.dp),
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.QrCodeScanner, contentDescription = null, tint = Paper, modifier = Modifier.size(21.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = record.value.replace('\n', ' '),
                    color = Paper,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(7.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GlassPill(record.format)
                    Spacer(Modifier.width(9.dp))
                    Text(text = timeLabel(record.timestamp), color = Subtle, fontSize = 11.sp)
                }
            }
            Spacer(Modifier.width(4.dp))
            GlassRowIcon(Icons.Filled.ContentCopy, "Copy code", onClick)
            GlassRowIcon(Icons.Filled.OpenInNew, "Open or share", onOpen)
            GlassRowIcon(Icons.Filled.Delete, "Delete", onDelete, tint = Rose)
        }
        Hairline(Modifier.padding(horizontal = 16.dp))
    }
}

@Composable
private fun GlassRowIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    tint: Color = Subtle,
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
    }
}
