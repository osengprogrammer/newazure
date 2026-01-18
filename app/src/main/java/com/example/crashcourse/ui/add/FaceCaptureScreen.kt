package com.example.crashcourse.ui.add

import android.Manifest
import android.graphics.Bitmap
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.crashcourse.ui.FaceOverlay
import com.example.crashcourse.ui.PermissionsHandler
import com.example.crashcourse.ui.add.components.*
import com.example.crashcourse.ui.camera.rememberFaceCameraEngine
import com.example.crashcourse.ui.components.FaceCaptureControls
import com.example.crashcourse.ui.components.overlay.FullscreenDimOverlay
import com.example.crashcourse.ui.components.overlay.OverlayStatusBanner
import com.example.crashcourse.utils.toBitmap
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun FaceCaptureScreen(
    mode: CaptureMode,
    onClose: () -> Unit,
    onEmbeddingCaptured: (FloatArray) -> Unit = {},
    onPhotoCaptured: (Bitmap) -> Unit = {}
) {

    /* ───────────────────────── Context & Permission ───────────────────────── */

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraPermission = rememberPermissionState(Manifest.permission.CAMERA)
    val hasPermission =
        cameraPermission.status is com.google.accompanist.permissions.PermissionStatus.Granted

    var useFrontCamera by remember { mutableStateOf(true) }
    val coroutineScope = rememberCoroutineScope()

    /* ───────────────────────── Camera Engine (SHARED) ───────────────────────── */

    val cameraEngine = rememberFaceCameraEngine(
        context = context,
        lifecycleOwner = lifecycleOwner,
        useFrontCamera = useFrontCamera,
        enabled = hasPermission
    )

    /* ───────────────────────── UI State ───────────────────────── */

    var isProcessing by remember { mutableStateOf(false) }
    var showFeedback by remember { mutableStateOf(false) }
    var captureSuccess by remember { mutableStateOf(false) }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val flashAlpha = remember { Animatable(0f) }
    val checkmarkScale = remember { Animatable(0.5f) }

    /* ───────────────────────── Derived State ───────────────────────── */

    val faceBounds = cameraEngine.faceBounds.value
    val lastEmbedding = cameraEngine.lastEmbedding.value

    val bannerText = when {
        faceBounds.isEmpty() ->
            "🔍 Searching for face..."

        mode == CaptureMode.EMBEDDING ->
            "✅ Face detected! Tap to capture embedding"

        else ->
            "✅ Face detected! Tap to take photo"
    }

    /* ───────────────────────── Feedback Animation ───────────────────────── */

    LaunchedEffect(showFeedback) {
        if (!showFeedback) return@LaunchedEffect

        flashAlpha.animateTo(1f, tween(100))
        delay(50)
        flashAlpha.animateTo(0f, tween(300))

        checkmarkScale.animateTo(
            targetValue = 1.2f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy)
        )
        checkmarkScale.animateTo(1f, tween(300))

        delay(1000)
        showFeedback = false
        capturedBitmap = null
    }

    /* ───────────────────────── Actions ───────────────────────── */

    fun handleCapture() {
        if (isProcessing) return

        coroutineScope.launch {
            isProcessing = true
            showFeedback = true
            captureSuccess = false

            when (mode) {
                CaptureMode.EMBEDDING -> {
                    lastEmbedding?.let {
                        delay(800)
                        onEmbeddingCaptured(it)
                        captureSuccess = true
                        delay(1200)
                        isProcessing = false
                        onClose()
                    } ?: run {
                        isProcessing = false
                        showFeedback = false
                    }
                }

                CaptureMode.PHOTO -> {
                    cameraEngine.takePhoto(
                        object : ImageCapture.OnImageCapturedCallback() {

                            override fun onCaptureSuccess(image: ImageProxy) {
                                coroutineScope.launch {
                                    try {
                                        val bmp = image.toBitmap()
                                        capturedBitmap = bmp
                                        captureSuccess = true
                                        delay(1200)
                                        onPhotoCaptured(bmp)
                                        isProcessing = false
                                        onClose()
                                    } finally {
                                        image.close()
                                    }
                                }
                            }

                            override fun onError(exception: ImageCaptureException) {
                                isProcessing = false
                                showFeedback = false
                                onClose()
                            }
                        }
                    )
                }
            }
        }
    }

    /* ───────────────────────── UI Composition ───────────────────────── */

    Box(modifier = Modifier.fillMaxSize()) {

        PermissionsHandler(cameraPermission) {
            AndroidView(
                factory = { cameraEngine.previewView },
                modifier = Modifier.fillMaxSize()
            )
        }

        FaceOverlay(
            faceBounds = faceBounds,
            imageSize = cameraEngine.imageSize.value,
            imageRotation = cameraEngine.imageRotation.value,
            isFrontCamera = useFrontCamera,
            modifier = Modifier.fillMaxSize()
        )

        // Flash overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White.copy(alpha = flashAlpha.value))
        )

        OverlayStatusBanner(
            text = bannerText,
            color = if (faceBounds.isEmpty()) Color.Yellow else Color.Green,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp)
        )

        FullscreenDimOverlay(visible = showFeedback) {
            Box(contentAlignment = Alignment.Center) {
                CaptureFeedbackContent(
                    mode = mode,
                    isProcessing = isProcessing,
                    success = captureSuccess,
                    bitmap = capturedBitmap,
                    checkmarkScale = checkmarkScale.value
                )
            }
        }

        FaceCaptureControls(
            isProcessing = isProcessing,
            useFrontCamera = useFrontCamera,
            onClose = onClose,
            onSwitchCamera = { useFrontCamera = !useFrontCamera },
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
        )

        FaceCaptureActionButtons(
            mode = mode,
            isProcessing = isProcessing,
            canCapture = when (mode) {
                CaptureMode.EMBEDDING -> lastEmbedding != null
                CaptureMode.PHOTO -> true
            },
            onCancel = onClose,
            onCapture = ::handleCapture,
            modifier = Modifier
                .align(Alignment.BottomCenter)
        )

        FaceAlignmentGuide(
            visible = !showFeedback && faceBounds.isEmpty()
        )
    }
}
