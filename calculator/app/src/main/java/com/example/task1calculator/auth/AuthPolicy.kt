package com.example.task1calculator.auth

data class AuthPolicy(
    val failedAttempts: Int,
    val lockedUntilEpochMillis: Long
) {
    fun isLocked(nowEpochMillis: Long): Boolean = lockedUntilEpochMillis > nowEpochMillis
}

