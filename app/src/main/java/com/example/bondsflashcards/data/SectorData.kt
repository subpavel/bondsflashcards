package com.example.bondsflashcards.data

import android.content.Context

data class Sector(val name: String, val issuers: List<String>)

fun parseSectors(raw: String): List<Sector> {
    val result = mutableListOf<Sector>()
    var current: MutableList<String>? = null
    raw.lineSequence().forEach { line ->
        val value = line.trim()
        if (value.isBlank()) return@forEach
        if (value.startsWith("--") && value.endsWith("--")) {
            val name = value.removePrefix("--").removeSuffix("--").trim()
            val issuers = mutableListOf<String>()
            result.add(Sector(name, issuers))
            current = issuers
        } else {
            current?.add(value)
        }
    }
    return result
}

fun Context.loadSectors(): List<Sector> {
    val text = assets.open("sectors.txt").bufferedReader(Charsets.UTF_8).use { it.readText() }
    return parseSectors(text)
}

fun normalize(text: String): String =
    text.lowercase().replace("ё", "е").filter { it.isLetterOrDigit() }