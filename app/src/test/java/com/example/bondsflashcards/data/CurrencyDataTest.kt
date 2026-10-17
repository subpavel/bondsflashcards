package com.example.bondsflashcards.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CurrencyDataTest {

    @Test
    fun bank_hasFortyQuestionsWithUniqueIdsAndPrompts() {
        assertEquals(40, currencyQuestions.size)
        assertEquals(40, currencyQuestions.map { it.id }.distinct().size)
        assertEquals(40, currencyQuestions.map { it.prompt }.distinct().size)
    }

    @Test
    fun everyQuestion_hasFourDistinctOptionsAndValidCorrectIndex() {
        currencyQuestions.forEach { question ->
            assertEquals("Вопрос ${question.id}", 4, question.options.size)
            assertEquals("Вопрос ${question.id}", 4, question.options.distinct().size)
            assertTrue("Вопрос ${question.id}", question.correctIndex in question.options.indices)
            assertTrue("Вопрос ${question.id}: пустой вариант", question.options.none { it.isBlank() })
        }
    }

    @Test
    fun everyQuestion_hasCategoryFromCatalogueAndExplanation() {
        currencyQuestions.forEach { question ->
            assertTrue("Вопрос ${question.id}", question.category in currencyCategories)
            assertTrue("Вопрос ${question.id}: нет пояснения", question.explanation.length > 20)
        }
    }

    @Test
    fun categorySizes_coverWholeBank() {
        val sizes = currencyCategorySizes()
        assertEquals(currencyCategories.size, sizes.size)
        assertTrue(sizes.all { (_, size) -> size > 0 })
        assertEquals(currencyQuestions.size, sizes.sumOf { (_, size) -> size })
    }

    @Test
    fun buildCurrencyQuiz_keepsCorrectAnswerAfterShuffling() {
        val quiz = buildCurrencyQuiz(count = currencyQuestions.size, category = null, random = Random(31))
        assertEquals(currencyQuestions.size, quiz.size)
        quiz.forEach { question ->
            val source = currencyQuestions.first { it.prompt == question.prompt }
            assertEquals(source.options[source.correctIndex], question.options[question.correctIndex])
            assertEquals(source.options.sorted(), question.options.sorted())
            assertEquals(source.category, question.topic)
            assertNotNull(question.explanation)
        }
    }

    @Test
    fun buildCurrencyQuiz_byCategory_usesOnlyThatCategory() {
        currencyCategories.forEach { category ->
            val expected = currencyQuestionsForCategory(category).size
            val quiz = buildCurrencyQuiz(count = expected, category = category, random = Random(41))
            assertEquals(expected, quiz.size)
            assertTrue(quiz.all { it.topic == category })
        }
    }

    @Test
    fun buildCurrencyQuiz_neverReturnsMoreThanPoolSize() {
        assertEquals(40, buildCurrencyQuiz(count = 500, category = null, random = Random(5)).size)
        assertEquals(6, buildCurrencyQuiz(count = 500, category = CurrencyCategory.TAX, random = Random(5)).size)
        assertEquals(0, buildCurrencyQuiz(count = 0, category = null, random = Random(5)).size)
    }

    @Test
    fun kinds_haveUniqueCodesAndFilledTexts() {
        assertEquals(currencyKinds.size, currencyKinds.map { it.code }.distinct().size)
        assertEquals(currencyKinds.size, currencyKinds.map { it.title }.distinct().size)
        assertEquals(currencyKinds.size, currencyKinds.map { it.payout }.distinct().size)
        currencyKinds.forEach { kind ->
            assertTrue(kind.code.isNotBlank())
            assertTrue(kind.summary.length > 30)
            assertTrue(kind.details.size >= 3)
            assertTrue(kind.details.none { it.isBlank() })
        }
    }

    @Test
    fun buildCurrencyKindDrill_mapsEveryKindToItsPayout() {
        val quiz = buildCurrencyKindDrill(Random(13))
        assertEquals(currencyKinds.size, quiz.size)
        quiz.forEach { question ->
            val kind = currencyKinds.first { it.title == question.prompt }
            assertEquals(kind.payout, question.options[question.correctIndex])
            assertEquals(4, question.options.distinct().size)
            assertEquals("Вид бумаги → как платит", question.topic)
        }
    }

    @Test
    fun mechanisms_haveUniqueNamesAndFilledTexts() {
        assertEquals(currencyMechanisms.size, currencyMechanisms.map { it.name }.distinct().size)
        assertEquals(currencyMechanisms.size, currencyMechanisms.map { it.meaning }.distinct().size)
        currencyMechanisms.forEach { item ->
            assertTrue(item.name.isNotBlank())
            assertTrue(item.meaning.length > 20)
            assertTrue(item.note.length > 20)
        }
    }

    @Test
    fun buildCurrencyMechanismDrill_matchesNameToMeaning() {
        val quiz = buildCurrencyMechanismDrill(Random(17))
        assertEquals(currencyMechanisms.size, quiz.size)
        quiz.forEach { question ->
            val source = currencyMechanisms.first { it.name == question.prompt }
            assertEquals(source.meaning, question.options[question.correctIndex])
            assertEquals(4, question.options.distinct().size)
        }
    }

    @Test
    fun topics_haveTitlesSummariesAndBullets() {
        assertTrue(currencyTopics.size >= 8)
        assertEquals(currencyTopics.size, currencyTopics.map { it.title }.distinct().size)
        currencyTopics.forEach { topic ->
            assertTrue(topic.title.isNotBlank())
            assertTrue(topic.summary.length > 30)
            assertTrue(topic.bullets.size >= 4)
            assertTrue(topic.bullets.none { it.isBlank() })
        }
    }
}
