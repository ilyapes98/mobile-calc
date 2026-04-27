package com.example.task1calculator.domain

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Pure calculator state machine (no Android/UI dependencies).
 */
class CalculatorEngine {
    private var leftText: String = "0"
    private var operator: CalculatorOperator? = null
    private var rightText: String? = null
    private var hasJustCalculated: Boolean = false
    private var errorMessage: String? = null

    fun reduce(action: CalculatorAction): CalculatorState {
        errorMessage = null
        when (action) {
            is CalculatorAction.EnterDigit -> enterDigit(action.digit)
            CalculatorAction.EnterDecimalSeparator -> enterDecimalSeparator()
            CalculatorAction.ToggleSign -> toggleSign()
            CalculatorAction.DeleteLast -> deleteLast()
            CalculatorAction.ClearAll -> clearAll()
            is CalculatorAction.ChooseOperator -> chooseOperator(action.operator)
            CalculatorAction.Calculate -> calculate()
        }
        return CalculatorState(
            display = currentDisplayText(),
            expression = currentExpressionText(),
            errorMessage = errorMessage
        )
    }

    private fun enterDigit(digit: Int) {
        if (digit !in 0..9) {
            return
        }
        if (hasJustCalculated && operator == null) {
            leftText = "0"
            hasJustCalculated = false
        }
        val target: String = currentInputTargetText()
        val updated: String = if (target == "0") digit.toString() else target + digit.toString()
        setTargetNumber(updated)
    }

    private fun enterDecimalSeparator() {
        if (hasJustCalculated && operator == null) {
            leftText = "0"
            hasJustCalculated = false
        }
        val target: String = currentInputTargetText()
        if (target.contains('.')) {
            return
        }
        val updated: String = target + "."
        setTargetNumber(updated)
    }

    private fun toggleSign() {
        if (hasJustCalculated && operator == null) {
            hasJustCalculated = false
        }
        val target: String = currentInputTargetText()
        if (target == "0" || target == "0.") {
            return
        }
        val updated: String = if (target.startsWith("-")) target.drop(1) else "-$target"
        setTargetNumber(updated)
    }

    private fun deleteLast() {
        if (hasJustCalculated && operator == null) {
            leftText = "0"
            hasJustCalculated = false
            return
        }
        val target: String = currentInputTargetText()
        val updated: String = when {
            target.length <= 1 -> "0"
            target.length == 2 && target.startsWith("-") -> "0"
            else -> target.dropLast(1)
        }
        setTargetNumber(updated)
    }

    private fun clearAll() {
        leftText = "0"
        operator = null
        rightText = null
        hasJustCalculated = false
        errorMessage = null
    }

    private fun chooseOperator(newOperator: CalculatorOperator) {
        if (hasJustCalculated) {
            hasJustCalculated = false
        }
        if (operator != null && rightText != null) {
            calculate()
        }
        operator = newOperator
        if (rightText == null) {
            rightText = null
        }
    }

    private fun calculate() {
        val currentOperator: CalculatorOperator = operator ?: run {
            hasJustCalculated = true
            return
        }
        val right: String = rightText ?: run {
            hasJustCalculated = true
            return
        }
        val leftValue: BigDecimal = leftText.toBigDecimalOrNullSafe() ?: run {
            setError("Invalid number")
            return
        }
        val rightValue: BigDecimal = right.toBigDecimalOrNullSafe() ?: run {
            setError("Invalid number")
            return
        }
        val result: BigDecimal = when (currentOperator) {
            CalculatorOperator.ADD -> leftValue + rightValue
            CalculatorOperator.SUBTRACT -> leftValue - rightValue
            CalculatorOperator.MULTIPLY -> leftValue * rightValue
            CalculatorOperator.DIVIDE -> {
                if (rightValue.compareTo(BigDecimal.ZERO) == 0) {
                    setError("Division by zero")
                    return
                }
                leftValue.divide(rightValue, 12, RoundingMode.HALF_UP)
            }
        }
        leftText = result.stripTrailingZeros().toPlainString().normalizeZero()
        operator = null
        rightText = null
        hasJustCalculated = true
    }

    private fun setTargetNumber(updated: String) {
        if (operator == null) {
            leftText = updated.normalizeZero()
            return
        }
        rightText = updated.normalizeZero()
    }

    private fun currentInputTargetText(): String {
        if (operator == null) {
            return leftText
        }
        return rightText ?: "0"
    }

    private fun currentDisplayText(): String {
        if (errorMessage != null) {
            return "Error"
        }
        return rightText ?: leftText
    }

    private fun currentExpressionText(): String {
        val op: CalculatorOperator = operator ?: return ""
        val right: String = rightText ?: ""
        return "${leftText} ${op.symbol} $right".trimEnd()
    }

    private fun setError(message: String) {
        errorMessage = message
        hasJustCalculated = true
        operator = null
        rightText = null
        leftText = "0"
    }
}

private fun String.toBigDecimalOrNullSafe(): BigDecimal? {
    val normalized: String = when {
        this.endsWith(".") -> this.dropLast(1)
        else -> this
    }
    if (normalized.isBlank() || normalized == "-" || normalized == "+") {
        return null
    }
    return normalized.toBigDecimalOrNull()
}

private fun String.normalizeZero(): String {
    return if (this == "-0") "0" else this
}

