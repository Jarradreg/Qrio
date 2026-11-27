package com.blastlabs.qrio.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.material.icons.filled.CenterFocusWeak
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.blastlabs.qrio.camera.CameraController
import com.blastlabs.qrio.data.HistoryStore
import com.blastlabs.qrio.data.ScanFeedback
import com.blastlabs.qrio.data.SettingsStore
import com.blastlabs.qrio.ui.components.IconAction
import com.blastlabs.qrio.ui.components.TinyPill
import com.blastlabs.qrio.ui.components.filmHoles
import com.blastlabs.qrio.ui.theme.Amber
import com.blastlabs.qrio.ui.theme.Bone
import com.blastlabs.qrio.ui.theme.Danger
import com.blastlabs.qrio.ui.theme.Gold
import com.blastlabs.qrio.ui.theme.Ink
import com.blastlabs.qrio.ui.theme.InkCard
import com.blastlabs.qrio.ui.theme.InkRaised
import com.blastlabs.qrio.ui.theme.Line
import com.blastlabs.qrio.ui.theme.Motion
import com.blastlabs.qrio.ui.theme.Muted
import com.blastlabs.qrio.ui.theme.QrioShape
import com.google.mlkit.vision.barcode.common.Barcode
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

private fun formatName(format: Int): String = when (format) {
    Barcode.FORMAT_QR_CODE -> "QR Code"
    Barcode.FORMAT_AZTEC -> "Aztec"
    Barcode.FORMAT_DATA_MATRIX -> "Data Matrix"
    Barcode.FORMAT_PDF417 -> "PDF417"
    Barcode.FORMAT_CODE_128 -> "Code 128"
    Barcode.FORMAT_CODE_39 -> "Code 39"
    Barcode.FORMAT_CODE_93 -> "Code 93"
    Barcode.FORMAT_CODABAR -> "Codabar"
    Barcode.FORMAT_EAN_8 -> "EAN-8"
    Barcode.FORMAT_EAN_13 -> "EAN-13"
    Barcode.FORMAT_ITF -> "ITF"
    Barcode.FORMAT_UPC_A -> "UPC-A"
    Barcode.FORMAT_UPC_E -> "UPC-E"
    else -> "Barcode"
}

private fun loadBitmap(context: Context, uri: Uri): Bitmap? = try {
    val original = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, _, _ ->
            decoder.isMutableRequired = true
        }
    } else {
        @Suppress("DEPRECATION")
        MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
    }
    val rotation = try {
        context.contentResolver.openInputStream(uri)?.use { input ->
            ExifInterface(input).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        } ?: ExifInterface.ORIENTATION_NORMAL
    } catch (_: Exception) {
        ExifInterface.ORIENTATION_NORMAL
    }
    val degrees = when (rotation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> 0f
    }
    if (degrees == 0f) original
    else Bitmap.createBitmap(
        original, 0, 0, original.width, original.height,
        Matrix().apply { postRotate(degrees) }, true,
    )
} catch (_: Exception) {
    null
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanScreen(
    settings: SettingsStore,
    history: HistoryStore,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    var permissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        permissionGranted = it
    }
    LaunchedEffect(Unit) {
        if (!permissionGranted) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    var result by remember { mutableStateOf<Barcode?>(null) }
    var torchOn by remember { mutableStateOf(false) }
    var torchAvailable by remember { mutableStateOf(false) }
    val zoomState = remember { mutableFloatStateOf(1f) }
    var focusRing by remember { mutableStateOf<Offset?>(null) }
    var status by remember { mutableStateOf("Ready to scan") }
    var photoIssue by remember { mutableStateOf<String?>(null) }
    var controlsVisible by remember { mutableStateOf(false) }

    val controller = remember {
        CameraController(
            context = context,
            lifecycleOwner = lifecycleOwner,
            onBarcode = { barcode ->
                val value = barcode.rawValue
                if (!value.isNullOrBlank()) {
                    history.add(value, formatName(barcode.format))
                    ScanFeedback.play(context, settings.scanSound, settings.haptics)
                    photoIssue = null
                    status = "Code found"
                    result = barcode
                }
            },
            onError = { message -> status = message },
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            controller.close()
            ScanFeedback.release()
        }
    }

    LaunchedEffect(settings.useFrontCamera, settings.focusMode, settings.highQuality) {
        controller.updateConfiguration(settings.useFrontCamera, settings.focusMode, settings.highQuality)
        zoomState.value = 1f
    }

    // Smooth, interruptible zoom. The camera follows an animated target instead of jumping.
    LaunchedEffect(zoomState.value) {
        animate(
            initialValue = controller.zoomRatio(),
            targetValue = zoomState.value,
            animationSpec = tween(220, easing = FastOutSlowInEasing),
        ) { value, _ -> controller.setZoom(value) }
    }

    LaunchedEffect(Unit) {
        delay(180)
        controlsVisible = true
        while (isActive) {
            delay(500)
            torchAvailable = controller.hasTorch()
        }
    }

    LaunchedEffect(focusRing) {
        if (focusRing != null) {
            delay(900)
            focusRing = null
        }
    }

    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            photoIssue = null
            status = "Reading photo"
            scope.launch {
                val bitmap = loadBitmap(context, uri)
                if (bitmap == null) {
                    photoIssue = "That photo could not be opened. Try a different image."
                    status = "Photo could not be read"
                    return@launch
                }
                status = "Developing photo"
                controller.scanBitmap(bitmap) { barcodes ->
                    val hit = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }
                    if (hit != null) {
                        val value = hit.rawValue ?: ""
                        history.add(value, formatName(hit.format))
                        ScanFeedback.play(context, settings.scanSound, settings.haptics)
                        photoIssue = null
                        status = "Code found"
                        result = hit
                        controller.unlock()
                    } else {
                        photoIssue = "No code found in that photo"
                        status = "Photo checked"
                    }
                }
            }
        }
    }

    fun launchPhotoPicker() {
        photoIssue = null
        pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    Box(modifier = modifier.fillMaxSize().background(Ink)) {
        if (!permissionGranted) {
            Column(
                modifier = Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = "CAMERA ACCESS",
                    color = Amber,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Let Qrio look",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Codes are read on your device. Nothing is uploaded, and there are no ads.",
                    color = Muted,
                    fontSize = 14.sp,
                    lineHeight = 21.sp,
                )
                Spacer(Modifier.height(28.dp))
                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = Ink),
                ) {
                    Text(text = "Allow camera", fontWeight = FontWeight.SemiBold)
                }
            }
        } else {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, _, zoomChange, _ ->
                            if (zoomChange != 1f) {
                                val min = controller.minZoom().takeIf { it > 0f } ?: 1f
                                val max = controller.maxZoom().takeIf { it > min } ?: 6f
                                zoomState.value = (zoomState.value * zoomChange).coerceIn(min, max)
                            }
                        }
                    }
                    .pointerInput(settings.focusMode) {
                        detectTapGestures { offset ->
                            if (settings.focusMode && controller.focusAt(offset.x, offset.y)) {
                                focusRing = offset
                            }
                        }
                    },
                factory = { ctx ->
                    PreviewView(ctx).apply {
                        implementationMode = PreviewView.ImplementationMode.PERFORMANCE
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                    }
                },
                update = { view ->
                    controller.attach(view, settings.useFrontCamera, settings.focusMode, settings.highQuality)
                },
            )

            val sweep by rememberInfiniteTransition(label = "scanline").animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(3_200, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
                label = "sweep",
            )

            // One cheap static overlay: dim + vignette + film framing. No frame polling or live blur.
            Canvas(modifier = Modifier.fillMaxSize()) {
                val frameWidth = size.width * 0.80f
                val frameHeight = minOf(frameWidth * 1.14f, size.height * 0.52f)
                val frameSize = Size(frameWidth, frameHeight)
                val frameLeft = (size.width - frameWidth) / 2
                val frameTop = (size.height - frameHeight) / 2 - 24f
                val frameTopLeft = Offset(frameLeft, frameTop)
                val frameRight = frameLeft + frameWidth
                val frameBottom = frameTop + frameHeight

                drawRect(Color.Black.copy(alpha = if (settings.blurBackground) 0.30f else 0.14f))
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)),
                        center = Offset(size.width / 2, size.height / 2),
                        radius = size.maxDimension * 0.78f,
                    ),
                )

                drawContext.canvas.save()
                translate(0f, -size.height / 2 + 24f) {
                    filmHoles(Gold, horizontal = true, count = 14, holeWidth = 9f, holeHeight = 15f, alpha = 0.26f)
                }
                drawContext.canvas.restore()
                drawContext.canvas.save()
                translate(0f, size.height / 2 - 39f) {
                    filmHoles(Gold, horizontal = true, count = 14, holeWidth = 9f, holeHeight = 15f, alpha = 0.26f)
                }
                drawContext.canvas.restore()

                if (settings.blurBackground) {
                    drawRoundRect(
                        color = Amber.copy(alpha = 0.055f),
                        topLeft = Offset(frameLeft - 12f, frameTop - 12f),
                        size = Size(frameWidth + 24f, frameHeight + 24f),
                        cornerRadius = CornerRadius(34f),
                        style = Stroke(width = 18f),
                    )
                }

                drawRoundRect(
                    topLeft = frameTopLeft,
                    size = frameSize,
                    cornerRadius = CornerRadius(28f),
                    color = Amber.copy(alpha = 0.24f),
                    style = Stroke(width = 1.5f),
                )

                val corner = 32f
                val brackets = listOf(
                    Offset(frameLeft, frameTop) to Offset(1f, 1f),
                    Offset(frameRight, frameTop) to Offset(-1f, 1f),
                    Offset(frameLeft, frameBottom) to Offset(1f, -1f),
                    Offset(frameRight, frameBottom) to Offset(-1f, -1f),
                )
                brackets.forEach { (origin, direction) ->
                    val path = Path().apply {
                        moveTo(origin.x + direction.x * corner, origin.y)
                        lineTo(origin.x, origin.y)
                        lineTo(origin.x, origin.y + direction.y * corner)
                    }
                    drawPath(path, color = Amber.copy(alpha = 0.20f), style = Stroke(width = 12f, cap = StrokeCap.Round))
                    drawPath(path, color = Gold, style = Stroke(width = 2.5f, cap = StrokeCap.Round))
                }

                val lineY = frameTop + 16f + sweep * (frameHeight - 32f)
                drawLine(
                    color = Amber.copy(alpha = 0.10f),
                    start = Offset(frameLeft + 22f, lineY),
                    end = Offset(frameRight - 22f, lineY),
                    strokeWidth = 14f,
                )
                drawLine(
                    color = Gold.copy(alpha = 0.78f),
                    start = Offset(frameLeft + 22f, lineY),
                    end = Offset(frameRight - 22f, lineY),
                    strokeWidth = 2f,
                )

                val barWidth = 88f
                val barY = frameBottom + 24f
                drawRoundRect(
                    topLeft = Offset(size.width / 2 - barWidth / 2, barY),
                    size = Size(barWidth, 3f),
                    cornerRadius = CornerRadius(2f),
                    color = Color.White.copy(alpha = 0.16f),
                )
                drawRoundRect(
                    topLeft = Offset(size.width / 2 - barWidth / 2, barY),
                    size = Size(barWidth * sweep, 3f),
                    cornerRadius = CornerRadius(2f),
                    color = Amber,
                )

                focusRing?.let { point ->
                    drawCircle(
                        color = Amber.copy(alpha = 0.80f),
                        radius = 26f,
                        center = point,
                        style = Stroke(2.dp.toPx()),
                    )
                    drawCircle(
                        color = Amber.copy(alpha = 0.25f),
                        radius = 40f,
                        center = point,
                        style = Stroke(1.dp.toPx()),
                    )
                }
            }

            AnimatedVisibility(
                visible = controlsVisible,
                enter = fadeIn(tween(Motion.Medium)) + slideInVertically(tween(Motion.Medium)) { -it / 8 },
                exit = fadeOut(tween(Motion.Fast)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "QRIO",
                            color = Bone,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 3.sp,
                        )
                        Text(
                            text = status.uppercase(),
                            color = Amber,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    if (torchAvailable) {
                        IconAction(
                            icon = Icons.Filled.FlashlightOn,
                            label = "Torch",
                            active = torchOn,
                            onClick = {
                                val next = !torchOn
                                if (controller.setTorch(next)) {
                                    torchOn = next
                                } else {
                                    Toast.makeText(context, "Torch unavailable", Toast.LENGTH_SHORT).show()
                                }
                            },
                        )
                        Spacer(Modifier.width(8.dp))
                    }
                    IconAction(
                        icon = Icons.Filled.FlipCameraAndroid,
                        label = "Flip",
                        onClick = {
                            settings.putUseFrontCamera(!settings.useFrontCamera)
                            torchOn = false
                            controller.setTorch(false)
                            photoIssue = null
                        },
                    )
                }
            }

            AnimatedVisibility(
                visible = photoIssue != null && result == null,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 140.dp),
                enter = fadeIn(tween(Motion.Medium)) + slideInVertically(tween(Motion.Medium)) { it / 4 },
                exit = fadeOut(tween(Motion.Fast)) + slideOutVertically(tween(Motion.Fast)) { it / 6 },
            ) {
                val issue = photoIssue ?: ""
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(QrioShape.Card))
                        .background(InkCard)
                        .border(1.dp, Danger.copy(alpha = 0.35f), RoundedCornerShape(QrioShape.Card))
                        .padding(18.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = Danger,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = issue,
                            color = Bone,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        androidx.compose.material3.IconButton(onClick = { photoIssue = null }) {
                            Icon(Icons.Filled.Close, contentDescription = "Dismiss", tint = Muted, modifier = Modifier.size(18.dp))
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Try a brighter, straight-on photo with the whole code inside the frame.",
                        color = Muted,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                    )
                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = Line, thickness = 1.dp)
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { launchPhotoPicker() },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = Ink),
                        ) { Text(text = "Try another photo", fontSize = 12.sp) }
                        OutlinedButton(
                            onClick = { photoIssue = null; status = "Ready to scan" },
                            modifier = Modifier.weight(1f),
                        ) { Text(text = "Back to scan", fontSize = 12.sp) }
                    }
                }
            }

            AnimatedVisibility(
                visible = controlsVisible && photoIssue == null,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp),
                enter = fadeIn(tween(Motion.Medium)) + slideInVertically(tween(Motion.Medium)) { it / 5 },
                exit = fadeOut(tween(Motion.Fast)),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        IconAction(
                            icon = Icons.Filled.ZoomOut,
                            label = "Zoom out",
                            onClick = {
                                val min = controller.minZoom().takeIf { it > 0f } ?: 1f
                                zoomState.value = (zoomState.value / 1.25f).coerceAtLeast(min)
                            },
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${String.format("%.1f", zoomState.value)}x",
                                color = Bone,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "ZOOM",
                                color = Muted,
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.2.sp,
                            )
                        }
                        IconAction(
                            icon = Icons.Filled.ZoomIn,
                            label = "Zoom in",
                            onClick = {
                                val max = controller.maxZoom().takeIf { it > 1f } ?: 6f
                                zoomState.value = (zoomState.value * 1.25f).coerceAtMost(max)
                            },
                        )
                        Spacer(Modifier.width(4.dp))
                        IconAction(
                            icon = Icons.Filled.PhotoLibrary,
                            label = "Photo",
                            onClick = { launchPhotoPicker() },
                        )
                        if (settings.focusMode) {
                            IconAction(
                                icon = Icons.Filled.CenterFocusWeak,
                                label = "Focus",
                                active = true,
                                onClick = {
                                    Toast.makeText(context, "Tap the frame to focus", Toast.LENGTH_SHORT).show()
                                },
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "QR CODE · BARCODE · OFFLINE",
                        color = Muted.copy(alpha = 0.8f),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.3.sp,
                    )
                }
            }
        }

        result?.let { barcode ->
            ModalBottomSheet(
                onDismissRequest = {
                    result = null
                    controller.unlock()
                    status = "Ready to scan"
                },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = InkRaised,
                dragHandle = null,
            ) {
                val value = barcode.rawValue ?: ""
                val isLink = value.startsWith("http://") || value.startsWith("https://")
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 22.dp, vertical = 24.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp, 4.dp)
                            .background(Amber.copy(alpha = 0.6f), RoundedCornerShape(2.dp))
                            .align(Alignment.CenterHorizontally),
                    )
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = "DECODED",
                        color = Amber,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TinyPill(formatName(barcode.format))
                        TinyPill("On device", color = Gold)
                    }
                    Spacer(Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Ink, RoundedCornerShape(14.dp))
                            .border(1.dp, Line, RoundedCornerShape(14.dp))
                            .padding(16.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        Text(value, color = Bone, fontSize = 16.sp, lineHeight = 24.sp)
                    }
                    Spacer(Modifier.height(18.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = Ink),
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Qrio", value))
                                Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                            },
                        ) { Text(text = "Copy", fontSize = 13.sp) }
                        OutlinedButton(
                            modifier = Modifier.weight(1f),
                            onClick = {
                                val share = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, value)
                                }
                                context.startActivity(Intent.createChooser(share, "Share code"))
                            },
                        ) { Text(text = "Share", fontSize = 13.sp) }
                        if (isLink) {
                            Button(
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(value)))
                                },
                            ) { Text(text = "Open", fontSize = 13.sp) }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}
