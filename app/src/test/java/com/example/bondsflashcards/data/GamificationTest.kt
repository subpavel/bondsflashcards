package com.example.bondsflashcards.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GamificationTest {

    @Test
    fun levelOne_startsAtZeroXp() {
        val level = playerLevel(0)
        assertEquals(1, level.level)
        assertEquals("Новичок", level.title)
        assertEquals(0, level.xpInLevel)
        assertEquals(100, level.xpForNextLevel)
        assertEquals(0f, level.progress, 0.001f)
    }

    @Test
    fun levelThresholds_growByOneHundredXpPerLevel() {
        assertEquals(0, xpToReachLevel(1))
        assertEquals(100, xpToReachLevel(2))
        assertEquals(300, xpToReachLevel(3))
        assertEquals(600, xpToReachLevel(4))
        assertEquals(100, xpForNextLevel(1))
        assertEquals(200, xpForNextLevel(2))
        assertEquals(300, xpForNextLevel(3))
        // шаг уровня плюс его начало дают начало следующего
        (1..20).forEach { lvl ->
            assertEquals(xpToReachLevel(lvl + 1), xpToReachLevel(lvl) + xpForNextLevel(lvl))
        }
    }

    @Test
    fun levelFromXp_isMonotonicAndMatchesBoundaries() {
        assertEquals(1, levelFromXp(0))
        assertEquals(1, levelFromXp(99))
        assertEquals(2, levelFromXp(100))
        assertEquals(2, levelFromXp(299))
        assertEquals(3, levelFromXp(300))
        var previous = 0
        (0..5000 step 25).forEach { xp ->
            val level = levelFromXp(xp)
            assertTrue("XP $xp", level >= previous)
            previous = level
            assertTrue("XP $xp", xpToReachLevel(level) <= xp)
            assertTrue("XP $xp", xpToReachLevel(level + 1) > xp)
        }
    }

    @Test
    fun progressInsideLevel_staysBetweenZeroAndOne() {
        (0..4000 step 7).forEach { xp ->
            val level = playerLevel(xp)
            assertTrue("XP $xp", level.progress in 0f..1f)
            assertEquals("XP $xp", xp, level.xp)
            assertEquals("XP $xp", level.xpForNextLevel, level.xpInLevel + level.xpToNext)
            assertEquals("XP $xp", level.xpToNext, level.nextLevelAt - xp)
            assertEquals("XP $xp", xpToReachLevel(level.level) + level.xpInLevel, xp)
        }
    }

    @Test
    fun quizXp_addsCorrectAnswersCompletionAndResultBonus() {
        assertEquals(10 * XP_PER_CORRECT_QUIZ + XP_QUIZ_DONE + 25, quizXp(10, 10))
        assertEquals(8 * XP_PER_CORRECT_QUIZ + XP_QUIZ_DONE + 10, quizXp(8, 10))
        assertEquals(6 * XP_PER_CORRECT_QUIZ + XP_QUIZ_DONE + 5, quizXp(6, 10))
        assertEquals(3 * XP_PER_CORRECT_QUIZ + XP_QUIZ_DONE, quizXp(3, 10))
        assertEquals(0 * XP_PER_CORRECT_QUIZ + XP_QUIZ_DONE, quizXp(0, 10))
        // пустая сессия ничего не приносит
        assertEquals(0, quizXp(0, 0))
    }

    @Test
    fun quizXp_rewardsFullScoreBest() {
        assertTrue(quizXp(10, 10) > quizXp(9, 10))
        assertTrue(quizXp(10, 10) > quizXp(8, 10))
        assertTrue(quizXp(10, 10) > quizXp(5, 10))
    }

    @Test
    fun cardsXp_countsAnswersAndPerfectRound() {
        assertEquals(12 * XP_PER_CORRECT_CARD + XP_CARDS_DONE + XP_PERFECT_CARDS, cardsXp(12, 12))
        assertEquals(10 * XP_PER_CORRECT_CARD + XP_CARDS_DONE, cardsXp(10, 12))
        assertEquals(XP_CARDS_DONE, cardsXp(0, 12))
        assertEquals(0, cardsXp(0, 0))
    }
    @Test
    fun matchXp_givesBonusOnlyForFlawlessRound() {
        assertEquals(XP_MATCH_DONE + XP_PERFECT_MATCH, matchXp(5, 5))
        assertEquals(XP_MATCH_DONE, matchXp(6, 5))
        assertEquals(XP_MATCH_DONE, matchXp(20, 5))
    }

    @Test
    fun streakBonus_paysOnMilestonesOnly() {
        assertEquals(0, streakBonus(1))
        assertEquals(0, streakBonus(2))
        assertEquals(XP_STREAK_3, streakBonus(3))
        assertEquals(XP_STREAK_7, streakBonus(7))
        assertEquals(XP_STREAK_30, streakBonus(30))
        assertEquals(0, streakBonus(31))
        assertTrue(XP_STREAK_7 > XP_STREAK_3)
        assertTrue(XP_STREAK_30 > XP_STREAK_7)
    }

    @Test
    fun titles_areFilledAndGrowWithLevel() {
        (1..15).forEach { lvl ->
            assertTrue("Уровень $lvl", levelTitle(lvl).isNotBlank())
        }
        assertEquals("Ученик", levelTitle(2))
        assertEquals("Аналитик", levelTitle(4))
        assertEquals("Легенда долгового рынка", levelTitle(11))
        assertTrue(playerLevel(xpToReachLevel(4)).title == "Аналитик")
    }

    @Test
    fun playerState_exposesLevelFromXp() {
        val state = PlayerState(xp = 350, streakDays = 4, todayXp = 40, todayTasks = 3)
        assertEquals(3, state.playerLevel.level)
        assertEquals("Практик", state.playerLevel.title)
        assertEquals(4, state.streakDays)
        assertEquals(40, state.todayXp)
    }

    @Test
    fun rules_coverEveryAwardAndAreNonEmpty() {
        assertTrue(xpRules.size >= 12)
        assertEquals(xpRules.size, xpRules.map { it.action }.distinct().size)
        xpRules.forEach { rule ->
            assertTrue(rule.action.isNotBlank())
            assertTrue(rule.xp.startsWith("+"))
        }
        assertTrue(xpRules.any { it.action.contains("тест") })
        assertTrue(xpRules.any { it.action.contains("карточк") })
        assertTrue(xpRules.any { it.action.contains("сопоставления") })
        assertTrue(xpRules.any { it.action.contains("выученная") })
        assertTrue(xpRules.any { it.action.contains("Серия") })
    }
}
