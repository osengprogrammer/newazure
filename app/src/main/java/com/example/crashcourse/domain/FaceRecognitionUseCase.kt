package com.example.crashcourse.domain

/**
 * Business use case for live face recognition (e.g. check-in).
 *
 * Rules:
 * - Uses FaceMatching as the ONLY matching algorithm
 * - Applies recognition threshold as a business decision
 * - No Android, no DB, no coroutine dependency
 */
class FaceRecognitionUseCase(
    private val threshold: Float = 0.4f
) {

    /**
     * @param embedding embedding from FacePreprocessPipeline
     * @param gallery registered faces
     * @return matched face if distance <= threshold, otherwise null
     */
    fun recognize(
        embedding: FloatArray,
        gallery: List<RegisteredFace>
    ): RegisteredFace? {

        if (gallery.isEmpty()) return null

        val result = FaceMatching.findBestMatch(
            embedding = embedding,
            gallery = gallery
        ) { it.embedding }

        return if (result.item != null && result.distance <= threshold) {
            result.item
        } else {
            null
        }
    }
}
