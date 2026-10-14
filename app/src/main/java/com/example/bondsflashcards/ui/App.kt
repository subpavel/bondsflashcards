package com.example.bondsflashcards.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.bondsflashcards.data.DIR_ISSUER_TO_SECTOR
import com.example.bondsflashcards.data.DIR_SECTOR_TO_ISSUER
import com.example.bondsflashcards.data.LearningStore
import com.example.bondsflashcards.data.Mistake
import com.example.bondsflashcards.data.OfzMode
import com.example.bondsflashcards.data.buildDeck
import com.example.bondsflashcards.data.buildIssuerSectorQuiz
import com.example.bondsflashcards.data.buildMatchRound
import com.example.bondsflashcards.data.buildOfzCodeQuiz
import com.example.bondsflashcards.data.buildOfzQuiz
import com.example.bondsflashcards.data.buildOfzTickerQuiz
import com.example.bondsflashcards.data.buildSectorIssuerQuiz
import com.example.bondsflashcards.data.buildTheoryQuiz
import com.example.bondsflashcards.data.loadSectors

private const val QUIZ_SIZE = 10
private const val MATCH_SIZE = 5
private const val DECK_SIZE = 12

sealed interface Screen {
    data object Home : Screen
    data object Browse : Screen
    data object QuizIssuer : Screen
    data object QuizSector : Screen
    data object Match : Screen
    data object Flashcards : Screen
    data object TheoryMenu : Screen
    data class TheorySession(val topic: String?, val count: Int, val label: String) : Screen
    data object OfzMenu : Screen
    data object OfzReference : Screen
    data class OfzSession(
        val mode: OfzMode,
        val category: String?,
        val count: Int,
        val label: String,
    ) : Screen
    data class Result(
        val title: String,
        val score: Int,
        val total: Int,
        val mistakes: List<Mistake>,
        val restart: () -> Unit,
    ) : Screen
}

@Composable
fun BondsFlashCardsApp() {
    val context = LocalContext.current
    val sectors = remember { context.loadSectors() }
    val store = remember { LearningStore(context) }
    val flags by store.flags.collectAsState()
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }

    val totalCount = sectors.sumOf { it.issuers.size }
    val learnedCount = sectors.sumOf { sector -> sector.issuers.count { store.isLearned(it) } }
    val learnedNames = remember(flags) { store.learnedNames() }
    val theoryBest by store.theoryBest.collectAsState()
    val ofzBest by store.ofzBest.collectAsState()

    when (val s = screen) {
        Screen.Home -> HomeScreen(
            sectorCount = sectors.size,
            totalCount = totalCount,
            learnedCount = learnedCount,
            theoryBest = theoryBest,
            ofzBest = ofzBest,
            onBrowse = { screen = Screen.Browse },
            onCards = { screen = Screen.Flashcards },
            onQuizIssuer = { screen = Screen.QuizIssuer },
            onQuizSector = { screen = Screen.QuizSector },
            onMatch = { screen = Screen.Match },
            onTheory = { screen = Screen.TheoryMenu },
            onOfz = { screen = Screen.OfzMenu }
        )

        Screen.Browse -> BrowseScreen(
            sectors = sectors,
            learned = learnedNames,
            onBack = { screen = Screen.Home }
        )

        Screen.QuizIssuer -> {
            val questions = remember { buildIssuerSectorQuiz(sectors, QUIZ_SIZE) }
            QuizScreen(
                title = "Эмитент → сектор",
                promptPrefix = "К какому сектору относится эмитент?",
                questions = questions,
                onBack = { screen = Screen.Home },
                isLearned = store::isLearned,
                onCorrect = { store.markCorrect(it, DIR_ISSUER_TO_SECTOR) },
                onFinish = { score, total, mistakes ->
                    screen = Screen.Result(
                        "Эмитент → сектор", score, total, mistakes
                    ) { screen = Screen.QuizIssuer }
                }
            )
        }

        Screen.QuizSector -> {
            val questions = remember { buildSectorIssuerQuiz(sectors, QUIZ_SIZE) }
            QuizScreen(
                title = "Сектор → эмитент",
                promptPrefix = "Какой эмитент относится к этому сектору?",
                questions = questions,
                onBack = { screen = Screen.Home },
                isLearned = store::isLearned,
                onCorrect = { store.markCorrect(it, DIR_SECTOR_TO_ISSUER) },
                onFinish = { score, total, mistakes ->
                    screen = Screen.Result(
                        "Сектор → эмитент", score, total, mistakes
                    ) { screen = Screen.QuizSector }
                }
            )
        }

        Screen.Match -> {
            val items = remember { buildMatchRound(sectors, MATCH_SIZE) }
            MatchScreen(
                items = items,
                onBack = { screen = Screen.Home },
                onRestart = { screen = Screen.Match },
                onHome = { screen = Screen.Home }
            )
        }

        Screen.Flashcards -> {
            val items = remember { buildDeck(sectors, DECK_SIZE) }
            FlashcardsScreen(
                items = items,
                onBack = { screen = Screen.Home },
                onExit = { screen = Screen.Home }
            )
        }

        Screen.TheoryMenu -> TheoryMenuScreen(
            best = theoryBest,
            onBack = { screen = Screen.Home },
            onStart = { topic, count, label ->
                screen = Screen.TheorySession(topic, count, label)
            }
        )

        is Screen.TheorySession -> {
            val questions = remember { buildTheoryQuiz(s.count, s.topic) }
            QuizScreen(
                title = s.label,
                promptPrefix = "Выберите один вариант ответа",
                questions = questions,
                onBack = { screen = Screen.TheoryMenu },
                isLearned = { false },
                onCorrect = {},
                onFinish = { score, total, mistakes ->
                    store.recordTheoryResult(score, total)
                    screen = Screen.Result(s.label, score, total, mistakes) {
                        screen = Screen.TheorySession(s.topic, s.count, s.label)
                    }
                }
            )
        }

        Screen.OfzMenu -> OfzMenuScreen(
            best = ofzBest,
            onBack = { screen = Screen.Home },
            onReference = { screen = Screen.OfzReference },
            onStart = { mode, category, count, label ->
                screen = Screen.OfzSession(mode, category, count, label)
            }
        )

        Screen.OfzReference -> OfzReferenceScreen(onBack = { screen = Screen.OfzMenu })

        is Screen.OfzSession -> {
            val questions = remember {
                when (s.mode) {
                    OfzMode.CODES -> buildOfzCodeQuiz()
                    OfzMode.TICKERS -> buildOfzTickerQuiz()
                    OfzMode.BANK -> buildOfzQuiz(s.count, s.category)
                }
            }
            QuizScreen(
                title = s.label,
                promptPrefix = when (s.mode) {
                    OfzMode.CODES -> "Что означает этот код?"
                    OfzMode.TICKERS -> "К какому виду относится выпуск?"
                    OfzMode.BANK -> "Выберите один вариант ответа"
                },
                questions = questions,
                onBack = { screen = Screen.OfzMenu },
                isLearned = { false },
                onCorrect = {},
                onFinish = { score, total, mistakes ->
                    store.recordOfzResult(score, total)
                    screen = Screen.Result(s.label, score, total, mistakes) {
                        screen = Screen.OfzSession(s.mode, s.category, s.count, s.label)
                    }
                }
            )
        }

        is Screen.Result -> ResultScreen(
            title = s.title,
            score = s.score,
            total = s.total,
            mistakes = s.mistakes,
            onRestart = s.restart,
            onHome = { screen = Screen.Home }
        )
    }
}