package com.example.task1calculator.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.task1calculator.data.history.HistoryRepository
import com.example.task1calculator.domain.CalculatorAction
import com.example.task1calculator.domain.CalculatorEngine
import com.example.task1calculator.domain.HistoryEntry
import com.example.task1calculator.domain.CalculatorOperator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CalculatorViewModel(
    private val historyRepository: HistoryRepository
) : ViewModel() {
    private val engine: CalculatorEngine = CalculatorEngine()
    private val _state: MutableStateFlow<CalculatorUiState> = MutableStateFlow(CalculatorUiState())
    val state: StateFlow<CalculatorUiState> = _state.asStateFlow()
    private var isHistoryClearArmed: Boolean = false

    init {
        viewModelScope.launch {
            val loadedHistory: List<HistoryEntry> = historyRepository.loadHistory()
            _state.value = _state.value.copy(history = loadedHistory)
        }
    }

    fun onDigitPressed(digit: Int) {
        isHistoryClearArmed = false
        _state.value = _state.value.copy(calculator = engine.reduce(CalculatorAction.EnterDigit(digit)))
    }

    fun onDecimalPressed() {
        isHistoryClearArmed = false
        _state.value = _state.value.copy(calculator = engine.reduce(CalculatorAction.EnterDecimalSeparator))
    }

    fun onOperatorPressed(operator: CalculatorOperator) {
        isHistoryClearArmed = false
        _state.value = _state.value.copy(calculator = engine.reduce(CalculatorAction.ChooseOperator(operator)))
    }

    fun onClearPressed() {
        if (isHistoryClearArmed) {
            val clearedCalculator = engine.reduce(CalculatorAction.ClearAll)
            _state.value = _state.value.copy(calculator = clearedCalculator, history = emptyList())
            isHistoryClearArmed = false
            viewModelScope.launch {
                historyRepository.saveHistory(emptyList())
            }
            return
        }
        isHistoryClearArmed = true
        _state.value = _state.value.copy(calculator = engine.reduce(CalculatorAction.ClearAll))
    }

    fun onDeletePressed() {
        isHistoryClearArmed = false
        _state.value = _state.value.copy(calculator = engine.reduce(CalculatorAction.DeleteLast))
    }

    fun onDeleteLongPressed() {
        isHistoryClearArmed = false
        _state.value = _state.value.copy(calculator = engine.reduce(CalculatorAction.ClearAll))
    }

    fun onToggleSignPressed() {
        isHistoryClearArmed = false
        _state.value = _state.value.copy(calculator = engine.reduce(CalculatorAction.ToggleSign))
    }

    fun onEqualsPressed() {
        isHistoryClearArmed = false
        val beforeExpression: String = _state.value.calculator.expression
        val after = engine.reduce(CalculatorAction.Calculate)
        val shouldStore: Boolean = beforeExpression.isNotBlank() && after.errorMessage == null
        val updatedHistory: List<HistoryEntry> = if (shouldStore) {
            listOf(
                HistoryEntry(
                    expression = beforeExpression,
                    result = after.display,
                    timestampMillis = System.currentTimeMillis()
                )
            ) + _state.value.history
        } else {
            _state.value.history
        }
        _state.value = _state.value.copy(calculator = after, history = updatedHistory)
        viewModelScope.launch {
            historyRepository.saveHistory(updatedHistory)
        }
    }
}

