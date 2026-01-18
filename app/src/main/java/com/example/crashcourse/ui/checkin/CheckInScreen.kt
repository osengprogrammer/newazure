package com.example.crashcourse.ui.checkin

import android.Manifest
import android.graphics.Rect
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.crashcourse.db.AppDatabase
import com.example.crashcourse.db.FaceCache
import com.example.crashcourse.domain.*
import com.example.crashcourse.scanner.FaceScannerScreen
import com.example.crashcourse.ui.PermissionsHandler
import com.example.crashcourse.ui.components.overlay.*
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.launch
import java.time.LocalDateTime

/* ─────────────────────────────────────────────── */
/* Configuration                                  */
/* ─────────────────────────────────────────────── */

private const val STABLE_FACE_MS = 700L
private const val FACE_LOST_RESET_MS = 1_500L
private const val CHECKIN_COOLDOWN_MS = 60_000L

/* ─────────────────────────────────────────────── */
/* Screen                                         */
/* ─────────────────────────────────────────────── */

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CheckInScreen(
    useBackCameraDefault: Boolean = false
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    /* ───────── Permission ───────── */

    val cameraPermissionState =
        rememberPermissionState(Manifest.permission.CAMERA)

    /* ───────── Domain controllers ───────── */

    val recognition = remember { FaceRecognitionUseCase() }
    val policy = remember { CheckInPolicyController(CHECKIN_COOLDOWN_MS) }
    val faceSession = remember {
        FaceSessionController(
            stableMs = STABLE_FACE_MS,
            faceLostResetMs = FACE_LOST_RESET_MS
        )
    }

    /* ───────── DB writer ───────── */

    val recorder = remember {
        val db = AppDatabase.getInstance(context)
        CheckInRecorderUseCase(db.checkInRecordDao())
    }

    /* ───────── Camera state ───────── */

    var useBackCamera by remember { mutableStateOf(useBackCameraDefault) }

    /* ───────── Face gallery ───────── */

    var gallery by remember { mutableStateOf<List<RegisteredFace>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }

    /* ───────── Overlay state ───────── */

    var overlayState by remember {
        mutableStateOf<ScannerOverlayState>(ScannerOverlayState.Loading)
    }

    /* ───────── Load registered faces ───────── */

    LaunchedEffect(Unit) {
        try {
            gallery = FaceCache
                .loadWithStudentIds(context)
                .map { (studentId, name, embedding) ->
                    RegisteredFace(
                        studentId = studentId,
                        name = name,
                        embedding = embedding
                    )
                }
        } catch (e: Exception) {
            e.printStackTrace()
            overlayState = ScannerOverlayState.None
        } finally {
            loading = false
        }
    }

    /* ───────── UI ───────── */

    Box(modifier = Modifier.fillMaxSize()) {

        /* ───── Permission gate ───── */
        if (cameraPermissionState.status !is PermissionStatus.Granted) {

            overlayState = ScannerOverlayState.NeedPermission

            PermissionsHandler(
                permissionState = cameraPermissionState
            ) {
                // Camera will render only after permission is granted
            }

        } else {

            /* ───── Camera + Face pipeline ───── */
            FaceScannerScreen(
                useBackCamera = useBackCamera
            ) { rect: Rect?, embedding: FloatArray? ->

                val now = System.currentTimeMillis()

                if (loading) {
                    overlayState = ScannerOverlayState.Loading
                    return@FaceScannerScreen
                }

                /* ─── No face ─── */
                if (rect == null || embedding == null) {
                    faceSession.onNoFace(now)
                    overlayState = ScannerOverlayState.NoFace
                    return@FaceScannerScreen
                }

                /* ─── Stability ─── */
                when (faceSession.onFace(now)) {
                    FaceSessionState.Unstable -> {
                        overlayState = ScannerOverlayState.HoldStill
                        return@FaceScannerScreen
                    }
                    FaceSessionState.NoFace -> {
                        overlayState = ScannerOverlayState.NoFace
                        return@FaceScannerScreen
                    }
                    FaceSessionState.Stable -> Unit
                }

                /* ─── Recognition ─── */
                val face = recognition.recognize(embedding, gallery)
                    ?: run {
                        overlayState = ScannerOverlayState.NoFace
                        return@FaceScannerScreen
                    }

                /* ─── Policy + DB ─── */
                when (policy.evaluate(face.studentId, now)) {

                    is CheckInDecision.Allowed -> {
                        scope.launch {
                            recorder.record(
                                faceId = face.studentId,
                                name = face.name,
                                timestamp = LocalDateTime.now()
                            )
                        }
                        overlayState =
                            ScannerOverlayState.CheckedIn(face.name)
                    }

                    is CheckInDecision.Blocked -> {
                        overlayState =
                            ScannerOverlayState.AlreadyCheckedIn(face.name)
                    }
                }
            }
        }

        /* ───── Camera switch ───── */
        IconButton(
            onClick = {
                useBackCamera = !useBackCamera
                faceSession.reset()
                overlayState = ScannerOverlayState.NoFace
            },
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .background(Color.Black.copy(alpha = 0.6f), CircleShape)
        ) {
            Icon(
                imageVector = Icons.Default.CameraAlt,
                contentDescription = "Switch camera",
                tint = Color.White
            )
        }

        /* ───── Overlay ───── */
        ScannerOverlay(state = overlayState)
    }
}
