package com.example.crashcourse.ui.components.overlay

sealed class ScannerOverlayState {

    object None : ScannerOverlayState()

    object Loading : ScannerOverlayState()
    object NeedPermission : ScannerOverlayState()

    object NoFace : ScannerOverlayState()
    object HoldStill : ScannerOverlayState()

    data class CheckedIn(val name: String) : ScannerOverlayState()
    data class AlreadyCheckedIn(val name: String) : ScannerOverlayState()
}
