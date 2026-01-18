package com.example.crashcourse.ui.add.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.example.crashcourse.ui.add.CaptureMode

@Composable
fun CaptureFeedbackContent(
    mode: CaptureMode,
    isProcessing: Boolean,
    success: Boolean,
    bitmap: Bitmap?,
    checkmarkScale: Float
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (success) {
            if (mode == CaptureMode.PHOTO && bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Captured photo",
                    modifier = Modifier
                        .size(150.dp)
                        .clip(MaterialTheme.shapes.medium)
                )
            }

            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(Color.Green.copy(alpha = 0.8f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Success",
                    tint = Color.White,
                    modifier = Modifier
                        .size(50.dp)
                        .scale(checkmarkScale)
                )
            }

            Text(
                text = when (mode) {
                    CaptureMode.EMBEDDING -> "Embedding Captured!"
                    CaptureMode.PHOTO -> "Photo Captured!"
                },
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall
            )
        } else {
            CircularProgressIndicator(
                modifier = Modifier.size(60.dp),
                color = Color.White,
                strokeWidth = 4.dp
            )
            Text(
                text = "Processing...",
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall
            )
        }
    }
}
