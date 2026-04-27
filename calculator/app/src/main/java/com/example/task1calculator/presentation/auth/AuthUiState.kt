package com.example.task1calculator.presentation.auth

data class AuthUiState(
    val isInitialized: Boolean,
    val isUnlocked: Boolean,
    val entered: String,
    val setupFirst: String?,
    val message: String? = null,
    val isLockedOut: Boolean = false
)

