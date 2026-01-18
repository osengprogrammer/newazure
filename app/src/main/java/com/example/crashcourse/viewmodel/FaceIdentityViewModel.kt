package com.example.crashcourse.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.crashcourse.db.*
import com.example.crashcourse.domain.FaceDuplicateDetector
import com.example.crashcourse.utils.PhotoStorageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class FaceIdentityViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val faceDao = database.faceDao()

    companion object {
        private const val DUPLICATE_DISTANCE_THRESHOLD = 0.3f
    }

    /**
     * Register a new face identity
     */
    fun registerFace(
        studentId: String,
        name: String,
        embedding: FloatArray,
        photoUrl: String,
        className: String = "",
        subClass: String = "",
        grade: String = "",
        subGrade: String = "",
        program: String = "",
        role: String = "",
        onSuccess: () -> Unit,
        onDuplicate: (existingName: String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // 1️⃣ Student ID duplicate
                val existing = faceDao.getFaceByStudentId(studentId)
                if (existing != null) {
                    withContext(Dispatchers.Main) {
                        onDuplicate(existing.name)
                    }
                    return@launch
                }

                // 2️⃣ Face duplicate check
                val cached = FaceCache.load(getApplication())
                val detector = FaceDuplicateDetector(DUPLICATE_DISTANCE_THRESHOLD)

                val duplicateName = detector.findDuplicateName(
                    embedding = embedding,
                    gallery = cached
                )

                if (duplicateName != null) {
                    withContext(Dispatchers.Main) {
                        onDuplicate(duplicateName)
                    }
                    return@launch
                }

                // 3️⃣ Insert
                val face = FaceEntity(
                    studentId = studentId,
                    name = name,
                    photoUrl = photoUrl,
                    embedding = embedding,
                    className = className,
                    subClass = subClass,
                    grade = grade,
                    subGrade = subGrade,
                    program = program,
                    role = role
                )

                faceDao.insert(face)
                FaceCache.refresh(getApplication())

                withContext(Dispatchers.Main) {
                    onSuccess()
                }

            } catch (e: Exception) {
                Log.e("FaceIdentityVM", "registerFace failed", e)
                withContext(Dispatchers.Main) {
                    onError(e.message ?: "Registration failed")
                }
            }
        }
    }

    /**
     * Update existing face (embedding + photo)
     */
    fun updateFaceWithPhoto(
        face: FaceEntity,
        newBitmap: Bitmap?,
        newEmbedding: FloatArray,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val photoUrl = if (newBitmap != null) {
                    PhotoStorageUtils.saveFacePhoto(
                        getApplication(),
                        newBitmap,
                        face.studentId
                    )
                } else {
                    face.photoUrl
                }

                val updated = face.copy(
                    embedding = newEmbedding,
                    photoUrl = photoUrl
                )

                faceDao.update(updated)
                FaceCache.refresh(getApplication())

                withContext(Dispatchers.Main) {
                    onSuccess()
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onError(e.message ?: "Update failed")
                }
            }
        }
    }

    /**
     * Delete face identity
     */
    fun deleteFace(
        face: FaceEntity,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                faceDao.delete(face)
                FaceCache.refresh(getApplication())

                withContext(Dispatchers.Main) {
                    onSuccess()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    onError(e.message ?: "Delete failed")
                }
            }
        }
    }
}
