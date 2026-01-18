package com.example.crashcourse.domain

import com.example.crashcourse.utils.cosineDistance

object FaceMatching {

    data class MatchResult<T>(
        val item: T?,
        val distance: Float
    )

    fun <T> findBestMatch(
        embedding: FloatArray,
        gallery: List<T>,
        extractor: (T) -> FloatArray
    ): MatchResult<T> {

        var bestItem: T? = null
        var bestDistance = Float.MAX_VALUE

        for (item in gallery) {
            val dist = cosineDistance(extractor(item), embedding)
            if (dist < bestDistance) {
                bestDistance = dist
                bestItem = item
            }
        }

        return MatchResult(bestItem, bestDistance)
    }
}
