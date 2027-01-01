package com.example.bondsflashcards.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SectorDataTest {

    @Test
    fun parseSectors_readsHeadersAndIssuers() {
        val raw = """
            --Банки--
            Сбербанк
            ВТБ

            --Лизинг--
            Каркаде
            Европлан
        """.trimIndent()
        val sectors = parseSectors(raw)
        assertEquals(2, sectors.size)
        assertEquals("Банки", sectors[0].name)
        assertEquals(listOf("Сбербанк", "ВТБ"), sectors[0].issuers)
        assertEquals(listOf("Каркаде", "Европлан"), sectors[1].issuers)
    }

    @Test
    fun parseSectors_skipsBlankLinesAndTrimsTrailingSpaces() {
        val raw = """
            --Машиностроение--

            КАМАЗ 

            Вертолеты России
        """.trimIndent()
        val sectors = parseSectors(raw)
        assertEquals(1, sectors.size)
        assertEquals(listOf("КАМАЗ", "Вертолеты России"), sectors[0].issuers)
    }

    @Test
    fun normalize_ignoresCaseSpacingAndYo() {
        assertEquals("сбербанк", normalize("СберБанк"))
        assertEquals("тбанктинькофф", normalize("Т-Банк | Тинькофф"))
        assertEquals("сферафинансов", normalize("Сфера финансов"))
        assertEquals("заед", normalize("ЗАЁД"))
    }

    @Test
    fun buildIssuerSectorQuiz_containsCorrectSectorAmongOptions() {
        val sectors = parseSectors(
            """
            --Банки--
            Сбербанк
            --Лизинг--
            Каркаде
            --Транспорт--
            РЖД
            --Торговля--
            Лента
            --Медицина--
            МЕДСИ
            --Сельское хозяйство--
            Эконива
            """.trimIndent()
        )
        val questions = buildIssuerSectorQuiz(sectors, 6)
        val pool = allIssuers(sectors)
        assertEquals(6, questions.size)
        questions.forEach { q ->
            val issuerSector = pool.first { it.first == q.prompt }.second
            assertEquals(issuerSector, q.options[q.correctIndex])
            assertTrue(q.options.contains(issuerSector))
            assertEquals(4, q.options.size)
        }
    }

    @Test
    fun buildSectorIssuerQuiz_optionsAreUnique() {
        val sectors = parseSectors(
            """
            --Банки--
            Сбербанк
            --Лизинг--
            Каркаде
            --Транспорт--
            РЖД
            --Торговля--
            Лента
            """.trimIndent()
        )
        val questions = buildSectorIssuerQuiz(sectors, 4)
        assertEquals(4, questions.size)
        questions.forEach { q ->
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.distinct().size)
        }
    }

    @Test
    fun buildMatchRound_usesDistinctSectors() {
        val sectors = parseSectors(
            """
            --Банки--
            Сбербанк
            ВТБ
            --Лизинг--
            Каркаде
            Европлан
            --Транспорт--
            РЖД
            Аэрофлот
            """.trimIndent()
        )
        val round = buildMatchRound(sectors, 3)
        assertEquals(3, round.size)
        assertEquals(3, round.map { it.sectorName }.distinct().size)
    }

    @Test
    fun buildDeck_returnsRequestedCount() {
        val sectors = parseSectors(
            """
            --Банки--
            Сбербанк
            ВТБ
            --Лизинг--
            Каркаде
            """.trimIndent()
        )
        assertEquals(3, buildDeck(sectors, 10).size)
    }
    @Test
    fun reverseQuizNeverContainsSecondCorrectIssuer() {
        val sectors = listOf(Sector("Банки", listOf("Сбер", "ВТБ", "Альфа")),
            Sector("Транспорт", listOf("РЖД", "Аэрофлот")), Sector("Торговля", listOf("Лента", "Х5")))
        val memberships = sectors.associate { it.name to it.issuers.toSet() }
        repeat(50) {
            buildSectorIssuerQuiz(sectors, 20).forEach { q ->
                assertEquals(listOf(q.options[q.correctIndex]), q.options.filter { it in memberships.getValue(q.prompt) })
            }
        }
    }

    @Test
    fun duplicateAndAmbiguousIssuersAreNotCountedAsUniqueCards() {
        val groups = listOf(Sector("A", listOf("Same", "Same", "Ambiguous")),
            Sector("B", listOf("Ambiguous", "Other")))
        assertEquals(4, allIssuers(groups).size)
        assertTrue(buildIssuerSectorQuiz(groups, 20).none { it.issuer == "Ambiguous" })
        assertTrue(buildMatchRound(groups, 20).none { it.issuer == "Ambiguous" })
    }
}