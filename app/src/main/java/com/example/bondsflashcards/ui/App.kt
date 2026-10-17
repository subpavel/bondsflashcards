package com.example.bondsflashcards.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.bondsflashcards.data.DIR_ISSUER_TO_SECTOR
import com.example.bondsflashcards.data.DIR_SECTOR_TO_ISSUER
import com.example.bondsflashcards.data.CurrencyMode
import com.example.bondsflashcards.data.GoldMode
import com.example.bondsflashcards.data.LinkerMode
import com.example.bondsflashcards.data.LearningStore
import com.example.bondsflashcards.data.Mistake
import com.example.bondsflashcards.data.OfzMode
import com.example.bondsflashcards.data.ReportMode
import com.example.bondsflashcards.data.VdoMode
import com.example.bondsflashcards.data.buildCurrencyKindDrill
import com.example.bondsflashcards.data.buildCurrencyMechanismDrill
import com.example.bondsflashcards.data.buildCurrencyQuiz
import com.example.bondsflashcards.data.buildDeck
import com.example.bondsflashcards.data.buildGoldInstrumentDrill
import com.example.bondsflashcards.data.buildGoldMechanismDrill
import com.example.bondsflashcards.data.buildGoldQuiz
import com.example.bondsflashcards.data.buildIssuerSectorQuiz
import com.example.bondsflashcards.data.buildLinkerKindDrill
import com.example.bondsflashcards.data.buildLinkerMechanismDrill
import com.example.bondsflashcards.data.buildLinkerQuiz
import com.example.bondsflashcards.data.buildMatchRound
import com.example.bondsflashcards.data.buildOfzCodeQuiz
import com.example.bondsflashcards.data.buildOfzIssueCards
import com.example.bondsflashcards.data.buildOfzQuiz
import com.example.bondsflashcards.data.buildOfzTickerQuiz
import com.example.bondsflashcards.data.buildReportQuiz
import com.example.bondsflashcards.data.buildReportRatioDrill
import com.example.bondsflashcards.data.buildReportStandardDrill
import com.example.bondsflashcards.data.buildReportTermDrill
import com.example.bondsflashcards.data.buildSectorIssuerQuiz
import com.example.bondsflashcards.data.buildTheoryQuiz
import com.example.bondsflashcards.data.buildVdoMechanismDrill
import com.example.bondsflashcards.data.buildVdoQuiz
import com.example.bondsflashcards.data.buildVdoRatingDrill
import com.example.bondsflashcards.data.loadSectors
import com.example.bondsflashcards.data.ofzIssueGroups
import com.example.bondsflashcards.data.reportLearningGroups

private const val QUIZ_SIZE = 10
private const val MATCH_SIZE = 5
private const val DECK_SIZE = 12

sealed interface Screen {
    data object Home : Screen
    data object Progress : Screen
    data object Browse : Screen
    data object SectorTraining : Screen
    data object QuizIssuer : Screen
    data object QuizSector : Screen
    data object Match : Screen
    data object EmitterCards : Screen
    data object OfzCards : Screen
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
    data object VdoMenu : Screen
    data object VdoReference : Screen
    data class VdoSession(
        val mode: VdoMode,
        val category: String?,
        val count: Int,
        val label: String,
    ) : Screen
    data object ReportMenu : Screen
    data object ReportReference : Screen
    data class ReportSession(
        val mode: ReportMode,
        val category: String?,
        val count: Int,
        val label: String,
    ) : Screen
    data object CurrencyMenu : Screen
    data object CurrencyReference : Screen
    data class CurrencySession(
        val mode: CurrencyMode,
        val category: String?,
        val count: Int,
        val label: String,
    ) : Screen
    data object GoldMenu : Screen
    data object GoldReference : Screen
    data class GoldSession(
        val mode: GoldMode,
        val category: String?,
        val count: Int,
        val label: String,
    ) : Screen
    data object LinkerMenu : Screen
    data object LinkerReference : Screen
    data class LinkerSession(
        val mode: LinkerMode,
        val category: String?,
        val count: Int,
        val label: String,
    ) : Screen
    data class Result(
        val title: String,
        val score: Int,
        val total: Int,
        val mistakes: List<Mistake>,
        val xpGained: Int = 0,
        val restart: () -> Unit,
    ) : Screen
}

@Composable
fun BondsFlashCardsApp() {
    val context = LocalContext.current
    // Сектора эмитентов, выпуски ОФЗ и группы по отчётности: и обучение, и тесты, и карточки.
    val sectors = remember { context.loadSectors() + ofzIssueGroups() + reportLearningGroups() }
    val store = remember { LearningStore(context) }
    val flags by store.flags.collectAsState()
    var screen by remember { mutableStateOf<Screen>(Screen.Home) }

    val totalCount = sectors.sumOf { it.issuers.size }
    val learnedCount = sectors.sumOf { sector -> sector.issuers.count { store.isLearned(it) } }
    val learnedNames = remember(flags) { store.learnedNames() }
    val theoryBest by store.theoryBest.collectAsState()
    val ofzBest by store.ofzBest.collectAsState()
    val vdoBest by store.vdoBest.collectAsState()
    val reportBest by store.reportBest.collectAsState()
    val currencyBest by store.currencyBest.collectAsState()
    val goldBest by store.goldBest.collectAsState()
    val linkerBest by store.linkerBest.collectAsState()
    val player by store.player.collectAsState()

    // Ежедневный опыт и серия дней: начисляются один раз при заходе в приложение.
    LaunchedEffect(Unit) { store.registerVisit() }

    CompositionLocalProvider(
        LocalPlayerLevel provides player.playerLevel,
        LocalOnLevelClick provides { screen = Screen.Progress }
    ) {
    AnimatedContent(
        targetState = screen,
        transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
        label = "screen"
    ) { s ->
    when (s) {
        Screen.Progress -> ProgressScreen(player = player, onBack = { screen = Screen.Home })
        Screen.Home -> HomeScreen(
            sectorCount = sectors.size,
            totalCount = totalCount,
            learnedCount = learnedCount,
            theoryBest = theoryBest,
            ofzBest = ofzBest,
            vdoBest = vdoBest,
            reportBest = reportBest,
            currencyBest = currencyBest,
            goldBest = goldBest,
            linkerBest = linkerBest,
            player = player,
            onBrowse = { screen = Screen.Browse },
            onSectorTraining = { screen = Screen.SectorTraining },
            onTheory = { screen = Screen.TheoryMenu },
            onOfz = { screen = Screen.OfzMenu },
            onVdo = { screen = Screen.VdoMenu },
            onReport = { screen = Screen.ReportMenu },
            onCurrency = { screen = Screen.CurrencyMenu },
            onGold = { screen = Screen.GoldMenu },
            onLinker = { screen = Screen.LinkerMenu },
            onEmitterCards = { screen = Screen.EmitterCards },
            onOfzCards = { screen = Screen.OfzCards }
        )

        Screen.Browse -> BrowseScreen(
            sectors = sectors,
            learned = learnedNames,
            onBack = { screen = Screen.Home }
        )

        Screen.SectorTraining -> SectorTrainMenuScreen(
            learnedCount = learnedCount,
            totalCount = totalCount,
            onBack = { screen = Screen.Home },
            onQuizIssuer = { screen = Screen.QuizIssuer },
            onQuizSector = { screen = Screen.QuizSector },
            onMatch = { screen = Screen.Match }
        )

        Screen.QuizIssuer -> {
            val questions = remember { buildIssuerSectorQuiz(sectors, QUIZ_SIZE) }
            QuizScreen(
                title = "Эмитент → сектор",
                promptPrefix = "К какому сектору относится эмитент?",
                questions = questions,
                onBack = { screen = Screen.SectorTraining },
                isLearned = store::isLearned,
                onCorrect = { store.markCorrect(it, DIR_ISSUER_TO_SECTOR) },
                onFinish = { score, total, mistakes ->
                    val gained = store.awardQuiz(score, total)
                    screen = Screen.Result(
                        "Эмитент → сектор", score, total, mistakes, xpGained = gained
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
                onBack = { screen = Screen.SectorTraining },
                isLearned = store::isLearned,
                onCorrect = { store.markCorrect(it, DIR_SECTOR_TO_ISSUER) },
                onFinish = { score, total, mistakes ->
                    val gained = store.awardQuiz(score, total)
                    screen = Screen.Result(
                        "Сектор → эмитент", score, total, mistakes, xpGained = gained
                    ) { screen = Screen.QuizSector }
                }
            )
        }

        Screen.Match -> {
            val items = remember { buildMatchRound(sectors, MATCH_SIZE) }
            MatchScreen(
                items = items,
                onBack = { screen = Screen.SectorTraining },
                onRestart = { screen = Screen.Match },
                onHome = { screen = Screen.Home },
                onComplete = { attempts, pairs -> store.awardMatch(attempts, pairs) }
            )
        }

        Screen.EmitterCards -> {
            val questions = remember { buildIssuerSectorQuiz(sectors, DECK_SIZE) }
            TapCardsScreen(
                title = "Флеш-карты: эмитенты",
                questions = questions,
                onBack = { screen = Screen.Home },
                onFinish = { score, total, mistakes ->
                    screen = Screen.Result(
                        "Флеш-карты: эмитенты", score, total, mistakes,
                        xpGained = store.awardCards(score, total)
                    ) {
                        screen = Screen.EmitterCards
                    }
                }
            )
        }

        Screen.OfzCards -> {
            val questions = remember { buildOfzIssueCards(DECK_SIZE) }
            TapCardsScreen(
                title = "Флеш-карты: ОФЗ",
                questions = questions,
                onBack = { screen = Screen.Home },
                onFinish = { score, total, mistakes ->
                    screen = Screen.Result(
                        "Флеш-карты: ОФЗ", score, total, mistakes,
                        xpGained = store.awardCards(score, total)
                    ) {
                        screen = Screen.OfzCards
                    }
                }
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
                    val gained = store.awardQuiz(score, total)
                    store.recordTheoryResult(score, total)
                    screen = Screen.Result(s.label, score, total, mistakes, xpGained = gained) {
                        screen = Screen.TheorySession(s.topic, s.count, s.label)
                    }
                }
            )
        }

        Screen.OfzMenu -> OfzMenuScreen(
            best = ofzBest,
            onBack = { screen = Screen.Home },
            onReference = { screen = Screen.OfzReference },
            onCards = { screen = Screen.OfzCards },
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
                    val gained = store.awardQuiz(score, total)
                    store.recordOfzResult(score, total)
                    screen = Screen.Result(s.label, score, total, mistakes, xpGained = gained) {
                        screen = Screen.OfzSession(s.mode, s.category, s.count, s.label)
                    }
                }
            )
        }

        Screen.VdoMenu -> VdoMenuScreen(
            best = vdoBest,
            onBack = { screen = Screen.Home },
            onReference = { screen = Screen.VdoReference },
            onStart = { mode, category, count, label ->
                screen = Screen.VdoSession(mode, category, count, label)
            }
        )

        Screen.VdoReference -> VdoReferenceScreen(onBack = { screen = Screen.VdoMenu })

        is Screen.VdoSession -> {
            val questions = remember {
                when (s.mode) {
                    VdoMode.RATINGS -> buildVdoRatingDrill()
                    VdoMode.MECHANISMS -> buildVdoMechanismDrill()
                    VdoMode.BANK -> buildVdoQuiz(s.count, s.category)
                }
            }
            QuizScreen(
                title = s.label,
                promptPrefix = when (s.mode) {
                    VdoMode.RATINGS -> "К какой категории относится рейтинг?"
                    VdoMode.MECHANISMS -> "Что это значит для инвестора?"
                    VdoMode.BANK -> "Выберите один вариант ответа"
                },
                questions = questions,
                onBack = { screen = Screen.VdoMenu },
                isLearned = { false },
                onCorrect = {},
                onFinish = { score, total, mistakes ->
                    val gained = store.awardQuiz(score, total)
                    store.recordVdoResult(score, total)
                    screen = Screen.Result(s.label, score, total, mistakes, xpGained = gained) {
                        screen = Screen.VdoSession(s.mode, s.category, s.count, s.label)
                    }
                }
            )
        }

        Screen.ReportMenu -> ReportMenuScreen(
            best = reportBest,
            onBack = { screen = Screen.Home },
            onReference = { screen = Screen.ReportReference },
            onStart = { mode, category, count, label ->
                screen = Screen.ReportSession(mode, category, count, label)
            }
        )

        Screen.ReportReference -> ReportReferenceScreen(onBack = { screen = Screen.ReportMenu })

        is Screen.ReportSession -> {
            val questions = remember {
                when (s.mode) {
                    ReportMode.TERMS -> buildReportTermDrill()
                    ReportMode.RATIOS -> buildReportRatioDrill()
                    ReportMode.STANDARDS -> buildReportStandardDrill()
                    ReportMode.BANK -> buildReportQuiz(s.count, s.category)
                }
            }
            QuizScreen(
                title = s.label,
                promptPrefix = when (s.mode) {
                    ReportMode.TERMS -> "Что означает этот термин?"
                    ReportMode.RATIOS -> "Как считается этот показатель?"
                    ReportMode.STANDARDS -> "Что регулирует этот стандарт?"
                    ReportMode.BANK -> "Выберите один вариант ответа"
                },
                questions = questions,
                onBack = { screen = Screen.ReportMenu },
                isLearned = { false },
                onCorrect = {},
                onFinish = { score, total, mistakes ->
                    val gained = store.awardQuiz(score, total)
                    store.recordReportResult(score, total)
                    screen = Screen.Result(s.label, score, total, mistakes, xpGained = gained) {
                        screen = Screen.ReportSession(s.mode, s.category, s.count, s.label)
                    }
                }
            )
        }

        Screen.CurrencyMenu -> CurrencyMenuScreen(
            best = currencyBest,
            onBack = { screen = Screen.Home },
            onReference = { screen = Screen.CurrencyReference },
            onStart = { mode, category, count, label ->
                screen = Screen.CurrencySession(mode, category, count, label)
            }
        )

        Screen.CurrencyReference -> CurrencyReferenceScreen(
            onBack = { screen = Screen.CurrencyMenu }
        )

        is Screen.CurrencySession -> {
            val questions = remember {
                when (s.mode) {
                    CurrencyMode.KINDS -> buildCurrencyKindDrill()
                    CurrencyMode.MECHANISMS -> buildCurrencyMechanismDrill()
                    CurrencyMode.BANK -> buildCurrencyQuiz(s.count, s.category)
                }
            }
            QuizScreen(
                title = s.label,
                promptPrefix = when (s.mode) {
                    CurrencyMode.KINDS -> "Как этот вид бумаги платит?"
                    CurrencyMode.MECHANISMS -> "Что означает это условие?"
                    CurrencyMode.BANK -> "Выберите один вариант ответа"
                },
                questions = questions,
                onBack = { screen = Screen.CurrencyMenu },
                isLearned = { false },
                onCorrect = {},
                onFinish = { score, total, mistakes ->
                    val gained = store.awardQuiz(score, total)
                    store.recordCurrencyResult(score, total)
                    screen = Screen.Result(s.label, score, total, mistakes, xpGained = gained) {
                        screen = Screen.CurrencySession(s.mode, s.category, s.count, s.label)
                    }
                }
            )
        }

        Screen.GoldMenu -> GoldMenuScreen(
            best = goldBest,
            onBack = { screen = Screen.Home },
            onReference = { screen = Screen.GoldReference },
            onStart = { mode, category, count, label ->
                screen = Screen.GoldSession(mode, category, count, label)
            }
        )

        Screen.GoldReference -> GoldReferenceScreen(onBack = { screen = Screen.GoldMenu })

        is Screen.GoldSession -> {
            val questions = remember {
                when (s.mode) {
                    GoldMode.INSTRUMENTS -> buildGoldInstrumentDrill()
                    GoldMode.MECHANISMS -> buildGoldMechanismDrill()
                    GoldMode.BANK -> buildGoldQuiz(s.count, s.category)
                }
            }
            QuizScreen(
                title = s.label,
                promptPrefix = when (s.mode) {
                    GoldMode.INSTRUMENTS -> "Как работает этот инструмент?"
                    GoldMode.MECHANISMS -> "Что означает этот термин?"
                    GoldMode.BANK -> "Выберите один вариант ответа"
                },
                questions = questions,
                onBack = { screen = Screen.GoldMenu },
                isLearned = { false },
                onCorrect = {},
                onFinish = { score, total, mistakes ->
                    val gained = store.awardQuiz(score, total)
                    store.recordGoldResult(score, total)
                    screen = Screen.Result(s.label, score, total, mistakes, xpGained = gained) {
                        screen = Screen.GoldSession(s.mode, s.category, s.count, s.label)
                    }
                }
            )
        }

        Screen.LinkerMenu -> LinkerMenuScreen(
            best = linkerBest,
            onBack = { screen = Screen.Home },
            onReference = { screen = Screen.LinkerReference },
            onStart = { mode, category, count, label ->
                screen = Screen.LinkerSession(mode, category, count, label)
            }
        )

        Screen.LinkerReference -> LinkerReferenceScreen(
            onBack = { screen = Screen.LinkerMenu }
        )

        is Screen.LinkerSession -> {
            val questions = remember {
                when (s.mode) {
                    LinkerMode.KINDS -> buildLinkerKindDrill()
                    LinkerMode.MECHANISMS -> buildLinkerMechanismDrill()
                    LinkerMode.BANK -> buildLinkerQuiz(s.count, s.category)
                }
            }
            QuizScreen(
                title = s.label,
                promptPrefix = when (s.mode) {
                    LinkerMode.KINDS -> "К чему привязан номинал?"
                    LinkerMode.MECHANISMS -> "Что означает этот термин?"
                    LinkerMode.BANK -> "Выберите один вариант ответа"
                },
                questions = questions,
                onBack = { screen = Screen.LinkerMenu },
                isLearned = { false },
                onCorrect = {},
                onFinish = { score, total, mistakes ->
                    val gained = store.awardQuiz(score, total)
                    store.recordLinkerResult(score, total)
                    screen = Screen.Result(s.label, score, total, mistakes, xpGained = gained) {
                        screen = Screen.LinkerSession(s.mode, s.category, s.count, s.label)
                    }
                }
            )
        }

        is Screen.Result -> ResultScreen(
            title = s.title,
            score = s.score,
            total = s.total,
            mistakes = s.mistakes,
            xpGained = s.xpGained,
            onRestart = s.restart,
            onHome = { screen = Screen.Home }
        )
    }
    }
    }
}