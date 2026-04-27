package com.example.task1calculator.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.task1calculator.auth.AuthPolicy
import com.example.task1calculator.auth.PasscodeRepository
import kotlin.math.ceil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: PasscodeRepository
) : ViewModel() {
    private var isResetRequested: Boolean = false
    private var lockoutJob: Job? = null
    private val _state: MutableStateFlow<AuthUiState> = MutableStateFlow(
        AuthUiState(
            isInitialized = repository.isInitialized(),
            isUnlocked = false,
            entered = "",
            setupFirst = null,
            isLockedOut = repository.getAuthPolicy().isLocked(nowEpochMillis = System.currentTimeMillis())
        )
    )
    val state: StateFlow<AuthUiState> = _state.asStateFlow()
    init {
        refreshLockoutState()
    }

    fun onDigit(digit: Int) {
        refreshLockoutState()
        val current: AuthUiState = _state.value
        if (current.isLockedOut) {
            return
        }
        if (current.entered.length >= PASSCODE_LENGTH) {
            return
        }
        _state.value = current.copy(entered = current.entered + digit.toString(), message = null)
        if (_state.value.entered.length == PASSCODE_LENGTH) {
            viewModelScope.launch { finalizeEntry() }
        }
    }

    fun onBackspace() {
        refreshLockoutState()
        val current: AuthUiState = _state.value
        if (current.isLockedOut) {
            return
        }
        if (current.entered.isBlank()) {
            return
        }
        _state.value = current.copy(entered = current.entered.dropLast(1), message = null)
    }

    fun onClear() {
        refreshLockoutState()
        val current: AuthUiState = _state.value
        _state.value = current.copy(entered = "", message = null)
    }

    fun onBiometricSuccess() {
        if (isResetRequested) {
            isResetRequested = false
            repository.clearPasscode()
            repository.saveAuthPolicy(AuthPolicy(failedAttempts = 0, lockedUntilEpochMillis = 0L))
            lockoutJob?.cancel()
            _state.value = AuthUiState(isInitialized = false, isUnlocked = false, entered = "", setupFirst = null, message = "Set a new passcode")
            return
        }
        val current: AuthUiState = _state.value
        repository.saveAuthPolicy(AuthPolicy(failedAttempts = 0, lockedUntilEpochMillis = 0L))
        lockoutJob?.cancel()
        _state.value = current.copy(isUnlocked = true, message = null)
    }

    fun onResetWithBiometric() {
        isResetRequested = true
    }

    fun onLock() {
        val current: AuthUiState = _state.value
        _state.value = current.copy(isUnlocked = false, entered = "", message = null)
    }

    private fun finalizeEntry() {
        refreshLockoutState()
        val current: AuthUiState = _state.value
        val now: Long = System.currentTimeMillis()
        val policy: AuthPolicy = repository.getAuthPolicy()
        if (policy.isLocked(nowEpochMillis = now)) {
            startLockoutCountdown(policy.lockedUntilEpochMillis)
            _state.value = _state.value.copy(entered = "")
            return
        }
        val passcode: String = current.entered
        if (!current.isInitialized) {
            if (current.setupFirst == null) {
                _state.value = current.copy(entered = "", setupFirst = passcode, message = "Repeat passcode")
                return
            }
            if (current.setupFirst != passcode) {
                _state.value = current.copy(entered = "", setupFirst = null, message = "Passcodes do not match")
                return
            }
            repository.savePasscode(passcode)
            repository.saveAuthPolicy(AuthPolicy(failedAttempts = 0, lockedUntilEpochMillis = 0L))
            lockoutJob?.cancel()
            _state.value = AuthUiState(isInitialized = true, isUnlocked = true, entered = "", setupFirst = null, message = null, isLockedOut = false)
            return
        }
        val isValid: Boolean = repository.verifyPasscode(passcode)
        if (!isValid) {
            val failed: Int = policy.failedAttempts + 1
            val lockMs: Long = when {
                failed >= 10 -> 60_000L
                failed >= 5 -> 15_000L
                else -> 0L
            }
            val lockedUntil: Long = if (lockMs > 0L) now + lockMs else 0L
            repository.saveAuthPolicy(AuthPolicy(failedAttempts = failed, lockedUntilEpochMillis = lockedUntil))
            if (lockMs > 0L) {
                startLockoutCountdown(lockedUntil)
                _state.value = _state.value.copy(entered = "")
            } else {
                _state.value = current.copy(
                    entered = "",
                    message = "Incorrect passcode",
                    isLockedOut = false
                )
            }
            return
        }
        repository.saveAuthPolicy(AuthPolicy(failedAttempts = 0, lockedUntilEpochMillis = 0L))
        lockoutJob?.cancel()
        _state.value = current.copy(isUnlocked = true, entered = "", message = null)
    }

    private fun refreshLockoutState() {
        val now: Long = System.currentTimeMillis()
        val policy: AuthPolicy = repository.getAuthPolicy()
        if (!policy.isLocked(nowEpochMillis = now)) {
            lockoutJob?.cancel()
            val current: AuthUiState = _state.value
            if (current.isLockedOut) {
                _state.value = current.copy(isLockedOut = false, message = null)
            }
            return
        }
        startLockoutCountdown(policy.lockedUntilEpochMillis)
    }

    private fun startLockoutCountdown(lockedUntilEpochMillis: Long) {
        if (lockedUntilEpochMillis <= System.currentTimeMillis()) {
            lockoutJob?.cancel()
            val current: AuthUiState = _state.value
            _state.value = current.copy(isLockedOut = false, message = null)
            return
        }
        lockoutJob?.cancel()
        lockoutJob = viewModelScope.launch {
            while (isActive) {
                val remainingMillis: Long = lockedUntilEpochMillis - System.currentTimeMillis()
                if (remainingMillis <= 0L) {
                    repository.saveAuthPolicy(AuthPolicy(failedAttempts = 0, lockedUntilEpochMillis = 0L))
                    val current: AuthUiState = _state.value
                    _state.value = current.copy(isLockedOut = false, message = null)
                    break
                }
                val remainingSeconds: Int = ceil(remainingMillis / 1000.0).toInt().coerceAtLeast(1)
                val current: AuthUiState = _state.value
                _state.value = current.copy(isLockedOut = true, message = "Too many attempts. Wait ${remainingSeconds}s")
                delay(1000L)
            }
        }
    }

    private companion object {
        private const val PASSCODE_LENGTH: Int = 4
    }
}

