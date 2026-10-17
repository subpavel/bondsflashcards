package com.example.bondsflashcards.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class GoldDataTest {

    @Test
    fun bank_hasFortyQuestionsWithUniqueIdsAndPrompts() {
        assertEquals(40, goldQuestions.size)
        assertEquals(40, goldQuestions.map { it.id }.distinct().size)
        assertEquals(40, goldQuestions.map { it.prompt }.distinct().size)
    }

    @Test
    fun everyQuestion_hasFourDistinctOptionsAndValidCorrectIndex() {
        goldQuestions.forEach { question ->
            assertEquals("Вопрос ${question.id}", 4, question.options.size)
            assertEquals("Вопрос ${question.id}", 4, question.options.distinct().size)
            assertTrue("Вопрос ${question.id}", question.correctIndex in question.options.indices)
            assertTrue("Вопрос ${question.id}: пустой вариант", question.options.none { it.isBlank() })
        }
    }

    @Test
    fun everyQuestion_hasCategoryFromCatalogueAndExplanation() {
        goldQuestions.forEach { question ->
            assertTrue("Вопрос ${question.id}", question.category in goldCategories)
            assertTrue("Вопрос ${question.id}: нет пояснения", question.explanation.length > 20)
        }
    }

    @Test
    fun categorySizes_coverWholeBank() {
        val sizes = goldCategorySizes()
        assertEquals(goldCategories.size, sizes.size)
        assertTrue(sizes.all { (_, size) -> size > 0 })
        assertEquals(goldQuestions.size, sizes.sumOf { (_, size) -> size })
    }

    @Test
    fun buildGoldQuiz_keepsCorrectAnswerAfterShuffling() {
        val quiz = buildGoldQuiz(count = goldQuestions.size, category = null, random = Random(23))
        assertEquals(goldQuestions.size, quiz.size)
        quiz.forEach { question ->
            val source = goldQuestions.first { it.prompt == question.prompt }
            assertEquals(source.options[source.correctIndex], question.options[question.correctIndex])
            assertEquals(source.options.sorted(), question.options.sorted())
            assertEquals(source.category, question.topic)
            assertNotNull(question.explanation)
        }
    }

    @Test
    fun buildGoldQuiz_byCategory_usesOnlyThatCategory() {
        goldCategories.forEach { category ->
            val expected = goldQuestionsForCategory(category).size
            val quiz = buildGoldQuiz(count = expected, category = category, random = Random(29))
            assertEquals(expected, quiz.size)
            assertTrue(quiz.all { it.topic == category })
        }
    }

    @Test
    fun buildGoldQuiz_neverReturnsMoreThanPoolSize() {
        assertEquals(40, buildGoldQuiz(count = 500, category = null, random = Random(3)).size)
        assertEquals(6, buildGoldQuiz(count = 500, category = GoldCategory.WHAT, random = Random(3)).size)
        assertEquals(0, buildGoldQuiz(count = 0, category = null, random = Random(3)).size)
    }

    @Test
    fun instruments_haveUniqueNamesAndFilledTexts() {
        assertEquals(goldInstruments.size, goldInstruments.map { it.name }.distinct().size)
        assertEquals(goldInstruments.size, goldInstruments.map { it.mechanics }.distinct().size)
        goldInstruments.forEach { instrument ->
            assertTrue(instrument.name.isNotBlank())
            assertTrue(instrument.unit.isNotBlank())
            assertTrue(instrument.mechanics.length > 30)
            assertTrue(instrument.costs.length > 20)
            assertTrue(instrument.note.length > 20)
        }
    }

    @Test
    fun buildGoldInstrumentDrill_mapsEveryInstrumentToItsMechanics() {
        val quiz = buildGoldInstrumentDrill(Random(37))
        assertEquals(goldInstruments.size, quiz.size)
        quiz.forEach { question ->
            val instrument = goldInstruments.first { it.name == question.prompt }
            assertEquals(instrument.mechanics, question.options[question.correctIndex])
            assertEquals(4, question.options.distinct().size)
            assertEquals("Инструмент → как работает", question.topic)
        }
    }

    @Test
    fun mechanisms_haveUniqueNamesAndFilledTexts() {
        assertEquals(goldMechanisms.size, goldMechanisms.map { it.name }.distinct().size)
        assertEquals(goldMechanisms.size, goldMechanisms.map { it.meaning }.distinct().size)
        goldMechanisms.forEach { item ->
            assertTrue(item.name.isNotBlank())
            assertTrue(item.meaning.length > 20)
            assertTrue(item.note.length > 20)
        }
    }

    @Test
    fun buildGoldMechanismDrill_matchesNameToMeaning() {
        val quiz = buildGoldMechanismDrill(Random(43))
        assertEquals(goldMechanisms.size, quiz.size)
        quiz.forEach { question ->
            val source = goldMechanisms.first { it.name == question.prompt }
            assertEquals(source.meaning, question.options[question.correctIndex])
            assertEquals(4, question.options.distinct().size)
        }
    }

    @Test
    fun topics_haveTitlesSummariesAndBullets() {
        assertTrue(goldTopics.size >= 8)
        assertEquals(goldTopics.size, goldTopics.map { it.title }.distinct().size)
        goldTopics.forEach { topic ->
            assertTrue(topic.title.isNotBlank())
            assertTrue(topic.summary.length > 30)
            assertTrue(topic.bullets.size >= 4)
            assertTrue(topic.bullets.none { it.isBlank() })
        }
    }
}
