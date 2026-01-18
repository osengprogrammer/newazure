package com.example.crashcourse.pipeline

import android.graphics.Bitmap
import android.graphics.ImageFormat
import android.graphics.Rect
import android.graphics.YuvImage
import android.media.Image
import java.io.ByteArrayOutputStream

object CameraBitmapAdapter {

    /**
     * Camera Image → embedding-ready ByteBuffer
     */
    fun preprocessFromCamera(
        image: Image,
        faceRect: Rect,
        rotationDegrees: Int
    ): java.nio.ByteBuffer {

        val bitmap = yuvToRgb(image)

        return FacePreprocessPipeline.preprocess(
            sourceBitmap = bitmap,
            faceRect = faceRect,
            rotationDegrees = rotationDegrees
        )
    }

    /* ───────── Image conversion ───────── */

    private fun yuvToRgb(image: Image): Bitmap {
        val yBuffer = image.planes[0].buffer
        val uBuffer = image.planes[1].buffer
        val vBuffer = image.planes[2].buffer

        val ySize = yBuffer.remaining()
        val uSize = uBuffer.remaining()
        val vSize = vBuffer.remaining()

        val nv21 = ByteArray(ySize + uSize + vSize)

        yBuffer.get(nv21, 0, ySize)
        vBuffer.get(nv21, ySize, vSize)
        uBuffer.get(nv21, ySize + vSize, uSize)

        val yuvImage = YuvImage(
            nv21,
            ImageFormat.NV21,
            image.width,
            image.height,
            null
        )

        val out = ByteArrayOutputStream()
        yuvImage.compressToJpeg(
            Rect(0, 0, image.width, image.height),
            100,
            out
        )

        val jpegBytes = out.toByteArray()
        return android.graphics.BitmapFactory.decodeByteArray(
            jpegBytes, 0, jpegBytes.size
        )
    }
}
