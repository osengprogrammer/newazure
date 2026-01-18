package com.example.crashcourse.pipeline

import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.Rect
import androidx.core.graphics.scale
import java.nio.ByteBuffer
import java.nio.ByteOrder

object FacePreprocessPipeline {

    private const val INPUT_SIZE = 160
    private const val CHANNELS = 3
    private const val BYTES_PER_FLOAT = 4

    /**
     * Full preprocessing pipeline:
     * rotate → crop → resize → normalize → ByteBuffer
     */
    fun preprocess(
        sourceBitmap: Bitmap,
        faceRect: Rect,
        rotationDegrees: Int = 0
    ): ByteBuffer {

        val rotated = rotateBitmap(sourceBitmap, rotationDegrees)
        val cropped = cropBitmap(rotated, faceRect)
        val resized = cropped.scale(INPUT_SIZE, INPUT_SIZE)

        return bitmapToNormalizedBuffer(resized)
    }

    /* ───────── Internal steps ───────── */

    private fun rotateBitmap(bitmap: Bitmap, rotation: Int): Bitmap {
        if (rotation == 0) return bitmap
        val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
        return Bitmap.createBitmap(
            bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true
        )
    }

    private fun cropBitmap(bitmap: Bitmap, rect: Rect): Bitmap {
        val left = rect.left.coerceAtLeast(0)
        val top = rect.top.coerceAtLeast(0)
        val width = rect.width().coerceAtMost(bitmap.width - left)
        val height = rect.height().coerceAtMost(bitmap.height - top)

        return Bitmap.createBitmap(bitmap, left, top, width, height)
    }

    private fun bitmapToNormalizedBuffer(bitmap: Bitmap): ByteBuffer {
        val buffer = ByteBuffer
            .allocateDirect(INPUT_SIZE * INPUT_SIZE * CHANNELS * BYTES_PER_FLOAT)
            .order(ByteOrder.nativeOrder())

        val pixels = IntArray(INPUT_SIZE * INPUT_SIZE)
        bitmap.getPixels(pixels, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE)

        var index = 0
        for (y in 0 until INPUT_SIZE) {
            for (x in 0 until INPUT_SIZE) {
                val pixel = pixels[index++]

                buffer.putFloat(((pixel shr 16 and 0xFF) - 127.5f) / 128f) // R
                buffer.putFloat(((pixel shr 8 and 0xFF) - 127.5f) / 128f)  // G
                buffer.putFloat(((pixel and 0xFF) - 127.5f) / 128f)        // B
            }
        }

        buffer.rewind()
        return buffer
    }
}
