package com.example.crashcourse.ui.add

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.crashcourse.viewmodel.FaceIdentityViewModel
import com.example.crashcourse.utils.PhotoStorageUtils
import kotlinx.coroutines.launch

@Composable
fun AddUserScreen(
    onNavigateBack: () -> Unit = {},
    onUserAdded: () -> Unit = {},
    viewModel: FaceIdentityViewModel = viewModel()
) {
    /* ───────── State ───────── */

    var name by remember { mutableStateOf("") }
    var studentId by remember { mutableStateOf("") }
    var embedding by remember { mutableStateOf<FloatArray?>(null) }
    var capturedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    var isSubmitting by remember { mutableStateOf(false) }
    var showFaceCapture by remember { mutableStateOf(false) }
    var captureMode by remember { mutableStateOf(CaptureMode.EMBEDDING) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    /* ───────── UI ───────── */

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Top
            ) {

                /* ───── Header ───── */

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Add New User", style = MaterialTheme.typography.headlineSmall)
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.Close, contentDescription = "Close")
                    }
                }

                Spacer(Modifier.height(24.dp))

                /* ───── Inputs ───── */

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = studentId,
                    onValueChange = { studentId = it },
                    label = { Text("Student ID") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(24.dp))

                /* ───── Face & Photo ───── */

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, MaterialTheme.colorScheme.primary),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        Text("Face & Photo", style = MaterialTheme.typography.titleMedium)

                        Button(
                            onClick = {
                                captureMode = CaptureMode.EMBEDDING
                                showFaceCapture = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                if (embedding == null)
                                    "Scan Face for Embedding"
                                else
                                    "Embedding Captured ✓"
                            )
                        }

                        Button(
                            onClick = {
                                captureMode = CaptureMode.PHOTO
                                showFaceCapture = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                if (capturedBitmap == null)
                                    "Capture Photo"
                                else
                                    "Photo Captured ✓"
                            )
                        }

                        capturedBitmap?.let { bmp ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Photo",
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(Modifier.width(12.dp))
                                Text("Photo ready")
                            }
                        }
                    }
                }

                Spacer(Modifier.height(32.dp))

                /* ───── Register ───── */

                Button(
                    modifier = Modifier.fillMaxWidth(),
                    enabled =
                        !isSubmitting &&
                        name.isNotBlank() &&
                        studentId.isNotBlank() &&
                        embedding != null &&
                        capturedBitmap != null,
                    onClick = {
                        isSubmitting = true

                        scope.launch {

                            val photoUrl = try {
                                PhotoStorageUtils.saveFacePhoto(
                                    context,
                                    capturedBitmap!!,
                                    studentId.trim()
                                )
                            } catch (e: Exception) {
                                null
                            }

                            if (photoUrl == null) {
                                isSubmitting = false
                                snackbarHostState.showSnackbar("Failed to save photo")
                                return@launch
                            }

                            viewModel.registerFace(
    studentId = studentId.trim(),
    name = name.trim(),
    embedding = embedding!!,
    photoUrl = photoUrl,
    onSuccess = {
        isSubmitting = false
        scope.launch {
            snackbarHostState.showSnackbar("User registered successfully")
        }
        name = ""
        studentId = ""
        embedding = null
        capturedBitmap = null
        onUserAdded()
    },
    onDuplicate = { existingName ->
        isSubmitting = false
        scope.launch {
            snackbarHostState.showSnackbar(
                "Duplicate face detected: $existingName"
            )
        }
    },
    onError = { message ->
        isSubmitting = false
        scope.launch {
            snackbarHostState.showSnackbar(message)
        }
    }
)

                        }
                    }
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Register User")
                    }
                }
            }

            /* ───── Face Capture Overlay ───── */

            if (showFaceCapture) {
                FaceCaptureScreen(
                    mode = captureMode,
                    onClose = { showFaceCapture = false },
                    onEmbeddingCaptured = {
                        embedding = it
                        showFaceCapture = false
                    },
                    onPhotoCaptured = {
                        capturedBitmap = it
                        showFaceCapture = false
                    }
                )
            }
        }
    }
}

/* ─────────────────────────────────────────────── */

enum class CaptureMode {
    EMBEDDING,
    PHOTO
}
