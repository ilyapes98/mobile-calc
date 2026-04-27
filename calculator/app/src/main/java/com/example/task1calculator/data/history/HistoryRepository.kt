package com.example.task1calculator.data.history

import com.example.task1calculator.domain.HistoryEntry

interface HistoryRepository {
    suspend fun loadHistory(): List<HistoryEntry>
    suspend fun saveHistory(history: List<HistoryEntry>)
}

