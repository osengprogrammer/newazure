package com.example.crashcourse.domain

class CheckInPolicyController(
    private val cooldownMs: Long
) {

    private val lastCheckIn = mutableMapOf<String, Long>()

    fun evaluate(name: String, now: Long): CheckInDecision {
        val last = lastCheckIn[name] ?: 0L

        return if (now - last > cooldownMs) {
            lastCheckIn[name] = now
            CheckInDecision.Allowed
        } else {
            CheckInDecision.Blocked(
                remainingMs = cooldownMs - (now - last)
            )
        }
    }
}

sealed class CheckInDecision {
    object Allowed : CheckInDecision()
    data class Blocked(val remainingMs: Long) : CheckInDecision()
}
