package com.example.bondsflashcards.data

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LearningStoreTest {

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = InstrumentationRegistry.getInstrumentation().targetContext
        context.getSharedPreferences("learning_progress", Context.MODE_PRIVATE)
            .edit()
            .clear()
            .commit()
    }

    @Test
    fun issuer_notLearned_untilBothDirectionsCorrect() {
        val store = LearningStore(context)
        assertFalse(store.isLearned("Газпром"))

        store.markCorrect("Газпром", DIR_ISSUER_TO_SECTOR)
        assertFalse(store.isLearned("Газпром"))

        store.markCorrect("Газпром", DIR_SECTOR_TO_ISSUER)
        assertTrue(store.isLearned("Газпром"))
        assertTrue(store.learnedNames().contains("Газпром"))
    }

    @Test
    fun progress_persistsAcrossStoreInstances() {
        val first = LearningStore(context)
        first.markCorrect("Сбербанк", DIR_ISSUER_TO_SECTOR)
        first.markCorrect("Сбербанк", DIR_SECTOR_TO_ISSUER)

        val second = LearningStore(context)
        assertTrue(second.isLearned("Сбербанк"))
    }
    @Test
    fun dailyPlanPersistsAndCannotBeFarmedByRestarting() {
        val store = LearningStore(context)
        val cards = dailyCurriculum(emptyList())
        val day = 20000L
        val plan = dailyPlan(cards, emptyMap(), day)
        store.saveDailyPlan(plan, day)
        assertEquals(plan, store.savedDailyPlan(cards, day))
        assertEquals(0, store.registerVisit())
        assertEquals(0, store.finishDailyLesson(day))
        val first = plan.first()
        assertEquals(3, store.recordDailyAnswer(first.id, true, day))
        assertEquals(0, store.recordDailyAnswer(first.id, true, day))
        val reopened = LearningStore(context)
        assertEquals(plan, reopened.savedDailyPlan(cards, day))
        assertEquals(0, reopened.recordDailyAnswer(first.id, true, day))
        plan.drop(1).forEach { reopened.recordDailyAnswer(it.id, true, day) }
        assertEquals(5, reopened.finishDailyLesson(day))
        assertEquals(0, reopened.finishDailyLesson(day))
        assertEquals(0, reopened.recordDailyAnswer(first.id, true, day))
        assertTrue(reopened.dailyCompleted(day))
        assertEquals(1, reopened.player.value.streakDays)
    }
}