package com.example.task1calculator.presentation

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CalculatorButton(
    model: CalculatorButtonModel,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val shape = RoundedCornerShape(18.dp)
    val colors = calculatorButtonColors(model.style)
    val a11yLabel: String = model.toA11yLabel()
    val clickLabel: String = "Press"
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1.15f)
            .clip(shape)
            .semantics { contentDescription = a11yLabel }
            .combinedClickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                role = Role.Button,
                onClickLabel = clickLabel,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
                onLongClick = if (onLongClick == null) null else {
                    {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongClick()
                    }
                }
            ),
        color = colors.container,
        contentColor = colors.content,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        shape = shape
    ) {
        BasicText(
            text = model.label,
            modifier = Modifier.padding(8.dp).fillMaxWidth(),
            style = MaterialTheme.typography.headlineSmall.copy(color = colors.content),
            maxLines = 1
        )
    }
}

private data class CalculatorButtonColors(
    val container: androidx.compose.ui.graphics.Color,
    val content: androidx.compose.ui.graphics.Color
)

@Composable
private fun calculatorButtonColors(style: CalculatorButtonStyle): CalculatorButtonColors {
    val scheme = MaterialTheme.colorScheme
    return when (style) {
        CalculatorButtonStyle.Digit -> CalculatorButtonColors(
            container = scheme.surfaceVariant,
            content = scheme.onSurfaceVariant
        )
        CalculatorButtonStyle.Utility -> CalculatorButtonColors(
            container = scheme.secondaryContainer,
            content = scheme.onSecondaryContainer
        )
        CalculatorButtonStyle.Operator -> CalculatorButtonColors(
            container = scheme.tertiaryContainer,
            content = scheme.onTertiaryContainer
        )
        CalculatorButtonStyle.Equals -> CalculatorButtonColors(
            container = scheme.primary,
            content = scheme.onPrimary
        )
    }
}

private fun CalculatorButtonModel.toA11yLabel(): String {
    return when (val action = this.action) {
        is CalculatorButtonAction.Digit -> "Digit ${action.digit}"
        CalculatorButtonAction.Decimal -> "Decimal point"
        CalculatorButtonAction.Equals -> "Equals"
        CalculatorButtonAction.Clear -> "All clear"
        CalculatorButtonAction.Delete -> "Backspace"
        CalculatorButtonAction.ToggleSign -> "Toggle sign"
        is CalculatorButtonAction.Operator -> when (action.operator) {
            com.example.task1calculator.domain.CalculatorOperator.ADD -> "Plus"
            com.example.task1calculator.domain.CalculatorOperator.SUBTRACT -> "Minus"
            com.example.task1calculator.domain.CalculatorOperator.MULTIPLY -> "Multiply"
            com.example.task1calculator.domain.CalculatorOperator.DIVIDE -> "Divide"
        }
    }
}

