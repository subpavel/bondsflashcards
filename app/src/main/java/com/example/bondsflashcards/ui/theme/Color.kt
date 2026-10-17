package com.example.bondsflashcards.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/*
 * Палитра приложения построена вокруг зелёного цвета логотипа (сертификат облигации):
 * деньги, рост, учёт. Всё остальное — спокойные тёмно-зелёные нейтрали,
 * чтобы длинные списки и тесты не утомляли глаза.
 */

// ——— Брендовый зелёный ———
private val Green10 = Color(0xFF00210F)
private val Green20 = Color(0xFF00391F)
private val Green30 = Color(0xFF00522F)
private val Green40 = Color(0xFF00794A)
private val Green60 = Color(0xFF2DBB75)
private val Green80 = Color(0xFF5FDDA0)
private val Green90 = Color(0xFFA8F0C6)
private val Green95 = Color(0xFFD3F8E1)

// ——— Синий акцент (ОФЗ, государственный долг) ———
private val Blue10 = Color(0xFF001E2C)
private val Blue30 = Color(0xFF004D63)
private val Blue40 = Color(0xFF00668C)
private val Blue80 = Color(0xFF7DD0F5)
private val Blue90 = Color(0xFFC7E7F7)
private val Blue95 = Color(0xFFE3F4FB)

// ——— Янтарный акцент (риск, ВДО) ———
private val Amber10 = Color(0xFF2B1700)
private val Amber30 = Color(0xFF663E00)
private val Amber40 = Color(0xFF8A5A00)
private val Amber80 = Color(0xFFF5BE48)
private val Amber90 = Color(0xFFFFDFA3)
private val Amber95 = Color(0xFFFFEFD2)

// ——— Нейтрали ———
private val NeutralLightBackground = Color(0xFFF3F8F5)
private val NeutralLightSurface = Color(0xFFFBFDFC)
private val NeutralLightOnSurface = Color(0xFF151C18)
private val NeutralLightVariant = Color(0xFF404943)
private val NeutralLightOutline = Color(0xFF6E7871)
private val NeutralLightOutlineVariant = Color(0xFFC2CBC5)

private val NeutralDarkBackground = Color(0xFF0A110D)
private val NeutralDarkSurface = Color(0xFF0A110D)
private val NeutralDarkOnSurface = Color(0xFFDFE4DF)
private val NeutralDarkVariant = Color(0xFFBFC9C1)
private val NeutralDarkOutline = Color(0xFF88938C)
private val NeutralDarkOutlineVariant = Color(0xFF3E4A43)

// ——— Красный для ошибок ———
private val RedLight = Color(0xFFB3261E)
private val RedLightContainer = Color(0xFFFBE1DE)
private val RedLightOnContainer = Color(0xFF410E0B)
private val RedDark = Color(0xFFFFB4AB)
private val RedDarkContainer = Color(0xFF5C1410)
private val RedDarkOnContainer = Color(0xFFFFDAD6)

val LightColorScheme = lightColorScheme(
    primary = Green40,
    onPrimary = Color.White,
    primaryContainer = Green90,
    onPrimaryContainer = Green10,
    inversePrimary = Green80,

    secondary = Blue40,
    onSecondary = Color.White,
    secondaryContainer = Blue90,
    onSecondaryContainer = Blue10,

    tertiary = Amber40,
    onTertiary = Color.White,
    tertiaryContainer = Amber90,
    onTertiaryContainer = Amber10,

    background = NeutralLightBackground,
    onBackground = NeutralLightOnSurface,
    surface = NeutralLightSurface,
    onSurface = NeutralLightOnSurface,
    surfaceVariant = Color(0xFFDEE5E0),
    onSurfaceVariant = NeutralLightVariant,
    surfaceTint = Green40,
    inverseSurface = Color(0xFF2A322D),
    inverseOnSurface = Color(0xFFEDF2EE),

    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF7FAF8),
    surfaceContainer = Color(0xFFEDF3EF),
    surfaceContainerHigh = Color(0xFFE7EEE9),
    surfaceContainerHighest = Color(0xFFE1E9E3),

    error = RedLight,
    onError = Color.White,
    errorContainer = RedLightContainer,
    onErrorContainer = RedLightOnContainer,

    outline = NeutralLightOutline,
    outlineVariant = NeutralLightOutlineVariant,
    scrim = Color.Black,
)

val DarkColorScheme = darkColorScheme(
    primary = Green80,
    onPrimary = Green20,
    primaryContainer = Green30,
    onPrimaryContainer = Green90,
    inversePrimary = Green40,

    secondary = Blue80,
    onSecondary = Blue10,
    secondaryContainer = Blue30,
    onSecondaryContainer = Blue90,

    tertiary = Amber80,
    onTertiary = Amber10,
    tertiaryContainer = Amber30,
    onTertiaryContainer = Amber90,

    background = NeutralDarkBackground,
    onBackground = NeutralDarkOnSurface,
    surface = NeutralDarkSurface,
    onSurface = NeutralDarkOnSurface,
    surfaceVariant = Color(0xFF39433C),
    onSurfaceVariant = NeutralDarkVariant,
    surfaceTint = Green80,
    inverseSurface = NeutralDarkOnSurface,
    inverseOnSurface = Color(0xFF222A25),

    // В тёмной теме карточки чуть светлее фона — иначе они читаются как провалы.
    surfaceContainerLowest = Color(0xFF111A15),
    surfaceContainerLow = Color(0xFF16211B),
    surfaceContainer = Color(0xFF1B2620),
    surfaceContainerHigh = Color(0xFF22302A),
    surfaceContainerHighest = Color(0xFF2C3A33),

    error = RedDark,
    onError = Color(0xFF690005),
    errorContainer = RedDarkContainer,
    onErrorContainer = RedDarkOnContainer,

    outline = NeutralDarkOutline,
    outlineVariant = NeutralDarkOutlineVariant,
    scrim = Color.Black,
)

/**
 * Цвета, которых нет в Material: правильный/неправильный ответ и акценты разделов.
 * Каждый раздел получает свой оттенок — по списку меню видно, где что, ещё до чтения.
 */
@Immutable
data class AppColors(
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val onDangerContainer: Color,
    val ofz: Color,
    val ofzContainer: Color,
    val vdo: Color,
    val vdoContainer: Color,
    val report: Color,
    val reportContainer: Color,
    val sector: Color,
    val sectorContainer: Color,
    val theory: Color,
    val theoryContainer: Color,
    val cards: Color,
    val cardsContainer: Color,
    /** Валютные облигации: стальной синий. */
    val currency: Color,
    val currencyContainer: Color,
    /** Золотые облигации: тёплое золото. */
    val gold: Color,
    val goldContainer: Color,
    /** Линкеры: винно-красный, отдельный от золота и от цвета ошибки. */
    val linker: Color,
    val linkerContainer: Color,
    /** Градиент главного экрана: от плотного зелёного к более глубокому. */
    val heroGradient: List<Color>,
)

val LightAppColors = AppColors(
    success = Color(0xFF136C3B),
    successContainer = Color(0xFFD3F5E1),
    onSuccessContainer = Color(0xFF042112),
    danger = RedLight,
    dangerContainer = RedLightContainer,
    onDangerContainer = RedLightOnContainer,
    ofz = Blue40,
    ofzContainer = Blue95,
    vdo = Color(0xFF9A5B00),
    vdoContainer = Amber95,
    report = Color(0xFF5B429C),
    reportContainer = Color(0xFFEDE7FB),
    sector = Color(0xFF0B6E60),
    sectorContainer = Color(0xFFD2F3EC),
    theory = Color(0xFF2C6E31),
    theoryContainer = Color(0xFFDBF2DC),
    cards = Color(0xFFA33163),
    cardsContainer = Color(0xFFFBE0EA),
    currency = Color(0xFF34558B),
    currencyContainer = Color(0xFFE2EAF7),
    gold = Color(0xFF7A6000),
    goldContainer = Color(0xFFFFF1BF),
    linker = Color(0xFF8E2440),
    linkerContainer = Color(0xFFFBE1E6),
    heroGradient = listOf(Color(0xFF007D57), Color(0xFF005C3F)),
)

val DarkAppColors = AppColors(
    success = Color(0xFF7ED9A4),
    successContainer = Color(0xFF133F26),
    onSuccessContainer = Color(0xFFCDEFD9),
    danger = RedDark,
    dangerContainer = RedDarkContainer,
    onDangerContainer = RedDarkOnContainer,
    ofz = Blue80,
    ofzContainer = Color(0xFF0F2E3D),
    vdo = Amber80,
    vdoContainer = Color(0xFF3B2B08),
    report = Color(0xFFC2AEF0),
    reportContainer = Color(0xFF2C2347),
    sector = Color(0xFF6FD9C6),
    sectorContainer = Color(0xFF0C3430),
    theory = Color(0xFF9BD89E),
    theoryContainer = Color(0xFF1B3620),
    cards = Color(0xFFF2A0C2),
    cardsContainer = Color(0xFF3D1C2A),
    currency = Color(0xFFA9C4F0),
    currencyContainer = Color(0xFF1B2942),
    gold = Color(0xFFEFC654),
    goldContainer = Color(0xFF3B2D05),
    linker = Color(0xFFF2A3B2),
    linkerContainer = Color(0xFF3D1620),
    heroGradient = listOf(Color(0xFF0C7A54), Color(0xFF06452E)),
)

val LocalAppColors = staticCompositionLocalOf { LightAppColors }

/** Мягкая подсветка карточек разделов — вместо плоского серого. */
val AppColors.heroBrush: Brush
    get() = Brush.linearGradient(heroGradient)
