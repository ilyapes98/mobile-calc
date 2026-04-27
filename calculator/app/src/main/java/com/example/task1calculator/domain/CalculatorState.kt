package com.example.task1calculator.domain

data class CalculatorState(
    val display: String = "0",
    val expression: String = "",
    val errorMessage: String? = null
)

