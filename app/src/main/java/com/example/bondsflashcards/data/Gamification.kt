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
    val l = level.coerceAtLeast(1)
    return 50 * l * (l - 1)
}

/** Сколько опыта нужно, чтобы перейти с уровня [level] на следующий. */
fun xpForNextLevel(level: Int): Int = 100 * level.coerceAtLeast(1)

fun levelFromXp(xp: Int): Int {
    val safe = xp.coerceAtLeast(0)
    var level = 1
    while (xpToReachLevel(level + 1) <= safe) level++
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

const val XP_PER_CORRECT_QUIZ = 2
const val XP_PER_CORRECT_CARD = 1
const val XP_QUIZ_DONE = 5
const val XP_CARDS_DONE = 5
const val XP_MATCH_DONE = 5
const val XP_PERFECT_CARDS = 10
const val XP_PERFECT_MATCH = 10
const val XP_LEARNED = 3
const val XP_DAILY = 5
const val XP_STREAK_3 = 10
const val XP_STREAK_7 = 25
const val XP_STREAK_30 = 100

/** Опыт за завершённый тест: правильные ответы, факт завершения и бонус за результат. */
fun quizXp(correct: Int, total: Int): Int {
    if (total <= 0) return 0
    val percent = correct * 100 / total
    val bonus = when {
        percent >= 100 -> 25
        percent >= 80 -> 10
        percent >= 60 -> 5
        else -> 0
    }
    return correct.coerceAtLeast(0) * XP_PER_CORRECT_QUIZ + XP_QUIZ_DONE + bonus
}

/** Опыт за раунд флеш-карточек. */
fun cardsXp(correct: Int, total: Int): Int {
    if (total <= 0) return 0
    val perfect = correct >= total
    return correct.coerceAtLeast(0) * XP_PER_CORRECT_CARD + XP_CARDS_DONE +
        if (perfect) XP_PERFECT_CARDS else 0
}

/** Опыт за раунд сопоставления: без ошибок — с бонусом. */
fun matchXp(attempts: Int, pairs: Int): Int {
    if (pairs <= 0) return 0
    return XP_MATCH_DONE + if (attempts == pairs) XP_PERFECT_MATCH else 0
}

/** Опыт за серию дней подряд. */
fun streakBonus(streak: Int): Int = when (streak) {
    3 -> XP_STREAK_3
    7 -> XP_STREAK_7
    30 -> XP_STREAK_30
    else -> 0
}

/** Правила начисления — показываются на экране прогресса. */
val xpRules: List<XpRule> = listOf(
    XpRule("Правильный ответ в тесте", "+2 XP"),
    XpRule("Тест пройден до конца", "+5 XP"),
    XpRule("Результат теста 60–79%", "+5 XP"),
    XpRule("Результат теста 80–99%", "+10 XP"),
    XpRule("Результат теста 100%", "+25 XP"),
    XpRule("Правильный ответ во флеш-карточках", "+1 XP"),
    XpRule("Раунд карточек пройден", "+5 XP"),
    XpRule("Раунд карточек без ошибок", "+10 XP"),
    XpRule("Раунд сопоставления пройден", "+5 XP"),
    XpRule("Сопоставление без ошибок", "+10 XP"),
    XpRule("Новая выученная позиция (в обе стороны)", "+3 XP", isTask = false),
    XpRule("Первое задание за день", "+5 XP", isTask = false),
    XpRule("Серия 3 дня подряд", "+10 XP", isTask = false),
    XpRule("Серия 7 дней подряд", "+25 XP", isTask = false),
    XpRule("Серия 30 дней подряд", "+100 XP", isTask = false),
)
