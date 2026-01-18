package com.example.crashcourse.ui.add.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.crashcourse.R

@Composable
fun FaceAlignmentGuide(
    visible: Boolean
) {
    if (!visible) return

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.face_outline),
            contentDescription = "Face alignment guide",
            colorFilter = ColorFilter.tint(Color.White.copy(alpha = 0.3f)),
            modifier = Modifier.size(200.dp)
        )
    }
}
