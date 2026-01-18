package com.example.crashcourse.domain

class FaceSessionController(
    private val stableMs: Long,
    private val faceLostResetMs: Long
) {

    private var firstSeenAt: Long? = null
    private var lastSeenAt: Long = 0L

    fun onNoFace(now: Long): FaceSessionState {
        if (now - lastSeenAt > faceLostResetMs) {
            firstSeenAt = null
        }
        return FaceSessionState.NoFace
    }

    fun onFace(now: Long): FaceSessionState {
        lastSeenAt = now

        if (firstSeenAt == null) {
            firstSeenAt = now
            return FaceSessionState.Unstable
        }

        return if (now - firstSeenAt!! >= stableMs) {
            FaceSessionState.Stable
        } else {
            FaceSessionState.Unstable
        }
    }

    fun reset() {
        firstSeenAt = null
        lastSeenAt = 0L
    }
}

sealed class FaceSessionState {
    object NoFace : FaceSessionState()
    object Unstable : FaceSessionState()
    object Stable : FaceSessionState()
}
