package com.blastlabs.qrio.camera

import android.content.Context
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.util.Size
import android.view.Surface
import androidx.camera.core.Camera
import androidx.camera.core.CameraInfo
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

@ExperimentalGetImage
class CameraController(
    private val context: Context,
    private val lifecycleOwner: LifecycleOwner,
    private val onBarcode: (Barcode) -> Unit,
    private val onError: (String) -> Unit,
) {
    private var provider: ProcessCameraProvider? = null
    private var camera: Camera? = null
    private var analysis: ImageAnalysis? = null
    private var attachedView: PreviewView? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val analyzerExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    private val locked = AtomicBoolean(false)
    private var lastValue: String? = null
    private var lastTime = 0L

    private var front = false
    private var focusMode = false
    private var highQuality = true
    private var started = false
    private var attaching = false

    val scanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(
                Barcode.FORMAT_QR_CODE,
                Barcode.FORMAT_AZTEC,
                Barcode.FORMAT_DATA_MATRIX,
                Barcode.FORMAT_PDF417,
                Barcode.FORMAT_CODE_128,
                Barcode.FORMAT_CODE_39,
                Barcode.FORMAT_CODE_93,
                Barcode.FORMAT_CODABAR,
                Barcode.FORMAT_EAN_8,
                Barcode.FORMAT_EAN_13,
                Barcode.FORMAT_ITF,
                Barcode.FORMAT_UPC_A,
                Barcode.FORMAT_UPC_E,
            )
            .build()
    )

    fun attach(view: PreviewView, useFront: Boolean, focusEnabled: Boolean, quality: Boolean) {
        if (started && attachedView == view) {
            updateConfiguration(useFront, focusEnabled, quality)
            return
        }
        if (attaching) return
        attaching = true
        attachedView = view
        view.scaleType = PreviewView.ScaleType.FILL_CENTER

        val future = ProcessCameraProvider.getInstance(context)
        future.addListener({
            attaching = false
            try {
                provider = future.get()
                started = true
                updateConfiguration(useFront, focusEnabled, quality)
                bind()
            } catch (e: Exception) {
                onError("camera unavailable · ${e.message ?: "unknown error"}")
            }
        }, ContextCompat.getMainExecutor(context))
    }

    fun updateConfiguration(useFront: Boolean, focusEnabled: Boolean, quality: Boolean) {
        val lensChanged = useFront != front
        val qualityChanged = quality != highQuality
        front = useFront
        focusMode = focusEnabled
        highQuality = quality
        if (started && (lensChanged || qualityChanged)) bind()
    }

    private fun bind() {
        val p = provider ?: return
        val view = attachedView ?: return
        val rotation = view.display?.rotation ?: Surface.ROTATION_0

        var selector = selectorFor(front)
        if (!p.hasCamera(selector)) selector = selectorFor(!front)

        val preview = Preview.Builder()
            .setTargetRotation(rotation)
            .build()
            .also { it.setSurfaceProvider(view.surfaceProvider) }

        val analysisBuilder = ImageAnalysis.Builder()
            .setTargetRotation(rotation)
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
        analysisBuilder.setTargetResolution(
            if (highQuality) Size(1920, 1080) else Size(1280, 720)
        )
        analysis = analysisBuilder.build()
        analysis?.setAnalyzer(analyzerExecutor) { proxy -> analyze(proxy) }

        try {
            p.unbindAll()
            camera = p.bindToLifecycle(lifecycleOwner, selector, preview, analysis)
            camera?.cameraControl?.setZoomRatio(1f)
            unlock()
        } catch (e: Exception) {
            onError("could not open camera · ${e.message ?: "unknown error"}")
        }
    }

    private fun selectorFor(useFront: Boolean): CameraSelector =
        CameraSelector.Builder()
            .requireLensFacing(
                if (useFront) CameraSelector.LENS_FACING_FRONT else CameraSelector.LENS_FACING_BACK
            )
            .build()

    private fun analyze(proxy: ImageProxy) {
        val mediaImage = proxy.image
        if (mediaImage == null) {
            proxy.close()
            return
        }
        val image = InputImage.fromMediaImage(mediaImage, proxy.imageInfo.rotationDegrees)
        scanner.process(image)
            .addOnSuccessListener { barcodes ->
                val hit = barcodes.firstOrNull { !it.rawValue.isNullOrBlank() }
                if (hit != null && !locked.get()) {
                    val now = System.currentTimeMillis()
                    if (hit.rawValue != lastValue || now - lastTime > 1_500L) {
                        locked.set(true)
                        lastValue = hit.rawValue
                        lastTime = now
                        val result = hit
                        mainHandler.post { onBarcode(result) }
                    }
                }
            }
            .addOnFailureListener { }
            .addOnCompleteListener { proxy.close() }
    }

    fun unlock() {
        locked.set(false)
    }

    fun scanBitmap(bitmap: Bitmap, callback: (List<Barcode>) -> Unit) {
        val image = InputImage.fromBitmap(bitmap, 0)
        scanner.process(image)
            .addOnSuccessListener(callback)
            .addOnFailureListener { callback(emptyList()) }
    }

    fun hasTorch(): Boolean = try {
        camera?.cameraInfo?.torchState?.value != null
    } catch (_: Exception) {
        false
    }

    fun setTorch(enabled: Boolean): Boolean {
        return try {
            if (hasTorch()) {
                camera?.cameraControl?.enableTorch(enabled)
                true
            } else false
        } catch (_: Exception) {
            false
        }
    }

    fun zoomRatio(): Float = camera?.cameraInfo?.zoomState?.value?.zoomRatio ?: 1f

    fun minZoom(): Float = camera?.cameraInfo?.zoomState?.value?.minZoomRatio ?: 1f

    fun maxZoom(): Float = camera?.cameraInfo?.zoomState?.value?.maxZoomRatio ?: 1f

    fun setZoom(ratio: Float) {
        try {
            val state = camera?.cameraInfo?.zoomState?.value ?: return
            camera?.cameraControl?.setZoomRatio(ratio.coerceIn(state.minZoomRatio, state.maxZoomRatio))
        } catch (_: Exception) {
        }
    }

    fun zoomBy(factor: Float) {
        setZoom(zoomRatio() * factor)
    }

    fun isFocusModeEnabled(): Boolean = focusMode

    fun focusAt(x: Float, y: Float): Boolean {
        if (!focusMode) return false
        val view = attachedView ?: return false
        val point = view.meteringPointFactory.createPoint(x, y)
        val action = FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE)
            .setAutoCancelDuration(3, TimeUnit.SECONDS)
            .build()
        return try {
            camera?.cameraControl?.startFocusAndMetering(action) != null
        } catch (_: Exception) {
            false
        }
    }

    fun close() {
        provider?.unbindAll()
        analysis?.setAnalyzer(analyzerExecutor) { }
        scanner.close()
        analyzerExecutor.shutdown()
        started = false
    }
}
