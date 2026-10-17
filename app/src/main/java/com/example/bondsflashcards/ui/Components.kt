package com.example.bondsflashcards.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.bondsflashcards.data.PlayerLevel
import com.example.bondsflashcards.ui.icons.AppIcons
import com.example.bondsflashcards.ui.theme.LocalAppColors
import com.example.bondsflashcards.ui.theme.SectionLabelStyle

/*
 * Общие кирпичи интерфейса. Держим их здесь, чтобы экраны описывали только смысл,
 * а толщина штрихов, отступы и радиусы совпадали везде.
 */

/** Уровень и опыт, доступные любой шапке. */
val LocalPlayerLevel = compositionLocalOf<PlayerLevel?> { null }
val LocalOnLevelClick = staticCompositionLocalOf<() -> Unit> { {} }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppBar(title: String, onBack: (() -> Unit)?) {
    val level = LocalPlayerLevel.current
    val onLevelClick = LocalOnLevelClick.current
    TopAppBar(
        title = {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        AppIcons.Back,
                        contentDescription = "Назад",
                        modifier = Modifier.size(23.dp),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        actions = {
            if (level != null) {
                LevelBadge(level, onLevelClick)
                Spacer(Modifier.width(8.dp))
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
        )
    )
}

@Composable
fun AppScaffold(
    title: String,
    onBack: (() -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit
) {
    // Системный жест «назад» и стрелка в шапке ведут в одно место.
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }
    Scaffold(
        topBar = { AppBar(title, onBack) },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        content(padding)
    }
}

/** Значок уровня: кольцо прогресса с номером и опытом. Нажатие — экран прогресса. */
@Composable
private fun LevelBadge(level: PlayerLevel, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(contentAlignment = Alignment.Center) {
            ProgressRing(
                progress = level.progress,
                modifier = Modifier.size(28.dp),
                strokeWidth = 3.dp,
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
            )
            Text(
                level.level.toString(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(Modifier.width(6.dp))
        Text(
            "${level.xp} XP",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
    }
}

/** Кольцевой прогресс: дуга с круглым концом, плавно догоняющая значение. */
@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 6.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.outlineVariant,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 650),
        label = "ring"
    )
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.matchParentSize()) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2f
            val diameter = size.minDimension - stroke
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                size = androidx.compose.ui.geometry.Size(diameter, diameter),
                style = Stroke(width = stroke),
            )
            if (animated > 0.001f) {
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * animated,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                    size = androidx.compose.ui.geometry.Size(diameter, diameter),
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
        content()
    }
}

/** Линейный прогресс с собственным треком: без лишних точек на конце. */
@Composable
fun ThinProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 500),
        label = "bar"
    )
    Canvas(modifier = modifier.height(height)) {
        val radius = size.height / 2f
        drawRoundRect(
            color = trackColor,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius, radius)
        )
        if (animated > 0.001f) {
            drawRoundRect(
                color = color,
                size = androidx.compose.ui.geometry.Size(size.width * animated, size.height),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius, radius)
            )
        }
    }
}

/** Карточка, которая заметно реагирует на палец: лёгкое сжатие плюс ripple. */
@Composable
fun PressableCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    shape: androidx.compose.ui.graphics.Shape = MaterialTheme.shapes.medium,
    border: BorderStroke? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.975f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "press"
    )
    Card(
        modifier = modifier.graphicsLayer { scaleX = scale; scaleY = scale },
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = border,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .clickable(
                    interactionSource = interaction,
                    indication = LocalIndication.current,
                    onClick = onClick,
                )
                .padding(contentPadding),
            content = content,
        )
    }
}

/** Иконка на цветной подложке — быстрый визуальный якорь раздела. */
@Composable
fun IconBadge(
    icon: ImageVector,
    tint: Color,
    container: Color,
    size: Dp = 42.dp,
    iconSize: Dp = 21.dp,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(13.dp),
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(shape)
            .background(container),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(iconSize))
    }
}

/** Компактная плашка: иконка и подпись. */
@Composable
fun InfoChip(
    text: String,
    container: Color,
    content: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconSize: Dp = 13.dp,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(container)
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(iconSize))
        }
        Text(text, style = MaterialTheme.typography.labelSmall, color = content, maxLines = 1)
    }
}

/** Заголовок раздела: акцентная черта и капс с разрядкой. */
@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.padding(top = 10.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .width(3.dp)
                .height(13.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(MaterialTheme.colorScheme.primary)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text.uppercase(),
            style = SectionLabelStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Пункт меню с иконкой раздела и шевроном. */
@Composable
fun MenuCard(
    title: String,
    description: String,
    icon: ImageVector,
    tint: Color,
    tintContainer: Color,
    onClick: () -> Unit,
    best: Int? = null,
) {
    PressableCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceContainerHigh),
        contentPadding = 14.dp,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon = icon, tint = tint, container = tintContainer)
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (best != null) {
                    Spacer(Modifier.height(7.dp))
                    InfoChip(
                        text = "Лучший результат: $best%",
                        container = LocalAppColors.current.successContainer,
                        content = LocalAppColors.current.onSuccessContainer,
                        icon = AppIcons.Star,
                        iconSize = 11.dp,
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
            Icon(
                AppIcons.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/** Состояние варианта ответа — общее для тестов и флеш-карточек. */
enum class OptionState { Idle, Correct, Wrong, Dimmed }

/** Вариант ответа: буква в кружке, текст и цветовая реакция на выбор. */
@Composable
fun OptionRow(
    letter: String,
    text: String,
    state: OptionState,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    val colors = LocalAppColors.current
    val scheme = MaterialTheme.colorScheme
    val container by animateColorAsState(
        targetValue = when (state) {
            OptionState.Idle -> scheme.surfaceContainerLowest
            OptionState.Correct -> colors.successContainer
            OptionState.Wrong -> colors.dangerContainer
            OptionState.Dimmed -> scheme.surfaceContainerLow
        },
        animationSpec = tween(180),
        label = "optionContainer"
    )
    val accent by animateColorAsState(
        targetValue = when (state) {
            OptionState.Idle -> scheme.outlineVariant
            OptionState.Correct -> colors.success
            OptionState.Wrong -> colors.danger
            OptionState.Dimmed -> scheme.surfaceContainerHigh
        },
        animationSpec = tween(180),
        label = "optionBorder"
    )
    val content = when (state) {
        OptionState.Idle -> scheme.onSurface
        OptionState.Correct -> colors.onSuccessContainer
        OptionState.Wrong -> colors.onDangerContainer
        OptionState.Dimmed -> scheme.onSurfaceVariant
    }
    val borderWidth = if (state == OptionState.Idle || state == OptionState.Dimmed) 1.dp else 1.6.dp
    // Кружок с буквой должен читаться и в тёмной теме: заливка плотнее, чем акцент рамки.
    val badgeContainer by animateColorAsState(
        targetValue = when (state) {
            OptionState.Idle -> scheme.surfaceContainerHigh
            OptionState.Correct -> colors.successContainer
            OptionState.Wrong -> colors.dangerContainer
            OptionState.Dimmed -> scheme.surfaceContainer
        },
        animationSpec = tween(180),
        label = "optionBadge"
    )
    val badgeContent = when (state) {
        OptionState.Correct -> colors.success
        OptionState.Wrong -> colors.danger
        OptionState.Dimmed -> scheme.onSurfaceVariant
        OptionState.Idle -> scheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .background(container)
            .border(borderWidth, accent, MaterialTheme.shapes.small)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .clip(CircleShape)
                .background(badgeContainer),
            contentAlignment = Alignment.Center
        ) {
            when (state) {
                OptionState.Correct -> Icon(
                    AppIcons.Check,
                    contentDescription = null,
                    tint = colors.success,
                    modifier = Modifier.size(15.dp)
                )
                OptionState.Wrong -> Icon(
                    AppIcons.Close,
                    contentDescription = null,
                    tint = colors.danger,
                    modifier = Modifier.size(14.dp)
                )
                else -> Text(
                    letter,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = badgeContent
                )
            }
        }
        Spacer(Modifier.width(11.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (state == OptionState.Correct || state == OptionState.Wrong) {
                FontWeight.Medium
            } else {
                FontWeight.Normal
            },
            color = content,
            modifier = Modifier.weight(1f)
        )
    }
}

/** Буква варианта: А, Б, В, Г, Д… */
fun optionLetter(index: Int): String {
    val alphabet = listOf("А", "Б", "В", "Г", "Д", "Е")
    return alphabet.getOrElse(index) { (index + 1).toString() }
}

/** Небольшая статистическая плитка: значение сверху, подпись снизу. */
@Composable
fun StatTile(
    value: String,
    label: String,
    icon: ImageVector,
    tint: Color,
    container: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(1.dp, MaterialTheme.colorScheme.surfaceContainerHigh, MaterialTheme.shapes.small)
            .padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
        IconBadge(icon = icon, tint = tint, container = container, size = 30.dp, iconSize = 16.dp)
        Spacer(Modifier.height(10.dp))
        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
