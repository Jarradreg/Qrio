package com.blastlabs.qrio.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.blastlabs.qrio.ui.components.AuroraBackdrop
import com.blastlabs.qrio.ui.components.GlassButton
import com.blastlabs.qrio.ui.components.GlassCard
import com.blastlabs.qrio.ui.components.GlassOutlineButton
import com.blastlabs.qrio.ui.components.GlassPill
import com.blastlabs.qrio.ui.components.HamsterMark
import com.blastlabs.qrio.ui.components.ScreenHeader
import com.blastlabs.qrio.ui.components.SectionLabel
import com.blastlabs.qrio.ui.theme.Mint
import com.blastlabs.qrio.ui.theme.Paper
import com.blastlabs.qrio.ui.theme.Rose
import com.blastlabs.qrio.ui.theme.Subtle
import com.blastlabs.qrio.ui.theme.VioletLight
import com.blastlabs.qrio.ui.theme.Void
import com.google.mlkit.vision.barcode.common.Barcode

@Composable
fun DecodedScreen(
    barcode: Barcode,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val value = barcode.rawValue.orEmpty()
    val isLink = value.startsWith("http://") || value.startsWith("https://")

    Box(modifier.fillMaxSize().background(Void)) {
        AuroraBackdrop(Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            ScreenHeader("Decoded", "A code, read entirely on this device.", onBack)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                HamsterMark(modifier = Modifier.size(120.dp))
                Spacer(Modifier.height(14.dp))
                GlassPill("On device", color = Mint)
            }
            Spacer(Modifier.height(24.dp))

            GlassCard(accent = VioletLight) {
                SectionLabel("Format")
                Text(
                    text = formatName(barcode.format),
                    color = Paper,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(20.dp))
                SectionLabel("Value")
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(18.dp))
                        .padding(18.dp)
                        .verticalScroll(rememberScrollState()),
                ) {
                    Text(value, color = Paper, fontSize = 16.sp, lineHeight = 24.sp)
                }
            }
            Spacer(Modifier.height(18.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlassButton(
                    label = "Copy",
                    icon = Icons.Filled.ContentCopy,
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Qrio", value))
                        Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f),
                )
                GlassOutlineButton(
                    label = "Share",
                    icon = Icons.Filled.OpenInNew,
                    onClick = {
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, value)
                        }
                        try {
                            context.startActivity(Intent.createChooser(share, "Share code"))
                        } catch (_: Exception) {
                            Toast.makeText(context, "No app can share this", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
            }
            if (isLink) {
                Spacer(Modifier.height(12.dp))
                GlassButton(
                    label = "Open link",
                    onClick = {
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(value)))
                        } catch (_: Exception) {
                            Toast.makeText(context, "No browser available", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
fun ConfirmClearScreen(
    count: Int,
    onConfirm: () -> Unit,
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
            verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(22.dp),
        ) {
            ScreenHeader("Clear history?", "This only affects this device.", onCancel)
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    GlassCard(modifier = Modifier.size(180.dp), accent = Rose) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Filled.DeleteSweep,
                                contentDescription = null,
                                tint = Rose,
                                modifier = Modifier.size(72.dp),
                            )
                        }
                    }
                    Spacer(Modifier.height(26.dp))
                    Text(
                        text = if (count == 1) "Delete 1 scan?" else "Delete all $count scans?",
                        color = Paper,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "They will be removed from Qrio's local history. This cannot be undone.",
                        color = Subtle,
                        fontSize = 15.sp,
                        lineHeight = 23.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp),
                    )
                }
            }
            GlassButton("Keep my history", onCancel, modifier = Modifier.fillMaxWidth())
            GlassOutlineButton("Delete everything", onConfirm, modifier = Modifier.fillMaxWidth())
        }
    }
}
