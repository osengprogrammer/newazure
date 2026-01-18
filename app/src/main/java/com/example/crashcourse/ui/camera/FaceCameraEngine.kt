package com.example.crashcourse.ui.camera

import android.content.Context
import android.graphics.Rect
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.runtime.*
import androidx.compose.ui.unit.IntSize
import androidx.lifecycle.LifecycleOwner
import com.example.crashcourse.ml.FaceAnalyzer
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

@Stable
class FaceCameraEngine internal constructor(
    val previewView: PreviewView,
    val faceBounds: State<List<Rect>>,
    val lastEmbedding: State<FloatArray?>,
    val imageSize: State<IntSize>,
    val imageRotation: State<Int>,
    private val imageCapture: ImageCapture,
    private val executor: ExecutorService,
    private val analyzer: FaceAnalyzer
) {

    fun takePhoto(callback: ImageCapture.OnImageCapturedCallback) {
        imageCapture.takePicture(executor, callback)
    }

    fun release() {
        executor.shutdown()
        analyzer.close()
    }
}

@Composable
fun rememberFaceCameraEngine(
    context: Context,
    lifecycleOwner: LifecycleOwner,
    useFrontCamera: Boolean,
    enabled: Boolean
): FaceCameraEngine {

    val faceBounds = remember { mutableStateOf<List<Rect>>(emptyList()) }
    val lastEmbedding = remember { mutableStateOf<FloatArray?>(null) }
    val imageSize = remember { mutableStateOf(IntSize.Zero) }
    val imageRotation = remember { mutableStateOf(0) }

    val executor = remember { Executors.newSingleThreadExecutor() }
    val imageCapture = remember { ImageCapture.Builder().build() }
    val previewView = remember { PreviewView(context) }

    val analyzer = remember {
        FaceAnalyzer { rect, embedding ->
            faceBounds.value = listOf(rect)
            lastEmbedding.value = embedding
            imageSize.value = IntSize(480, 640) // TODO real value
            imageRotation.value = 270           // TODO real value
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            executor.shutdown()
            analyzer.close()
        }
    }

    LaunchedEffect(enabled, useFrontCamera) {
        if (!enabled) return@LaunchedEffect

        val provider = ProcessCameraProvider.getInstance(context).get()
        val selector =
            if (useFrontCamera) CameraSelector.DEFAULT_FRONT_CAMERA
            else CameraSelector.DEFAULT_BACK_CAMERA

        val preview = Preview.Builder().build().also {
            it.setSurfaceProvider(previewView.surfaceProvider)
        }

        val analysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build().also {
                it.setAnalyzer(executor, analyzer)
            }

        provider.unbindAll()
        provider.bindToLifecycle(
            lifecycleOwner,
            selector,
            preview,
            analysis,
            imageCapture
        )
    }

    return remember {
        FaceCameraEngine(
            previewView = previewView,
            faceBounds = faceBounds,
            lastEmbedding = lastEmbedding,
            imageSize = imageSize,
            imageRotation = imageRotation,
            imageCapture = imageCapture,
            executor = executor,
            analyzer = analyzer
        )
    }
}
