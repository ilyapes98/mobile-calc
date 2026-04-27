package com.example.task1calculator.presentation

import com.example.task1calculator.domain.CalculatorState
import com.example.task1calculator.domain.HistoryEntry

data class CalculatorUiState(
    val calculator: CalculatorState = CalculatorState(),
    val history: List<HistoryEntry> = emptyList()
)

