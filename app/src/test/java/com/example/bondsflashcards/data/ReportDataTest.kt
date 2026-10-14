package com.example.bondsflashcards.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ReportDataTest {

    @Test
    fun bank_hasFiftyQuestionsWithUniqueIdsAndPrompts() {
        assertEquals(50, reportQuestions.size)
        assertEquals(50, reportQuestions.map { it.id }.distinct().size)
        assertEquals(50, reportQuestions.map { it.prompt }.distinct().size)
    }

    @Test
    fun everyQuestion_hasFourDistinctOptionsAndValidCorrectIndex() {
        reportQuestions.forEach { question ->
            assertEquals("Вопрос ${question.id}", 4, question.options.size)
            assertEquals("Вопрос ${question.id}", 4, question.options.distinct().size)
            assertTrue("Вопрос ${question.id}", question.correctIndex in question.options.indices)
            assertTrue("Вопрос ${question.id}: пустой вариант", question.options.none { it.isBlank() })
            assertTrue("Вопрос ${question.id}: нет пояснения", question.explanation.length > 20)
        }
    }

    @Test
    fun everyQuestion_hasCategoryFromCatalogue() {
        reportQuestions.forEach { question ->
            assertTrue("Вопрос ${question.id}", question.category in reportCategories)
        }
    }

    @Test
    fun categorySizes_coverWholeBank() {
        val sizes = reportCategorySizes()
        assertEquals(reportCategories.size, sizes.size)
        assertTrue(sizes.all { (_, size) -> size > 0 })
        assertEquals(reportQuestions.size, sizes.sumOf { (_, size) -> size })
    }

    @Test
    fun buildReportQuiz_keepsCorrectAnswerAfterShuffling() {
        val quiz = buildReportQuiz(count = reportQuestions.size, category = null, random = Random(31))
        assertEquals(reportQuestions.size, quiz.size)
        quiz.forEach { question ->
            val source = reportQuestions.first { it.prompt == question.prompt }
            assertEquals(source.options[source.correctIndex], question.options[question.correctIndex])
            assertEquals(source.options.sorted(), question.options.sorted())
            assertEquals(source.category, question.topic)
            assertNotNull(question.explanation)
        }
    }

    @Test
    fun buildReportQuiz_byCategory_usesOnlyThatCategory() {
        reportCategories.forEach { category ->
            val expected = reportQuestionsForCategory(category).size
            val quiz = buildReportQuiz(count = expected, category = category, random = Random(9))
            assertEquals(expected, quiz.size)
            assertTrue(quiz.all { it.topic == category })
        }
    }

    @Test
    fun buildReportQuiz_neverReturnsMoreThanPoolSize() {
        assertEquals(50, buildReportQuiz(count = 500, category = null, random = Random(5)).size)
        assertEquals(7, buildReportQuiz(count = 500, category = ReportCategory.FLAGS, random = Random(5)).size)
        assertEquals(0, buildReportQuiz(count = 0, category = null, random = Random(5)).size)
    }

    @Test
    fun terms_haveUniqueNamesAndFilledMeanings() {
        assertTrue(reportTerms.size >= 12)
        assertEquals(reportTerms.size, reportTerms.map { it.term }.distinct().size)
        assertEquals(reportTerms.size, reportTerms.map { it.meaning }.distinct().size)
        reportTerms.forEach { term ->
            assertTrue(term.term.isNotBlank())
            assertTrue(term.meaning.length > 15)
            assertTrue(term.note.length > 15)
        }
    }

    @Test
    fun buildReportTermDrill_matchesTermToMeaning() {
        val quiz = buildReportTermDrill(Random(13))
        assertEquals(reportTerms.size, quiz.size)
        quiz.forEach { question ->
            val source = reportTerms.first { it.term == question.prompt }
            assertEquals(source.meaning, question.options[question.correctIndex])
            assertEquals(4, question.options.distinct().size)
            assertEquals("Термин → смысл", question.topic)
        }
    }

    @Test
    fun ratios_haveUniqueFormulasAndFilledNotes() {
        assertEquals(reportRatios.size, reportRatios.map { it.name }.distinct().size)
        assertEquals(reportRatios.size, reportRatios.map { it.formula }.distinct().size)
        reportRatios.forEach { ratio ->
            assertTrue(ratio.name.isNotBlank())
            assertTrue(ratio.formula.isNotBlank())
            assertTrue(ratio.note.length > 15)
        }
        assertTrue(reportRatios.size >= 8)
    }

    @Test
    fun buildReportRatioDrill_matchesNameToFormula() {
        val quiz = buildReportRatioDrill(Random(23))
        assertEquals(reportRatios.size, quiz.size)
        quiz.forEach { question ->
            val source = reportRatios.first { it.name == question.prompt }
            assertEquals(source.formula, question.options[question.correctIndex])
            assertEquals(4, question.options.distinct().size)
        }
    }

    @Test
    fun standards_coverIfrsAndRsbuAndAreMapped() {
        assertTrue(reportStandards.size >= 20)
        assertEquals(reportStandards.size, reportStandards.map { it.code }.distinct().size)
        assertEquals(reportStandards.size, reportStandards.map { it.topic }.distinct().size)
        assertTrue(reportStandards.any { it.code.startsWith("IAS") })
        assertTrue(reportStandards.any { it.code.startsWith("IFRS") })
        assertTrue(reportStandards.any { it.code.startsWith("ФСБУ") })
        assertTrue(reportStandards.any { it.code.startsWith("ПБУ") })
        val quiz = buildReportStandardDrill(Random(37))
        assertEquals(reportStandards.size, quiz.size)
        quiz.forEach { question ->
            val source = reportStandards.first { it.code == question.prompt }
            assertEquals(source.topic, question.options[question.correctIndex])
            assertEquals(4, question.options.distinct().size)
        }
    }

    @Test
    fun topics_areDeepEnough() {
        assertTrue(reportTopics.size >= 10)
        assertEquals(reportTopics.size, reportTopics.map { it.title }.distinct().size)
        reportTopics.forEach { topic ->
            assertTrue(topic.title.isNotBlank())
            assertTrue(topic.summary.length > 40)
            assertTrue(topic.bullets.size >= 4)
            assertTrue(topic.bullets.none { it.isBlank() })
        }
    }

    @Test
    fun learningGroups_areReadyForTheLearningSection() {
        val groups = reportLearningGroups()
        assertEquals(6, groups.size)
        assertEquals(groups.size, groups.map { it.name }.distinct().size)
        groups.forEach { group ->
            assertTrue(group.name, group.issuers.size >= 5)
            assertEquals(group.name, group.issuers.distinct().size, group.issuers.size)
            assertTrue(group.name, group.issuers.none { it.isBlank() })
        }
        val all = groups.flatMap { it.issuers }
        assertTrue(all.contains("EBITDA"))
        assertTrue(all.any { it.startsWith("IFRS 16") })
        assertTrue(all.any { it.startsWith("ФСБУ 25/2018") })
    }
}
