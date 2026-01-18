package com.example.crashcourse.pipeline

import android.graphics.Bitmap
import android.graphics.Rect

object PhotoBitmapAdapter {

    /**
     * Static Bitmap → embedding-ready ByteBuffer
     */
    fun preprocessFromBitmap(
        bitmap: Bitmap,
        faceRect: Rect
    ): java.nio.ByteBuffer {

        return FacePreprocessPipeline.preprocess(
            sourceBitmap = bitmap,
            faceRect = faceRect,
            rotationDegrees = 0
        )
    }
}
