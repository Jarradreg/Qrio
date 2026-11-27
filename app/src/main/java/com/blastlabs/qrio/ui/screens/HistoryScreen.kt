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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blastlabs.qrio.data.HistoryStore
import com.blastlabs.qrio.data.ScanRecord
import com.blastlabs.qrio.ui.components.ScreenHeader
import com.blastlabs.qrio.ui.components.TinyPill
import com.blastlabs.qrio.ui.theme.Amber
import com.blastlabs.qrio.ui.theme.Bone
import com.blastlabs.qrio.ui.theme.Ink
import com.blastlabs.qrio.ui.theme.InkCard
import com.blastlabs.qrio.ui.theme.Line
import com.blastlabs.qrio.ui.theme.Motion
import com.blastlabs.qrio.ui.theme.Muted
import com.blastlabs.qrio.ui.theme.QrioShape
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
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var confirmClear by remember { mutableStateOf(false) }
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

    Box(modifier = modifier.fillMaxSize().background(Ink)) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 18.dp)) {
            ScreenHeader(
                title = "History",
                subtitle = "Everything you decoded, kept on this device",
                trailing = {
                    if (history.records.isNotEmpty()) {
                        TextButton(onClick = { confirmClear = true }) {
                            Text(text = "Clear all", color = Amber, fontSize = 13.sp)
                        }
                    }
                },
            )

            if (history.records.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(InkCard)
                            .border(1.dp, Line, RoundedCornerShape(22.dp))
                            .background(Amber.copy(alpha = 0.05f), RoundedCornerShape(22.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Filled.QrCodeScanner,
                            contentDescription = null,
                            tint = Amber,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = "Nothing developed yet",
                        color = Bone,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Scan a code and it will appear here, stored only on this device.",
                        color = Muted,
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp,
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = onScan,
                        colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = Ink),
                    ) { Text(text = "Go to scanner") }
                }
            } else {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = Muted, modifier = Modifier.size(18.dp))
                    },
                    placeholder = { Text("Search codes or formats", color = Muted, fontSize = 13.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = Bone,
                        unfocusedTextColor = Bone,
                        focusedContainerColor = InkCard,
                        unfocusedContainerColor = InkCard,
                        focusedIndicatorColor = Amber,
                        unfocusedIndicatorColor = Line,
                        focusedPlaceholderColor = Muted,
                        unfocusedPlaceholderColor = Muted,
                        cursorColor = Amber,
                    ),
                )

                if (filtered.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "No matching scans", color = Muted, fontSize = 14.sp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        groups.forEach { (label, records) ->
                            item(key = "header-$label") {
                                Text(
                                    text = label.uppercase(),
                                    color = Amber,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.6.sp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Ink)
                                        .padding(vertical = 8.dp),
                                )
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
                        item { Spacer(Modifier.height(16.dp)) }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = deleted != null,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp),
            enter = fadeIn(tween(Motion.Fast)) + slideInVertically(tween(Motion.Medium)) { it / 3 },
            exit = fadeOut(tween(Motion.Fast)) + slideOutVertically(tween(Motion.Fast)) { it / 4 },
        ) {
            deleted?.let { record ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(QrioShape.Control))
                        .background(InkCard)
                        .border(1.dp, Line, RoundedCornerShape(QrioShape.Control))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = "Scan removed", color = Bone, fontSize = 13.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = {
                        history.add(record.value, record.format)
                        deleted = null
                    }) { Text(text = "Undo", color = Amber, fontWeight = FontWeight.Bold) }
                }
            }
        }

        if (confirmClear) {
            AlertDialog(
                onDismissRequest = { confirmClear = false },
                containerColor = InkCard,
                title = { Text(text = "Clear history?", color = Bone, fontWeight = FontWeight.SemiBold) },
                text = {
                    Text(
                        text = "All ${history.records.size} scans will be removed from this device.",
                        color = Muted,
                        fontSize = 13.5.sp,
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        history.clear()
                        confirmClear = false
                    }) { Text(text = "Clear all", color = Amber) }
                },
                dismissButton = {
                    TextButton(onClick = { confirmClear = false }) { Text(text = "Keep", color = Muted) }
                },
            )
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
        targetValue = if (pressed) 0.99f else 1f,
        animationSpec = tween(Motion.Fast, easing = FastOutSlowInEasing),
        label = "history-row-press",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(QrioShape.Card))
            .background(InkCard)
            .border(1.dp, Line.copy(alpha = 0.6f), RoundedCornerShape(QrioShape.Card))
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .heightIn(min = 78.dp)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(QrioShape.Tile))
                .background(Amber.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Filled.QrCodeScanner,
                contentDescription = null,
                tint = Amber,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(13.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = record.value.replace('\n', ' '),
                color = Bone,
                fontSize = 14.5.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(7.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                TinyPill(record.format)
                Spacer(Modifier.width(8.dp))
                Text(text = timeLabel(record.timestamp), color = Muted, fontSize = 11.sp)
            }
        }
        IconButton(onClick = onClick) {
            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy code", tint = Muted, modifier = Modifier.size(18.dp))
        }
        IconButton(onClick = onOpen) {
            Icon(Icons.Filled.OpenInNew, contentDescription = "Open or share", tint = Muted, modifier = Modifier.size(18.dp))
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = Muted, modifier = Modifier.size(18.dp))
        }
    }
}
