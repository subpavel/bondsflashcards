package com.example.bondsflashcards.data

import android.content.Context
import java.util.Calendar
import org.json.JSONObject
import org.json.JSONArray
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

    private val _reviews = MutableStateFlow(loadReviews())
    val reviews: StateFlow<Map<String, ReviewState>> = _reviews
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
     * Исторические флаги старого каталога сохраняются для совместимости;
     * новый учебный прогресс считается из daily_reviews_v1.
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
        return learned
    }

    // ── Опыт и уровни ─────────────────────────────────────────────────────────

    private fun loadPlayer(): PlayerState {
        val sameDay = prefs.getLong(KEY_TODAY_DAY, Long.MIN_VALUE) == dayKey(0)
        return PlayerState(
            xp = prefs.getInt(KEY_XP, 0),
            streakDays = if (prefs.contains(KEY_DAILY_COMPLETED)) {
                val last = prefs.getLong(KEY_DAILY_COMPLETED, Long.MIN_VALUE)
                if (last == dayKey(0) || last == dayKey(-1)) prefs.getInt(KEY_DAILY_STREAK, 0) else 0
            } else 0,
            todayXp = if (sameDay) prefs.getInt(KEY_TODAY_XP, 0) else 0,
            todayTasks = if (sameDay) prefs.getInt(KEY_TODAY_TASKS, 0) else 0,
        )
    }

    /** Свободная практика не начисляет XP, чтобы не поощрять повторение лёгких тестов. */
    fun awardQuiz(correct: Int, total: Int): Int = quizXp(correct, total)
    fun awardCards(correct: Int, total: Int): Int = cardsXp(correct, total)
    fun awardMatch(attempts: Int, pairs: Int): Int = matchXp(attempts, pairs)

    /** Простой запуск приложения теперь не продлевает учебную серию. */
    fun registerVisit(): Int = 0

    fun currentDay(): Long = dayKey(0)

    fun dailyCompleted(day: Long = currentDay()): Boolean =
        prefs.getLong(KEY_DAILY_COMPLETED, Long.MIN_VALUE) == day


    fun savedDailyPlan(cards: List<DailyCard>, day: Long): List<DailyCard>? {
        if (prefs.getLong(KEY_PLAN_DAY, Long.MIN_VALUE) != day) return null
        val byId = cards.associateBy { it.id }
        val ids = runCatching { JSONArray(prefs.getString(KEY_PLAN_IDS, "[]")) }.getOrNull() ?: return null
        return (0 until ids.length()).mapNotNull { byId[ids.getString(it)]?.let { card -> shuffleDailyCard(card, day) } }.takeIf { it.isNotEmpty() }
    }

    /** Keep the day's exact set stable when the app is closed or a learner takes a break. */
    fun saveDailyPlan(cards: List<DailyCard>, day: Long) {
        if (cards.isEmpty() || prefs.getLong(KEY_PLAN_DAY, Long.MIN_VALUE) == day) return
        val ids = JSONArray().apply { cards.forEach { put(it.id) } }
        prefs.edit().putString(KEY_PLAN_IDS, ids.toString()).putLong(KEY_PLAN_DAY, day).apply()
    }

    private fun loadReviews(): Map<String, ReviewState> = runCatching {
        val json = JSONObject(prefs.getString(KEY_REVIEWS, "{}") ?: "{}")
        json.keys().asSequence().associateWith { key ->
            val row = json.getJSONObject(key)
            ReviewState(
                dueDay = row.getLong("due"), lastDay = row.getLong("last"),
                correctDays = row.getInt("correctDays"), lapses = row.getInt("lapses"),
                lastCorrect = row.getBoolean("lastCorrect"), everCorrect = row.optBoolean("everCorrect"),
            )
        }
    }.getOrElse { emptyMap() }

    private fun encodeReviews(rows: Map<String, ReviewState>): String = JSONObject().apply {
        rows.forEach { (id, row) ->
            put(id, JSONObject().apply {
                put("due", row.dueDay); put("last", row.lastDay)
                put("correctDays", row.correctDays); put("lapses", row.lapses)
                put("lastCorrect", row.lastCorrect); put("everCorrect", row.everCorrect)
            })
        }
    }.toString()

    /** Все попытки сохраняются сразу; XP начисляется только за новые/положенные к повторению ответы. */
    @Synchronized
    fun recordDailyAnswer(id: String, correct: Boolean, day: Long): Int {
        if (id.isBlank() || dailyCompleted(day) || day < prefs.getLong(KEY_DAILY_COMPLETED, Long.MIN_VALUE)) return 0
        val planned = runCatching { JSONArray(prefs.getString(KEY_PLAN_IDS, "[]")) }.getOrNull() ?: return 0
        if (prefs.getLong(KEY_PLAN_DAY, Long.MIN_VALUE) != day || (0 until planned.length()).none { planned.getString(it) == id }) return 0
        val update = reviewAnswer(_reviews.value[id], correct, day)
        val nextRows = _reviews.value + (id to update.state)
        val current = _player.value
        val sameDay = prefs.getLong(KEY_TODAY_DAY, Long.MIN_VALUE) == day
        val next = current.copy(
            xp = (current.xp.toLong() + update.xp).coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
            todayXp = (if (sameDay) current.todayXp else 0) + update.xp,
            todayTasks = if (sameDay) current.todayTasks else 0,
        )
        prefs.edit().putString(KEY_REVIEWS, encodeReviews(nextRows))
            .putInt(KEY_XP, next.xp).putInt(KEY_TODAY_XP, next.todayXp)
            .putInt(KEY_TODAY_TASKS, next.todayTasks).putLong(KEY_TODAY_DAY, day).apply()
        _reviews.value = nextRows
        _player.value = next
        return update.xp
    }

    /** Завершение урока засчитывается только один раз в локальный календарный день. */
    @Synchronized
    fun finishDailyLesson(day: Long): Int {
        if (dailyCompleted(day)) return 0
        val planned = runCatching { JSONArray(prefs.getString(KEY_PLAN_IDS, "[]")) }.getOrNull() ?: return 0
        if (prefs.getLong(KEY_PLAN_DAY, Long.MIN_VALUE) != day || planned.length() == 0 ||
            (0 until planned.length()).any { _reviews.value[planned.getString(it)]?.lastDay != day }) return 0
        val last = prefs.getLong(KEY_DAILY_COMPLETED, Long.MIN_VALUE)
        if (day < last) return 0
        val streak = advanceStreak(last, prefs.getInt(KEY_DAILY_STREAK, 0), day)
        val amount = XP_DAILY
        val current = _player.value
        val sameDay = prefs.getLong(KEY_TODAY_DAY, Long.MIN_VALUE) == day
        val next = current.copy(
            xp = (current.xp.toLong() + amount).coerceAtMost(Int.MAX_VALUE.toLong()).toInt(),
            streakDays = streak, todayXp = (if (sameDay) current.todayXp else 0) + amount,
            todayTasks = 1,
        )
        prefs.edit().putLong(KEY_DAILY_COMPLETED, day).putInt(KEY_DAILY_STREAK, streak)
            .putInt(KEY_XP, next.xp).putInt(KEY_TODAY_XP, next.todayXp)
            .putInt(KEY_TODAY_TASKS, next.todayTasks).putLong(KEY_TODAY_DAY, day).apply()
        _player.value = next
        return amount
    }

    /** Epoch day in local time; works before and after the year changes. */
    private fun dayKey(offsetDays: Int): Long {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, offsetDays)
        val millis = calendar.timeInMillis
        return Math.floorDiv(millis + calendar.timeZone.getOffset(millis), 86_400_000L)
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
        const val KEY_PLAN_DAY = "daily_plan_day"
        const val KEY_PLAN_IDS = "daily_plan_ids"
        const val KEY_REVIEWS = "daily_reviews_v1"
        const val KEY_DAILY_COMPLETED = "daily_completed_epoch_day"
        const val KEY_DAILY_STREAK = "daily_study_streak"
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
