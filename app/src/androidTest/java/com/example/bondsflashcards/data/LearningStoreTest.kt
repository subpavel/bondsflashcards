package com.example.bondsflashcards.data

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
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
}