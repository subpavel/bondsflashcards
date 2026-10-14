package com.example.bondsflashcards.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class TheoryDataTest {

    @Test
    fun bank_hasFiftyQuestionsWithUniqueIdsAndPrompts() {
        assertEquals(50, theoryQuestions.size)
        assertEquals(50, theoryQuestions.map { it.id }.distinct().size)
        assertEquals(50, theoryQuestions.map { it.prompt }.distinct().size)
    }

    @Test
    fun everyQuestion_hasFourDistinctOptionsAndValidCorrectIndex() {
        theoryQuestions.forEach { question ->
            assertEquals("Вопрос ${question.id}", 4, question.options.size)
            assertEquals("Вопрос ${question.id}", 4, question.options.distinct().size)
            assertTrue("Вопрос ${question.id}", question.correctIndex in question.options.indices)
            assertTrue("Вопрос ${question.id}: пустой вариант", question.options.none { it.isBlank() })
        }
    }

    @Test
    fun everyQuestion_hasTopicFromCatalogueAndExplanation() {
        theoryQuestions.forEach { question ->
            assertTrue("Вопрос ${question.id}", question.topic in theoryTopics)
            assertTrue("Вопрос ${question.id}: нет пояснения", question.explanation.length > 20)
        }
    }

    @Test
    fun eachTopic_hasSameNumberOfQuestions() {
        val sizes = theoryTopicSizes()
        assertEquals(theoryTopics.size, sizes.size)
        assertTrue(sizes.all { (_, size) -> size > 0 })
        assertEquals(theoryQuestions.size, sizes.sumOf { (_, size) -> size })
    }

    @Test
    fun buildTheoryQuiz_keepsCorrectAnswerAfterShuffling() {
        val quiz = buildTheoryQuiz(count = 50, topic = null, random = Random(42))
        assertEquals(50, quiz.size)
        quiz.forEach { question ->
            val source = theoryQuestions.first { it.prompt == question.prompt }
            assertEquals(source.correctIndex.let { source.options[it] }, question.options[question.correctIndex])
            assertEquals(source.options.sorted(), question.options.sorted())
            assertNotNull(question.explanation)
            assertEquals(source.topic, question.topic)
        }
    }

    @Test
    fun buildTheoryQuiz_byTopic_usesOnlyThatTopic() {
        theoryTopics.forEach { topic ->
            val expected = theoryQuestionsForTopic(topic).size
            val quiz = buildTheoryQuiz(count = expected, topic = topic, random = Random(7))
            assertEquals(expected, quiz.size)
            assertTrue(quiz.all { it.topic == topic })
        }
    }

    @Test
    fun buildTheoryQuiz_neverReturnsMoreThanPoolSize() {
        assertEquals(5, buildTheoryQuiz(count = 500, topic = TheoryTopic.TAXES, random = Random(1)).size)
        assertEquals(50, buildTheoryQuiz(count = 500, topic = null, random = Random(1)).size)
        assertEquals(0, buildTheoryQuiz(count = 0, topic = null, random = Random(1)).size)
    }
}
