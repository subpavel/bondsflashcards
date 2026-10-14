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

    private val _theoryBest = MutableStateFlow(prefs.getInt(KEY_THEORY_BEST, NO_RESULT))
    /** Лучший результат проверки теории в процентах или [NO_RESULT], если тест ещё не проходили. */
    val theoryBest: StateFlow<Int> = _theoryBest

    private val _ofzBest = MutableStateFlow(prefs.getInt(KEY_OFZ_BEST, NO_RESULT))
    /** Лучший результат тренировки по ОФЗ в процентах или [NO_RESULT], если её ещё не проходили. */
    val ofzBest: StateFlow<Int> = _ofzBest

    private val _vdoBest = MutableStateFlow(prefs.getInt(KEY_VDO_BEST, NO_RESULT))
    /** Лучший результат тренировки по ВДО в процентах или [NO_RESULT], если её ещё не проходили. */
    val vdoBest: StateFlow<Int> = _vdoBest

    private val _reportBest = MutableStateFlow(prefs.getInt(KEY_REPORT_BEST, NO_RESULT))
    /** Лучший результат тренировки по МСФО и РСБУ в процентах или [NO_RESULT]. */
    val reportBest: StateFlow<Int> = _reportBest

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

    /** Возвращает лучший результат в процентах: он же сохраняется в настройках. */
    fun recordTheoryResult(score: Int, total: Int): Int =
        recordBest(KEY_THEORY_BEST, _theoryBest, score, total)

    /** То же самое для тренировки по ОФЗ. */
    fun recordOfzResult(score: Int, total: Int): Int =
        recordBest(KEY_OFZ_BEST, _ofzBest, score, total)

    /** То же самое для тренировки по ВДО. */
    fun recordVdoResult(score: Int, total: Int): Int =
        recordBest(KEY_VDO_BEST, _vdoBest, score, total)

    /** То же самое для тренировки по отчётности (МСФО и РСБУ). */
    fun recordReportResult(score: Int, total: Int): Int =
        recordBest(KEY_REPORT_BEST, _reportBest, score, total)

    private fun recordBest(key: String, flow: MutableStateFlow<Int>, score: Int, total: Int): Int {
        val percent = if (total <= 0) 0 else score * 100 / total
        if (percent > flow.value) {
            flow.value = percent
            prefs.edit().putInt(key, percent).apply()
        }
        return percent
    }

    private companion object {
        const val KEY_ENTRIES = "entries"
        const val KEY_THEORY_BEST = "theory_best_percent"
        const val KEY_OFZ_BEST = "ofz_best_percent"
        const val KEY_VDO_BEST = "vdo_best_percent"
        const val KEY_REPORT_BEST = "report_best_percent"
    }
}

/** Значение лучшего результата, когда тест ещё не проходили. */
const val NO_RESULT = -1