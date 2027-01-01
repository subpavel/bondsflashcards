package com.example.bondsflashcards.data

import org.junit.Assert.*
import org.junit.Test

class DailyLearningTest {
    private val sectors = listOf(
        Sector("Банки", listOf("Банк А", "Банк Б", "Банк Б", "Двойное имя")),
        Sector("Нефть", listOf("Нефть А", "Нефть Б", "Двойное имя")),
        Sector("Транспорт", listOf("Транспорт А")),
        Sector("Лизинг", listOf("Лизинг А")),
    )
    private val cards = dailyCurriculum(sectors)

    @Test fun curriculumHasUniqueStableIdsAndUsesAllTheBanks() {
        val bankCount = theoryQuestions.size + ofzQuestions.size + vdoQuestions.size +
            linkerQuestions.size + currencyQuestions.size + goldQuestions.size + reportQuestions.size
        assertEquals(bankCount + 8 + 12, cards.size)
        assertEquals(cards.size, cards.map { it.id }.toSet().size)
        assertEquals(cards.map { it.id }.toSet(), dailyCurriculum(sectors.reversed()).map { it.id }.toSet())
        for (c in cards) {
            assertEquals(c.id, c.question.id)
            assertFalse(c.question.explanation.isNullOrBlank())
            assertTrue(c.question.correctIndex in c.question.options.indices)
            assertTrue(c.question.options.size >= 2)
        }
    }

    @Test fun issuerCardsNeverOfferAnotherCorrectAnswerAndBothDirectionsAreCovered() {
        val memberships = sectors.flatMap { s -> s.issuers.map { it to s.name } }
            .groupBy({ it.first }, { it.second })
        val issuerCards = cards.filter { it.id.startsWith("issuer:") }
        val grouped = issuerCards.groupBy { it.question.issuer }
        assertFalse("Ambiguous name excluded", grouped.containsKey("Двойное имя"))
        assertTrue(grouped.values.all { it.size == 2 })
        for (card in issuerCards) {
            val q = card.question
            val actualSector = memberships.getValue(q.issuer).distinct().single()
            val correctCount = if (card.id.endsWith(":reverse")) {
                q.options.count { actualSector in memberships.getValue(it) }
            } else {
                q.options.count { it == actualSector }
            }
            assertEquals(1, correctCount)
        }
    }

    @Test fun newSessionsStartWithBasicsAndUnlockOnlyAfterPriorLesson() {
        val first = dailyPlan(cards, emptyMap(), 100)
        assertEquals(DAILY_QUESTION_COUNT, first.size)
        assertTrue(first.all { it.lesson.startsWith("1.") })
        val complete = first.associate { it.id to reviewAnswer(null, true, 100).state }
        val next = dailyPlan(cards, complete, 101)
        assertTrue(next.any { it.lesson.startsWith("2.") })
        assertTrue(next.any { it.lesson.startsWith("1.") })
        assertFalse(next.any { it.lesson.startsWith("3.") })
        assertTrue(next.size <= DAILY_QUESTION_COUNT)
        assertEquals(next.size, next.map { it.id }.distinct().size)
    }

    @Test fun masteryNeedsDifferentScheduledDaysAndXpCannotBeFarmed() {
        val first = reviewAnswer(null, true, 100)
        assertEquals(3, first.xp)
        assertEquals(101L, first.state.dueDay)
        assertFalse(first.state.mastered)
        assertEquals(0, reviewAnswer(first.state, true, 100).xp)
        val second = reviewAnswer(first.state, true, 101)
        assertEquals(2, second.xp)
        assertEquals(104L, second.state.dueDay)
        val early = reviewAnswer(second.state, true, 102)
        assertEquals(0, early.xp)
        assertEquals(104L, early.state.dueDay)
        assertFalse(early.state.mastered)
        val third = reviewAnswer(early.state, true, 104)
        assertTrue(third.state.mastered)
        assertEquals(111L, third.state.dueDay)
        assertEquals(0, reviewAnswer(third.state, true, 104).xp)
        assertEquals(0, reviewAnswer(third.state, true, 103).xp)
    }

    @Test fun errorsReturnTomorrowAndUndoMastery() {
        val known = ReviewState(110, 100, 4, 0, true, true)
        val wrong = reviewAnswer(known, false, 101)
        assertEquals(0, wrong.xp)
        assertEquals(102L, wrong.state.dueDay)
        assertFalse(wrong.state.mastered)
        assertEquals(1, wrong.state.lapses)
        val corrected = reviewAnswer(wrong.state, true, 101)
        assertEquals(0, corrected.xp)
        assertEquals(0, corrected.state.correctDays)
        val next = dailyPlan(cards.take(1), mapOf(cards.first().id to corrected.state), 102)
        assertEquals(cards.first().id, next.single().id)
        assertEquals(1, reviewAnswer(corrected.state, true, 102).state.correctDays)
    }

    @Test fun schedulePreservesCorrectAnswersAndEmptyPoolIsSafe() {
        val byId = cards.associateBy { it.id }
        val session = dailyPlan(cards, emptyMap(), 100)
        for (c in session) {
            assertEquals(byId.getValue(c.id).question.let { it.options[it.correctIndex] },
                c.question.options[c.question.correctIndex])
        }
        assertEquals(session, dailyPlan(cards, emptyMap(), 100))
        assertTrue(dailyPlan(emptyList(), emptyMap(), 100).isEmpty())
        assertTrue(dailyPlan(cards, emptyMap(), 100, 0).isEmpty())
    }

    @Test fun streakOnlyAdvancesOnDifferentConsecutiveCompletedDays() {
        assertEquals(1, advanceStreak(Long.MIN_VALUE, 0, 100))
        assertEquals(1, advanceStreak(100, 1, 100))
        assertEquals(2, advanceStreak(100, 1, 101))
        assertEquals(1, advanceStreak(100, 7, 103))
        assertEquals(7, advanceStreak(100, 7, 99))
    }
}
