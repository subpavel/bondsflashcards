package com.example.bondsflashcards.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class LinkerDataTest {

    @Test
    fun bank_hasFortyQuestionsWithUniqueIdsAndPrompts() {
        assertEquals(40, linkerQuestions.size)
        assertEquals(40, linkerQuestions.map { it.id }.distinct().size)
        assertEquals(40, linkerQuestions.map { it.prompt }.distinct().size)
    }

    @Test
    fun everyQuestion_hasFourDistinctOptionsAndValidCorrectIndex() {
        linkerQuestions.forEach { question ->
            assertEquals("Вопрос ${question.id}", 4, question.options.size)
            assertEquals("Вопрос ${question.id}", 4, question.options.distinct().size)
            assertTrue("Вопрос ${question.id}", question.correctIndex in question.options.indices)
            assertTrue("Вопрос ${question.id}: пустой вариант", question.options.none { it.isBlank() })
        }
    }

    @Test
    fun everyQuestion_hasCategoryFromCatalogueAndExplanation() {
        linkerQuestions.forEach { question ->
            assertTrue("Вопрос ${question.id}", question.category in linkerCategories)
            assertTrue("Вопрос ${question.id}: нет пояснения", question.explanation.length > 20)
        }
    }

    @Test
    fun categorySizes_coverWholeBank() {
        val sizes = linkerCategorySizes()
        assertEquals(linkerCategories.size, sizes.size)
        assertTrue(sizes.all { (_, size) -> size > 0 })
        assertEquals(linkerQuestions.size, sizes.sumOf { (_, size) -> size })
    }

    @Test
    fun buildLinkerQuiz_keepsCorrectAnswerAfterShuffling() {
        val quiz = buildLinkerQuiz(count = linkerQuestions.size, category = null, random = Random(61))
        assertEquals(linkerQuestions.size, quiz.size)
        quiz.forEach { question ->
            val source = linkerQuestions.first { it.prompt == question.prompt }
            assertEquals(source.options[source.correctIndex], question.options[question.correctIndex])
            assertEquals(source.options.sorted(), question.options.sorted())
            assertEquals(source.category, question.topic)
            assertNotNull(question.explanation)
        }
    }

    @Test
    fun buildLinkerQuiz_byCategory_usesOnlyThatCategory() {
        linkerCategories.forEach { category ->
            val expected = linkerQuestionsForCategory(category).size
            val quiz = buildLinkerQuiz(count = expected, category = category, random = Random(67))
            assertEquals(expected, quiz.size)
            assertTrue(quiz.all { it.topic == category })
        }
    }

    @Test
    fun buildLinkerQuiz_neverReturnsMoreThanPoolSize() {
        assertEquals(40, buildLinkerQuiz(count = 500, category = null, random = Random(7)).size)
        assertEquals(
            6,
            buildLinkerQuiz(count = 500, category = LinkerCategory.WHAT, random = Random(7)).size
        )
        assertEquals(0, buildLinkerQuiz(count = 0, category = null, random = Random(7)).size)
    }

    @Test
    fun kinds_haveUniqueCodesAndDistinctIndexation() {
        assertEquals(linkerKinds.size, linkerKinds.map { it.code }.distinct().size)
        assertEquals(linkerKinds.size, linkerKinds.map { it.title }.distinct().size)
        // Варианты ответа в тренажёре строятся из basis, поэтому они обязаны различаться.
        assertEquals(linkerKinds.size, linkerKinds.map { it.basis }.distinct().size)
        linkerKinds.forEach { kind ->
            assertTrue(kind.code.isNotBlank())
            assertTrue(kind.summary.length > 30)
            assertTrue(kind.details.size >= 3)
            assertTrue(kind.details.none { it.isBlank() })
        }
    }

    @Test
    fun buildLinkerKindDrill_mapsEveryKindToItsIndexation() {
        val quiz = buildLinkerKindDrill(Random(71))
        assertEquals(linkerKinds.size, quiz.size)
        quiz.forEach { question ->
            val kind = linkerKinds.first { it.title == question.prompt }
            assertEquals(kind.basis, question.options[question.correctIndex])
            assertEquals(4, question.options.distinct().size)
            assertEquals("Вид линкера → индексация", question.topic)
        }
    }

    @Test
    fun mechanisms_haveUniqueNamesAndFilledTexts() {
        assertEquals(linkerMechanisms.size, linkerMechanisms.map { it.name }.distinct().size)
        assertEquals(linkerMechanisms.size, linkerMechanisms.map { it.meaning }.distinct().size)
        linkerMechanisms.forEach { item ->
            assertTrue(item.name.isNotBlank())
            assertTrue(item.meaning.length > 20)
            assertTrue(item.note.length > 20)
        }
    }

    @Test
    fun buildLinkerMechanismDrill_matchesNameToMeaning() {
        val quiz = buildLinkerMechanismDrill(Random(73))
        assertEquals(linkerMechanisms.size, quiz.size)
        quiz.forEach { question ->
            val source = linkerMechanisms.first { it.name == question.prompt }
            assertEquals(source.meaning, question.options[question.correctIndex])
            assertEquals(4, question.options.distinct().size)
        }
    }

    @Test
    fun topics_haveTitlesSummariesAndBullets() {
        assertTrue(linkerTopics.size >= 6)
        assertEquals(linkerTopics.size, linkerTopics.map { it.title }.distinct().size)
        linkerTopics.forEach { topic ->
            assertTrue(topic.title.isNotBlank())
            assertTrue(topic.summary.length > 30)
            assertTrue(topic.bullets.size >= 4)
            assertTrue(topic.bullets.none { it.isBlank() })
        }
    }

    @Test
    fun veb58Case_hasFilledFieldsAndNotes() {
        assertTrue(veb58Case.title.isNotBlank())
        assertTrue(veb58Case.subtitle.isNotBlank())
        assertTrue(veb58Case.fields.size >= 8)
        assertTrue(veb58Case.fields.all { (label, value) -> label.isNotBlank() && value.isNotBlank() })
        assertTrue(veb58Case.bullets.size >= 4)
        assertTrue(veb58Case.bullets.none { it.isBlank() })
    }

    @Test
    fun bank_mentionsVeb58AndOfzIn() {
        val veb = linkerQuestions.count { question ->
            question.options.any { it.contains("ВЭБ", ignoreCase = true) } ||
                question.prompt.contains("ВЭБ", ignoreCase = true)
        }
        val ofzIn = linkerQuestions.count { question ->
            question.prompt.contains("ОФЗ-ИН", ignoreCase = true)
        }
        assertTrue("Про ВЭБ-58 должно быть несколько вопросов", veb >= 3)
        assertTrue("Про ОФЗ-ИН должно быть несколько вопросов", ofzIn >= 3)
    }
}
