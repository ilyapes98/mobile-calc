package com.example.task1calculator.domain

data class HistoryEntry(
    val expression: String,
    val result: String,
    val timestampMillis: Long
)

