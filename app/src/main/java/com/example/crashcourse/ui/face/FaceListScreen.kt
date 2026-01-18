package com.example.crashcourse.ui

import androidx.compose.runtime.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.crashcourse.ui.components.FaceAvatar
import com.example.crashcourse.db.FaceEntity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.util.Log
import kotlinx.coroutines.launch
import com.example.crashcourse.viewmodel.FaceViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FaceListScreen(
    viewModel: FaceViewModel = viewModel(),
    onEditUser: (FaceEntity) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var searchQuery by remember { mutableStateOf("") }

    val allFaces by viewModel.faceList.collectAsStateWithLifecycle(emptyList())
    val filteredFaces = allFaces.filter {
        it.name.contains(searchQuery, ignoreCase = true)
    }

    var editingFace by remember { mutableStateOf<FaceEntity?>(null) }

    // Editable fields (unchanged)
    var editName by remember { mutableStateOf("") }
    var editClass by remember { mutableStateOf("") }
    var editSubClass by remember { mutableStateOf("") }
    var editGrade by remember { mutableStateOf("") }
    var editSubGrade by remember { mutableStateOf("") }
    var editProgram by remember { mutableStateOf("") }
    var editRole by remember { mutableStateOf("") }

    // Quick edit dialog (unchanged)
    editingFace?.let { face ->
        AlertDialog(
            onDismissRequest = { editingFace = null },
            title = { Text("Edit Face Data") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(editName, { editName = it }, label = { Text("Name") })
                    OutlinedTextField(editClass, { editClass = it }, label = { Text("Class") })
                    OutlinedTextField(editSubClass, { editSubClass = it }, label = { Text("SubClass") })
                    OutlinedTextField(editGrade, { editGrade = it }, label = { Text("Grade") })
                    OutlinedTextField(editSubGrade, { editSubGrade = it }, label = { Text("SubGrade") })
                    OutlinedTextField(editProgram, { editProgram = it }, label = { Text("Program") })
                    OutlinedTextField(editRole, { editRole = it }, label = { Text("Role") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.updateFace(
                        face.copy(
                            name = editName,
                            className = editClass,
                            subClass = editSubClass,
                            grade = editGrade,
                            subGrade = editSubGrade,
                            program = editProgram,
                            role = editRole
                        )
                    ) { editingFace = null }
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingFace = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Face Management (${allFaces.size})") },
                actions = {
                    IconButton(onClick = {
                        scope.launch {
                            com.example.crashcourse.db.FaceCache.refresh(context)
                        }
                    }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }

                    IconButton(onClick = {}) {
                        Icon(Icons.Default.BugReport, contentDescription = "Debug")
                    }

                    IconButton(onClick = {}) {
                        Icon(Icons.Default.Add, contentDescription = "Add Test Face")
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
        ) {

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search by name") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(16.dp))

            if (filteredFaces.isEmpty()) {
                Text("No records found.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filteredFaces, key = { it.studentId }) { face ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                editingFace = face
                                editName = face.name
                                editClass = face.className
                                editSubClass = face.subClass
                                editGrade = face.grade
                                editSubGrade = face.subGrade
                                editProgram = face.program
                                editRole = face.role
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FaceAvatar(
                                    photoPath = face.photoUrl,
                                    size = 64
                                )

                                Spacer(Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(face.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "ID: ${face.studentId}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TextButton(
                                    onClick = {
                                        editingFace = face
                                        editName = face.name
                                        editClass = face.className
                                        editSubClass = face.subClass
                                        editGrade = face.grade
                                        editSubGrade = face.subGrade
                                        editProgram = face.program
                                        editRole = face.role
                                    }
                                ) {
                                    Text("Quick Edit")
                                }

                                TextButton(
                                    onClick = { onEditUser(face) }
                                ) {
                                    Text("Edit + Photo")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
