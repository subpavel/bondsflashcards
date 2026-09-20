package com.example.bondsflashcards.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

const val DIR_ISSUER_TO_SECTOR = 1
const val DIR_SECTOR_TO_ISSUER = 2
const val ISSUER_LEARNED = DIR_ISSUER_TO_SECTOR or DIR_SECTOR_TO_ISSUER

class LearningStore(context: Context) {
    private val prefs = context.getSharedPreferences("learning_progress", Context.MODE_PRIVATE)

    private val _flags = MutableStateFlow(load())
    val flags: StateFlow<Map<String, Int>> = _flags

    private fun load(): Map<String, Int> {
        val result = mutableMapOf<String, Int>()
        prefs.getStringSet(KEY_ENTRIES, emptySet())?.forEach { entry ->
            val idx = entry.indexOf('=')
            if (idx > 0) {
                result[entry.substring(0, idx)] = entry.substring(idx + 1).toIntOrNull() ?: 0
            }
        }
        return result
    }

    fun isLearned(issuer: String): Boolean {
        val value = _flags.value[issuer] ?: 0
        return (value and ISSUER_LEARNED) == ISSUER_LEARNED
    }

    fun learnedNames(): Set<String> =
        _flags.value.filterKeys { isLearned(it) }.keys

    fun markCorrect(issuer: String, direction: Int) {
        val current = _flags.value[issuer] ?: 0
        val updated = current or direction
        if (updated != current) {
            _flags.value = _flags.value + (issuer to updated)
            val persisted = _flags.value.map { (name, value) -> "$name=$value" }.toSet()
            prefs.edit().putStringSet(KEY_ENTRIES, persisted).apply()
        }
    }

    private companion object {
        const val KEY_ENTRIES = "entries"
    }
}