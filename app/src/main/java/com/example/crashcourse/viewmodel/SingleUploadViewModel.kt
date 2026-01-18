package com.example.crashcourse.viewmodel

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.crashcourse.domain.FaceRegistrationUseCase
import com.example.crashcourse.domain.RegistrationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SingleUploadViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val registrationUseCase = FaceRegistrationUseCase()

    private val _state = MutableStateFlow<SingleUploadState>(SingleUploadState.Idle)
    val state: StateFlow<SingleUploadState> = _state

    /**
     * Register a single face from gallery or camera.
     *
     * @param studentId unique student ID
     * @param name person name
     * @param embedding face embedding (already generated)
     * @param faceBitmap bitmap to save (optional)
     */
    fun registerSingle(
        studentId: String,
        name: String,
        embedding: FloatArray,
        faceBitmap: Bitmap?
    ) {
        if (studentId.isBlank() || name.isBlank()) {
            _state.value = SingleUploadState.Error("Student ID and name are required")
            return
        }

        _state.value = SingleUploadState.Processing

        viewModelScope.launch {
            when (
                val result = registrationUseCase.registerSingle(
                    context = getApplication(),
                    studentId = studentId.trim(),
                    name = name.trim(),
                    embedding = embedding,
                    faceBitmapToSave = faceBitmap
                )
            ) {
                is RegistrationResult.Success -> {
                    _state.value = SingleUploadState.Success(result.face.studentId)
                }

                is RegistrationResult.DuplicateId -> {
                    _state.value = SingleUploadState.Duplicate(result.existingName)
                }

                is RegistrationResult.DuplicateFace -> {
                    _state.value = SingleUploadState.Duplicate(result.existingName)
                }

                is RegistrationResult.Error -> {
                    _state.value = SingleUploadState.Error(result.message)
                }
            }
        }
    }

    fun reset() {
        _state.value = SingleUploadState.Idle
    }
}
