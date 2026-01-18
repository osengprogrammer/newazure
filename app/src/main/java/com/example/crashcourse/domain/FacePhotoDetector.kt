package com.example.crashcourse.domain

import android.graphics.Bitmap
import android.graphics.Rect
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetector
import com.google.mlkit.vision.face.FaceDetectorOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

/**
 * FacePhotoDetector
 * -----------------
 * Static face detection ONLY.
 * No preprocessing, no embedding, no domain logic.
 */
object FacePhotoDetector {

    private const val TAG = "FacePhotoDetector"

    /**
     * Detect faces in a static bitmap.
     */
    suspend fun detectFaces(bitmap: Bitmap): List<Rect> =
        withContext(Dispatchers.Default) {
            suspendCancellableCoroutine { continuation ->
                try {
                    val image = InputImage.fromBitmap(bitmap, 0)
                    val detector = createDetector()

                    detector.process(image)
                        .addOnSuccessListener { faces ->
                            val rects = faces.map { it.boundingBox }
                            Log.d(TAG, "Detected ${rects.size} face(s)")
                            continuation.resume(rects)
                            detector.close()
                        }
                        .addOnFailureListener { e ->
                            Log.e(TAG, "Face detection failed", e)
                            continuation.resume(emptyList())
                            detector.close()
                        }

                } catch (e: Exception) {
                    Log.e(TAG, "Unexpected detection error", e)
                    continuation.resume(emptyList())
                }
            }
        }

    /**
     * Pick the most prominent face (largest area).
     */
    fun pickLargestFace(faces: List<Rect>): Rect? =
        faces.maxByOrNull { it.width() * it.height() }

    /**
     * Validate face size to avoid tiny / noisy detections.
     */
    fun isFaceValid(faceRect: Rect, minSizePx: Int = 50): Boolean =
        faceRect.width() >= minSizePx && faceRect.height() >= minSizePx

    /* ───────── Internal ───────── */

    private fun createDetector(): FaceDetector {
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_NONE)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
            // ❌ DO NOT call enableTracking(false)
            // ✅ Tracking is disabled by default
            .build()

        return FaceDetection.getClient(options)
    }
}
