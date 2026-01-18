package com.example.crashcourse.domain

/**
 * Business rule wrapper for duplicate-face detection during registration.
 * This class has NO Android, NO DB, NO coroutine dependency.
 */
class FaceDuplicateDetector(
    private val threshold: Float
) {

    /**
     * @return existing person's name if duplicate detected, otherwise null
     */
    fun findDuplicateName(
        embedding: FloatArray,
        gallery: List<Pair<String, FloatArray>>
    ): String? {
        if (gallery.isEmpty()) return null

        val result = FaceMatching.findBestMatch(
            embedding = embedding,
            gallery = gallery
        ) { it.second } // Pair<String, FloatArray> → embedding

        return if (result.item != null && result.distance <= threshold) {
            result.item.first // existing name
        } else {
            null
        }
    }
}
