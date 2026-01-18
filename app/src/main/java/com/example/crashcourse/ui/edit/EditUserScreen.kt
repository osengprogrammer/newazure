package com.example.crashcourse.ui.edit

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.crashcourse.ui.add.CaptureMode
import com.example.crashcourse.ui.add.FaceCaptureScreen
import com.example.crashcourse.utils.PhotoStorageUtils
import com.example.crashcourse.utils.showToast
import com.example.crashcourse.viewmodel.FaceIdentityViewModel
import com.example.crashcourse.viewmodel.FaceViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditUserScreen(
    studentId: String,
    useBackCamera: Boolean = false,
    onNavigateBack: () -> Unit,
    onUserUpdated: () -> Unit,
    faceIdentityViewModel: FaceIdentityViewModel = viewModel(),
    faceViewModel: FaceViewModel = viewModel()
) {
    val context = LocalContext.current

    /* ───────── Load user (READ-ONLY VM) ───────── */

    val allFaces by faceViewModel.faceList.collectAsStateWithLifecycle()
    val user = allFaces.firstOrNull { it.studentId == studentId }

    if (user == null) {
        ErrorStateScreen(
            title = "User Not Found",
            message = "User with ID $studentId does not exist.",
            onNavigateBack = onNavigateBack
        )
        return
    }

    /* ───────── UI State ───────── */

    var name by remember { mutableStateOf(user.name) }
    var embedding by remember { mutableStateOf<FloatArray?>(null) }
    var newPhoto by remember { mutableStateOf<Bitmap?>(null) }
    var currentPhoto by remember { mutableStateOf<Bitmap?>(null) }

    var isSaving by remember { mutableStateOf(false) }
    var showFaceCapture by remember { mutableStateOf(false) }
    var captureMode by remember { mutableStateOf(CaptureMode.EMBEDDING) }

    // 🔴 delete state
    var showDeleteConfirm by remember { mutableStateOf(false) }

    /* ───────── Load existing photo once ───────── */

    LaunchedEffect(user.photoUrl) {
        user.photoUrl?.let { path ->
            currentPhoto = withContext(Dispatchers.IO) {
                PhotoStorageUtils.loadFacePhoto(path)
            }
        }
    }

    /* ───────── Save logic ───────── */

    fun saveUser() {
        isSaving = true

        val finalEmbedding = embedding ?: user.embedding
        val finalBitmap = newPhoto

        faceIdentityViewModel.updateFaceWithPhoto(
            face = user.copy(name = name.trim()),
            newBitmap = finalBitmap,
            newEmbedding = finalEmbedding,
            onSuccess = {
                isSaving = false
                context.showToast("User updated successfully")
                onUserUpdated()
                onNavigateBack()
            },
            onError = { msg ->
                isSaving = false
                context.showToast(msg)
            }
        )
    }

    /* ───────── UI ───────── */

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit User") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(
                        onClick = { saveUser() },
                        enabled = !isSaving && name.isNotBlank()
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Save")
                        }
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            /* ───── Student ID (read-only) ───── */

            OutlinedTextField(
                value = user.studentId,
                onValueChange = {},
                label = { Text("Student ID") },
                modifier = Modifier.fillMaxWidth(),
                enabled = false
            )

            /* ───── Name ───── */

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Name") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(Icons.Default.Person, contentDescription = null)
                }
            )

            /* ───── Face & Photo ───── */

            Card {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Face & Photo", style = MaterialTheme.typography.titleMedium)

                    Button(
                        onClick = {
                            captureMode = CaptureMode.EMBEDDING
                            showFaceCapture = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Rescan Face")
                    }

                    Button(
                        onClick = {
                            captureMode = CaptureMode.PHOTO
                            showFaceCapture = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Capture New Photo")
                    }

                    val displayPhoto = newPhoto ?: currentPhoto
                    if (displayPhoto != null) {
                        Image(
                            bitmap = displayPhoto.asImageBitmap(),
                            contentDescription = "User Photo",
                            modifier = Modifier
                                .size(96.dp)
                                .clip(CircleShape)
                        )
                    }
                }
            }

            /* ───── DELETE BUTTON (NEW) ───── */

            Divider()

            TextButton(
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                onClick = { showDeleteConfirm = true }
            ) {
                Text("Delete User")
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
                    newPhoto = it
                    showFaceCapture = false
                }
            )
        }
    }

    /* ───── DELETE CONFIRMATION DIALOG (NEW) ───── */

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete User") },
            text = { Text("This action cannot be undone. Are you sure?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        faceIdentityViewModel.deleteFace(
                            face = user,
                            onSuccess = {
                                context.showToast("User deleted")
                                onNavigateBack()
                            },
                            onError = { msg ->
                                context.showToast(msg)
                            }
                        )
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

/* ───────────────────────────────────────────── */

@Composable
fun ErrorStateScreen(
    title: String,
    message: String,
    onNavigateBack: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Card(modifier = Modifier.padding(32.dp)) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    Icons.Default.Error,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.error
                )
                Text(title, fontWeight = FontWeight.Bold)
                Text(message, textAlign = TextAlign.Center)
                Button(onClick = onNavigateBack) {
                    Text("Go Back")
                }
            }
        }
    }
}
