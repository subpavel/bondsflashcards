package com.example.bondsflashcards.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class OfzDataTest {

    @Test
    fun bank_hasFiftyQuestionsWithUniqueIdsAndPrompts() {
        assertEquals(50, ofzQuestions.size)
        assertEquals(50, ofzQuestions.map { it.id }.distinct().size)
        assertEquals(50, ofzQuestions.map { it.prompt }.distinct().size)
        assertTrue(ofzQuestionsForCategory(OfzCategory.ISSUES).size >= 10)
    }

    @Test
    fun everyQuestion_hasFourDistinctOptionsAndValidCorrectIndex() {
        ofzQuestions.forEach { question ->
            assertEquals("Вопрос ${question.id}", 4, question.options.size)
            assertEquals("Вопрос ${question.id}", 4, question.options.distinct().size)
            assertTrue("Вопрос ${question.id}", question.correctIndex in question.options.indices)
            assertTrue("Вопрос ${question.id}: пустой вариант", question.options.none { it.isBlank() })
        }
    }

    @Test
    fun everyQuestion_hasCategoryFromCatalogueAndExplanation() {
        ofzQuestions.forEach { question ->
            assertTrue("Вопрос ${question.id}", question.category in ofzCategories)
            assertTrue("Вопрос ${question.id}: нет пояснения", question.explanation.length > 20)
        }
    }

    @Test
    fun categorySizes_coverWholeBank() {
        val sizes = ofzCategorySizes()
        assertEquals(ofzCategories.size, sizes.size)
        assertTrue(sizes.all { (_, size) -> size > 0 })
        assertEquals(ofzQuestions.size, sizes.sumOf { (_, size) -> size })
    }

    @Test
    fun buildOfzQuiz_keepsCorrectAnswerAfterShuffling() {
        val quiz = buildOfzQuiz(count = ofzQuestions.size, category = null, random = Random(11))
        assertEquals(ofzQuestions.size, quiz.size)
        quiz.forEach { question ->
            val source = ofzQuestions.first { it.prompt == question.prompt }
            assertEquals(source.options[source.correctIndex], question.options[question.correctIndex])
            assertEquals(source.options.sorted(), question.options.sorted())
            assertEquals(source.category, question.topic)
            assertNotNull(question.explanation)
        }
    }

    @Test
    fun buildOfzQuiz_byCategory_usesOnlyThatCategory() {
        ofzCategories.forEach { category ->
            val expected = ofzQuestionsForCategory(category).size
            val quiz = buildOfzQuiz(count = expected, category = category, random = Random(5))
            assertEquals(expected, quiz.size)
            assertTrue(quiz.all { it.topic == category })
        }
    }

    @Test
    fun buildOfzQuiz_neverReturnsMoreThanPoolSize() {
        assertEquals(50, buildOfzQuiz(count = 500, category = null, random = Random(3)).size)
        assertEquals(4, buildOfzQuiz(count = 500, category = OfzCategory.TAX, random = Random(3)).size)
        assertEquals(0, buildOfzQuiz(count = 0, category = null, random = Random(3)).size)
    }

    @Test
    fun kinds_haveUniqueCodesAndFilledFields() {
        assertEquals(ofzKinds.size, ofzKinds.map { it.code }.distinct().size)
        assertEquals(ofzKinds.size, ofzKinds.map { it.title }.distinct().size)
        ofzKinds.forEach { kind ->
            assertTrue(kind.code, kind.code.isNotBlank())
            assertTrue(kind.code, kind.summary.length > 30)
            assertTrue(kind.code, kind.ticker.isNotBlank())
            assertTrue(kind.code, kind.coupon.isNotBlank())
            assertTrue(kind.code, kind.nominal.isNotBlank())
            assertTrue(kind.code, kind.duration.isNotBlank())
            assertTrue(kind.code, kind.details.isNotEmpty())
        }
    }

    @Test
    fun kinds_coverAllMainOfzTypes() {
        val codes = ofzKinds.map { it.code }
        listOf("ОФЗ-ПД", "ОФЗ-ПК", "ОФЗ-ИН", "ОФЗ-АД").forEach { code ->
            assertTrue("Нет вида $code", code in codes)
        }
    }

    @Test
    fun buildOfzCodeQuiz_asksEveryKindWithItsOwnMeaning() {
        val quiz = buildOfzCodeQuiz(Random(9))
        assertEquals(ofzKinds.size, quiz.size)
        quiz.forEach { question ->
            val kind = ofzKinds.first { it.code == question.prompt }
            assertEquals(kind.title, question.options[question.correctIndex])
            assertEquals("Расшифровка кодов ОФЗ", question.topic)
        }
    }

    @Test
    fun buildOfzTickerQuiz_mapsEveryTradedIssueToItsKind() {
        val quiz = buildOfzTickerQuiz(Random(4))
        assertEquals(ofzIssues.size, quiz.size)
        quiz.forEach { question ->
            val issue = ofzIssues.first { question.prompt.startsWith(it.ticker) }
            assertEquals(issue.code, question.options[question.correctIndex])
            assertEquals(4, question.options.distinct().size)
        }
    }

    @Test
    fun issues_haveUniqueTickersAndTradedCodes() {
        assertEquals(ofzIssues.size, ofzIssues.map { it.ticker }.distinct().size)
        assertEquals(ofzIssues.size, ofzIssues.map { it.name }.distinct().size)
        assertTrue(ofzIssues.size > 50)
        ofzIssues.forEach { issue ->
            assertTrue(issue.name, issue.code in ofzTradedCodes)
            assertTrue(issue.name, issue.year in 2026..2050)
            assertTrue(issue.name, issue.coupon.isNotBlank())
            assertTrue(issue.name, issue.short.contains(issue.year.toString()))
        }
    }

    @Test
    fun issueGroups_coverEveryTradedCodeAndAllIssues() {
        val groups = ofzIssueGroups()
        assertEquals(ofzTradedCodes, groups.map { it.name })
        assertEquals(ofzIssues.size, groups.sumOf { it.issuers.size })
        assertEquals(ofzIssues.size, groups.flatMap { it.issuers }.distinct().size)
        groups.forEach { group ->
            assertTrue(group.name, group.issuers.isNotEmpty())
            assertEquals(ofzIssuesForCode(group.name).size, group.issuers.size)
        }
    }

    @Test
    fun buildOfzIssueCards_usesRealIssuesAndValidTypes() {
        val cards = buildOfzIssueCards(count = 12, random = Random(17))
        assertEquals(12, cards.size)
        cards.forEach { card ->
            val issue = ofzIssues.first { it.short == card.prompt }
            assertEquals(issue.code, card.options[card.correctIndex])
            assertEquals(4, card.options.distinct().size)
            assertEquals("Выпуск → вид ОФЗ", card.topic)
        }
        assertEquals(ofzIssues.size, buildOfzIssueCards(count = 500, random = Random(17)).size)
        assertEquals(0, buildOfzIssueCards(count = 0, random = Random(17)).size)
    }

    @Test
    fun tenors_describeShortMiddleAndLongSegments() {
        assertEquals(listOf("Короткие", "Средние", "Длинные"), ofzTenors.map { it.title })
        ofzTenors.forEach { tenor ->
            assertTrue(tenor.range.isNotBlank())
            assertTrue(tenor.examples.isNotBlank())
            assertTrue(tenor.comment.isNotBlank())
        }
    }
}
