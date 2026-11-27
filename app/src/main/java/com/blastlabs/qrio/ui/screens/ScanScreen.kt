package com.blastlabs.qrio.ui.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.blastlabs.qrio.ui.components.AuroraBackdrop
import com.blastlabs.qrio.ui.components.GlassButton
import com.blastlabs.qrio.ui.components.GlassCard
import com.blastlabs.qrio.ui.components.GlassIconButton
import com.blastlabs.qrio.ui.components.GlassOutlineButton
import com.blastlabs.qrio.ui.components.GlassPill
import com.blastlabs.qrio.ui.theme.Ember
import com.blastlabs.qrio.ui.theme.Motion
import com.blastlabs.qrio.ui.theme.Paper
import com.blastlabs.qrio.ui.theme.Rose
import com.blastlabs.qrio.ui.theme.Subtle
import com.blastlabs.qrio.ui.theme.Violet
import com.blastlabs.qrio.ui.theme.VioletLight
import com.blastlabs.qrio.ui.theme.Void
import com.google.mlkit.vision.barcode.common.Barcode
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/** Shared by the scanner and the decoded-code page. */
fun formatName(format: Int): String = when (format) {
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

@Composable
fun ScanScreen(
    settings: SettingsStore,
    history: HistoryStore,
    onResult: (Barcode) -> Unit,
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

    var torchOn by remember { mutableStateOf(false) }
    var torchAvailable by remember { mutableStateOf(false) }
    var showTorchPanel by remember { mutableStateOf(false) }
    var torchLevel by remember { mutableIntStateOf(80) }
    var issue by remember { mutableStateOf<String?>(null) }
    var focusSpot by remember { mutableStateOf<Offset?>(null) }
    var focusJob by remember { mutableStateOf<Job?>(null) }
    val zoomState = remember { mutableFloatStateOf(1f) }

    val controller = remember {
        CameraController(
            context = context,
            lifecycleOwner = lifecycleOwner,
            onBarcode = { barcode ->
                val value = barcode.rawValue
                if (!value.isNullOrBlank()) {
                    if (settings.saveScans) history.add(value, formatName(barcode.format))
                    ScanFeedback.play(context, settings.scanSound, settings.haptics)
                    issue = null
                    onResult(barcode)
                }
            },
            onError = { message -> issue = message.replaceFirstChar { it.uppercaseChar() } },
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

    // The camera follows an animated target so zoom never jumps.
    LaunchedEffect(zoomState.value) {
        animate(
            initialValue = controller.zoomRatio(),
            targetValue = zoomState.value,
            animationSpec = tween(240, easing = FastOutSlowInEasing),
        ) { value, _ -> controller.setZoom(value) }
    }

    LaunchedEffect(Unit) {
        while (isActive) {
            delay(600)
            torchAvailable = controller.hasTorch()
        }
    }

    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            issue = null
            scope.launch {
                val bitmap = loadBitmap(context, uri)
                if (bitmap == null) {
                    issue = "That photo could not be opened. Try a different image."
                    return@launch
                }
                controller.scanBitmap(bitmap) { barcodes ->
                    val hit = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }
                    if (hit != null) {
                        val value = hit.rawValue ?: ""
                        if (settings.saveScans) history.add(value, formatName(hit.format))
                        ScanFeedback.play(context, settings.scanSound, settings.haptics)
                        issue = null
                        onResult(hit)
                    } else {
                        issue = "No code found in that photo. Try a brighter, straight-on shot."
                    }
                }
            }
        }
    }

    fun launchPhotoPicker() {
        issue = null
        pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    fun changeZoom(factor: Float) {
        val min = controller.minZoom().takeIf { it > 0f } ?: 1f
        val max = controller.maxZoom().takeIf { it > min } ?: 6f
        zoomState.value = (zoomState.value * factor).coerceIn(min, max)
    }

    fun adjustTorch(change: Int) {
        val next = (torchLevel + change).coerceIn(20, 100)
        torchLevel = next
        if (!torchOn) {
            if (controller.setTorch(true)) torchOn = true
        }
    }

    Box(modifier = modifier.fillMaxSize().background(Void)) {
        if (!permissionGranted) {
            AuroraBackdrop(Modifier.fillMaxSize())
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                GlassCard {
                    GlassPill("Camera access")
                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = "Let Qrio look",
                        color = Paper,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Codes are read on this device. Nothing is uploaded, and there are no ads.",
                        color = Subtle,
                        fontSize = 15.sp,
                        lineHeight = 23.sp,
                    )
                    Spacer(Modifier.height(26.dp))
                    GlassButton(
                        label = "Allow camera",
                        onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        } else {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, _, zoomChange, _ ->
                            if (zoomChange != 1f) changeZoom(zoomChange)
                        }
                    }
                    .pointerInput(settings.focusMode) {
                        detectTapGestures { offset ->
                            if (settings.focusMode && controller.focusAt(offset.x, offset.y)) {
                                focusSpot = offset
                                focusJob?.cancel()
                                changeZoom(1.7f)
                                focusJob = scope.launch {
                                    delay(2_200)
                                    focusSpot = null
                                    zoomState.value = 1f
                                }
                            }
                        }
                    },
                factory = { ctx ->
                    PreviewView(ctx).apply {
                        implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                    }
                },
                update = { view ->
                    controller.attach(view, settings.useFrontCamera, settings.focusMode, settings.highQuality)
                },
            )

            // Softens the preview when the dimmer is pulled down.
            if (showTorchPanel && torchLevel < 100) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = (100 - torchLevel) / 100f * 0.34f)),
                )
            }

            val sweep by rememberInfiniteTransition(label = "scan-sweep").animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2_900, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart,
                ),
                label = "sweep",
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                val frameWidth = size.width * 0.82f
                val frameHeight = minOf(frameWidth * 1.12f, size.height * 0.48f)
                val frameSize = Size(frameWidth, frameHeight)
                val frameLeft = (size.width - frameWidth) / 2
                val frameTop = (size.height - frameHeight) / 2 - 18f
                val frameRight = frameLeft + frameWidth
                val frameBottom = frameTop + frameHeight

                drawRect(Color.Black.copy(alpha = if (settings.blurBackground) 0.34f else 0.12f))
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.58f)),
                        center = Offset(size.width / 2, size.height / 2),
                        radius = size.maxDimension * 0.76f,
                    ),
                )

                if (settings.blurBackground) {
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(Violet.copy(0.22f), Ember.copy(0.16f))),
                        topLeft = Offset(frameLeft - 20f, frameTop - 20f),
                        size = Size(frameWidth + 40f, frameHeight + 40f),
                        cornerRadius = CornerRadius(42f),
                        style = Stroke(width = 24f),
                    )
                }

                drawRoundRect(
                    topLeft = Offset(frameLeft, frameTop),
                    size = frameSize,
                    cornerRadius = CornerRadius(34f),
                    brush = Brush.linearGradient(listOf(VioletLight.copy(0.55f), Ember.copy(0.48f))),
                    style = Stroke(width = 1.6f),
                )

                val corner = 34f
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
                    drawPath(path, color = Violet.copy(alpha = 0.22f), style = Stroke(width = 14f, cap = StrokeCap.Round))
                    drawPath(path, color = Paper.copy(alpha = 0.88f), style = Stroke(width = 2.6f, cap = StrokeCap.Round))
                }

                val lineY = frameTop + 18f + sweep * (frameHeight - 36f)
                drawLine(
                    color = Violet.copy(alpha = 0.12f),
                    start = Offset(frameLeft + 24f, lineY),
                    end = Offset(frameRight - 24f, lineY),
                    strokeWidth = 16f,
                )
                drawLine(
                    color = Ember.copy(alpha = 0.85f),
                    start = Offset(frameLeft + 24f, lineY),
                    end = Offset(frameRight - 24f, lineY),
                    strokeWidth = 2f,
                )

                focusSpot?.let { spot ->
                    drawRect(Color.Black.copy(alpha = 0.76f))
                    drawCircle(
                        color = Color.Transparent,
                        radius = 112f,
                        center = spot,
                        blendMode = BlendMode.Clear,
                    )
                    drawCircle(
                        brush = Brush.linearGradient(listOf(VioletLight, Ember)),
                        radius = 112f,
                        center = spot,
                        style = Stroke(2.dp.toPx()),
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.34f),
                        radius = 126f,
                        center = spot,
                        style = Stroke(1.dp.toPx()),
                    )
                }
            }

            // Frosted panels outside the frame: a real blur modifier where the platform
            // supports it, and a soft glass tint everywhere else.
            if (settings.blurBackground && focusSpot == null) {
                val glass = Modifier
                    .background(Color.White.copy(alpha = 0.035f))
                    .blur(18.dp)
                Box(Modifier.fillMaxSize()) {
                    Box(glass.fillMaxWidth().height(120.dp).align(Alignment.TopCenter))
                    Box(glass.fillMaxWidth().height(150.dp).align(Alignment.BottomCenter))
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "qrio",
                        color = Paper,
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-1).sp,
                    )
                    Text(
                        text = "HAMSTER",
                        color = VioletLight,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    GlassIconButton(
                        icon = Icons.Filled.PhotoLibrary,
                        label = "Photo",
                        onClick = { launchPhotoPicker() },
                    )
                    if (torchAvailable) {
                        GlassIconButton(
                            icon = Icons.Filled.FlashlightOn,
                            label = "Torch",
                            active = torchOn,
                            onClick = {
                                val next = !torchOn
                                if (controller.setTorch(next)) torchOn = next
                            },
                            onLongClick = {
                                showTorchPanel = true
                                if (!torchOn && controller.setTorch(true)) torchOn = true
                            },
                        )
                    }
                    GlassIconButton(
                        icon = Icons.Filled.FlipCameraAndroid,
                        label = "Flip",
                        onClick = {
                            settings.putUseFrontCamera(!settings.useFrontCamera)
                            torchOn = false
                            controller.setTorch(false)
                            issue = null
                        },
                    )
                }
            }

            issue?.let { message ->
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(horizontal = 18.dp)
                        .padding(bottom = 108.dp),
                ) {
                    GlassCard(accent = Rose) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Info, contentDescription = null, tint = Rose, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(message, color = Paper, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                            Box(
                                Modifier
                                    .size(30.dp)
                                    .clickable { issue = null },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Dismiss", tint = Subtle, modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GlassButton("Try again", { launchPhotoPicker() }, modifier = Modifier.weight(1f))
                            GlassOutlineButton("Dismiss", { issue = null }, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            if (issue == null) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        GlassIconButton(
                            icon = Icons.Filled.ZoomOut,
                            label = "Out",
                            size = 48.dp,
                            onClick = { changeZoom(1f / 1.3f) },
                        )
                        Spacer(Modifier.width(18.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${String.format("%.1f", zoomState.value)}x",
                                color = Paper,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text("ZOOM", color = Subtle, fontSize = 9.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.8.sp)
                        }
                        Spacer(Modifier.width(18.dp))
                        GlassIconButton(
                            icon = Icons.Filled.ZoomIn,
                            label = "In",
                            size = 48.dp,
                            onClick = { changeZoom(1.3f) },
                        )
                    }
                }
            }

            if (showTorchPanel) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.58f))
                        .clickable { showTorchPanel = false },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(Modifier.clickable { }) {
                        GlassCard(modifier = Modifier.fillMaxWidth(0.88f), accent = Ember) {
                            GlassPill("Torch dimmer", color = Ember)
                            Spacer(Modifier.height(16.dp))
                            Text("Brightness", color = Paper, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Softens the preview while the torch stays steady.",
                                color = Subtle,
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                            )
                            Spacer(Modifier.height(22.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                GlassIconButton(
                                    icon = Icons.Filled.Remove,
                                    label = "Dim",
                                    size = 52.dp,
                                    onClick = { adjustTorch(-20) },
                                )
                                Column(Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        repeat(5) { index ->
                                            val lit = torchLevel >= (index + 1) * 20
                                            Box(
                                                Modifier
                                                    .weight(1f)
                                                    .height(10.dp)
                                                    .background(
                                                        if (lit) Brush.linearGradient(listOf(Violet, Ember))
                                                        else Brush.linearGradient(listOf(Color.White.copy(0.12f), Color.White.copy(0.06f))),
                                                        RoundedCornerShape(50),
                                                    ),
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = "$torchLevel%",
                                        color = Paper,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.align(Alignment.End),
                                    )
                                }
                                GlassIconButton(
                                    icon = Icons.Filled.Add,
                                    label = "Bright",
                                    size = 52.dp,
                                    onClick = { adjustTorch(20) },
                                )
                            }
                            Spacer(Modifier.height(24.dp))
                            GlassButton(
                                label = "Done",
                                onClick = { showTorchPanel = false },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }
}
