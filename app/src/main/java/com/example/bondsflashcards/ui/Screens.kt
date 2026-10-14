package com.example.bondsflashcards.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.bondsflashcards.data.Question
import com.example.bondsflashcards.data.Sector
import com.example.bondsflashcards.data.THEORY_QUICK_COUNT
import com.example.bondsflashcards.data.ofzCategorySizes
import com.example.bondsflashcards.data.ofzKinds
import com.example.bondsflashcards.data.ofzQuestions
import com.example.bondsflashcards.data.ofzTenors
import com.example.bondsflashcards.data.ofzTickerSamples
import com.example.bondsflashcards.data.theoryQuestions
import com.example.bondsflashcards.data.theoryTopicSizes
import kotlinx.coroutines.delay

private val CorrectGreen = Color(0xFF2E7D32)
private val CorrectGreenBg = Color(0xFFE8F5E9)
private val WrongRed = Color(0xFFC62828)
private val WrongRedBg = Color(0xFFFFEBEE)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppBar(title: String, onBack: (() -> Unit)? = null) {
    CenterAlignedTopAppBar(
        title = {
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) { Text("←", fontSize = 24.sp) }
            }
        }
    )
}

@Composable
fun AppScaffold(title: String, onBack: (() -> Unit)? = null, content: @Composable (PaddingValues) -> Unit) {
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
    onCards: () -> Unit,
    onQuizIssuer: () -> Unit,
    onQuizSector: () -> Unit,
    onMatch: () -> Unit,
    onBrowse: () -> Unit,
    onTheory: () -> Unit,
    onOfz: () -> Unit,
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
                        "$sectorCount секторов · $totalCount эмитентов",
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
            item { MenuCard("Обучение", "Все сектора и эмитенты", onBrowse) }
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
                item {
                    Text(
                        "Лучший результат по теории: $theoryBest%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }
            item { SectionHeader("ОФЗ") }
            item {
                MenuCard(
                    title = "Тренировка по ОФЗ",
                    description = "Все виды: фиксы, флоатеры, линкеры, амортизация, юаневые. " +
                        "Справочник, ${ofzQuestions.size} вопросов, коды и тикеры",
                    onClick = onOfz
                )
            }
            if (ofzBest != NO_RESULT) {
                item {
                    Text(
                        "Лучший результат по ОФЗ: $ofzBest%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }
            item { SectionHeader("Флеш карты") }
            item { MenuCard("Флеш-карточки", "Эмитент — вспомни сектор", onCards) }
            item { SectionHeader("Тесты: эмитенты") }
            item { MenuCard("Викторина: эмитент → сектор", "Выбери сектор для эмитента", onQuizIssuer) }
            item { MenuCard("Викторина: сектор → эмитент", "Выбери эмитента из сектора", onQuizSector) }
            item { MenuCard("Сопоставление", "Соедини эмитентов с секторами", onMatch) }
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
                    "${ofzTickerSamples.size} реальных выпусков: 26248, 29016, 52002, 46020…",
                    { onStart(OfzMode.TICKERS, null, 0, "ОФЗ: тикер → вид") }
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
    onRestart: () -> Unit,
    onHome: () -> Unit,
) {
    AppScaffold(title, onBack = onHome) { padding ->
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
) {
    AppScaffold("Сопоставление", onBack = onBack) { padding ->
        var selected by remember { mutableStateOf<Int?>(null) }
        var matched by remember { mutableStateOf(setOf<Int>()) }
        var wrongFlash by remember { mutableStateOf<Int?>(null) }
        var attempts by remember { mutableStateOf(0) }
        val issuerOrder = remember { items.indices.shuffled() }
        val sectorOrder = remember { items.indices.shuffled() }

        LaunchedEffect(wrongFlash) {
            if (wrongFlash != null) {
                delay(500)
                wrongFlash = null
            }
        }

        val done = (0 until items.size).all { matched.contains(it) }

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

@Composable
fun FlashcardsScreen(
    items: List<Pair<String, String>>,
    onBack: () -> Unit,
    onExit: () -> Unit,
) {
    AppScaffold("Флеш-карточки", onBack = onBack) { padding ->
        var index by remember { mutableStateOf(0) }
        var seen by remember { mutableStateOf(false) }
        var knew by remember { mutableStateOf(false) }
        val pair = items[index]

        fun advance() {
            if (index == items.lastIndex) {
                onExit()
            } else {
                index++
                seen = false
            }
        }

        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Карточка ${index + 1} из ${items.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(12.dp))
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .border(
                        width = 2.dp,
                        color = if (seen) {
                            if (knew) CorrectGreen else WrongRed
                        } else {
                            Color.Transparent
                        },
                        shape = RoundedCornerShape(20.dp)
                    ),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = when {
                        seen && knew -> CorrectGreenBg
                        seen && !knew -> WrongRedBg
                        else -> MaterialTheme.colorScheme.primaryContainer
                    }
                )
            ) {
                Column(
                    Modifier.fillMaxSize().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        if (seen) "Сектор" else "Эмитент",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        if (seen) pair.second else pair.first,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    if (seen) {
                        Spacer(Modifier.height(20.dp))
                        Text(
                            if (knew) "Знал(а) ✓" else "Не знал(а)",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (knew) CorrectGreen else WrongRed,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            if (!seen) {
                Text(
                    "Какой сектор у этого эмитента?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.weight(1f))
            if (!seen) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            seen = true
                            knew = false
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = WrongRed),
                        modifier = Modifier.weight(1f)
                    ) { Text("Не знаю") }
                    Button(
                        onClick = {
                            seen = true
                            knew = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CorrectGreen),
                        modifier = Modifier.weight(1f)
                    ) { Text("Знаю") }
                }
            } else {
                Button(
                    onClick = { advance() },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(if (index == items.lastIndex) "Завершить" else "Далее") }
            }
            Spacer(Modifier.height(8.dp))
            if (index > 0) {
                OutlinedButton(
                    onClick = {
                        index--
                        seen = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Назад") }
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