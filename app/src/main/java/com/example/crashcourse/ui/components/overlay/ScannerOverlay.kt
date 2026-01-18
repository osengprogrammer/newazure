package com.example.crashcourse.ui.components.overlay

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp

@Composable
fun BoxScope.ScannerOverlay(
    state: ScannerOverlayState
) {
    when (state) {

        ScannerOverlayState.None -> Unit

        ScannerOverlayState.Loading ->
            OverlayStatusBanner(
                text = "Initializing…",
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )

        ScannerOverlayState.NeedPermission ->
            FullscreenDimOverlay(visible = true) {
                OverlayStatusBanner(
                    text = "Camera permission is required",
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

        ScannerOverlayState.NoFace ->
            OverlayStatusBanner(
                text = "Align your face",
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )

        ScannerOverlayState.HoldStill ->
            OverlayStatusBanner(
                text = "Hold still…",
                color = Color.Yellow,
                modifier = Modifier.align(Alignment.Center)
            )

        is ScannerOverlayState.CheckedIn ->
            OverlayStatusBanner(
                text = "${state.name} checked in",
                color = Color(0xFF00C853),
                modifier = Modifier.align(Alignment.TopCenter)
                .padding(top = 16.dp) // 👈 aligns with camera icon
            )

        is ScannerOverlayState.AlreadyCheckedIn ->
            OverlayStatusBanner(
                text = "${state.name} already checked in",
                color = Color(0xFFFFA000),
                modifier = Modifier.align(Alignment.TopCenter)
                .padding(top = 16.dp) // 👈 aligns with camera icon
            )
    }
}
