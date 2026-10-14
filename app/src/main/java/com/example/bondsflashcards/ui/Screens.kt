package com.example.bondsflashcards.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bondsflashcards.data.MatchItem
import com.example.bondsflashcards.data.Mistake
import com.example.bondsflashcards.data.NO_RESULT
import com.example.bondsflashcards.data.OfzMode
import com.example.bondsflashcards.data.OFZ_QUICK_COUNT
import com.example.bondsflashcards.data.PlayerLevel
import com.example.bondsflashcards.data.PlayerState
import com.example.bondsflashcards.data.Question
import com.example.bondsflashcards.data.REPORT_QUICK_COUNT
import com.example.bondsflashcards.data.ReportMode
import com.example.bondsflashcards.data.Sector
import com.example.bondsflashcards.data.THEORY_QUICK_COUNT
import com.example.bondsflashcards.data.VDO_QUICK_COUNT
import com.example.bondsflashcards.data.VdoMode
import com.example.bondsflashcards.data.levelTitle
import com.example.bondsflashcards.data.xpForNextLevel
import com.example.bondsflashcards.data.xpRules
import com.example.bondsflashcards.data.xpToReachLevel
import com.example.bondsflashcards.data.ofzCategorySizes
import com.example.bondsflashcards.data.ofzKinds
import com.example.bondsflashcards.data.ofzIssues
import com.example.bondsflashcards.data.ofzQuestions
import com.example.bondsflashcards.data.ofzTenors
import com.example.bondsflashcards.data.theoryQuestions
import com.example.bondsflashcards.data.theoryTopicSizes
import com.example.bondsflashcards.data.reportCategorySizes
import com.example.bondsflashcards.data.reportQuestions
import com.example.bondsflashcards.data.reportRatios
import com.example.bondsflashcards.data.reportStandards
import com.example.bondsflashcards.data.reportTerms
import com.example.bondsflashcards.data.reportTopics
import com.example.bondsflashcards.data.vdoCategorySizes
import com.example.bondsflashcards.data.vdoMechanisms
import com.example.bondsflashcards.data.vdoQuestions
import com.example.bondsflashcards.data.vdoRatings
import com.example.bondsflashcards.data.vdoTopics
import kotlinx.coroutines.delay

private val CorrectGreen = Color(0xFF2E7D32)
private val CorrectGreenBg = Color(0xFFE8F5E9)
private val WrongRed = Color(0xFFC62828)
private val WrongRedBg = Color(0xFFFFEBEE)

/** Сколько держится подсветка ответа во флеш-карточках перед автопереходом. */
private const val CARD_REVEAL_CORRECT_MS = 1200L
private const val CARD_REVEAL_WRONG_MS = 2600L

/** Уровень и опыт, доступные любой шапке: значок слева виден на всех экранах. */
val LocalPlayerLevel = compositionLocalOf<PlayerLevel?> { null }
val LocalOnLevelClick = staticCompositionLocalOf<() -> Unit> { {} }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppBar(
    title: String,
    onBack: (() -> Unit)? = null,
) {
    val level = LocalPlayerLevel.current
    val onLevelClick = LocalOnLevelClick.current
    CenterAlignedTopAppBar(
        title = {
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        },
        navigationIcon = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) {
                    IconButton(onClick = onBack) { Text("←", fontSize = 24.sp) }
                }
                if (level != null) {
                    LevelBadge(level, onLevelClick)
                }
            }
        }
    )
}

/** Значок уровня в левом верхнем углу: номер уровня и полоса опыта. */
@Composable
private fun LevelBadge(level: PlayerLevel, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .padding(start = 8.dp, end = 4.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                level.level.toString(),
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.width(6.dp))
        Column {
            LinearProgressIndicator(
                progress = { level.progress },
                modifier = Modifier.width(46.dp).height(5.dp)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                "${level.xp} XP",
                fontSize = 9.sp,
                maxLines = 1,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun AppScaffold(title: String, onBack: (() -> Unit)? = null, content: @Composable (PaddingValues) -> Unit) {
    // Системный жест «назад» и кнопка «назад» ведут туда же, куда стрелка в шапке.
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }
    Scaffold(topBar = { AppBar(title, onBack) }) { padding ->
        content(padding)
    }
}

@Composable
fun HomeScreen(
    sectorCount: Int,
    totalCount: Int,
    learnedCount: Int,
    theoryBest: Int,
    ofzBest: Int,
    vdoBest: Int,
    reportBest: Int,
    onBrowse: () -> Unit,
    onSectorTraining: () -> Unit,
    onTheory: () -> Unit,
    onOfz: () -> Unit,
    onVdo: () -> Unit,
    onReport: () -> Unit,
    onEmitterCards: () -> Unit,
    onOfzCards: () -> Unit,
) {
    AppScaffold(title = "Эмитенты и секторы") { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                val percent = if (totalCount == 0) 0 else learnedCount * 100 / totalCount
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "$sectorCount ${plural(sectorCount, "сектор", "сектора", "секторов")} · " +
                            "$totalCount ${plural(totalCount, "позиция", "позиции", "позиций")}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "Прогресс обучения: $percent%",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "$learnedCount / $totalCount",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.width(6.dp))
                            LinearProgressIndicator(
                                progress = {
                                    if (totalCount == 0) 0f else learnedCount.toFloat() / totalCount
                                },
                                modifier = Modifier.width(80.dp).height(6.dp)
                            )
                        }
                    }
                }
            }
            item { SectionHeader("Обучение") }
            item {
                MenuCard(
                    title = "Эмитенты, секторы, ОФЗ и отчётность",
                    description = "Все сектора, эмитенты, выпуски ОФЗ, формы и показатели МСФО и РСБУ",
                    onClick = onBrowse
                )
            }
            item { SectionHeader("Тренировки") }
            item {
                MenuCard(
                    title = "ОФЗ",
                    description = "Все виды: фиксы, флоатеры, линкеры, амортизация, юаневые. " +
                        "Справочник, ${ofzQuestions.size} вопросов, коды, тикеры и карточки выпусков",
                    onClick = onOfz
                )
            }
            if (ofzBest != NO_RESULT) {
                item { BestLine("ОФЗ", ofzBest) }
            }
            item {
                MenuCard(
                    title = "ВДО",
                    description = "Высокодоходные облигации: рейтинги, структура, защита, риски, доступ. " +
                        "Справочник, ${vdoQuestions.size} вопросов, тренажёры по рейтингам",
                    onClick = onVdo
                )
            }
            if (vdoBest != NO_RESULT) {
                item { BestLine("ВДО", vdoBest) }
            }
            item {
                MenuCard(
                    title = "МСФО и РСБУ",
                    description = "Отчётность серьёзно: формы и стандарты, различия, ФСБУ, коэффициенты, " +
                        "EBITDA, красные флаги. Справочник, ${reportQuestions.size} вопросов и тренажёры",
                    onClick = onReport
                )
            }
            if (reportBest != NO_RESULT) {
                item { BestLine("отчётности", reportBest) }
            }
            item {
                MenuCard(
                    title = "Эмитенты по секторам",
                    description = "Викторины «эмитент → сектор» и «сектор → эмитент», сопоставление. " +
                        "В наборе ${totalCount} позиций, включая выпуски ОФЗ",
                    onClick = onSectorTraining
                )
            }
            item { SectionHeader("Проверка теории") }
            item {
                MenuCard(
                    title = "Теория облигаций",
                    description = "${theoryQuestions.size} вопросов: дюрация, доходность к погашению, " +
                        "ОФЗ, линкеры, золотые облигации, налоги, оферты и другое",
                    onClick = onTheory
                )
            }
            if (theoryBest != NO_RESULT) {
                item { BestLine("теории", theoryBest) }
            }
            item { SectionHeader("Флеш-карты") }
            item {
                MenuCard(
                    title = "Эмитенты",
                    description = "Одно нажатие — и ответ: эмитент → сектор",
                    onClick = onEmitterCards
                )
            }
            item {
                MenuCard(
                    title = "ОФЗ",
                    description = "Одно нажатие — и ответ: выпуск → вид ОФЗ (ПД, ПК, ИН, АД, юаневые)",
                    onClick = onOfzCards
                )
            }
        }
    }
}

@Composable
fun TheoryMenuScreen(
    best: Int,
    onBack: () -> Unit,
    onStart: (topic: String?, count: Int, label: String) -> Unit,
) {
    val total = theoryQuestions.size
    AppScaffold("Проверка теории", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Теория облигаций: дюрация, доходность к погашению, ОФЗ, линкеры, " +
                        "золотые облигации, кредитный риск, налоги",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (best != NO_RESULT) {
                item {
                    Text(
                        "Лучший результат: $best%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            item { MenuCard("Все вопросы", "$total вопросов, случайный порядок", { onStart(null, total, "Теория: все вопросы") }) }
            item {
                MenuCard(
                    "Быстрый тест",
                    "$THEORY_QUICK_COUNT случайных вопросов из всех тем",
                    { onStart(null, THEORY_QUICK_COUNT, "Теория: быстрый тест") }
                )
            }
            item { SectionHeader("По темам") }
            items(theoryTopicSizes(), key = { it.first }) { (topic, size) ->
                MenuCard(topic, "$size вопросов", { onStart(topic, size, "Теория: $topic") })
            }
        }
    }
}

@Composable
fun OfzMenuScreen(
    best: Int,
    onBack: () -> Unit,
    onReference: () -> Unit,
    onCards: () -> Unit,
    onStart: (mode: OfzMode, category: String?, count: Int, label: String) -> Unit,
) {
    val total = ofzQuestions.size
    AppScaffold("Тренировка по ОФЗ", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Все виды ОФЗ: фиксы (ПД), флоатеры (ПК), линкеры (ИН), амортизация (АД), " +
                        "исторические ОФЗ-ФД и ОФЗ-н, юаневые выпуски — плюс короткие, средние и длинные",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (best != NO_RESULT) {
                item {
                    Text(
                        "Лучший результат: $best%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            item { SectionHeader("Сначала разобраться") }
            item {
                MenuCard(
                    "Справочник видов ОФЗ",
                    "ПД, ПК, ИН, АД, ФД, ОФЗ-н, юаневые + срочность и реальные выпуски",
                    onReference
                )
            }
            item { SectionHeader("Тесты") }
            item { MenuCard("Все вопросы по ОФЗ", "$total вопросов по всем темам", { onStart(OfzMode.BANK, null, total, "ОФЗ: все вопросы") }) }
            item {
                MenuCard(
                    "Быстрый тест по ОФЗ",
                    "$OFZ_QUICK_COUNT случайных вопросов",
                    { onStart(OfzMode.BANK, null, OFZ_QUICK_COUNT, "ОФЗ: быстрый тест") }
                )
            }
            item {
                MenuCard(
                    "Код → расшифровка",
                    "ОФЗ-ПД, ОФЗ-ПК, ОФЗ-ИН… — что означает каждый код",
                    { onStart(OfzMode.CODES, null, 0, "ОФЗ: расшифровка кодов") }
                )
            }
            item {
                MenuCard(
                    "Тикер → вид ОФЗ",
                    "${ofzIssues.size} выпусков в обращении: 26248, 29016, 52002, 46020…",
                    { onStart(OfzMode.TICKERS, null, 0, "ОФЗ: тикер → вид") }
                )
            }
            item { SectionHeader("Флеш-карты") }
            item {
                MenuCard(
                    "Выпуск → вид ОФЗ",
                    "12 случайных выпусков: одно нажатие — и ответ",
                    onCards
                )
            }
            item { SectionHeader("По темам") }
            items(ofzCategorySizes(), key = { it.first }) { (category, size) ->
                MenuCard(category, "$size вопросов", { onStart(OfzMode.BANK, category, size, "ОФЗ: $category") })
            }
        }
    }
}

@Composable
fun OfzReferenceScreen(onBack: () -> Unit) {
    AppScaffold("Виды ОФЗ", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Данные Мосбиржи на октябрь 2026 года. Купон, номинал и дюрация — то, чем виды ОФЗ " +
                        "отличаются друг от друга.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item { SectionHeader("Виды ОФЗ") }
            items(ofzKinds, key = { it.code }) { kind ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                kind.code,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                kind.status,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(kind.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        Text(kind.summary, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        KindField("Тикеры", kind.ticker)
                        KindField("Купон", kind.coupon)
                        KindField("Номинал", kind.nominal)
                        KindField("Дюрация", kind.duration)
                        Spacer(Modifier.height(8.dp))
                        kind.details.forEach { detail ->
                            Text(
                                "• $detail",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                    }
                }
            }
            item { SectionHeader("Срочность: короткие, средние, длинные") }
            items(ofzTenors, key = { it.title }) { tenor ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                tenor.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                tenor.range,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(tenor.examples, style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            tenor.comment,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KindField(label: String, value: String) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append("$label: ") }
            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurfaceVariant)) { append(value) }
        },
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.padding(bottom = 2.dp)
    )
}

@Composable
fun VdoMenuScreen(
    best: Int,
    onBack: () -> Unit,
    onReference: () -> Unit,
    onStart: (mode: VdoMode, category: String?, count: Int, label: String) -> Unit,
) {
    val total = vdoQuestions.size
    AppScaffold("Тренировка по ВДО", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "ВДО — высокодоходные облигации: рейтинги от ruBBB- и ниже, структура выпуска, " +
                        "защита инвестора, красные флаги, доступ и налоги",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (best != NO_RESULT) {
                item {
                    Text(
                        "Лучший результат: $best%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            item { SectionHeader("Сначала разобраться") }
            item {
                MenuCard(
                    "Справочник по ВДО",
                    "Определение, критерии, индексы, рейтинги, структура, риски, налоги и чек-лист",
                    onReference
                )
            }
            item { SectionHeader("Тесты") }
            item { MenuCard("Все вопросы по ВДО", "$total вопросов по всем темам", { onStart(VdoMode.BANK, null, total, "ВДО: все вопросы") }) }
            item {
                MenuCard(
                    "Быстрый тест по ВДО",
                    "$VDO_QUICK_COUNT случайных вопросов",
                    { onStart(VdoMode.BANK, null, VDO_QUICK_COUNT, "ВДО: быстрый тест") }
                )
            }
            item {
                MenuCard(
                    "Рейтинг → категория",
                    "ruBBB-, ruBB+, ruB-, ruCCC, ruD — тренажёр по национальной шкале",
                    { onStart(VdoMode.RATINGS, null, 0, "ВДО: рейтинг → категория") }
                )
            }
            item {
                MenuCard(
                    "Условие выпуска → смысл",
                    "${vdoMechanisms.size} элементов структуры: оферты, ковенанты, поручительство, залог, амортизация",
                    { onStart(VdoMode.MECHANISMS, null, 0, "ВДО: условие → смысл") }
                )
            }
            item { SectionHeader("По темам") }
            items(vdoCategorySizes(), key = { it.first }) { (category, size) ->
                MenuCard(category, "$size вопросов", { onStart(VdoMode.BANK, category, size, "ВДО: $category") })
            }
        }
    }
}

@Composable
fun VdoReferenceScreen(onBack: () -> Unit) {
    AppScaffold("Справочник по ВДО", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Данные рынка — 2026 год. ВДО — сегмент повышенного кредитного риска: " +
                        "доходность здесь платят за риск, а не за надёжность.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item { SectionHeader("Что нужно знать") }
            items(vdoTopics, key = { it.title }) { topic ->
                InfoCard(topic.title, topic.summary, topic.bullets)
            }
            item { SectionHeader("Национальная шкала рейтингов") }
            items(vdoRatings, key = { it.code }) { rating ->
                InfoCard(rating.code, rating.category, listOf(rating.meaning))
            }
            item { SectionHeader("Структура выпуска и защита") }
            items(vdoMechanisms, key = { it.name }) { item ->
                InfoCard(item.name, item.meaning, listOf(item.note))
            }
        }
    }
}

@Composable
fun ReportMenuScreen(
    best: Int,
    onBack: () -> Unit,
    onReference: () -> Unit,
    onStart: (mode: ReportMode, category: String?, count: Int, label: String) -> Unit,
) {
    val total = reportQuestions.size
    AppScaffold("МСФО и РСБУ", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Отчётность для кредитного анализа: формы и стандарты МСФО, РСБУ и ФСБУ, " +
                        "различия между ними, коэффициенты, EBITDA и красные флаги",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (best != NO_RESULT) {
                item {
                    Text(
                        "Лучший результат: $best%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            item { SectionHeader("Сначала разобраться") }
            item {
                MenuCard(
                    "Справочник по отчётности",
                    "12 разделов: состав отчётности, различия МСФО и РСБУ, ФСБУ, метрики, EBITDA, красные флаги",
                    onReference
                )
            }
            item { SectionHeader("Тесты") }
            item { MenuCard("Все вопросы по отчётности", "$total вопросов по всем темам", { onStart(ReportMode.BANK, null, total, "Отчётность: все вопросы") }) }
            item {
                MenuCard(
                    "Быстрый тест",
                    "$REPORT_QUICK_COUNT случайных вопросов",
                    { onStart(ReportMode.BANK, null, REPORT_QUICK_COUNT, "Отчётность: быстрый тест") }
                )
            }
            item {
                MenuCard(
                    "Термин → смысл",
                    "${reportTerms.size} терминов: EBITDA, чистый долг, CFO, FCF, оборотный капитал…",
                    { onStart(ReportMode.TERMS, null, 0, "Отчётность: термин → смысл") }
                )
            }
            item {
                MenuCard(
                    "Коэффициент → формула",
                    "${reportRatios.size} коэффициентов: долговая нагрузка, покрытие, ликвидность",
                    { onStart(ReportMode.RATIOS, null, 0, "Отчётность: коэффициент → формула") }
                )
            }
            item {
                MenuCard(
                    "Стандарт → о чём",
                    "${reportStandards.size} стандартов: IAS, IFRS, ФСБУ и ПБУ",
                    { onStart(ReportMode.STANDARDS, null, 0, "Отчётность: стандарт → о чём") }
                )
            }
            item { SectionHeader("По темам") }
            items(reportCategorySizes(), key = { it.first }) { (category, size) ->
                MenuCard(category, "$size вопросов", { onStart(ReportMode.BANK, category, size, "Отчётность: $category") })
            }
        }
    }
}

@Composable
fun ReportReferenceScreen(onBack: () -> Unit) {
    AppScaffold("Справочник: МСФО и РСБУ", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    "Разбор для инвестора в облигации: как читать отчётность эмитента и где искать риск. " +
                        "Данные о стандартах и формах — по состоянию на 2026 год.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item { SectionHeader("Разделы") }
            items(reportTopics, key = { it.title }) { topic ->
                InfoCard(topic.title, topic.summary, topic.bullets)
            }
            item { SectionHeader("Термины") }
            items(reportTerms, key = { it.term }) { term ->
                InfoCard(term.term, term.meaning, listOf(term.note))
            }
            item { SectionHeader("Показатели и формулы") }
            items(reportRatios, key = { it.name }) { ratio ->
                InfoCard(ratio.name, ratio.formula, listOf(ratio.note))
            }
            item { SectionHeader("Стандарты: шпаргалка") }
            items(reportStandards, key = { it.code }) { standard ->
                InfoCard("${standard.code} — ${standard.topic}", standard.note, emptyList())
            }
        }
    }
}

@Composable
fun ProgressScreen(player: PlayerState, onBack: () -> Unit) {
    val level = player.playerLevel
    AppScaffold("Уровень и опыт", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(Modifier.fillMaxWidth().padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    level.level.toString(),
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Уровень ${level.level}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    level.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        LinearProgressIndicator(
                            progress = { level.progress },
                            modifier = Modifier.fillMaxWidth().height(10.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "${level.xp} XP всего · до уровня ${level.level + 1} осталось ${level.xpToNext} XP",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            "Внутри уровня: ${level.xpInLevel} из ${level.xpForNextLevel} XP",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("Серия", "${player.streakDays} дн.", Modifier.weight(1f))
                    StatCard("Сегодня XP", "+${player.todayXp}", Modifier.weight(1f))
                    StatCard("Заданий", player.todayTasks.toString(), Modifier.weight(1f))
                }
            }
            item {
                Text(
                    "Опыт начисляется один раз за завершённое задание. Ошибки опыт не отнимают: " +
                        "важно дойти до конца и разобрать ошибки.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item { SectionHeader("Как начисляется опыт") }
            items(xpRules, key = { it.action }) { rule ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                    )
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(rule.action, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        Text(
                            rule.xp,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            item { SectionHeader("Уровни") }
            items((1..12).toList(), key = { it }) { lvl ->
                val from = xpToReachLevel(lvl)
                val to = xpForNextLevel(lvl)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (lvl == level.level) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLow
                        }
                    )
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Ур. $lvl",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(levelTitle(lvl), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "с $from XP · шаг $to",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun InfoCard(title: String, summary: String, bullets: List<String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(4.dp))
            Text(summary, style = MaterialTheme.typography.bodyMedium)
            if (bullets.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                bullets.forEach { bullet ->
                    Text(
                        "• $bullet",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuCard(title: String, description: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(
                description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
private fun BestLine(label: String, percent: Int) {
    Text(
        "Лучший результат по $label: $percent%",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp)
    )
}

@Composable
fun SectorTrainMenuScreen(
    learnedCount: Int,
    totalCount: Int,
    onBack: () -> Unit,
    onQuizIssuer: () -> Unit,
    onQuizSector: () -> Unit,
    onMatch: () -> Unit,
) {
    AppScaffold("Эмитенты по секторам", onBack = onBack) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                val percent = if (totalCount == 0) 0 else learnedCount * 100 / totalCount
                Text(
                    "Сектора, эмитенты и выпуски ОФЗ. Выучено $learnedCount из $totalCount ($percent%): " +
                        "позиция считается выученной, когда вы ответили верно в обе стороны.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item { MenuCard("Викторина: эмитент → сектор", "Выбери сектор для эмитента или вид для выпуска ОФЗ", onQuizIssuer) }
            item { MenuCard("Викторина: сектор → эмитент", "Выбери позицию, которая относится к сектору", onQuizSector) }
            item { MenuCard("Сопоставление", "Соедини эмитентов и выпуски ОФЗ с их секторами", onMatch) }
        }
    }
}

@Composable
fun BrowseScreen(sectors: List<Sector>, learned: Set<String>, onBack: () -> Unit) {
    var selected by remember { mutableStateOf<Sector?>(null) }
    val sector = selected
    if (sector == null) {
        AppScaffold("Обучение", onBack = onBack) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sectors, key = { it.name }) { s ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { selected = s }
                    ) {
                        Row(
                            Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(s.name, Modifier.weight(1f), fontWeight = FontWeight.Medium)
                            val learnedInSector = s.issuers.count { it in learned }
                            Text(
                                "$learnedInSector / ${s.issuers.size}",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    } else {
        AppScaffold(sector.name, onBack = { selected = null }) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sector.issuers) { issuer ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(issuer, Modifier.weight(1f))
                            if (issuer in learned) {
                                Text("✓", color = CorrectGreen, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun QuizScreen(
    title: String,
    promptPrefix: String,
    questions: List<Question>,
    onBack: () -> Unit,
    isLearned: (String) -> Boolean,
    onCorrect: (String) -> Unit,
    onFinish: (score: Int, total: Int, mistakes: List<Mistake>) -> Unit,
) {
    AppScaffold(title, onBack = onBack) { padding ->
        var index by remember { mutableStateOf(0) }
        var selected by remember { mutableStateOf<Int?>(null) }
        var score by remember { mutableStateOf(0) }
        val mistakes = remember { mutableListOf<Mistake>() }
        val question = questions[index]
        val revealed = selected != null

        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text(
                "Вопрос ${index + 1} из ${questions.size}",
                style = MaterialTheme.typography.labelLarge,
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

            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                Text(
                    promptPrefix,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Text(question.prompt, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                if (isLearned(question.issuer)) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Выучен ✓",
                        style = MaterialTheme.typography.labelMedium,
                        color = CorrectGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.height(16.dp))

                question.options.forEachIndexed { i, option ->
                    val isCorrect = i == question.correctIndex
                    val isSelected = i == selected
                    val container = when {
                        revealed && isCorrect -> CorrectGreenBg
                        revealed && isSelected && !isCorrect -> WrongRedBg
                        else -> MaterialTheme.colorScheme.surfaceContainerHigh
                    }
                    val border = when {
                        revealed && isCorrect -> CorrectGreen
                        revealed && isSelected && !isCorrect -> WrongRed
                        isSelected -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }
                    val content = when {
                        revealed && isCorrect -> CorrectGreen
                        revealed && isSelected && !isCorrect -> WrongRed
                        else -> MaterialTheme.colorScheme.onSurface
                    }
                    OptionRow(
                        text = option,
                        container = container,
                        border = border,
                        content = content,
                        onClick = {
                            if (selected == null) {
                                selected = i
                                if (isCorrect) {
                                    score++
                                    onCorrect(question.issuer)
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

                if (revealed && question.explanation != null) {
                    Spacer(Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(Modifier.padding(12.dp)) {
                            Text(
                                "Пояснение",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(question.explanation, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    if (index == questions.lastIndex) {
                        onFinish(score, questions.size, mistakes.toList())
                    } else {
                        index++
                        selected = null
                    }
                },
                enabled = revealed,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (index == questions.lastIndex) "Показать результат" else "Далее")
            }
        }
    }
}

@Composable
private fun OptionRow(
    text: String,
    container: Color,
    border: Color,
    content: Color,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = container,
        border = BorderStroke(1.dp, border),
        onClick = onClick
    ) {
        Text(text, Modifier.padding(16.dp), color = content, fontWeight = FontWeight.Medium)
    }
}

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
    AppScaffold(title, onBack = onHome) { padding ->
        val level = LocalPlayerLevel.current
        val percent = if (total == 0) 0 else score * 100 / total
        val comment = when {
            percent >= 90 -> "Отлично!"
            percent >= 70 -> "Хорошо!" 
            percent >= 50 -> "Неплохо, разберите ошибки."
            else -> "Стоит повторить материал."
        }
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text(
                "$score из $total",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                "$percent% — $comment",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (xpGained > 0) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "+$xpGained XP",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (level != null) {
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "Уровень ${level.level} · ${level.title}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Row {
                OutlinedButton(onClick = onRestart, modifier = Modifier.weight(1f)) { Text("Повторить") }
                Spacer(Modifier.width(8.dp))
                Button(onClick = onHome, modifier = Modifier.weight(1f)) { Text("В меню") }
            }
            Spacer(Modifier.height(16.dp))
            if (mistakes.isNotEmpty()) {
                Text("Разбор ошибок", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(mistakes) { mistake ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            )
                        ) {
                            Column(Modifier.padding(12.dp)) {
                                Text(mistake.prompt, fontWeight = FontWeight.Medium)
                                Text(
                                    "Правильно: ${mistake.correct}",
                                    color = CorrectGreen,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    "Ваш ответ: ${mistake.user}",
                                    color = WrongRed,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (mistake.explanation != null) {
                                    Spacer(Modifier.height(4.dp))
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
}

@Composable
fun MatchScreen(
    items: List<MatchItem>,
    onBack: () -> Unit,
    onRestart: () -> Unit,
    onHome: () -> Unit,
    onComplete: (attempts: Int, pairs: Int) -> Int = { _, _ -> 0 },
) {
    AppScaffold("Сопоставление", onBack = onBack) { padding ->
        var selected by remember { mutableStateOf<Int?>(null) }
        var matched by remember { mutableStateOf(setOf<Int>()) }
        var wrongFlash by remember { mutableStateOf<Int?>(null) }
        var attempts by remember { mutableStateOf(0) }
        var xpGained by remember { mutableStateOf(0) }
        val issuerOrder = remember { items.indices.shuffled() }
        val sectorOrder = remember { items.indices.shuffled() }

        LaunchedEffect(wrongFlash) {
            if (wrongFlash != null) {
                delay(500)
                wrongFlash = null
            }
        }

        val done = (0 until items.size).all { matched.contains(it) }

        LaunchedEffect(done) {
            if (done) xpGained = onComplete(attempts, items.size)
        }

        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text(
                "Соответствий: ${matched.size / 2} из ${items.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    issuerOrder.forEach { itemIndex ->
                        val item = items[itemIndex]
                        val isMatched = matched.contains(itemIndex)
                        MatchCard(
                            text = item.issuer,
                            flavor = if (isMatched) "Сопоставлен" else null,
                            isSelected = selected == itemIndex,
                            isMatched = isMatched,
                            isWrong = false,
                            onClick = {
                                if (!isMatched) {
                                    selected = if (selected == itemIndex) null else itemIndex
                                }
                            }
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    sectorOrder.forEach { sectorIndex ->
                        val sectorItem = items[sectorIndex]
                        val isMatched = matched.contains(sectorIndex)
                        MatchCard(
                            text = sectorItem.sectorName,
                            flavor = null,
                            isSelected = false,
                            isMatched = isMatched,
                            isWrong = wrongFlash == sectorIndex,
                            onClick = {
                                val sel = selected ?: return@MatchCard
                                if (isMatched) return@MatchCard
                                attempts++
                                if (items[sel].sectorName == sectorItem.sectorName) {
                                    matched = matched + sel + sectorIndex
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
            if (done) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CorrectGreenBg,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            "Все соответствия найдены!",
                            color = CorrectGreen,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "Выполнено за ${attempts} ${plural(attempts, "ход", "хода", "ходов")}",
                            color = CorrectGreen,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (xpGained > 0) {
                            Text(
                                "Получено +$xpGained XP",
                                color = CorrectGreen,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row {
                    OutlinedButton(onClick = onRestart, modifier = Modifier.weight(1f)) { Text("Ещё раунд") }
                    Spacer(Modifier.width(8.dp))
                    Button(onClick = onHome, modifier = Modifier.weight(1f)) { Text("В меню") }
                }
            }
        }
    }
}

@Composable
private fun MatchCard(
    text: String,
    flavor: String?,
    isSelected: Boolean,
    isMatched: Boolean,
    isWrong: Boolean,
    onClick: () -> Unit,
) {
    val container = when {
        isMatched -> CorrectGreenBg
        isWrong -> WrongRedBg
        isSelected -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerLow
    }
    val border = when {
        isMatched -> CorrectGreen
        isWrong -> WrongRed
        isSelected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        color = container,
        border = BorderStroke(1.dp, border),
        onClick = onClick
    ) {
        Column(Modifier.padding(10.dp)) {
            Text(text, fontSize = 13.sp, fontWeight = FontWeight.Medium, maxLines = 2)
            if (flavor != null) {
                Text(flavor, fontSize = 11.sp, color = CorrectGreen)
            }
        }
    }
}

/**
 * Флеш-карточки с ответом в одно нажатие: варианты лежат прямо на карточке,
 * после нажатия показывается верный ответ и карточка сама листается дальше.
 */
@Composable
fun TapCardsScreen(
    title: String,
    questions: List<Question>,
    onBack: () -> Unit,
    onFinish: (score: Int, total: Int, mistakes: List<Mistake>) -> Unit,
) {
    AppScaffold(title, onBack = onBack) { padding ->
        var index by remember { mutableStateOf(0) }
        var selected by remember { mutableStateOf<Int?>(null) }
        var score by remember { mutableStateOf(0) }
        val mistakes = remember { mutableListOf<Mistake>() }
        val question = questions[index]
        val revealed = selected != null
        val isCorrect = selected == question.correctIndex

        LaunchedEffect(selected, index) {
            val chosen = selected ?: return@LaunchedEffect
            delay(if (chosen == question.correctIndex) CARD_REVEAL_CORRECT_MS else CARD_REVEAL_WRONG_MS)
            if (index == questions.lastIndex) {
                onFinish(score, questions.size, mistakes.toList())
            } else {
                index++
                selected = null
            }
        }

        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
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
                    fontWeight = FontWeight.SemiBold,
                    color = CorrectGreen
                )
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { (index + 1).toFloat() / questions.size },
                modifier = Modifier.fillMaxWidth().height(6.dp)
            )
            Spacer(Modifier.height(16.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        revealed && isCorrect -> CorrectGreenBg
                        revealed -> WrongRedBg
                        else -> MaterialTheme.colorScheme.primaryContainer
                    }
                )
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        question.topic ?: "",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        question.prompt,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = when {
                            revealed && isCorrect -> CorrectGreen
                            revealed -> WrongRed
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            question.options.forEachIndexed { i, option ->
                val container = when {
                    revealed && i == question.correctIndex -> CorrectGreenBg
                    revealed && i == selected -> WrongRedBg
                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                }
                val border = when {
                    revealed && i == question.correctIndex -> CorrectGreen
                    revealed && i == selected -> WrongRed
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                val content = when {
                    revealed && i == question.correctIndex -> CorrectGreen
                    revealed && i == selected -> WrongRed
                    else -> MaterialTheme.colorScheme.onSurface
                }
                OptionRow(
                    text = option,
                    container = container,
                    border = border,
                    content = content,
                    onClick = {
                        if (selected == null) {
                            selected = i
                            if (i == question.correctIndex) {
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

            if (revealed) {
                Spacer(Modifier.height(4.dp))
                Text(
                    if (isCorrect) {
                        "Верно! Дальше…"
                    } else {
                        "Правильный ответ: ${question.options[question.correctIndex]}"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isCorrect) CorrectGreen else WrongRed
                )
                if (!isCorrect && question.explanation != null) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        question.explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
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