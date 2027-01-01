package com.example.bondsflashcards.data

/** Уровень игрока: номер, титул и прогресс внутри уровня. */
data class PlayerLevel(
    val level: Int,
    val title: String,
    val xp: Int,
    val xpInLevel: Int,
    val xpForNextLevel: Int,
    val progress: Float,
) {
    val xpToNext: Int get() = (xpForNextLevel - xpInLevel).coerceAtLeast(0)
    val nextLevelAt: Int get() = xp + xpToNext
}

/** Состояние прогресса: опыт, серия дней и активность за сегодня. */
data class PlayerState(
    val xp: Int = 0,
    val streakDays: Int = 0,
    val todayXp: Int = 0,
    val todayTasks: Int = 0,
) {
    val playerLevel: PlayerLevel get() = playerLevel(xp)
}

/** Сколько всего опыта нужно, чтобы достичь уровня [level]. */
fun xpToReachLevel(level: Int): Int {
    val l = level.coerceAtLeast(1).toLong()
    if (l > 6554) return Int.MAX_VALUE
    return (50L * l * (l - 1)).coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
}

/** Сколько опыта нужно, чтобы перейти с уровня [level] на следующий. */
fun xpForNextLevel(level: Int): Int = 100 * level.coerceAtLeast(1)

fun levelFromXp(xp: Int): Int {
    val safe = xp.coerceAtLeast(0)
    var level = 1
    while (xpToReachLevel(level + 1) < Int.MAX_VALUE && xpToReachLevel(level + 1) <= safe) level++
    return level
}

/** Титул уровня — чтобы рост был заметен не только по цифре. */
fun levelTitle(level: Int): String = when {
    level >= 10 -> "Легенда долгового рынка"
    level == 9 -> "Гуру долгового рынка"
    level == 8 -> "Мастер облигаций"
    level == 7 -> "Профи рынка"
    level == 6 -> "Портфельный аналитик"
    level == 5 -> "Кредитный аналитик"
    level == 4 -> "Аналитик"
    level == 3 -> "Практик"
    level == 2 -> "Ученик"
    else -> "Новичок"
}

fun playerLevel(xp: Int): PlayerLevel {
    val safe = xp.coerceAtLeast(0)
    val level = levelFromXp(safe)
    val start = xpToReachLevel(level)
    val step = xpForNextLevel(level)
    val inLevel = safe - start
    return PlayerLevel(
        level = level,
        title = levelTitle(level),
        xp = safe,
        xpInLevel = inLevel,
        xpForNextLevel = step,
        progress = (inLevel.toFloat() / step).coerceIn(0f, 1f),
    )
}

/** Начисление опыта за действие: [xp] — сколько даём, [task] — считать ли заданием дня. */
data class XpRule(val action: String, val xp: String, val isTask: Boolean = true)

const val XP_DAILY = 5

/** Свободные тренировки — повторение без начисления XP. */
@Suppress("UNUSED_PARAMETER")
fun quizXp(correct: Int, total: Int): Int = 0
@Suppress("UNUSED_PARAMETER")
fun cardsXp(correct: Int, total: Int): Int = 0
@Suppress("UNUSED_PARAMETER")
fun matchXp(attempts: Int, pairs: Int): Int = 0

/** Правила начисления — показываются на экране прогресса. */
val xpRules: List<XpRule> = listOf(
    XpRule("Новый правильный ответ в уроке дня", "+3 XP"),
    XpRule("Успешное повторение по графику", "+2 XP"),
    XpRule("Завершённый урок дня", "+5 XP"),
)
