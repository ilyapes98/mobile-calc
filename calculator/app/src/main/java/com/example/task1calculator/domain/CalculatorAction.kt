package com.example.task1calculator.domain

sealed interface CalculatorAction {
    data class EnterDigit(val digit: Int) : CalculatorAction
    data object EnterDecimalSeparator : CalculatorAction
    data object ToggleSign : CalculatorAction
    data object DeleteLast : CalculatorAction
    data object ClearAll : CalculatorAction
    data class ChooseOperator(val operator: CalculatorOperator) : CalculatorAction
    data object Calculate : CalculatorAction
}

