package com.example.task1calculator.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.task1calculator.domain.CalculatorOperator

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel,
    onToggleDarkMode: () -> Unit = {},
    onCycleAccentColor: () -> Unit = {},
    onLock: () -> Unit = {},
    onChangePasscode: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    val buttons: List<CalculatorButtonModel> = remember { CalculatorButtonModel.defaultLayout() }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(
                    onClick = onToggleDarkMode,
                    contentPadding = ButtonDefaults.ContentPadding
                ) { Text(text = "Theme") }
                Spacer(modifier = Modifier.width(10.dp))
                OutlinedButton(
                    onClick = onCycleAccentColor,
                    contentPadding = ButtonDefaults.ContentPadding
                ) { Text(text = "Color") }
                Spacer(modifier = Modifier.width(10.dp))
                OutlinedButton(
                    onClick = onChangePasscode,
                    contentPadding = ButtonDefaults.ContentPadding
                ) { Text(text = "PIN") }
                Spacer(modifier = Modifier.width(10.dp))
                OutlinedButton(
                    onClick = onLock,
                    contentPadding = ButtonDefaults.ContentPadding
                ) { Text(text = "Lock") }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.End
            ) {
                if (state.calculator.expression.isNotBlank()) {
                    Text(
                        text = state.calculator.expression,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = state.calculator.display,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.End
                )
                if (state.calculator.errorMessage != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = state.calculator.errorMessage ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (state.history.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    reverseLayout = true
                ) {
                    items(state.history.take(5)) { item ->
                        Text(
                            text = "${item.expression} = ${item.result}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.End
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val columns: Int = 4
                val spacing: Int = 10

                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(spacing.dp),
                    verticalArrangement = Arrangement.spacedBy(spacing.dp)
                ) {
                    items(
                        items = buttons,
                        key = { it.id },
                        span = { model -> GridItemSpan(model.span) }
                    ) { model ->
                        CalculatorButton(
                            model = model,
                            onClick = {
                                when (model.action) {
                                    CalculatorButtonAction.Clear -> viewModel.onClearPressed()
                                    CalculatorButtonAction.Delete -> viewModel.onDeletePressed()
                                    CalculatorButtonAction.ToggleSign -> viewModel.onToggleSignPressed()
                                    is CalculatorButtonAction.Digit -> viewModel.onDigitPressed(model.action.digit)
                                    CalculatorButtonAction.Decimal -> viewModel.onDecimalPressed()
                                    is CalculatorButtonAction.Operator -> viewModel.onOperatorPressed(model.action.operator)
                                    CalculatorButtonAction.Equals -> viewModel.onEqualsPressed()
                                }
                            },
                            onLongClick = if (model.action == CalculatorButtonAction.Delete) {
                                { viewModel.onDeleteLongPressed() }
                            } else {
                                null
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

sealed interface CalculatorButtonAction {
    data class Digit(val digit: Int) : CalculatorButtonAction
    data class Operator(val operator: CalculatorOperator) : CalculatorButtonAction
    data object Decimal : CalculatorButtonAction
    data object Equals : CalculatorButtonAction
    data object Clear : CalculatorButtonAction
    data object Delete : CalculatorButtonAction
    data object ToggleSign : CalculatorButtonAction
}

data class CalculatorButtonModel(
    val id: String,
    val label: String,
    val action: CalculatorButtonAction,
    val style: CalculatorButtonStyle,
    val span: Int = 1
) {
    companion object {
        fun defaultLayout(): List<CalculatorButtonModel> {
            return listOf(
                CalculatorButtonModel("clear", "AC", CalculatorButtonAction.Clear, CalculatorButtonStyle.Utility),
                CalculatorButtonModel("sign", "+/−", CalculatorButtonAction.ToggleSign, CalculatorButtonStyle.Utility),
                CalculatorButtonModel("del", "⌫", CalculatorButtonAction.Delete, CalculatorButtonStyle.Utility),
                CalculatorButtonModel("div", "÷", CalculatorButtonAction.Operator(CalculatorOperator.DIVIDE), CalculatorButtonStyle.Operator),
                CalculatorButtonModel("7", "7", CalculatorButtonAction.Digit(7), CalculatorButtonStyle.Digit),
                CalculatorButtonModel("8", "8", CalculatorButtonAction.Digit(8), CalculatorButtonStyle.Digit),
                CalculatorButtonModel("9", "9", CalculatorButtonAction.Digit(9), CalculatorButtonStyle.Digit),
                CalculatorButtonModel("mul", "×", CalculatorButtonAction.Operator(CalculatorOperator.MULTIPLY), CalculatorButtonStyle.Operator),
                CalculatorButtonModel("4", "4", CalculatorButtonAction.Digit(4), CalculatorButtonStyle.Digit),
                CalculatorButtonModel("5", "5", CalculatorButtonAction.Digit(5), CalculatorButtonStyle.Digit),
                CalculatorButtonModel("6", "6", CalculatorButtonAction.Digit(6), CalculatorButtonStyle.Digit),
                CalculatorButtonModel("sub", "−", CalculatorButtonAction.Operator(CalculatorOperator.SUBTRACT), CalculatorButtonStyle.Operator),
                CalculatorButtonModel("1", "1", CalculatorButtonAction.Digit(1), CalculatorButtonStyle.Digit),
                CalculatorButtonModel("2", "2", CalculatorButtonAction.Digit(2), CalculatorButtonStyle.Digit),
                CalculatorButtonModel("3", "3", CalculatorButtonAction.Digit(3), CalculatorButtonStyle.Digit),
                CalculatorButtonModel("add", "+", CalculatorButtonAction.Operator(CalculatorOperator.ADD), CalculatorButtonStyle.Operator),
                CalculatorButtonModel("0", "0", CalculatorButtonAction.Digit(0), CalculatorButtonStyle.Digit, span = 2),
                CalculatorButtonModel("dot", ".", CalculatorButtonAction.Decimal, CalculatorButtonStyle.Digit),
                CalculatorButtonModel("eq", "=", CalculatorButtonAction.Equals, CalculatorButtonStyle.Equals)
            )
        }
    }
}

enum class CalculatorButtonStyle {
    Digit,
    Operator,
    Utility,
    Equals
}

