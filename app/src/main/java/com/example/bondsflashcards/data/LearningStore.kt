package com.example.bondsflashcards.data

import android.content.Context
import java.util.Calendar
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

    private val _currencyBest = MutableStateFlow(prefs.getInt(KEY_CURRENCY_BEST, NO_RESULT))
    /** Лучший результат по валютным облигациям в процентах или [NO_RESULT]. */
    val currencyBest: StateFlow<Int> = _currencyBest

    private val _goldBest = MutableStateFlow(prefs.getInt(KEY_GOLD_BEST, NO_RESULT))
    /** Лучший результат по золотым облигациям в процентах или [NO_RESULT]. */
    val goldBest: StateFlow<Int> = _goldBest

    private val _linkerBest = MutableStateFlow(prefs.getInt(KEY_LINKER_BEST, NO_RESULT))
    /** Лучший результат по линкерам в процентах или [NO_RESULT]. */
    val linkerBest: StateFlow<Int> = _linkerBest

    private val _player = MutableStateFlow(loadPlayer())
    /** Опыт, уровень и серия занятий. */
    val player: StateFlow<PlayerState> = _player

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

    /**
     * Отмечает верный ответ по позиции. Возвращает true, если позиция стала выученной
     * именно сейчас: за это начисляется опыт.
     */
    fun markCorrect(issuer: String, direction: Int): Boolean {
        val current = _flags.value[issuer] ?: 0
        val updated = current or direction
        if (updated == current) return false
        _flags.value = _flags.value + (issuer to updated)
        val persisted = _flags.value.map { (name, value) -> "$name=$value" }.toSet()
        prefs.edit().putStringSet(KEY_ENTRIES, persisted).apply()
        val learned = (updated and ISSUER_LEARNED) == ISSUER_LEARNED &&
            (current and ISSUER_LEARNED) != ISSUER_LEARNED
        if (learned) award(XP_LEARNED, task = false)
        return learned
    }

    // ── Опыт и уровни ─────────────────────────────────────────────────────────

    private fun loadPlayer(): PlayerState {
        val sameDay = prefs.getLong(KEY_TODAY_DAY, Long.MIN_VALUE) == dayKey(0)
        return PlayerState(
            xp = prefs.getInt(KEY_XP, 0),
            streakDays = prefs.getInt(KEY_STREAK, 0),
            todayXp = if (sameDay) prefs.getInt(KEY_TODAY_XP, 0) else 0,
            todayTasks = if (sameDay) prefs.getInt(KEY_TODAY_TASKS, 0) else 0,
        )
    }

    private fun award(amount: Int, task: Boolean): Int {
        if (amount <= 0) return 0
        val today = dayKey(0)
        val sameDay = prefs.getLong(KEY_TODAY_DAY, Long.MIN_VALUE) == today
        val current = _player.value
        val next = current.copy(
            xp = current.xp + amount,
            todayXp = (if (sameDay) current.todayXp else 0) + amount,
            todayTasks = (if (sameDay) current.todayTasks else 0) + if (task) 1 else 0,
        )
        _player.value = next
        prefs.edit()
            .putInt(KEY_XP, next.xp)
            .putInt(KEY_TODAY_XP, next.todayXp)
            .putInt(KEY_TODAY_TASKS, next.todayTasks)
            .putLong(KEY_TODAY_DAY, today)
            .apply()
        return amount
    }

    /** Опыт за завершённый тест. */
    fun awardQuiz(correct: Int, total: Int): Int = award(quizXp(correct, total), task = true)

    /** Опыт за раунд флеш-карточек. */
    fun awardCards(correct: Int, total: Int): Int = award(cardsXp(correct, total), task = true)

    /** Опыт за раунд сопоставления. */
    fun awardMatch(attempts: Int, pairs: Int): Int = award(matchXp(attempts, pairs), task = true)

    /**
     * Отмечает заход в приложение: первый раз за день даёт опыт и продлевает серию.
     * Возвращает начисленный опыт (0, если сегодня уже заходили).
     */
    fun registerVisit(): Int {
        val today = dayKey(0)
        val last = prefs.getLong(KEY_LAST_DAY, Long.MIN_VALUE)
        if (last == today) return 0
        val streak = if (last == dayKey(-1)) prefs.getInt(KEY_STREAK, 0) + 1 else 1
        prefs.edit().putLong(KEY_LAST_DAY, today).putInt(KEY_STREAK, streak).apply()
        _player.value = _player.value.copy(streakDays = streak)
        return award(XP_DAILY + streakBonus(streak), task = false)
    }

    private fun dayKey(offsetDays: Int): Long {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, offsetDays)
        return calendar.get(Calendar.YEAR) * 1000L + calendar.get(Calendar.DAY_OF_YEAR)
    }

    // ── Лучшие результаты ─────────────────────────────────────────────────────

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

    /** То же самое для тренировки по валютным облигациям. */
    fun recordCurrencyResult(score: Int, total: Int): Int =
        recordBest(KEY_CURRENCY_BEST, _currencyBest, score, total)

    /** То же самое для тренировки по золотым облигациям. */
    fun recordGoldResult(score: Int, total: Int): Int =
        recordBest(KEY_GOLD_BEST, _goldBest, score, total)

    /** То же самое для тренировки по линкерам. */
    fun recordLinkerResult(score: Int, total: Int): Int =
        recordBest(KEY_LINKER_BEST, _linkerBest, score, total)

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
        const val KEY_CURRENCY_BEST = "currency_best_percent"
        const val KEY_GOLD_BEST = "gold_best_percent"
        const val KEY_LINKER_BEST = "linker_best_percent"
        const val KEY_XP = "player_xp"
        const val KEY_STREAK = "player_streak"
        const val KEY_LAST_DAY = "player_last_day"
        const val KEY_TODAY_DAY = "player_today_day"
        const val KEY_TODAY_XP = "player_today_xp"
        const val KEY_TODAY_TASKS = "player_today_tasks"
    }
}

/** Значение лучшего результата, когда тест ещё не проходили. */
const val NO_RESULT = -1
