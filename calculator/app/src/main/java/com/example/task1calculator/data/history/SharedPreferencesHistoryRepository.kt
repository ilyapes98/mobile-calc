package com.example.task1calculator.data.history

import android.content.Context
import com.example.task1calculator.domain.HistoryEntry
import org.json.JSONArray
import org.json.JSONObject

class SharedPreferencesHistoryRepository(
    appContext: Context
) : HistoryRepository {
    private val preferences = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override suspend fun loadHistory(): List<HistoryEntry> {
        val raw: String = preferences.getString(KEY_HISTORY_JSON, null) ?: return emptyList()
        return runCatching {
            val jsonArray = JSONArray(raw)
            val items = mutableListOf<HistoryEntry>()
            for (index in 0 until jsonArray.length()) {
                val item = jsonArray.optJSONObject(index) ?: continue
                val expression: String = item.optString(JSON_EXPRESSION, "")
                val result: String = item.optString(JSON_RESULT, "")
                val timestampMillis: Long = item.optLong(JSON_TIMESTAMP, 0L)
                if (expression.isBlank() || result.isBlank() || timestampMillis <= 0L) {
                    continue
                }
                items.add(
                    HistoryEntry(
                        expression = expression,
                        result = result,
                        timestampMillis = timestampMillis
                    )
                )
            }
            items
        }.getOrElse { emptyList() }
    }

    override suspend fun saveHistory(history: List<HistoryEntry>) {
        val trimmed: List<HistoryEntry> = history.take(MAX_HISTORY_ITEMS)
        val array = JSONArray()
        trimmed.forEach { entry: HistoryEntry ->
            val item = JSONObject()
            item.put(JSON_EXPRESSION, entry.expression)
            item.put(JSON_RESULT, entry.result)
            item.put(JSON_TIMESTAMP, entry.timestampMillis)
            array.put(item)
        }
        preferences.edit().putString(KEY_HISTORY_JSON, array.toString()).apply()
    }

    private companion object {
        private const val PREFS_NAME: String = "calculator_history"
        private const val KEY_HISTORY_JSON: String = "entries_json"
        private const val JSON_EXPRESSION: String = "expression"
        private const val JSON_RESULT: String = "result"
        private const val JSON_TIMESTAMP: String = "timestampMillis"
        private const val MAX_HISTORY_ITEMS: Int = 50
    }
}

