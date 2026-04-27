package com.example.task1calculator

import android.Manifest
import android.os.Bundle
import android.os.Build
import android.content.pm.PackageManager
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.ComposeView
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.task1calculator.presentation.CalculatorScreen
import com.example.task1calculator.presentation.CalculatorViewModel
import com.example.task1calculator.presentation.auth.AuthViewModel
import com.example.task1calculator.presentation.auth.PasscodeScreen
import com.example.task1calculator.presentation.theme.AppThemeViewModel
import com.example.task1calculator.presentation.theme.Task1CalculatorTheme
import androidx.biometric.BiometricPrompt
import androidx.biometric.BiometricManager
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.tasks.await
import android.util.Log
import android.view.WindowManager

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        setContentView(
            ComposeView(this).apply {
                setContent {
                    val container = (application as CalculatorApplication).appContainer
                    val themeViewModel: AppThemeViewModel = viewModel(
                        factory = remember {
                            object : ViewModelProvider.Factory {
                                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                    @Suppress("UNCHECKED_CAST")
                                    return AppThemeViewModel(container.themeSettingsRepository) as T
                                }
                            }
                        }
                    )
                    val authViewModel: AuthViewModel = viewModel(
                        factory = remember {
                            object : ViewModelProvider.Factory {
                                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                    @Suppress("UNCHECKED_CAST")
                                    return AuthViewModel(container.passcodeRepository) as T
                                }
                            }
                        }
                    )
                    val calculatorViewModel: CalculatorViewModel = viewModel(
                        factory = remember {
                            object : ViewModelProvider.Factory {
                                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                                    @Suppress("UNCHECKED_CAST")
                                    return CalculatorViewModel(container.historyRepository) as T
                                }
                            }
                        }
                    )
                    val settings by themeViewModel.settings.collectAsState()
                    val authState by authViewModel.state.collectAsState()
                    val context = LocalContext.current
                    LaunchedEffect(authState.isUnlocked) {
                        if (authState.isUnlocked) {
                            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                        } else {
                            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                        }
                    }

                    val requestPermissionLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.RequestPermission()
                    ) { isGranted: Boolean ->
                        if (isGranted) {
                            // token fetch happens in LaunchedEffect below
                        }
                    }
                    LaunchedEffect(Unit) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val granted: Boolean =
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                            if (!granted) {
                                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        }
                    }
                    LaunchedEffect(Unit) {
                        if (FirebaseApp.getApps(context).isEmpty()) {
                            Log.i("MainActivity", "Firebase not configured; skipping token fetch.")
                            return@LaunchedEffect
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val granted: Boolean =
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
                            if (!granted) {
                                return@LaunchedEffect
                            }
                        }
                        runCatching {
                            val token: String = FirebaseMessaging.getInstance().token.await()
                            Log.i("MainActivity", "FCM token: ${token.take(12)}...")
                        }.onFailure { err: Throwable ->
                            Log.w("MainActivity", "FCM token fetch failed.", err)
                        }
                    }

                    val biometricPrompt = remember {
                        val executor = ContextCompat.getMainExecutor(this@MainActivity)
                        BiometricPrompt(
                            this@MainActivity,
                            executor,
                            object : BiometricPrompt.AuthenticationCallback() {
                                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                                    authViewModel.onBiometricSuccess()
                                }
                            }
                        )
                    }
                    val biometricInfo = remember {
                        BiometricPrompt.PromptInfo.Builder()
                            .setTitle("Unlock")
                            .setSubtitle("Use biometrics to unlock or reset passcode")
                            .setNegativeButtonText("Cancel")
                            .build()
                    }
                    val isBiometricAvailable = remember {
                        BiometricManager.from(context).canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
                            BiometricManager.BIOMETRIC_SUCCESS
                    }

                    Task1CalculatorTheme(settings = settings) {
                        if (authState.isUnlocked) {
                            CalculatorScreen(
                                viewModel = calculatorViewModel,
                                onToggleDarkMode = { themeViewModel.onToggleDarkMode() },
                                onCycleAccentColor = { themeViewModel.onCycleAccentColor() },
                                onLock = { authViewModel.onLock() },
                                onChangePasscode = {
                                    authViewModel.onResetWithBiometric()
                                    biometricPrompt.authenticate(
                                        BiometricPrompt.PromptInfo.Builder()
                                            .setTitle("Change passcode")
                                            .setSubtitle("Authenticate to change passcode")
                                            .setNegativeButtonText("Cancel")
                                            .build()
                                    )
                                }
                            )
                        } else {
                            PasscodeScreen(
                                state = authState,
                                onDigit = { authViewModel.onDigit(it) },
                                onBackspace = { authViewModel.onBackspace() },
                                onUseBiometric = if (authState.isInitialized && isBiometricAvailable && !authState.isLockedOut) {
                                    { biometricPrompt.authenticate(biometricInfo) }
                                } else {
                                    null
                                },
                                onResetWithBiometric = if (authState.isInitialized && isBiometricAvailable) {
                                    {
                                        authViewModel.onResetWithBiometric()
                                        biometricPrompt.authenticate(
                                            BiometricPrompt.PromptInfo.Builder()
                                                .setTitle("Reset passcode")
                                                .setSubtitle("Authenticate to reset passcode")
                                                .setNegativeButtonText("Cancel")
                                                .build()
                                        )
                                    }
                                } else {
                                    null
                                }
                            )
                        }
                    }
                }
            }
        )
    }
}

