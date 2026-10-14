package com.example.bondsflashcards.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class VdoDataTest {

    @Test
    fun bank_hasFortyQuestionsWithUniqueIdsAndPrompts() {
        assertEquals(40, vdoQuestions.size)
        assertEquals(40, vdoQuestions.map { it.id }.distinct().size)
        assertEquals(40, vdoQuestions.map { it.prompt }.distinct().size)
    }

    @Test
    fun everyQuestion_hasFourDistinctOptionsAndValidCorrectIndex() {
        vdoQuestions.forEach { question ->
            assertEquals("Вопрос ${question.id}", 4, question.options.size)
            assertEquals("Вопрос ${question.id}", 4, question.options.distinct().size)
            assertTrue("Вопрос ${question.id}", question.correctIndex in question.options.indices)
            assertTrue("Вопрос ${question.id}: пустой вариант", question.options.none { it.isBlank() })
        }
    }

    @Test
    fun everyQuestion_hasCategoryFromCatalogueAndExplanation() {
        vdoQuestions.forEach { question ->
            assertTrue("Вопрос ${question.id}", question.category in vdoCategories)
            assertTrue("Вопрос ${question.id}: нет пояснения", question.explanation.length > 20)
        }
    }

    @Test
    fun categorySizes_coverWholeBank() {
        val sizes = vdoCategorySizes()
        assertEquals(vdoCategories.size, sizes.size)
        assertTrue(sizes.all { (_, size) -> size > 0 })
        assertEquals(vdoQuestions.size, sizes.sumOf { (_, size) -> size })
    }

    @Test
    fun buildVdoQuiz_keepsCorrectAnswerAfterShuffling() {
        val quiz = buildVdoQuiz(count = vdoQuestions.size, category = null, random = Random(21))
        assertEquals(vdoQuestions.size, quiz.size)
        quiz.forEach { question ->
            val source = vdoQuestions.first { it.prompt == question.prompt }
            assertEquals(source.options[source.correctIndex], question.options[question.correctIndex])
            assertEquals(source.options.sorted(), question.options.sorted())
            assertEquals(source.category, question.topic)
            assertNotNull(question.explanation)
        }
    }

    @Test
    fun buildVdoQuiz_byCategory_usesOnlyThatCategory() {
        vdoCategories.forEach { category ->
            val expected = vdoQuestionsForCategory(category).size
            val quiz = buildVdoQuiz(count = expected, category = category, random = Random(6))
            assertEquals(expected, quiz.size)
            assertTrue(quiz.all { it.topic == category })
        }
    }

    @Test
    fun buildVdoQuiz_neverReturnsMoreThanPoolSize() {
        assertEquals(40, buildVdoQuiz(count = 500, category = null, random = Random(2)).size)
        assertEquals(6, buildVdoQuiz(count = 500, category = VdoCategory.TAX, random = Random(2)).size)
        assertEquals(0, buildVdoQuiz(count = 0, category = null, random = Random(2)).size)
    }

    @Test
    fun ratingScale_hasInvestmentGradeBoundaryAtBBBMinus() {
        val boundary = vdoRatings.first { it.code == "ruBBB-" }
        assertEquals(VDO_RATING_IG, boundary.category)
        val firstSpeculative = vdoRatings.first { it.code == "ruBB+" }
        assertEquals(VDO_RATING_HY, firstSpeculative.category)
        assertEquals(VDO_RATING_DEFAULT, vdoRatings.first { it.code == "ruD" }.category)
        assertEquals(vdoRatings.size, vdoRatings.map { it.code }.distinct().size)
        assertTrue(vdoRatings.all { it.meaning.isNotBlank() })
        assertTrue(vdoRatings.count { it.category == VDO_RATING_IG } > 0)
        assertTrue(vdoRatings.count { it.category == VDO_RATING_HY } > 0)
    }

    @Test
    fun buildVdoRatingDrill_mapsEveryRatingToItsCategory() {
        val quiz = buildVdoRatingDrill(Random(8))
        assertEquals(vdoRatings.size, quiz.size)
        quiz.forEach { question ->
            val rating = vdoRatings.first { it.code == question.prompt }
            assertEquals(rating.category, question.options[question.correctIndex])
            assertEquals(4, question.options.distinct().size)
            assertEquals("Рейтинг → категория", question.topic)
        }
    }

    @Test
    fun mechanisms_haveUniqueNamesAndFilledTexts() {
        assertEquals(vdoMechanisms.size, vdoMechanisms.map { it.name }.distinct().size)
        assertEquals(vdoMechanisms.size, vdoMechanisms.map { it.meaning }.distinct().size)
        vdoMechanisms.forEach { item ->
            assertTrue(item.name.isNotBlank())
            assertTrue(item.meaning.length > 20)
            assertTrue(item.note.length > 20)
        }
    }

    @Test
    fun buildVdoMechanismDrill_matchesNameToMeaning() {
        val quiz = buildVdoMechanismDrill(Random(12))
        assertEquals(vdoMechanisms.size, quiz.size)
        quiz.forEach { question ->
            val source = vdoMechanisms.first { it.name == question.prompt }
            assertEquals(source.meaning, question.options[question.correctIndex])
            assertEquals(4, question.options.distinct().size)
        }
    }

    @Test
    fun topics_haveTitlesSummariesAndBullets() {
        assertTrue(vdoTopics.size >= 8)
        assertEquals(vdoTopics.size, vdoTopics.map { it.title }.distinct().size)
        vdoTopics.forEach { topic ->
            assertTrue(topic.title.isNotBlank())
            assertTrue(topic.summary.length > 30)
            assertTrue(topic.bullets.size >= 4)
            assertTrue(topic.bullets.none { it.isBlank() })
        }
    }
}
