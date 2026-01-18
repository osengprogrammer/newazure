package com.example.crashcourse.domain

import android.content.Context
import com.example.crashcourse.db.AppDatabase
import com.example.crashcourse.db.FaceCache
import com.example.crashcourse.db.FaceEntity
import com.example.crashcourse.utils.PhotoStorageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed class RegistrationResult {
    data class Success(val face: FaceEntity) : RegistrationResult()
    data class DuplicateId(val existingName: String) : RegistrationResult()
    data class DuplicateFace(val existingName: String) : RegistrationResult()
    data class Error(val message: String) : RegistrationResult()
}

/**
 * Domain use-case that encapsulates registration rules:
 *  - Student ID uniqueness
 *  - Face duplicate detection (using FaceDuplicateDetector)
 *  - DB insert + FaceCache refresh
 */
class FaceRegistrationUseCase(
    private val duplicateThreshold: Float = 0.30f
) {

    suspend fun registerSingle(
        context: Context,
        studentId: String,
        name: String,
        embedding: FloatArray,
        faceBitmapToSave: android.graphics.Bitmap? = null
    ): RegistrationResult = withContext(Dispatchers.IO) {
        try {
            val db = AppDatabase.getInstance(context)
            val faceDao = db.faceDao()

            // 1) Student ID duplicate
            val existingById = faceDao.getFaceByStudentId(studentId)
            if (existingById != null) {
                return@withContext RegistrationResult.DuplicateId(existingById.name)
            }

            // 2) Face duplicate detection
            val cached = FaceCache.load(context) // returns List<Pair<String, FloatArray>>
            val detector = FaceDuplicateDetector(threshold = duplicateThreshold)
            val duplicateName = detector.findDuplicateName(embedding, cached)
            if (duplicateName != null) {
                return@withContext RegistrationResult.DuplicateFace(duplicateName)
            }

            // 3) Save photo if provided
            val photoUrl = faceBitmapToSave?.let { PhotoStorageUtils.saveFacePhoto(context, it, studentId) }

            // 4) Create entity and insert
            val faceEntity = FaceEntity(
                studentId = studentId,
                name = name,
                photoUrl = photoUrl,
                embedding = embedding,
                className = "",
                subClass = "",
                grade = "",
                subGrade = "",
                program = "",
                role = "",
                timestamp = System.currentTimeMillis()
            )

            faceDao.insert(faceEntity)

            // 5) Refresh cache (best-effort)
            try { FaceCache.refresh(context) } catch (_: Throwable) {}

            return@withContext RegistrationResult.Success(faceEntity)

        } catch (e: Exception) {
            return@withContext RegistrationResult.Error(e.message ?: "Unknown error")
        }
    }
}
