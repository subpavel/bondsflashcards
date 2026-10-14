package com.example.bondsflashcards.data

import kotlin.random.Random

data class Question(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val issuer: String,
    val topic: String? = null,
    val explanation: String? = null,
)

data class Mistake(
    val prompt: String,
    val correct: String,
    val user: String,
    val explanation: String? = null,
)

data class MatchItem(val issuer: String, val sectorName: String)

val exerciseRandom: Random = Random(System.currentTimeMillis())

fun allIssuers(sectors: List<Sector>): List<Pair<String, String>> =
    sectors.flatMap { sector -> sector.issuers.map { issuer -> issuer to sector.name } }

fun buildIssuerSectorQuiz(sectors: List<Sector>, count: Int): List<Question> {
    val pool = allIssuers(sectors)
    return pool.shuffled(exerciseRandom).take(count).map { (issuer, sectorName) ->
        val wrong = sectors.map { it.name }.filter { it != sectorName }.shuffled(exerciseRandom).take(3)
        val options = (listOf(sectorName) + wrong).shuffled(exerciseRandom)
        Question(issuer, options, options.indexOf(sectorName), issuer)
    }
}

fun buildSectorIssuerQuiz(sectors: List<Sector>, count: Int): List<Question> {
    val pool = allIssuers(sectors)
    return pool.shuffled(exerciseRandom).take(count).map { (issuer, sectorName) ->
        val wrong = pool.map { it.first }.filter { it != issuer }.distinct().shuffled(exerciseRandom).take(3)
        val options = (listOf(issuer) + wrong).shuffled(exerciseRandom)
        Question(sectorName, options, options.indexOf(issuer), issuer)
    }
}

fun buildMatchRound(sectors: List<Sector>, count: Int): List<MatchItem> {
    val result = mutableListOf<MatchItem>()
    for (sector in sectors.shuffled(exerciseRandom)) {
        if (result.size >= count) break
        val issuer = sector.issuers.randomOrNull(exerciseRandom) ?: continue
        result.add(MatchItem(issuer, sector.name))
    }
    return result
}

fun buildDeck(sectors: List<Sector>, count: Int): List<Pair<String, String>> =
    allIssuers(sectors).shuffled(exerciseRandom).take(count)