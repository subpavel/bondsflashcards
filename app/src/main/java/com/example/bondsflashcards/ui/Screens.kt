package com.example.bondsflashcards.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.bondsflashcards.data.CURRENCY_QUICK_COUNT
import com.example.bondsflashcards.data.CurrencyMode
import com.example.bondsflashcards.data.GOLD_QUICK_COUNT
import com.example.bondsflashcards.data.GoldMode
import com.example.bondsflashcards.data.LINKER_QUICK_COUNT
import com.example.bondsflashcards.data.LinkerMode
import com.example.bondsflashcards.data.MatchItem
import com.example.bondsflashcards.data.Mistake
import com.example.bondsflashcards.data.NO_RESULT
import com.example.bondsflashcards.data.OFZ_QUICK_COUNT
import com.example.bondsflashcards.data.OfzMode
import com.example.bondsflashcards.data.PlayerState
import com.example.bondsflashcards.data.Question
import com.example.bondsflashcards.data.REPORT_QUICK_COUNT
import com.example.bondsflashcards.data.ReportMode
import com.example.bondsflashcards.data.Sector
import com.example.bondsflashcards.data.THEORY_QUICK_COUNT
import com.example.bondsflashcards.data.VDO_QUICK_COUNT
import com.example.bondsflashcards.data.VdoMode
import com.example.bondsflashcards.data.currencyCategorySizes
import com.example.bondsflashcards.data.currencyKinds
import com.example.bondsflashcards.data.currencyMechanisms
import com.example.bondsflashcards.data.currencyQuestions
import com.example.bondsflashcards.data.currencyTopics
import com.example.bondsflashcards.data.goldCategorySizes
import com.example.bondsflashcards.data.goldInstruments
import com.example.bondsflashcards.data.goldMechanisms
import com.example.bondsflashcards.data.goldQuestions
import com.example.bondsflashcards.data.goldTopics
import com.example.bondsflashcards.data.levelTitle
import com.example.bondsflashcards.data.linkerCategorySizes
import com.example.bondsflashcards.data.linkerKinds
import com.example.bondsflashcards.data.linkerMechanisms
import com.example.bondsflashcards.data.linkerQuestions
import com.example.bondsflashcards.data.linkerTopics
import com.example.bondsflashcards.data.veb58Case
import com.example.bondsflashcards.data.ofzCategorySizes
import com.example.bondsflashcards.data.ofzIssues
import com.example.bondsflashcards.data.ofzKinds
import com.example.bondsflashcards.data.ofzQuestions
import com.example.bondsflashcards.data.ofzTenors
import com.example.bondsflashcards.data.reportCategorySizes
import com.example.bondsflashcards.data.reportQuestions
import com.example.bondsflashcards.data.reportRatios
import com.example.bondsflashcards.data.reportStandards
import com.example.bondsflashcards.data.reportTerms
import com.example.bondsflashcards.data.reportTopics
import com.example.bondsflashcards.data.theoryQuestions
import com.example.bondsflashcards.data.theoryTopicSizes
import com.example.bondsflashcards.data.vdoCategorySizes
import com.example.bondsflashcards.data.vdoMechanisms
import com.example.bondsflashcards.data.vdoQuestions
import com.example.bondsflashcards.data.vdoRatings
import com.example.bondsflashcards.data.vdoTopics
import com.example.bondsflashcards.data.xpRules
import com.example.bondsflashcards.data.xpToReachLevel
import com.example.bondsflashcards.ui.icons.AppIcons
import com.example.bondsflashcards.ui.theme.LocalAppColors
import com.example.bondsflashcards.ui.theme.heroBrush
import kotlinx.coroutines.delay

/** Сколько держится подсветка ответа во флеш-карточках перед автопереходом. */
private const val CARD_REVEAL_CORRECT_MS = 1200L
private const val CARD_REVEAL_WRONG_MS = 2600L

/** Единый вертикальный ритм списков. */
private val ScreenPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp)

// ————————————————————————————— Главный экран —————————————————————————————

@Composable
fun HomeScreen(
    sectorCount: Int,
    totalCount: Int,
    learnedCount: Int,
    theoryBest: Int,
    ofzBest: Int,
    vdoBest: Int,
    reportBest: Int,
    currencyBest: Int,
    goldBest: Int,
    linkerBest: Int,
    player: PlayerState,
    onBrowse: () -> Unit,
    onSectorTraining: () -> Unit,
    onTheory: () -> Unit,
    onOfz: () -> Unit,
    onVdo: () -> Unit,
    onReport: () -> Unit,
    onCurrency: () -> Unit,
    onGold: () -> Unit,
    onLinker: () -> Unit,
    onEmitterCards: () -> Unit,
    onOfzCards: () -> Unit,
    onDailyLesson: (() -> Unit)? = null,
    dailyTitle: String = "Урок дня",
    dailyCompleted: Boolean = false,
    dailyStageProgress: List<Triple<String, Int, Int>> = emptyList(),
) {
    val colors = LocalAppColors.current
    AppScaffold(title = "Тренажёр облигаций") { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = ScreenPadding,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (onDailyLesson != null) {
                item { SectionHeader("Ваш учебный маршрут") }
                item {
                    if (dailyCompleted) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = colors.successContainer,
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(AppIcons.CheckCircle, contentDescription = null, tint = colors.onSuccessContainer)
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text("Урок дня выполнен!", style = MaterialTheme.typography.titleMedium, color = colors.onSuccessContainer)
                                    Text("Продолжите завтра или закрепите знания в свободной практике.", style = MaterialTheme.typography.bodySmall, color = colors.onSuccessContainer)
                                }
                            }
                        }
                    } else {
                        MenuCard(
                            title = "Урок дня: $dailyTitle",
                            description = "Около 10 минут · вопросы и повторение · пояснения после ответов",
                            icon = AppIcons.Star,
                            tint = colors.theory,
                            tintContainer = colors.theoryContainer,
                            onClick = onDailyLesson,
                        )
                    }
                }
                if (dailyStageProgress.isNotEmpty()) item {
                    GroupedRowsCard(
                        items = dailyStageProgress.map { (name, learned, total) ->
                            GroupedItem(name, "$learned/$total", highlighted = learned < total && name == dailyTitle) {}
                        },
                        clickable = false,
                    )
                    Text("Вопросы с верным ответом. Закрепление проверяется позже по графику повторений.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            item {
                HeroCard(
                    learned = learnedCount,
                    total = totalCount,
                    sectors = sectorCount,
                    player = player,
                )
            }

            item { SectionHeader("Обучение") }
            item {
                MenuCard(
                    title = "Все сектора и эмитенты",
                    description = "Справочник компаний по отраслям",
                    icon = AppIcons.Grid,
                    tint = colors.sector,
                    tintContainer = colors.sectorContainer,
                    onClick = onBrowse,
                )
            }

            item { SectionHeader("Свободная практика") }
            item {
                MenuCard(
                    title = "ОФЗ",
                    description = "Фиксы, флоатеры, линкеры, амортизация, юаневые. " +
                        "${ofzQuestions.size} вопросов, коды и тикеры",
                    icon = AppIcons.Document,
                    tint = colors.ofz,
                    tintContainer = colors.ofzContainer,
                    best = ofzBest.takeIf { it != NO_RESULT },
                    onClick = onOfz,
                )
            }
            item {
                MenuCard(
                    title = "ВДО",
                    description = "Высокодоходные облигации: рейтинги, структура, защита, риски. " +
                        "${vdoQuestions.size} вопросов",
                    icon = AppIcons.Shield,
                    tint = colors.vdo,
                    tintContainer = colors.vdoContainer,
                    best = vdoBest.takeIf { it != NO_RESULT },
                    onClick = onVdo,
                )
            }
            item {
                MenuCard(
                    title = "Валютные облигации",
                    description = "Замещающие, юаневые и юаневые ОФЗ. " +
                        "${currencyQuestions.size} вопросов о курсе и расчётах",
                    icon = AppIcons.Globe,
                    tint = colors.currency,
                    tintContainer = colors.currencyContainer,
                    best = currencyBest.takeIf { it != NO_RESULT },
                    onClick = onCurrency,
                )
            }
            item {
                MenuCard(
                    title = "Золотые облигации",
                    description = "Номинал в граммах, купон и цена металла. " +
                        "${goldQuestions.size} вопросов",
                    icon = AppIcons.Ingots,
                    tint = colors.gold,
                    tintContainer = colors.goldContainer,
                    best = goldBest.takeIf { it != NO_RESULT },
                    onClick = onGold,
                )
            }
            item {
                MenuCard(
                    title = "Линкеры",
                    description = "ОФЗ-ИН и ВЭБ-58: номинал растёт с инфляцией. " +
                        "${linkerQuestions.size} вопросов",
                    icon = AppIcons.TrendingUp,
                    tint = colors.linker,
                    tintContainer = colors.linkerContainer,
                    best = linkerBest.takeIf { it != NO_RESULT },
                    onClick = onLinker,
                )
            }
            item {
                MenuCard(
                    title = "МСФО и РСБУ",
                    description = "Формы, стандарты, коэффициенты, EBITDA, красные флаги. " +
                        "${reportQuestions.size} вопросов",
                    icon = AppIcons.Chart,
                    tint = colors.report,
                    tintContainer = colors.reportContainer,
                    best = reportBest.takeIf { it != NO_RESULT },
                    onClick = onReport,
                )
            }
            item {
                MenuCard(
                    title = "Эмитенты по секторам",
                    description = "Викторины и сопоставление пар",
                    icon = AppIcons.Grid,
                    tint = colors.sector,
                    tintContainer = colors.sectorContainer,
                    onClick = onSectorTraining,
                )
            }

            item { SectionHeader("Справочная теория") }
            item {
                MenuCard(
                    title = "Теория облигаций",
                    description = "Дюрация, доходность, налоги, оферты. По желанию, без XP",
                    icon = AppIcons.Book,
                    tint = colors.theory,
                    tintContainer = colors.theoryContainer,
                    onClick = onTheory,
                )
            }

            item { SectionHeader("Флеш-карты") }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FlashCardEntry(
                        title = "Эмитенты",
                        subtitle = "эмитент → сектор",
                        icon = AppIcons.Layers,
                        tint = colors.cards,
                        container = colors.cardsContainer,
                        onClick = onEmitterCards,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                    FlashCardEntry(
                        title = "ОФЗ",
                        subtitle = "выпуск → вид",
                        icon = AppIcons.Layers,
                        tint = colors.ofz,
                        container = colors.ofzContainer,
                        onClick = onOfzCards,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
            }
        }
    }
}

/** Верхняя карточка: сколько выучено, кольцо процента и серия дней. */
@Composable
private fun HeroCard(learned: Int, total: Int, sectors: Int, player: PlayerState) {
    val colors = LocalAppColors.current
    val percent = if (total == 0) 0 else learned * 100 / total
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(colors.heroBrush)
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "Выучено",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.82f)
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "$learned из $total",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    "$sectors ${plural(sectors, "сектор", "сектора", "секторов")} · " +
                        "$total ${plural(total, "позиция", "позиции", "позиций")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.78f)
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (player.streakDays > 0) {
                        InfoChip(
                            text = "Серия ${player.streakDays} ${plural(player.streakDays, "день", "дня", "дней")}",
                            container = Color.White.copy(alpha = 0.16f),
                            content = Color.White,
                            icon = AppIcons.Bolt,
                            iconSize = 12.dp,
                        )
                    }
                    InfoChip(
                        text = "+${player.todayXp} XP сегодня",
                        container = Color.White.copy(alpha = 0.16f),
                        content = Color.White,
                        icon = AppIcons.Star,
                        iconSize = 11.dp,
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            ProgressRing(
                progress = percent / 100f,
                modifier = Modifier.size(88.dp),
                strokeWidth = 9.dp,
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.24f),
            ) {
                Text(
                    "$percent%",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun FlashCardEntry(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    container: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PressableCard(
        onClick = onClick,
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceContainerHigh),
        contentPadding = 14.dp,
    ) {
        IconBadge(icon = icon, tint = tint, container = container, size = 36.dp, iconSize = 18.dp)
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        Spacer(Modifier.height(2.dp))
        Text(
            subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

// ————————————————————————————— Меню теории —————————————————————————————

/** Справочник по теории: можно открыть в любой момент, не требуется для уроков. */
@Composable
fun TheoryMenuScreen(
    best: Int,
    onBack: () -> Unit,
    onStart: (topic: String?, count: Int, label: String) -> Unit,
) {
    AppScaffold("Справочник по теории", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = ScreenPadding,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { IntroText("Откройте теорию, когда нужна подсказка. Это справочник, а не обязательный урок — опыт не начисляется.", best = NO_RESULT) }
            theoryQuestions.groupBy { it.topic }.forEach { (topic, questions) ->
                item { SectionHeader(topic) }
                items(questions) { question ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceContainerHigh),
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(question.prompt, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            Text(question.explanation, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

// ————————————————————————————— Меню ОФЗ —————————————————————————————

@Composable
fun OfzMenuScreen(
    best: Int,
    onBack: () -> Unit,
    onReference: () -> Unit,
    onCards: () -> Unit,
    onStart: (mode: OfzMode, category: String?, count: Int, label: String) -> Unit,
) {
    val colors = LocalAppColors.current
    val total = ofzQuestions.size
    AppScaffold("Тренировка по ОФЗ", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = ScreenPadding,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                IntroText(
                    "Фиксы (ПД), флоатеры (ПК), линкеры (ИН), амортизация (АД), исторические ФД " +
                        "и юаневые выпуски — плюс деление на короткие, средние и длинные.",
                    best = best,
                )
            }
            item { SectionHeader("Сначала разобраться") }
            item {
                MenuCard(
                    title = "Справочник видов ОФЗ",
                    description = "ПД, ПК, ИН, АД, ФД, ОФЗ-н, юаневые + срочность и реальные выпуски",
                    icon = AppIcons.Document,
                    tint = colors.ofz,
                    tintContainer = colors.ofzContainer,
                    onClick = onReference,
                )
            }
            item { SectionHeader("Тесты") }
            item {
                MenuCard(
                    title = "Все вопросы по ОФЗ",
                    description = "$total вопросов по всем темам",
                    icon = AppIcons.CheckCircle,
                    tint = colors.ofz,
                    tintContainer = colors.ofzContainer,
                    onClick = { onStart(OfzMode.BANK, null, total, "ОФЗ: все вопросы") },
                )
            }
            item {
                MenuCard(
                    title = "Быстрый тест",
                    description = "$OFZ_QUICK_COUNT случайных вопросов",
                    icon = AppIcons.Bolt,
                    tint = colors.ofz,
                    tintContainer = colors.ofzContainer,
                    onClick = { onStart(OfzMode.BANK, null, OFZ_QUICK_COUNT, "ОФЗ: быстрый тест") },
                )
            }
            item {
                MenuCard(
                    title = "Код → расшифровка",
                    description = "ОФЗ-ПД, ОФЗ-ПК, ОФЗ-ИН… — что означает каждый код",
                    icon = AppIcons.Document,
                    tint = colors.ofz,
                    tintContainer = colors.ofzContainer,
                    onClick = { onStart(OfzMode.CODES, null, 0, "ОФЗ: расшифровка кодов") },
                )
            }
            item {
                MenuCard(
                    title = "Тикер → вид ОФЗ",
                    description = "${ofzIssues.size} выпусков в обращении: 26248, 29016, 52002, 46020…",
                    icon = AppIcons.Chart,
                    tint = colors.ofz,
                    tintContainer = colors.ofzContainer,
                    onClick = { onStart(OfzMode.TICKERS, null, 0, "ОФЗ: тикер → вид") },
                )
            }
            item { SectionHeader("Флеш-карты") }
            item {
                MenuCard(
                    title = "Выпуск → вид ОФЗ",
                    description = "12 случайных выпусков: одно нажатие — и ответ",
                    icon = AppIcons.Layers,
                    tint = colors.cards,
                    tintContainer = colors.cardsContainer,
                    onClick = onCards,
                )
            }
            item { SectionHeader("По темам") }
            item {
                GroupedRowsCard(
                    items = ofzCategorySizes().map { (category, size) ->
                        GroupedItem(category, "$size вопр.") {
                            onStart(OfzMode.BANK, category, size, "ОФЗ: $category")
                        }
                    },
                )
            }
        }
    }
}

// ————————————————————————————— Справочник ОФЗ —————————————————————————————

@Composable
fun OfzReferenceScreen(onBack: () -> Unit) {
    val colors = LocalAppColors.current
    AppScaffold("Виды ОФЗ", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = ScreenPadding,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                IntroText(
                    "Данные Мосбиржи на октябрь 2026 года. Купон, номинал и дюрация — то, чем " +
                        "виды ОФЗ отличаются друг от друга.",
                    best = NO_RESULT,
                )
            }
            item { SectionHeader("Виды ОФЗ") }
            items(ofzKinds, key = { it.code }) { kind ->
                ReferenceCard(
                    badge = kind.code,
                    title = kind.title,
                    caption = kind.status,
                    summary = kind.summary,
                    tint = colors.ofz,
                    container = colors.ofzContainer,
                    fields = listOf(
                        "Тикеры" to kind.ticker,
                        "Купон" to kind.coupon,
                        "Номинал" to kind.nominal,
                        "Дюрация" to kind.duration,
                    ),
                    bullets = kind.details,
                )
            }
            item { SectionHeader("Срочность") }
            items(ofzTenors, key = { it.title }) { tenor ->
                ReferenceCard(
                    title = tenor.title,
                    caption = tenor.range,
                    summary = tenor.examples,
                    tint = colors.ofz,
                    container = colors.ofzContainer,
                    bullets = listOf(tenor.comment),
                )
            }
        }
    }
}

// ————————————————————————————— Меню ВДО —————————————————————————————

@Composable
fun VdoMenuScreen(
    best: Int,
    onBack: () -> Unit,
    onReference: () -> Unit,
    onStart: (mode: VdoMode, category: String?, count: Int, label: String) -> Unit,
) {
    val colors = LocalAppColors.current
    val total = vdoQuestions.size
    AppScaffold("Тренировка по ВДО", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = ScreenPadding,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                IntroText(
                    "Высокодоходные облигации: рейтинги от ruBBB- и ниже, структура выпуска, " +
                        "защита инвестора, красные флаги, доступ и налоги.",
                    best = best,
                )
            }
            item { SectionHeader("Сначала разобраться") }
            item {
                MenuCard(
                    title = "Справочник по ВДО",
                    description = "Определение, критерии, индексы, рейтинги, структура, риски и чек-лист",
                    icon = AppIcons.Document,
                    tint = colors.vdo,
                    tintContainer = colors.vdoContainer,
                    onClick = onReference,
                )
            }
            item { SectionHeader("Тесты") }
            item {
                MenuCard(
                    title = "Все вопросы по ВДО",
                    description = "$total вопросов по всем темам",
                    icon = AppIcons.CheckCircle,
                    tint = colors.vdo,
                    tintContainer = colors.vdoContainer,
                    onClick = { onStart(VdoMode.BANK, null, total, "ВДО: все вопросы") },
                )
            }
            item {
                MenuCard(
                    title = "Быстрый тест",
                    description = "$VDO_QUICK_COUNT случайных вопросов",
                    icon = AppIcons.Bolt,
                    tint = colors.vdo,
                    tintContainer = colors.vdoContainer,
                    onClick = { onStart(VdoMode.BANK, null, VDO_QUICK_COUNT, "ВДО: быстрый тест") },
                )
            }
            item {
                MenuCard(
                    title = "Рейтинг → категория",
                    description = "ruBBB-, ruBB+, ruB-, ruCCC, ruD — тренажёр по национальной шкале",
                    icon = AppIcons.Chart,
                    tint = colors.vdo,
                    tintContainer = colors.vdoContainer,
                    onClick = { onStart(VdoMode.RATINGS, null, 0, "ВДО: рейтинг → категория") },
                )
            }
            item {
                MenuCard(
                    title = "Условие выпуска → смысл",
                    description = "${vdoMechanisms.size} элементов структуры: оферты, ковенанты, " +
                        "поручительство, залог, амортизация",
                    icon = AppIcons.Shield,
                    tint = colors.vdo,
                    tintContainer = colors.vdoContainer,
                    onClick = { onStart(VdoMode.MECHANISMS, null, 0, "ВДО: условие → смысл") },
                )
            }
            item { SectionHeader("По темам") }
            item {
                GroupedRowsCard(
                    items = vdoCategorySizes().map { (category, size) ->
                        GroupedItem(category, "$size вопр.") {
                            onStart(VdoMode.BANK, category, size, "ВДО: $category")
                        }
                    },
                )
            }
        }
    }
}

// ————————————————————————————— Справочник ВДО —————————————————————————————

@Composable
fun VdoReferenceScreen(onBack: () -> Unit) {
    val colors = LocalAppColors.current
    AppScaffold("Справочник по ВДО", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = ScreenPadding,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                IntroText(
                    "Данные рынка — 2026 год. ВДО — сегмент повышенного кредитного риска: " +
                        "доходность здесь платят за риск, а не за надёжность.",
                    best = NO_RESULT,
                )
            }
            item { SectionHeader("Что нужно знать") }
            items(vdoTopics, key = { it.title }) { topic ->
                ReferenceCard(
                    title = topic.title,
                    summary = topic.summary,
                    bullets = topic.bullets,
                    tint = colors.vdo,
                    container = colors.vdoContainer,
                )
            }
            item { SectionHeader("Национальная шкала рейтингов") }
            items(vdoRatings, key = { it.code }) { rating ->
                ReferenceCard(
                    badge = rating.code,
                    title = rating.category,
                    summary = rating.meaning,
                    tint = colors.vdo,
                    container = colors.vdoContainer,
                )
            }
            item { SectionHeader("Структура выпуска и защита") }
            items(vdoMechanisms, key = { it.name }) { mechanism ->
                ReferenceCard(
                    title = mechanism.name,
                    summary = mechanism.meaning,
                    bullets = listOf(mechanism.note),
                    tint = colors.vdo,
                    container = colors.vdoContainer,
                )
            }
        }
    }
}

// ————————————————————————————— Меню отчётности —————————————————————————————

@Composable
fun ReportMenuScreen(
    best: Int,
    onBack: () -> Unit,
    onReference: () -> Unit,
    onStart: (mode: ReportMode, category: String?, count: Int, label: String) -> Unit,
) {
    val colors = LocalAppColors.current
    val total = reportQuestions.size
    AppScaffold("МСФО и РСБУ", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = ScreenPadding,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                IntroText(
                    "Отчётность для кредитного анализа: формы и стандарты МСФО, РСБУ и ФСБУ, " +
                        "различия между ними, коэффициенты, EBITDA и красные флаги.",
                    best = best,
                )
            }
            item { SectionHeader("Сначала разобраться") }
            item {
                MenuCard(
                    title = "Справочник по отчётности",
                    description = "12 разделов: состав отчётности, различия МСФО и РСБУ, ФСБУ, " +
                        "метрики, EBITDA, красные флаги",
                    icon = AppIcons.Document,
                    tint = colors.report,
                    tintContainer = colors.reportContainer,
                    onClick = onReference,
                )
            }
            item { SectionHeader("Тесты") }
            item {
                MenuCard(
                    title = "Все вопросы по отчётности",
                    description = "$total вопросов по всем темам",
                    icon = AppIcons.CheckCircle,
                    tint = colors.report,
                    tintContainer = colors.reportContainer,
                    onClick = { onStart(ReportMode.BANK, null, total, "Отчётность: все вопросы") },
                )
            }
            item {
                MenuCard(
                    title = "Быстрый тест",
                    description = "$REPORT_QUICK_COUNT случайных вопросов",
                    icon = AppIcons.Bolt,
                    tint = colors.report,
                    tintContainer = colors.reportContainer,
                    onClick = { onStart(ReportMode.BANK, null, REPORT_QUICK_COUNT, "Отчётность: быстрый тест") },
                )
            }
            item {
                MenuCard(
                    title = "Термин → смысл",
                    description = "${reportTerms.size} терминов: EBITDA, чистый долг, CFO, FCF, " +
                        "оборотный капитал…",
                    icon = AppIcons.Book,
                    tint = colors.report,
                    tintContainer = colors.reportContainer,
                    onClick = { onStart(ReportMode.TERMS, null, 0, "Отчётность: термин → смысл") },
                )
            }
            item {
                MenuCard(
                    title = "Коэффициент → формула",
                    description = "${reportRatios.size} коэффициентов: долговая нагрузка, покрытие, " +
                        "ликвидность",
                    icon = AppIcons.Chart,
                    tint = colors.report,
                    tintContainer = colors.reportContainer,
                    onClick = { onStart(ReportMode.RATIOS, null, 0, "Отчётность: коэффициент → формула") },
                )
            }
            item {
                MenuCard(
                    title = "Стандарт → о чём",
                    description = "${reportStandards.size} стандартов: IAS, IFRS, ФСБУ и ПБУ",
                    icon = AppIcons.Document,
                    tint = colors.report,
                    tintContainer = colors.reportContainer,
                    onClick = { onStart(ReportMode.STANDARDS, null, 0, "Отчётность: стандарт → о чём") },
                )
            }
            item { SectionHeader("По темам") }
            item {
                GroupedRowsCard(
                    items = reportCategorySizes().map { (category, size) ->
                        GroupedItem(category, "$size вопр.") {
                            onStart(ReportMode.BANK, category, size, "Отчётность: $category")
                        }
                    },
                )
            }
        }
    }
}

// ————————————————————————————— Справочник отчётности —————————————————————————————

@Composable
fun ReportReferenceScreen(onBack: () -> Unit) {
    val colors = LocalAppColors.current
    AppScaffold("Справочник: МСФО и РСБУ", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = ScreenPadding,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                IntroText(
                    "Как читать отчётность эмитента и где искать риск. Данные о стандартах и " +
                        "формах — по состоянию на 2026 год.",
                    best = NO_RESULT,
                )
            }
            item { SectionHeader("Разделы") }
            items(reportTopics, key = { it.title }) { topic ->
                ReferenceCard(
                    title = topic.title,
                    summary = topic.summary,
                    bullets = topic.bullets,
                    tint = colors.report,
                    container = colors.reportContainer,
                )
            }
            item { SectionHeader("Термины") }
            items(reportTerms, key = { it.term }) { term ->
                ReferenceCard(
                    badge = term.term,
                    summary = term.meaning,
                    bullets = listOf(term.note),
                    tint = colors.report,
                    container = colors.reportContainer,
                )
            }
            item { SectionHeader("Показатели и формулы") }
            items(reportRatios, key = { it.name }) { ratio ->
                ReferenceCard(
                    title = ratio.name,
                    summary = ratio.formula,
                    bullets = listOf(ratio.note),
                    tint = colors.report,
                    container = colors.reportContainer,
                )
            }
            item { SectionHeader("Стандарты: шпаргалка") }
            items(reportStandards, key = { it.code }) { standard ->
                ReferenceCard(
                    badge = standard.code,
                    summary = "${standard.topic}. ${standard.note}",
                    tint = colors.report,
                    container = colors.reportContainer,
                )
            }
        }
    }
}

// ————————————————————————————— Валютные облигации —————————————————————————————

@Composable
fun CurrencyMenuScreen(
    best: Int,
    onBack: () -> Unit,
    onReference: () -> Unit,
    onStart: (mode: CurrencyMode, category: String?, count: Int, label: String) -> Unit,
) {
    val colors = LocalAppColors.current
    val total = currencyQuestions.size
    SectionMenu(
        title = "Валютные облигации",
        intro = "Замещающие и юаневые выпуски, юаневые ОФЗ: как валютный долг работает " +
            "внутри России, откуда берётся рублёвый результат и где здесь риск.",
        best = best,
        accent = colors.currency,
        accentContainer = colors.currencyContainer,
        onBack = onBack,
        blocks = listOf(
            "Сначала разобраться" to listOf(
                MenuEntry(
                    title = "Справочник по валютным облигациям",
                    description = "Виды выпусков, механика расчётов, инфраструктура, риски и налоги",
                    icon = AppIcons.Document,
                    onClick = onReference,
                ),
            ),
            "Тесты" to listOf(
                MenuEntry(
                    title = "Все вопросы",
                    description = "$total вопросов по всем темам",
                    icon = AppIcons.CheckCircle,
                ) { onStart(CurrencyMode.BANK, null, total, "Валютные: все вопросы") },
                MenuEntry(
                    title = "Быстрый тест",
                    description = "$CURRENCY_QUICK_COUNT случайных вопросов",
                    icon = AppIcons.Bolt,
                ) { onStart(CurrencyMode.BANK, null, CURRENCY_QUICK_COUNT, "Валютные: быстрый тест") },
                MenuEntry(
                    title = "Вид бумаги → как платит",
                    description = "${currencyKinds.size} видов: замещающие, юаневые, юаневые ОФЗ, еврооблигации…",
                    icon = AppIcons.Globe,
                ) { onStart(CurrencyMode.KINDS, null, 0, "Валютные: виды бумаг") },
                MenuEntry(
                    title = "Условие → смысл",
                    description = "${currencyMechanisms.size} терминов: оговорка, расчёт по курсу ЦБ, замещение",
                    icon = AppIcons.Layers,
                ) { onStart(CurrencyMode.MECHANISMS, null, 0, "Валютные: термины") },
            ),
        ),
        categories = currencyCategorySizes(),
        onCategory = { category, size ->
            onStart(CurrencyMode.BANK, category, size, "Валютные: $category")
        },
    )
}

@Composable
fun CurrencyReferenceScreen(onBack: () -> Unit) {
    val colors = LocalAppColors.current
    AppScaffold("Валютные облигации", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = ScreenPadding,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                IntroText(
                    "Состояние рынка — 2026 год. Валютная облигация внутри России: номинал " +
                        "в валюте, выплаты по правилам выпуска, риск эмитента и курса.",
                    best = NO_RESULT,
                )
            }
            item { SectionHeader("Виды валютных бумаг") }
            items(currencyKinds, key = { it.code }) { kind ->
                ReferenceCard(
                    badge = kind.code,
                    title = kind.title,
                    caption = kind.status,
                    summary = kind.summary,
                    tint = colors.currency,
                    container = colors.currencyContainer,
                    fields = listOf(
                        "Номинал" to kind.nominal,
                        "Выплаты" to kind.payout,
                        "Риск" to kind.risk,
                    ),
                    bullets = kind.details,
                )
            }
            item { SectionHeader("Механика и инфраструктура") }
            items(currencyMechanisms, key = { it.name }) { mechanism ->
                ReferenceCard(
                    title = mechanism.name,
                    summary = mechanism.meaning,
                    bullets = listOf(mechanism.note),
                    tint = colors.currency,
                    container = colors.currencyContainer,
                )
            }
            item { SectionHeader("Что нужно знать") }
            items(currencyTopics, key = { it.title }) { topic ->
                ReferenceCard(
                    title = topic.title,
                    summary = topic.summary,
                    bullets = topic.bullets,
                    tint = colors.currency,
                    container = colors.currencyContainer,
                )
            }
        }
    }
}

// ————————————————————————————— Золотые облигации —————————————————————————————

@Composable
fun GoldMenuScreen(
    best: Int,
    onBack: () -> Unit,
    onReference: () -> Unit,
    onStart: (mode: GoldMode, category: String?, count: Int, label: String) -> Unit,
) {
    val colors = LocalAppColors.current
    val total = goldQuestions.size
    SectionMenu(
        title = "Золотые облигации",
        intro = "Бумаги с номиналом в граммах золота: купон, расчёт по цене Банка России и " +
            "честное сравнение с ОМС, слитками и фондами на золото.",
        best = best,
        accent = colors.gold,
        accentContainer = colors.goldContainer,
        onBack = onBack,
        blocks = listOf(
            "Сначала разобраться" to listOf(
                MenuEntry(
                    title = "Справочник по золотым облигациям",
                    description = "Механика номинала в граммах, эмитенты, риски и альтернативы",
                    icon = AppIcons.Document,
                    onClick = onReference,
                ),
            ),
            "Тесты" to listOf(
                MenuEntry(
                    title = "Все вопросы",
                    description = "$total вопросов по всем темам",
                    icon = AppIcons.CheckCircle,
                ) { onStart(GoldMode.BANK, null, total, "Золотые: все вопросы") },
                MenuEntry(
                    title = "Быстрый тест",
                    description = "$GOLD_QUICK_COUNT случайных вопросов",
                    icon = AppIcons.Bolt,
                ) { onStart(GoldMode.BANK, null, GOLD_QUICK_COUNT, "Золотые: быстрый тест") },
                MenuEntry(
                    title = "Инструмент → как работает",
                    description = "${goldInstruments.size} способов: облигации, ОМС, слитки, фонды, фьючерс…",
                    icon = AppIcons.Ingots,
                ) { onStart(GoldMode.INSTRUMENTS, null, 0, "Золотые: инструменты") },
                MenuEntry(
                    title = "Термин → смысл",
                    description = "${goldMechanisms.size} терминов: учётная цена ЦБ, номинал, купон, тест №6",
                    icon = AppIcons.Layers,
                ) { onStart(GoldMode.MECHANISMS, null, 0, "Золотые: термины") },
            ),
        ),
        categories = goldCategorySizes(),
        onCategory = { category, size ->
            onStart(GoldMode.BANK, category, size, "Золотые: $category")
        },
    )
}

@Composable
fun GoldReferenceScreen(onBack: () -> Unit) {
    val colors = LocalAppColors.current
    AppScaffold("Золотые облигации", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = ScreenPadding,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                IntroText(
                    "Состояние рынка — 2026 год. Номинал в граммах, купон в процентах от " +
                        "рублёвой стоимости и расчёт по учётной цене Банка России.",
                    best = NO_RESULT,
                )
            }
            item { SectionHeader("Способы вложиться в золото") }
            items(goldInstruments, key = { it.name }) { instrument ->
                ReferenceCard(
                    title = instrument.name,
                    caption = instrument.unit,
                    summary = instrument.mechanics,
                    tint = colors.gold,
                    container = colors.goldContainer,
                    fields = listOf("Издержки и риски" to instrument.costs),
                    bullets = listOf(instrument.note),
                )
            }
            item { SectionHeader("Термины и условия выпуска") }
            items(goldMechanisms, key = { it.name }) { mechanism ->
                ReferenceCard(
                    title = mechanism.name,
                    summary = mechanism.meaning,
                    bullets = listOf(mechanism.note),
                    tint = colors.gold,
                    container = colors.goldContainer,
                )
            }
            item { SectionHeader("Что нужно знать") }
            items(goldTopics, key = { it.title }) { topic ->
                ReferenceCard(
                    title = topic.title,
                    summary = topic.summary,
                    bullets = topic.bullets,
                    tint = colors.gold,
                    container = colors.goldContainer,
                )
            }
        }
    }
}

// ————————————————————————————— Линкеры —————————————————————————————

@Composable
fun LinkerMenuScreen(
    best: Int,
    onBack: () -> Unit,
    onReference: () -> Unit,
    onStart: (mode: LinkerMode, category: String?, count: Int, label: String) -> Unit,
) {
    val colors = LocalAppColors.current
    val total = linkerQuestions.size
    SectionMenu(
        title = "Линкеры",
        intro = "Облигации с индексируемым номиналом: ОФЗ-ИН с привязкой к инфляции, " +
            "ВЭБ-58 с привязкой к RUONIA — и как считать реальную доходность.",
        best = best,
        accent = colors.linker,
        accentContainer = colors.linkerContainer,
        onBack = onBack,
        blocks = listOf(
            "Сначала разобраться" to listOf(
                MenuEntry(
                    title = "Справочник по линкерам",
                    description = "ОФЗ-ИН, ВЭБ-58, мировая практика, реальная доходность и налоги",
                    icon = AppIcons.Document,
                    onClick = onReference,
                ),
            ),
            "Тесты" to listOf(
                MenuEntry(
                    title = "Все вопросы",
                    description = "$total вопросов по всем темам",
                    icon = AppIcons.CheckCircle,
                ) { onStart(LinkerMode.BANK, null, total, "Линкеры: все вопросы") },
                MenuEntry(
                    title = "Быстрый тест",
                    description = "$LINKER_QUICK_COUNT случайных вопросов",
                    icon = AppIcons.Bolt,
                ) { onStart(LinkerMode.BANK, null, LINKER_QUICK_COUNT, "Линкеры: быстрый тест") },
                MenuEntry(
                    title = "Вид линкера → индексация",
                    description = "${linkerKinds.size} вида: ОФЗ-ИН, RUONIA-линкер, корпоративный, мировой",
                    icon = AppIcons.TrendingUp,
                ) { onStart(LinkerMode.KINDS, null, 0, "Линкеры: виды") },
                MenuEntry(
                    title = "Термин → смысл",
                    description = "${linkerMechanisms.size} терминов: breakeven, лаг, реальная доходность",
                    icon = AppIcons.Layers,
                ) { onStart(LinkerMode.MECHANISMS, null, 0, "Линкеры: термины") },
            ),
        ),
        categories = linkerCategorySizes(),
        onCategory = { category, size ->
            onStart(LinkerMode.BANK, category, size, "Линкеры: $category")
        },
    )
}

@Composable
fun LinkerReferenceScreen(onBack: () -> Unit) {
    val colors = LocalAppColors.current
    AppScaffold("Линкеры", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = ScreenPadding,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                IntroText(
                    "Состояние рынка — 2026 год. Линкер — облигация, у которой номинал растёт " +
                        "вслед за индексом: инфляцией или ставкой денежного рынка.",
                    best = NO_RESULT,
                )
            }
            item { SectionHeader("Пример: ${veb58Case.title}") }
            item {
                ReferenceCard(
                    title = veb58Case.title,
                    caption = veb58Case.subtitle,
                    summary = "Линкер к RUONIA: купон низкий, а доход инвестор получает " +
                        "через прирост номинала вместе со ставкой денежного рынка.",
                    tint = colors.linker,
                    container = colors.linkerContainer,
                    fields = veb58Case.fields,
                    bullets = veb58Case.bullets,
                )
            }
            item { SectionHeader("Виды линкеров") }
            items(linkerKinds, key = { it.code }) { kind ->
                ReferenceCard(
                    badge = kind.code,
                    title = kind.title,
                    caption = kind.status,
                    summary = kind.summary,
                    tint = colors.linker,
                    container = colors.linkerContainer,
                    fields = listOf(
                        "Индексируется" to kind.basis,
                        "Купон" to kind.coupon,
                        "Пример" to kind.example,
                    ),
                    bullets = kind.details,
                )
            }
            item { SectionHeader("Термины и условия") }
            items(linkerMechanisms, key = { it.name }) { mechanism ->
                ReferenceCard(
                    title = mechanism.name,
                    summary = mechanism.meaning,
                    bullets = listOf(mechanism.note),
                    tint = colors.linker,
                    container = colors.linkerContainer,
                )
            }
            item { SectionHeader("Что нужно знать") }
            items(linkerTopics, key = { it.title }) { topic ->
                ReferenceCard(
                    title = topic.title,
                    summary = topic.summary,
                    bullets = topic.bullets,
                    tint = colors.linker,
                    container = colors.linkerContainer,
                )
            }
        }
    }
}

// ————————————————————————————— Прогресс и опыт —————————————————————————————

@Composable
fun ProgressScreen(player: PlayerState, onBack: () -> Unit) {
    val colors = LocalAppColors.current
    val level = player.playerLevel
    AppScaffold("Уровень и опыт", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = ScreenPadding,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProgressRing(
                        progress = level.progress,
                        modifier = Modifier.size(104.dp),
                        strokeWidth = 11.dp,
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                level.level.toString(),
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "уровень",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.width(18.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            level.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${level.xp} XP всего",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "${level.xpInLevel} из ${level.xpForNextLevel} XP внутри уровня",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        ThinProgress(
                            progress = level.progress,
                            modifier = Modifier.fillMaxWidth(),
                            height = 8.dp,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "До уровня ${level.level + 1} — ${level.xpToNext} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatTile(
                        value = "${player.streakDays} дн.",
                        label = "Серия",
                        icon = AppIcons.Bolt,
                        tint = colors.vdo,
                        container = colors.vdoContainer,
                        modifier = Modifier.weight(1f),
                    )
                    StatTile(
                        value = "+${player.todayXp}",
                        label = "XP сегодня",
                        icon = AppIcons.Star,
                        tint = colors.success,
                        container = colors.successContainer,
                        modifier = Modifier.weight(1f),
                    )
                    StatTile(
                        value = player.todayTasks.toString(),
                        label = "Заданий",
                        icon = AppIcons.CheckCircle,
                        tint = colors.ofz,
                        container = colors.ofzContainer,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            item {
                Text(
                    "XP начисляется за новые правильные ответы, повторения по графику и завершение урока дня. " +
                        "Ошибки не отнимают опыт; свободная практика и справочник не начисляют XP.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item { SectionHeader("Как начисляется опыт") }
            item {
                GroupedRowsCard(
                    items = xpRules.map { rule -> GroupedItem(rule.action, rule.xp) {} },
                    clickable = false,
                )
            }
            item { SectionHeader("Уровни") }
            item {
                GroupedRowsCard(
                    items = (1..12).map { lvl ->
                        GroupedItem(
                            title = "Уровень $lvl · ${levelTitle(lvl)}",
                            trailing = "с ${xpToReachLevel(lvl)} XP",
                            highlighted = lvl == level.level,
                        ) {}
                    },
                    clickable = false,
                )
            }
        }
    }
}

// ————————————————————————————— Меню тренировки по секторам —————————————————————————————

@Composable
fun SectorTrainMenuScreen(
    learnedCount: Int,
    totalCount: Int,
    onBack: () -> Unit,
    onQuizIssuer: () -> Unit,
    onQuizSector: () -> Unit,
    onMatch: () -> Unit,
) {
    val colors = LocalAppColors.current
    val percent = if (totalCount == 0) 0 else learnedCount * 100 / totalCount
    AppScaffold("Эмитенты по секторам", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = ScreenPadding,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Column {
                    Text(
                        "Выучено $learnedCount из $totalCount",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(6.dp))
                    ThinProgress(progress = percent / 100f, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Позиция считается выученной, когда вы ответили верно в обе стороны: " +
                            "и «эмитент → сектор», и «сектор → эмитент».",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            item { SectionHeader("Форматы") }
            item {
                MenuCard(
                    title = "Викторина: эмитент → сектор",
                    description = "Выбери сектор для эмитента или вид для выпуска ОФЗ",
                    icon = AppIcons.Document,
                    tint = colors.sector,
                    tintContainer = colors.sectorContainer,
                    onClick = onQuizIssuer,
                )
            }
            item {
                MenuCard(
                    title = "Викторина: сектор → эмитент",
                    description = "Выбери позицию, которая относится к сектору",
                    icon = AppIcons.Grid,
                    tint = colors.sector,
                    tintContainer = colors.sectorContainer,
                    onClick = onQuizSector,
                )
            }
            item {
                MenuCard(
                    title = "Сопоставление",
                    description = "Соедини эмитентов и выпуски ОФЗ с их секторами",
                    icon = AppIcons.Layers,
                    tint = colors.cards,
                    tintContainer = colors.cardsContainer,
                    onClick = onMatch,
                )
            }
        }
    }
}

// ————————————————————————————— Справочник по эмитентам —————————————————————————————

@Composable
fun BrowseScreen(sectors: List<Sector>, learned: Set<String>, onBack: () -> Unit) {
    var selected by remember { mutableStateOf<Sector?>(null) }
    val sector = selected
    if (sector == null) {
        AppScaffold("Обучение", onBack = onBack) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = ScreenPadding,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        "Выберите сектор — внутри список эмитентов и выпусков с отметками " +
                            "о том, что уже выучено.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                items(sectors, key = { it.name }) { s ->
                    val learnedInSector = s.issuers.count { it in learned }
                    val fraction = if (s.issuers.isEmpty()) 0f else {
                        learnedInSector.toFloat() / s.issuers.size
                    }
                    PressableCard(
                        onClick = { selected = s },
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceContainerHigh),
                        contentPadding = 12.dp,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(LocalAppColors.current.sectorContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    s.name.take(1).uppercase(),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = LocalAppColors.current.sector
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        s.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "$learnedInSector / ${s.issuers.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (learnedInSector == 0) {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        } else {
                                            LocalAppColors.current.success
                                        }
                                    )
                                }
                                Spacer(Modifier.height(7.dp))
                                ThinProgress(
                                    progress = fraction,
                                    modifier = Modifier.fillMaxWidth(),
                                    height = 4.dp,
                                    color = LocalAppColors.current.sector,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                )
                            }
                        }
                    }
                }
            }
        }
    } else {
        val learnedInSector = sector.issuers.count { it in learned }
        AppScaffold(sector.name, onBack = { selected = null }) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = ScreenPadding,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Column {
                        Text(
                            "Выучено $learnedInSector из ${sector.issuers.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(6.dp))
                        ThinProgress(
                            progress = if (sector.issuers.isEmpty()) 0f else {
                                learnedInSector.toFloat() / sector.issuers.size
                            },
                            modifier = Modifier.fillMaxWidth(),
                            color = LocalAppColors.current.sector,
                        )
                    }
                }
                items(sector.issuers) { issuer ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.surfaceContainerHigh,
                                MaterialTheme.shapes.small
                            )
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            issuer,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (issuer in learned) {
                            Icon(
                                AppIcons.CheckCircle,
                                contentDescription = "Выучено",
                                tint = LocalAppColors.current.success,
                                modifier = Modifier.size(17.dp)
                            )
                        } else {
                            Box(
                                Modifier
                                    .size(17.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ————————————————————————————— Тест —————————————————————————————

@Composable
fun QuizScreen(
    title: String,
    promptPrefix: String,
    questions: List<Question>,
    onBack: () -> Unit,
    isLearned: (String) -> Boolean,
    onCorrect: (String) -> Unit,
    onFinish: (score: Int, total: Int, mistakes: List<Mistake>) -> Unit,
    onAnswer: (question: Question, correct: Boolean) -> Unit = { _, _ -> },
    daily: Boolean = false,
) {
    val colors = LocalAppColors.current
    AppScaffold(title, onBack = onBack) { padding ->
        if (questions.isEmpty()) {
            Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.Center) {
                Text("Нет доступных вопросов", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(16.dp))
                PrimaryButton(text = "Назад", onClick = onBack)
            }
            return@AppScaffold
        }
        var index by remember(questions) { mutableStateOf(0) }
        var selected by remember(questions) { mutableStateOf<Int?>(null) }
        var score by remember(questions) { mutableStateOf(0) }
        var finished by remember(questions) { mutableStateOf(false) }
        val mistakes = remember(questions) { mutableListOf<Mistake>() }
        val question = questions[index]
        val revealed = selected != null
        val feedback = question.explanation?.takeIf { it.isNotBlank() }
            ?: "Правильный ответ: ${question.options[question.correctIndex]}"
        val questionScroll = rememberScrollState()
        LaunchedEffect(index) { questionScroll.scrollTo(0) }

        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp, vertical = 4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Вопрос ${index + 1} из ${questions.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                if (score > 0) {
                    InfoChip(
                        text = "Верно: $score",
                        container = colors.successContainer,
                        content = colors.onSuccessContainer,
                        icon = AppIcons.Check,
                        iconSize = 11.dp,
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            ThinProgress(
                progress = (index + if (revealed) 1 else 0).toFloat() / questions.size,
                modifier = Modifier.fillMaxWidth(),
                height = 6.dp,
            )
            Spacer(Modifier.height(14.dp))

            // Вопрос прижат к шапке: когда снизу появляется пояснение,
            // сам вопрос и варианты остаются на месте.
            Column(
                Modifier
                    .weight(1f)
                    .verticalScroll(questionScroll)
            ) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceContainerHigh),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            promptPrefix,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (question.topic != null) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                question.topic,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            question.prompt,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (isLearned(question.issuer)) {
                            Spacer(Modifier.height(10.dp))
                            InfoChip(
                                text = "Позиция выучена",
                                container = colors.successContainer,
                                content = colors.onSuccessContainer,
                                icon = AppIcons.CheckCircle,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))

                question.options.forEachIndexed { i, option ->
                    val state = when {
                        !revealed -> OptionState.Idle
                        i == question.correctIndex -> OptionState.Correct
                        i == selected -> OptionState.Wrong
                        else -> OptionState.Dimmed
                    }
                    OptionRow(
                        letter = optionLetter(i),
                        text = option,
                        state = state,
                        enabled = !revealed,
                        onClick = {
                            if (selected == null && !finished) {
                                selected = i
                                val correct = i == question.correctIndex
                                onAnswer(question, correct)
                                if (correct) {
                                    score++
                                    onCorrect(question.issuer)
                                } else {
                                    mistakes.add(
                                        Mistake(
                                            prompt = question.prompt,
                                            correct = question.options[question.correctIndex],
                                            user = option,
                                            explanation = feedback
                                        )
                                    )
                                }
                            }
                        }
                    )
                    Spacer(Modifier.height(8.dp))
                }

                AnimatedVisibility(
                    visible = revealed && !daily && (question.explanation != null || selected != question.correctIndex),
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    ExplanationCard(feedback)
                }
            }

            if (daily && revealed) {
                val correct = selected == question.correctIndex
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (correct) colors.successContainer else colors.dangerContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.heightIn(max = 180.dp).verticalScroll(rememberScrollState()).padding(12.dp)) {
                        Text(if (correct) "Верно!" else "Неверно. Правильный ответ:",
                            fontWeight = FontWeight.Bold,
                            color = if (correct) colors.onSuccessContainer else colors.onDangerContainer)
                        if (!correct) Text(question.options[question.correctIndex],
                            color = colors.onDangerContainer,
                            style = MaterialTheme.typography.bodyMedium)
                        if (correct || !question.explanation.isNullOrBlank()) {
                            Text(feedback, style = MaterialTheme.typography.bodySmall,
                                color = if (correct) colors.onSuccessContainer else colors.onDangerContainer)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            PrimaryButton(
                text = if (index == questions.lastIndex) "Показать результат" else "Далее",
                onClick = {
                    if (selected == null || finished) return@PrimaryButton
                    if (index == questions.lastIndex) {
                        finished = true
                        onFinish(score, questions.size, mistakes.toList())
                    } else {
                        index++
                        selected = null
                    }
                },
                enabled = revealed && !finished,
            )
        }
    }
}

/** Короткий учебный урок: только выбор ответа и немедленная обратная связь. */
@Composable
fun DailyLessonScreen(
    title: String,
    questions: List<Question>,
    onBack: () -> Unit,
    onAnswer: (question: Question, correct: Boolean) -> Unit,
    onFinish: (score: Int, total: Int, mistakes: List<Mistake>) -> Unit,
) {
    QuizScreen(
        title = title,
        promptPrefix = "Урок дня · выберите ответ",
        questions = questions,
        onBack = onBack,
        isLearned = { false },
        onCorrect = {},
        onFinish = onFinish,
        onAnswer = onAnswer,
        daily = true,
    )
}

/** Пояснение к ответу: иконка, заголовок и текст в спокойной плашке. */
@Composable
private fun ExplanationCard(text: String) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.secondaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            Icon(
                AppIcons.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    "Пояснение",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

// ————————————————————————————— Результат —————————————————————————————

@Composable
fun ResultScreen(
    title: String,
    score: Int,
    total: Int,
    mistakes: List<Mistake>,
    xpGained: Int = 0,
    onRestart: () -> Unit,
    onHome: () -> Unit,
) {
    val colors = LocalAppColors.current
    AppScaffold(title, onBack = onHome) { padding ->
        val level = LocalPlayerLevel.current
        val percent = if (total == 0) 0 else score * 100 / total
        val (comment, ringColor) = when {
            percent >= 90 -> "Отлично!" to colors.success
            percent >= 70 -> "Хорошо!" to colors.success
            percent >= 50 -> "Неплохо, разберите ошибки" to MaterialTheme.colorScheme.tertiary
            else -> "Стоит повторить материал" to colors.danger
        }
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ProgressRing(
                    progress = percent / 100f,
                    modifier = Modifier.size(140.dp),
                    strokeWidth = 13.dp,
                    color = ringColor,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "$percent%",
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            "$score из $total",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    comment,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (xpGained > 0) {
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoChip(
                            text = "+$xpGained XP",
                            container = colors.successContainer,
                            content = colors.onSuccessContainer,
                            icon = AppIcons.Star,
                            iconSize = 12.dp,
                        )
                        if (level != null) {
                            InfoChip(
                                text = "Уровень ${level.level} · ${level.title}",
                                container = MaterialTheme.colorScheme.primaryContainer,
                                content = MaterialTheme.colorScheme.onPrimaryContainer,
                                icon = AppIcons.Bolt,
                                iconSize = 12.dp,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onRestart,
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Text(
                        "Повторить",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Button(
                    onClick = onHome,
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Text("В меню", style = MaterialTheme.typography.labelLarge)
                }
            }
            Spacer(Modifier.height(18.dp))

            if (mistakes.isEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .background(colors.successContainer)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        AppIcons.CheckCircle,
                        contentDescription = null,
                        tint = colors.success,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Ошибок нет — так держать",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = colors.onSuccessContainer
                    )
                }
            } else {
                Text(
                    "Разбор ошибок · ${mistakes.size}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 16.dp),
                ) {
                    items(mistakes) { mistake ->
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.surfaceContainerHigh,
                                    MaterialTheme.shapes.small
                                )
                                .padding(13.dp)
                        ) {
                            Text(
                                mistake.prompt,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(Modifier.height(7.dp))
                            MistakeLine(
                                icon = AppIcons.Check,
                                text = mistake.correct,
                                color = colors.success,
                            )
                            Spacer(Modifier.height(3.dp))
                            MistakeLine(
                                icon = AppIcons.Close,
                                text = mistake.user,
                                color = colors.danger,
                            )
                            if (mistake.explanation != null) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    mistake.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MistakeLine(icon: ImageVector, text: String, color: Color) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(7.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

// ————————————————————————————— Сопоставление —————————————————————————————

@Composable
fun MatchScreen(
    items: List<MatchItem>,
    onBack: () -> Unit,
    onRestart: () -> Unit,
    onHome: () -> Unit,
    onComplete: (attempts: Int, pairs: Int) -> Int = { _, _ -> 0 },
) {
    val colors = LocalAppColors.current
    AppScaffold("Сопоставление", onBack = onBack) { padding ->
        var selected by remember(items) { mutableStateOf<Int?>(null) }
        var matched by remember(items) { mutableStateOf(setOf<Int>()) }
        var wrongFlash by remember(items) { mutableStateOf<Int?>(null) }
        var attempts by remember(items) { mutableStateOf(0) }
        var xpGained by remember(items) { mutableStateOf(0) }
        val issuerOrder = remember(items) { items.indices.shuffled() }
        val sectorOrder = remember(items) { items.indices.shuffled() }

        LaunchedEffect(wrongFlash) {
            if (wrongFlash != null) {
                delay(500)
                wrongFlash = null
            }
        }

        val done = items.isNotEmpty() && matched.size == items.size

        var completionAwarded by remember(items) { mutableStateOf(false) }
        LaunchedEffect(done) {
            if (done && !completionAwarded) {
                completionAwarded = true
                xpGained = onComplete(attempts, items.size)
            }
        }
        if (items.isEmpty()) {
            Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.Center) {
                Text("Нет доступных пар", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(16.dp))
                PrimaryButton(text = "Назад", onClick = onBack)
            }
            return@AppScaffold
        }

        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 4.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Найдено ${matched.size} из ${items.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "${attempts} ${plural(attempts, "ход", "хода", "ходов")}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            ThinProgress(
                progress = if (items.isEmpty()) 0f else matched.size.toFloat() / items.size,
                modifier = Modifier.fillMaxWidth(),
                height = 6.dp,
            )
            Spacer(Modifier.height(14.dp))

            Row(Modifier.fillMaxWidth()) {
                Text(
                    "Эмитент / выпуск",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    "Сектор",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    issuerOrder.forEach { itemIndex ->
                        val item = items[itemIndex]
                        val isMatched = matched.contains(itemIndex)
                        MatchCard(
                            text = item.issuer,
                            isSelected = selected == itemIndex,
                            isMatched = isMatched,
                            isWrong = false,
                            onClick = {
                                if (itemIndex !in matched && !done) {
                                    selected = if (selected == itemIndex) null else itemIndex
                                }
                            }
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    sectorOrder.forEach { sectorIndex ->
                        val sectorItem = items[sectorIndex]
                        val isMatched = matched.contains(sectorIndex)
                        MatchCard(
                            text = sectorItem.sectorName,
                            isSelected = false,
                            isMatched = isMatched,
                            isWrong = wrongFlash == sectorIndex,
                            onClick = {
                                val sel = selected ?: return@MatchCard
                                if (sel in matched || sectorIndex in matched || done) return@MatchCard
                                attempts++
                                if (sel == sectorIndex) {
                                    matched = matched + sel
                                    selected = null
                                } else {
                                    wrongFlash = sectorIndex
                                    selected = null
                                }
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            if (!done) {
                Text(
                    "Сначала выберите позицию слева, затем подходящий сектор справа. " +
                        "Пара исчезает, когда совпадение верное.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (done) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .background(colors.successContainer)
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            AppIcons.CheckCircle,
                            contentDescription = null,
                            tint = colors.success,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Все соответствия найдены",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSuccessContainer
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Выполнено за ${attempts} ${plural(attempts, "ход", "хода", "ходов")}" +
                            if (xpGained > 0) " · +$xpGained XP" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSuccessContainer
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onRestart,
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Text(
                            "Ещё раунд",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Button(
                        onClick = onHome,
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = MaterialTheme.shapes.medium,
                    ) {
                        Text("В меню", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchCard(
    text: String,
    isSelected: Boolean,
    isMatched: Boolean,
    isWrong: Boolean,
    onClick: () -> Unit,
) {
    val colors = LocalAppColors.current
    val container = when {
        isMatched -> colors.successContainer
        isWrong -> colors.dangerContainer
        isSelected -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerLowest
    }
    val border = when {
        isMatched -> colors.success
        isWrong -> colors.danger
        isSelected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val contentColor = when {
        isMatched -> colors.onSuccessContainer
        isWrong -> colors.onDangerContainer
        isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(container)
            .border(if (isMatched || isWrong || isSelected) 1.5.dp else 1.dp, border, MaterialTheme.shapes.small)
            .clickable(enabled = !isMatched, onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = contentColor,
            modifier = Modifier.weight(1f),
            maxLines = 3,
        )
        if (isMatched) {
            Spacer(Modifier.width(6.dp))
            Icon(
                AppIcons.Check,
                contentDescription = null,
                tint = colors.success,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

// ————————————————————————————— Флеш-карточки —————————————————————————————

/**
 * Флеш-карточки: варианты лежат прямо на карточке, после нажатия показывается
 * верный ответ, и карточка сама листается дальше.
 */
@Composable
fun TapCardsScreen(
    title: String,
    questions: List<Question>,
    onBack: () -> Unit,
    onFinish: (score: Int, total: Int, mistakes: List<Mistake>) -> Unit,
    onAnswer: (question: Question, correct: Boolean) -> Unit = { _, _ -> },
) {
    val colors = LocalAppColors.current
    AppScaffold(title, onBack = onBack) { padding ->
        if (questions.isEmpty()) {
            Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.Center) {
                Text("Нет доступных карточек", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(16.dp))
                PrimaryButton(text = "Назад", onClick = onBack)
            }
            return@AppScaffold
        }
        var index by remember(questions) { mutableStateOf(0) }
        var selected by remember(questions) { mutableStateOf<Int?>(null) }
        var score by remember(questions) { mutableStateOf(0) }
        var finished by remember(questions) { mutableStateOf(false) }
        val mistakes = remember(questions) { mutableListOf<Mistake>() }
        val question = questions[index]
        val revealed = selected != null
        val isCorrect = selected == question.correctIndex

        LaunchedEffect(selected, index) {
            val chosen = selected ?: return@LaunchedEffect
            delay(if (chosen == question.correctIndex) CARD_REVEAL_CORRECT_MS else CARD_REVEAL_WRONG_MS)
            if (finished) return@LaunchedEffect
            if (index == questions.lastIndex) {
                finished = true
                onFinish(score, questions.size, mistakes.toList())
            } else {
                index++
                selected = null
            }
        }

        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Карточка ${index + 1} из ${questions.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Верно: $score",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.success
                )
            }
            Spacer(Modifier.height(8.dp))
            ThinProgress(
                progress = (index + if (revealed) 1 else 0).toFloat() / questions.size,
                modifier = Modifier.fillMaxWidth(),
                height = 6.dp,
            )
            Spacer(Modifier.height(16.dp))

            // Карточка фиксируется по высоте: короткий вопрос не тонет в пустом
            // прямоугольнике, а длинный получает больше места.
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 190.dp, max = 320.dp),
                shape = MaterialTheme.shapes.large,
                color = when {
                    revealed && isCorrect -> colors.successContainer
                    revealed -> colors.dangerContainer
                    else -> MaterialTheme.colorScheme.primaryContainer
                },
            ) {
                Column(
                    Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    if (!question.topic.isNullOrBlank()) {
                        Text(
                            question.topic,
                            style = MaterialTheme.typography.labelSmall,
                            color = when {
                                revealed && isCorrect -> colors.success
                                revealed -> colors.danger
                                else -> MaterialTheme.colorScheme.primary
                            }
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                    Text(
                        question.prompt,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = when {
                            revealed && isCorrect -> colors.onSuccessContainer
                            revealed -> colors.onDangerContainer
                            else -> MaterialTheme.colorScheme.onPrimaryContainer
                        }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            question.options.forEachIndexed { i, option ->
                val state = when {
                    !revealed -> OptionState.Idle
                    i == question.correctIndex -> OptionState.Correct
                    i == selected -> OptionState.Wrong
                    else -> OptionState.Dimmed
                }
                OptionRow(
                    letter = optionLetter(i),
                    text = option,
                    state = state,
                    enabled = !revealed,
                    onClick = {
                        if (selected == null && !finished) {
                            selected = i
                            val correct = i == question.correctIndex
                            onAnswer(question, correct)
                            if (correct) {
                                score++
                            } else {
                                mistakes.add(
                                    Mistake(
                                        prompt = question.prompt,
                                        correct = question.options[question.correctIndex],
                                        user = option,
                                        explanation = question.explanation
                                    )
                                )
                            }
                        }
                    }
                )
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.weight(1f))

            if (!revealed) {
                Text(
                    "Нажмите на вариант — ответ откроется сразу",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            AnimatedVisibility(
                visible = revealed,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                Column {
                    Text(
                        if (isCorrect) "Верно! Дальше…" else "Правильный ответ: ${question.options[question.correctIndex]}",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isCorrect) colors.success else colors.danger
                    )
                    if (!isCorrect && question.explanation != null) {
                        Spacer(Modifier.height(8.dp))
                        ExplanationCard(question.explanation)
                    }
                }
            }
        }
    }
}

// ————————————————————————————— Мелкие общие блоки —————————————————————————————

/** Пункт меню раздела: иконка, заголовок, описание и действие. */
private data class MenuEntry(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
)

/**
 * Меню раздела: вступление, блоки карточек и оглавление тем.
 * Один каркас на валютные бумаги, золото и любой следующий раздел такого типа.
 */
@Composable
private fun SectionMenu(
    title: String,
    intro: String,
    best: Int,
    accent: Color,
    accentContainer: Color,
    onBack: () -> Unit,
    blocks: List<Pair<String, List<MenuEntry>>>,
    categories: List<Pair<String, Int>> = emptyList(),
    onCategory: (String, Int) -> Unit = { _, _ -> },
) {
    AppScaffold(title, onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = ScreenPadding,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { IntroText(intro, best) }
            blocks.forEach { (header, entries) ->
                item { SectionHeader(header) }
                items(entries) { entry ->
                    MenuCard(
                        title = entry.title,
                        description = entry.description,
                        icon = entry.icon,
                        tint = accent,
                        tintContainer = accentContainer,
                        onClick = entry.onClick,
                    )
                }
            }
            if (categories.isNotEmpty()) {
                item { SectionHeader("По темам") }
                item {
                    GroupedRowsCard(
                        items = categories.map { (category, size) ->
                            GroupedItem(category, "$size вопр.") { onCategory(category, size) }
                        },
                    )
                }
            }
        }
    }
}

/** Вступительный абзац меню и, если есть, лучший результат. */
@Composable
private fun IntroText(text: String, best: Int) {
    val colors = LocalAppColors.current
    Column {
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (best != NO_RESULT) {
            Spacer(Modifier.height(10.dp))
            InfoChip(
                text = "Лучший результат: $best%",
                container = colors.successContainer,
                content = colors.onSuccessContainer,
                icon = AppIcons.Star,
                iconSize = 12.dp,
            )
        }
    }
}

/** Карточка справочника: шильдик, заголовок, текст, поля и список уточнений. */
@Composable
private fun ReferenceCard(
    title: String? = null,
    summary: String,
    bullets: List<String> = emptyList(),
    tint: Color,
    container: Color,
    badge: String? = null,
    caption: String? = null,
    fields: List<Pair<String, String>> = emptyList(),
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(1.dp, MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.shapes.medium)
            .padding(15.dp)
    ) {
        if (badge != null || title != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (badge != null) {
                    Text(
                        badge,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = tint,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(container)
                            .padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                    if (title != null) Spacer(Modifier.width(9.dp))
                }
                if (title != null) {
                    // Заголовок забирает всю оставшуюся ширину: подпись рядом
                    // не должна сплющивать его до переноса по буквам.
                    Text(
                        title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(7.dp))
        }
        if (caption != null) {
            Text(
                caption,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(5.dp))
        }
        Text(
            summary,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (fields.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            fields.forEach { (label, value) ->
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                            append("$label: ")
                        }
                        withStyle(
                            SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        ) { append(value) }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }
        }
        if (bullets.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            bullets.forEach { bullet ->
                Row(Modifier.padding(bottom = 4.dp), verticalAlignment = Alignment.Top) {
                    Box(
                        Modifier
                            .padding(top = 6.dp)
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(tint)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        bullet,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/** Строка сгруппированного списка. */
private data class GroupedItem(
    val title: String,
    val trailing: String? = null,
    val highlighted: Boolean = false,
    val onClick: () -> Unit,
)

/**
 * Одна карточка с несколькими строками вместо стопки отдельных карточек:
 * список тем не раздувает экран и читается как оглавление.
 */
@Composable
private fun GroupedRowsCard(
    items: List<GroupedItem>,
    clickable: Boolean = true,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(1.dp, MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.shapes.medium)
    ) {
        items.forEachIndexed { index, item ->
            if (index > 0) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 13.dp)
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                )
            }
            val rowModifier = Modifier
                .fillMaxWidth()
                .then(
                    if (item.highlighted) {
                        Modifier.background(MaterialTheme.colorScheme.primaryContainer)
                    } else {
                        Modifier
                    }
                )
                .then(if (clickable) Modifier.clickable(onClick = item.onClick) else Modifier)
                .padding(horizontal = 13.dp, vertical = 13.dp)
            Row(modifier = rowModifier, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    item.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (item.highlighted) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    modifier = Modifier.weight(1f)
                )
                if (item.trailing != null) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        item.trailing,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (clickable) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        AppIcons.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

/** Основная кнопка: заметная, одинаковой высоты на всех экранах. */
@Composable
private fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp, pressedElevation = 0.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
    }
}

private fun plural(n: Int, one: String, few: String, many: String): String {
    val n10 = n % 10
    val n100 = n % 100
    return when {
        n10 == 1 && n100 != 11 -> one
        n10 in 2..4 && (n100 < 12 || n100 > 14) -> few
        else -> many
    }
}
