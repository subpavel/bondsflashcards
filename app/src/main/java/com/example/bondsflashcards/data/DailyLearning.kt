package com.example.bondsflashcards.data

import java.security.MessageDigest
import kotlin.random.Random

/** A curriculum item has a stable, namespaced identifier independent of display order. */
data class DailyCard(val id: String, val lesson: String, val question: Question)

data class ReviewState(
    val dueDay: Long = 0,
    val lastDay: Long = Long.MIN_VALUE,
    val correctDays: Int = 0,
    val lapses: Int = 0,
    val lastCorrect: Boolean = false,
    val everCorrect: Boolean = false,
) {
    /** Knowledge must be recalled on several different scheduled days, not guessed twice. */
    val mastered: Boolean get() = correctDays >= 3 && lastCorrect
}

data class ReviewUpdate(val state: ReviewState, val xp: Int)

const val DAILY_QUESTION_COUNT = 12
private val reviewIntervals = listOf(1L, 3L, 7L, 14L, 30L, 60L)

/**
 * The first scheduled correct answer each day advances spacing and earns XP. Practising
 * ahead of schedule does not move a due date or award XP. Errors require a next-day recall,
 * even when a learner immediately sees and corrects the answer in the same lesson.
 */
fun reviewAnswer(previous: ReviewState?, correct: Boolean, today: Long): ReviewUpdate {
    val old = previous ?: ReviewState()
    if (today < old.lastDay) return ReviewUpdate(old, 0)
    val sameDay = today == old.lastDay
    if (!correct) {
        return ReviewUpdate(
            old.copy(
                dueDay = today + 1,
                lastDay = today,
                correctDays = 0,
                lapses = if (!sameDay || old.lastCorrect) old.lapses + 1 else old.lapses,
                lastCorrect = false,
            ), 0
        )
    }
    if (sameDay) {
        return ReviewUpdate(old.copy(everCorrect = true), 0)
    }
    if (previous != null && today < old.dueDay) {
        return ReviewUpdate(old.copy(lastDay = today, everCorrect = true), 0)
    }
    val recalled = (old.correctDays + 1).coerceAtMost(reviewIntervals.size)
    val next = old.copy(
        dueDay = today + reviewIntervals[recalled - 1],
        lastDay = today,
        correctDays = recalled,
        lastCorrect = true,
        everCorrect = true,
    )
    val xp = if (!old.everCorrect) 3 else 2
    return ReviewUpdate(next, xp)
}

/** The streak tracks days with completed lessons only. A missed day never removes XP/mastery. */
fun advanceStreak(lastCompleted: Long, streak: Int, today: Long): Int = when {
    today <= lastCompleted -> streak
    lastCompleted != Long.MIN_VALUE && today - lastCompleted == 1L -> streak + 1
    else -> 1
}

private fun card(id: String, lesson: String, prompt: String, options: List<String>,
                 correctIndex: Int, explanation: String, issuer: String = ""): DailyCard =
    DailyCard(id, lesson, Question(prompt, options, correctIndex, issuer, lesson, explanation, id))

private fun stableDigest(value: String): String = MessageDigest.getInstance("SHA-256")
    .digest(value.toByteArray(Charsets.UTF_8)).joinToString("") { "%02x".format(it) }

private fun issuerCards(sectors: List<Sector>): List<DailyCard> {
    // Drop duplicate entries (and ambiguously classified names) rather than silently testing
    // somebody against an incorrect single answer. Order by name within each sector, round-robin.
    val membership = sectors.flatMap { s -> s.issuers.map { it.trim() to s.name.trim() } }
        .filter { it.first.isNotBlank() && it.second.isNotBlank() }
        .distinct().groupBy({ it.first }, { it.second })
    val entries = membership.filterValues { it.size == 1 }
        .map { (name, sector) -> name to sector.single() }
    val groups = entries.groupBy { it.second }.toSortedMap()
        .values.map { group -> group.sortedBy { it.first } }
    val ordered = (0 until (groups.maxOfOrNull { it.size } ?: 0))
        .flatMap { idx -> groups.mapNotNull { it.getOrNull(idx) } }
    val names = entries.map { it.first }.sorted()
    val sectorNames = membership.values.flatten().distinct().sorted()
    return ordered.flatMap { (issuer, sector) ->
        val key = stableDigest("$issuer\u0000$sector")
        val random = Random(key.hashCode())
        val wrongSectors = sectorNames.filter { it != sector }.shuffled(random).take(3)
        val wrongIssuers = names.filter { sector !in membership.getValue(it) }.shuffled(random).take(3)
        // No question with fewer than two possible choices.
        if (wrongSectors.isEmpty() || wrongIssuers.isEmpty()) return@flatMap emptyList()
        val sectorChoices = listOf(sector) + wrongSectors
        val issuerChoices = listOf(issuer) + wrongIssuers
        listOf(
            card("issuer:$key:forward", "Эмитенты по секторам",
                "К какому сектору относится $issuer?", sectorChoices, 0,
                "$issuer — $sector согласно справочнику эмитентов приложения.", issuer),
            card("issuer:$key:reverse", "Эмитенты по секторам",
                "Кто из перечисленных относится к сектору «$sector»?", issuerChoices, 0,
                "$issuer — $sector. Остальные варианты относятся к другим секторам.", issuer),
        )
    }
}

/** Existing factual banks are reused intact; the curriculum orders them from basic to applied. */
fun dailyCurriculum(sectors: List<Sector>): List<DailyCard> = buildList {
    fun theory(topic: String, lesson: String) {
        theoryQuestions.filter { it.topic == topic }.forEach { q ->
            add(card("theory:${q.id}", lesson, q.prompt, q.options, q.correctIndex, q.explanation))
        }
    }
    fun theoryIds(ids: Set<Int>, lesson: String) {
        theoryQuestions.filter { it.id in ids }.forEach { q ->
            add(card("theory:${q.id}", lesson, q.prompt, q.options, q.correctIndex, q.explanation))
        }
    }
    val basics = "1. Устройство облигаций"
    // The existing theory bank starts at intermediate level (duration, floats, subordination).
    // Eight simple introductory questions let a beginner discover fundamentals by answering,
    // with an immediate explanation instead of a mandatory theory page.
    add(card("basics:nominal", basics, "Что такое номинал обычной облигации?",
        listOf("Сумма долга на одну бумагу", "Рыночная цена", "Купон", "Комиссия брокера"), 0,
        "Номинал — предусмотренная условиями сумма основного долга на одну бумагу. Цена на бирже может отличаться."))
    add(card("basics:issuer", basics, "Кто выплачивает долг по облигации?",
        listOf("Её эмитент", "Биржа", "Брокер покупателя", "Другие инвесторы"), 0,
        "Эмитент привлекает деньги в долг и отвечает за предусмотренные выпуском выплаты."))
    add(card("basics:coupon", basics, "Что называют купоном облигации?",
        listOf("Предусмотренную выпуском процентную выплату", "Рыночную цену", "Номинал", "Дивиденд"), 0,
        "Купон — выплата по условиям долговой бумаги. У бескупонных облигаций такой отдельной выплаты нет."))
    add(card("basics:maturity", basics, "Что означает дата окончательного погашения?",
        listOf("Дата возврата оставшегося основного долга по графику", "Дата покупки бумаги", "Дата выплаты любого купона", "Дата открытия брокерского счёта"), 0,
        "В дату погашения эмитент должен вернуть оставшийся долг по условиям выпуска, если исполнит обязательства."))
    add(card("basics:price", basics, "Облигация с номиналом 1000 ₽ стоит 95% номинала. Какова её чистая цена?",
        listOf("950 ₽", "95 ₽", "1050 ₽", "1000 ₽"), 0,
        "95% × 1000 ₽ = 950 ₽. НКД и комиссии могут увеличивать фактические расходы при покупке."))
    add(card("basics:accrual", basics, "Зачем покупатель обычно платит накопленный купонный доход (НКД) продавцу?",
        listOf("Чтобы компенсировать накопленную до сделки часть купона", "Чтобы выкупить у эмитента долг", "Чтобы оплатить дивиденды", "Чтобы застраховаться от дефолта"), 0,
        "НКД — накопленная часть текущего купона, которую продавец обычно получает при сделке вместе с чистой ценой."))
    add(card("basics:coupon-calc", basics, "Купонная ставка 10% годовых, номинал 1000 ₽, один купон за год. Каков годовой купон до налогов?",
        listOf("100 ₽", "10 ₽", "1000 ₽", "1100 ₽"), 0,
        "1000 ₽ × 10% = 100 ₽. При другой частоте выплат годовую сумму делят по условиям выпуска."))
    add(card("basics:default", basics, "Может ли инвестор потерять деньги в облигации?",
        listOf("Да, например при дефолте или продаже по более низкой цене", "Нет, если зарегистрирован брокер", "Нет, если известен номинал", "Только если у него есть акции"), 0,
        "Облигации не гарантируют сохранность вложений: есть кредитный, рыночный и другие риски."))
    theoryIds(setOf(46, 47, 49, 50), basics)
    theory(TheoryTopic.YIELD, "2. Цена и доходность")
    theory(TheoryTopic.DURATION, "2. Цена и доходность")
    theory(TheoryTopic.TAXES, "2. Цена и доходность")
    theoryIds(setOf(11, 12), "2. Цена и доходность")
    theory(TheoryTopic.OFZ, "3. Государственные облигации")
    ofzQuestions.forEach { q ->
        add(card("ofz:${q.id}", "3. Государственные облигации", q.prompt, q.options, q.correctIndex, q.explanation))
    }
    theory(TheoryTopic.CREDIT, "4. Кредитный риск и условия")
    theory(TheoryTopic.EVENTS, "4. Кредитный риск и условия")
    theoryIds(setOf(13, 14, 15), "4. Кредитный риск и условия")
    vdoQuestions.forEach { q ->
        add(card("vdo:${q.id}", "4. Кредитный риск и условия", q.prompt, q.options, q.correctIndex, q.explanation))
    }
    theory(TheoryTopic.LINKERS, "5. Линкеры")
    linkerQuestions.forEach { q ->
        add(card("linker:${q.id}", "5. Линкеры", q.prompt, q.options, q.correctIndex, q.explanation))
    }
    theory(TheoryTopic.GOLD, "6. Валютные и золотые облигации")
    theoryIds(setOf(48), "6. Валютные и золотые облигации")
    currencyQuestions.forEach { q ->
        add(card("currency:${q.id}", "6. Валютные и золотые облигации", q.prompt, q.options, q.correctIndex, q.explanation))
    }
    goldQuestions.forEach { q ->
        add(card("gold:${q.id}", "6. Валютные и золотые облигации", q.prompt, q.options, q.correctIndex, q.explanation))
    }
    reportQuestions.forEach { q ->
        add(card("report:${q.id}", "7. Отчётность и кредитный анализ", q.prompt, q.options, q.correctIndex, q.explanation))
    }
    addAll(issuerCards(sectors))
}

/**
 * Each session mixes scheduled recalls with new items in the earliest unfinished stage.
 * Stages unlock after all their items have been answered correctly at least once; mastery is
 * separately acquired through repeated, spaced recall. No requirement to study a reference.
 * At most one occurrence of an ID per plan, and no new advanced topic while an earlier
 * stage remains unfinished. If everything is ahead of schedule, optional practice is available.
 */
fun dailyPlan(
    cards: List<DailyCard>,
    reviews: Map<String, ReviewState>,
    today: Long,
    count: Int = DAILY_QUESTION_COUNT,
): List<DailyCard> {
    if (count <= 0 || cards.isEmpty()) return emptyList()
    val stages = cards.groupBy { it.lesson }.values.toList()
    val currentIndex = stages.indexOfFirst { stage -> stage.any { reviews[it.id]?.everCorrect != true } }
    val eligible = if (currentIndex < 0) cards else stages.take(currentIndex + 1).flatten()
    val due = eligible.filter { c ->
        reviews[c.id]?.let { it.dueDay <= today && it.lastDay < today } == true
    }.sortedWith(compareBy<DailyCard> { reviews.getValue(it.id).dueDay }
        .thenBy { reviews.getValue(it.id).lastCorrect })
    val fresh = eligible.filter { reviews[it.id] == null }
    val result = mutableListOf<DailyCard>()
    // Interleaving keeps reviews and new material in balance even with a long queue.
    val dueIter = due.iterator()
    val freshIter = fresh.iterator()
    while (result.size < count && (dueIter.hasNext() || freshIter.hasNext())) {
        if (dueIter.hasNext()) result.add(dueIter.next())
        if (result.size < count && freshIter.hasNext()) result.add(freshIter.next())
    }
    // A few extra questions may be practice (never farm XP). Prioritise wrong/lower mastery.
    if (result.size < count) {
        val selected = result.map { it.id }.toSet()
        result.addAll(eligible.filter { it.id !in selected && it.id in reviews }
            .sortedWith(compareBy<DailyCard> { reviews.getValue(it.id).lastDay == today }
                .thenBy { reviews.getValue(it.id).correctDays }
                .thenBy { reviews.getValue(it.id).lastDay })
            .take(count - result.size))
    }
    // Deterministic daily options make a restarted lesson stable, but avoid answer-position recall.
    return result.map { shuffleDailyCard(it, today) }
}

/** Shuffle the canonical curriculum item deterministically for the saved session day. */
fun shuffleDailyCard(c: DailyCard, today: Long): DailyCard {
    val q = c.question
    val correct = q.options[q.correctIndex]
    val options = q.options.distinct().shuffled(Random(today.hashCode() xor c.id.hashCode()))
    return c.copy(question = q.copy(options = options, correctIndex = options.indexOf(correct)))
}
