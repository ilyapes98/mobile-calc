package com.example.task1calculator.auth

interface PasscodeRepository {
    fun isInitialized(): Boolean
    fun verifyPasscode(passcode: String): Boolean
    fun savePasscode(passcode: String)
    fun clearPasscode()
    fun getAuthPolicy(): AuthPolicy
    fun saveAuthPolicy(policy: AuthPolicy)
}

