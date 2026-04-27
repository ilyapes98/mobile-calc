package com.example.task1calculator.presentation.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.task1calculator.presentation.CalculatorButton
import com.example.task1calculator.presentation.CalculatorButtonAction
import com.example.task1calculator.presentation.CalculatorButtonModel
import com.example.task1calculator.presentation.CalculatorButtonStyle

@Composable
fun PasscodeScreen(
    state: AuthUiState,
    onDigit: (Int) -> Unit,
    onBackspace: () -> Unit,
    onUseBiometric: (() -> Unit)?,
    onResetWithBiometric: (() -> Unit)?
) {
    val title: String = when {
        !state.isInitialized -> if (state.setupFirst == null) "Create passcode" else "Confirm passcode"
        else -> "Enter passcode"
    }
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = title, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "●".repeat(state.entered.length).padEnd(4, '○'),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            if (state.message != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = state.message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
            }
            Spacer(modifier = Modifier.height(18.dp))
            val rows: List<List<CalculatorButtonModel>> = listOf(
                listOf(1, 2, 3).map { digitButton(it) },
                listOf(4, 5, 6).map { digitButton(it) },
                listOf(7, 8, 9).map { digitButton(it) },
                listOf(biometricButton(onUseBiometric), digitButton(0), backspaceButton())
            )
            rows.forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { model ->
                        CalculatorButton(
                            model = model,
                            onClick = {
                                if (state.isLockedOut) {
                                    return@CalculatorButton
                                }
                                when (val action = model.action) {
                                    is CalculatorButtonAction.Digit -> onDigit(action.digit)
                                    CalculatorButtonAction.Delete -> onBackspace()
                                    CalculatorButtonAction.ToggleSign -> onUseBiometric?.invoke()
                                    else -> Unit
                                }
                            },
                            onLongClick = if (model.id == "bio_reset") {
                                { onResetWithBiometric?.invoke() }
                            } else {
                                null
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
            if (onResetWithBiometric != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Long-press Bio to reset",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Spacer(modifier = Modifier.width(1.dp))
        }
    }
}

private fun digitButton(digit: Int): CalculatorButtonModel {
    return CalculatorButtonModel(
        id = "pin_$digit",
        label = digit.toString(),
        action = CalculatorButtonAction.Digit(digit),
        style = CalculatorButtonStyle.Digit
    )
}

private fun backspaceButton(): CalculatorButtonModel {
    return CalculatorButtonModel(
        id = "pin_back",
        label = "⌫",
        action = CalculatorButtonAction.Delete,
        style = CalculatorButtonStyle.Utility
    )
}

private fun biometricButton(onUseBiometric: (() -> Unit)?): CalculatorButtonModel {
    return if (onUseBiometric == null) {
        CalculatorButtonModel(
            id = "pin_empty",
            label = "",
            action = CalculatorButtonAction.Clear,
            style = CalculatorButtonStyle.Utility
        )
    } else {
        CalculatorButtonModel(
            id = "bio_reset",
            label = "Bio",
            action = CalculatorButtonAction.ToggleSign,
            style = CalculatorButtonStyle.Operator
        )
    }
}

