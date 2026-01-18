package com.example.crashcourse.scanner

import android.Manifest
import android.graphics.Rect
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import com.example.crashcourse.ui.FaceOverlay
import com.example.crashcourse.ui.PermissionsHandler
import com.example.crashcourse.ui.camera.rememberFaceCameraEngine
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun FaceScannerScreen(
    useBackCamera: Boolean = false,
    onFaceDetected: (Rect?, FloatArray?) -> Unit
) {
    /* ───────────────────────── Context & Permission ───────────────────────── */

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraPermission = rememberPermissionState(Manifest.permission.CAMERA)
    val hasPermission =
        cameraPermission.status is com.google.accompanist.permissions.PermissionStatus.Granted

    /* ───────────────────────── Camera Engine (SHARED) ───────────────────────── */

    val cameraEngine = rememberFaceCameraEngine(
        context = context,
        lifecycleOwner = lifecycleOwner,
        useFrontCamera = !useBackCamera,
        enabled = hasPermission
    )

    /* ───────────────────────── Observed Camera State ───────────────────────── */

    val faceBounds = cameraEngine.faceBounds.value
    val lastEmbedding = cameraEngine.lastEmbedding.value

    /* ───────────────────────── Emit Detection Events ───────────────────────── */

    LaunchedEffect(faceBounds, lastEmbedding) {
        if (faceBounds.isNotEmpty() && lastEmbedding != null) {
            // ✅ Face detected
            onFaceDetected(faceBounds.first(), lastEmbedding)
        } else {
            // ✅ No face in frame
            onFaceDetected(null, null)
        }
    }

    /* ───────────────────────── UI ───────────────────────── */

    PermissionsHandler(permissionState = cameraPermission) {
        Box(modifier = Modifier.fillMaxSize()) {

            AndroidView(
                factory = { cameraEngine.previewView },
                modifier = Modifier.fillMaxSize()
            )

            FaceOverlay(
                faceBounds = faceBounds,
                imageSize = cameraEngine.imageSize.value,
                imageRotation = cameraEngine.imageRotation.value,
                isFrontCamera = !useBackCamera,
                paddingFactor = 0.1f,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
