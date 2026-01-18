package com.example.crashcourse.ui.add.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.crashcourse.ui.add.CaptureMode
import com.example.crashcourse.ui.components.button.AzuraPrimaryButton

@Composable
fun FaceCaptureActionButtons(
    mode: CaptureMode,
    isProcessing: Boolean,
    canCapture: Boolean,
    onCancel: () -> Unit,
    onCapture: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.padding(bottom = 48.dp),
        horizontalArrangement = Arrangement.spacedBy(32.dp)
    ) {
        AzuraPrimaryButton(
            text = "Cancel",
            loading = false,
            enabled = !isProcessing,
            containerColor = Color.Red,
            onClick = onCancel
        )

        AzuraPrimaryButton(
            text = when (mode) {
                CaptureMode.EMBEDDING -> "Capture Embedding"
                CaptureMode.PHOTO -> "Take Photo"
            },
            loading = isProcessing,
            enabled = canCapture && !isProcessing,
            containerColor = Color.Green,
            onClick = onCapture
        )
    }
}
