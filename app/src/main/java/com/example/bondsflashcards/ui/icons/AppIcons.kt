package com.example.bondsflashcards.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/*
 * Собственный набор иконок: тонкие линейные, в одном весе штриха.
 * Рисуются кодом, чтобы не тянуть библиотеку иконок и не зависеть от её версий.
 */
object AppIcons {

    /** Стрелка назад. */
    val Back: ImageVector = strokeIcon("Back") {
        moveTo(19f, 12f)
        lineTo(5.5f, 12f)
        moveTo(11f, 5.5f)
        lineTo(5f, 12f)
        lineTo(11f, 18.5f)
    }

    /** Шеврон вправо — намёк «нажми и перейдёшь». */
    val ChevronRight: ImageVector = strokeIcon("ChevronRight", strokeWidth = 2f) {
        moveTo(9.5f, 5.5f)
        lineTo(16f, 12f)
        lineTo(9.5f, 18.5f)
    }

    val Check: ImageVector = strokeIcon("Check", strokeWidth = 2.2f) {
        moveTo(5f, 12.5f)
        lineTo(9.5f, 17f)
        lineTo(19f, 6.5f)
    }

    val Close: ImageVector = strokeIcon("Close", strokeWidth = 2f) {
        moveTo(6.5f, 6.5f)
        lineTo(17.5f, 17.5f)
        moveTo(17.5f, 6.5f)
        lineTo(6.5f, 17.5f)
    }

    /** Документ — справочники и ОФЗ. */
    val Document: ImageVector = strokeIcon("Document") {
        roundRect(4.5f, 3f, 19.5f, 21f, 2.8f)
        moveTo(8.2f, 8.2f)
        lineTo(15.8f, 8.2f)
        moveTo(8.2f, 12f)
        lineTo(15.8f, 12f)
        moveTo(8.2f, 15.8f)
        lineTo(12.6f, 15.8f)
    }

    /** Сетка — сектора эмитентов. */
    val Grid: ImageVector = strokeIcon("Grid") {
        roundRect(4f, 4f, 10.6f, 10.6f, 2f)
        roundRect(13.4f, 4f, 20f, 10.6f, 2f)
        roundRect(4f, 13.4f, 10.6f, 20f, 2f)
        roundRect(13.4f, 13.4f, 20f, 20f, 2f)
    }

    /** Столбики — отчётность и метрики. */
    val Chart: ImageVector = strokeIcon("Chart") {
        moveTo(5.2f, 20f)
        lineTo(5.2f, 13.4f)
        moveTo(12f, 20f)
        lineTo(12f, 5.5f)
        moveTo(18.8f, 20f)
        lineTo(18.8f, 10f)
        moveTo(3.5f, 20f)
        lineTo(20.5f, 20f)
    }

    /** Щит — риск и защита в ВДО. */
    val Shield: ImageVector = strokeIcon("Shield") {
        moveTo(12f, 3.2f)
        lineTo(19.2f, 5.9f)
        lineTo(19.2f, 11.8f)
        quadTo(19.2f, 18f, 12f, 20.8f)
        quadTo(4.8f, 18f, 4.8f, 11.8f)
        lineTo(4.8f, 5.9f)
        close()
    }

    /** Стопка карточек — флеш-карты. */
    val Layers: ImageVector = strokeIcon("Layers") {
        moveTo(8f, 3.6f)
        lineTo(18f, 3.6f)
        quadTo(20.4f, 3.6f, 20.4f, 6f)
        lineTo(20.4f, 16.2f)
        roundRect(3.6f, 7.4f, 16.4f, 20.4f, 2.4f)
    }

    /** Книга — теория. */
    val Book: ImageVector = strokeIcon("Book") {
        moveTo(4.2f, 5.4f)
        lineTo(4.2f, 19.2f)
        lineTo(9f, 19.2f)
        quadTo(12f, 19.2f, 12f, 21.2f)
        quadTo(12f, 19.2f, 15f, 19.2f)
        lineTo(19.8f, 19.2f)
        lineTo(19.8f, 5.4f)
        lineTo(15f, 5.4f)
        quadTo(12f, 5.4f, 12f, 3.4f)
        quadTo(12f, 5.4f, 9f, 5.4f)
        close()
        moveTo(12f, 6.2f)
        lineTo(12f, 19.2f)
    }

    /** Молния — опыт и серия дней. */
    val Bolt: ImageVector = strokeIcon("Bolt") {
        moveTo(13.2f, 2.8f)
        lineTo(5.6f, 13.4f)
        lineTo(11.2f, 13.4f)
        lineTo(10.7f, 21.2f)
        lineTo(18.5f, 10.4f)
        lineTo(12.8f, 10.4f)
        close()
    }

    /** Звезда — лучший результат. */
    val Star: ImageVector = filledIcon("Star") {
        star(cx = 12f, cy = 12.2f, outer = 9.2f, inner = 4.1f)
    }

    /** Круг с «i» — пояснения и подсказки. */
    val Info: ImageVector = strokeIcon("Info") {
        circle(12f, 12f, 8.6f)
        moveTo(12f, 11.2f)
        lineTo(12f, 16.4f)
        dot(12f, 7.9f)
    }

    /** Галочка в круге — успех. */
    val CheckCircle: ImageVector = strokeIcon("CheckCircle") {
        circle(12f, 12f, 8.8f)
        moveTo(8.2f, 12.2f)
        lineTo(11f, 15f)
        lineTo(16f, 9.2f)
    }

    /** Глобус — валютные облигации. */
    val Globe: ImageVector = strokeIcon("Globe") {
        circle(12f, 12f, 8.6f)
        // «Экватор» и «меридиан»: два полуэллипса каждый.
        moveTo(3.4f, 12f)
        arcTo(8.6f, 3.6f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 20.6f, y1 = 12f)
        arcTo(8.6f, 3.6f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 3.4f, y1 = 12f)
        moveTo(12f, 3.4f)
        arcTo(3.6f, 8.6f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 12f, y1 = 20.6f)
        arcTo(3.6f, 8.6f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 12f, y1 = 3.4f)
    }

    /** Стопка слитков — золотые облигации. */
    val Ingots: ImageVector = strokeIcon("Ingots") {
        // Верхний слиток.
        moveTo(8.7f, 5.2f)
        lineTo(15.3f, 5.2f)
        lineTo(14.1f, 8.8f)
        lineTo(9.9f, 8.8f)
        close()
        // Средний.
        moveTo(6.6f, 10.6f)
        lineTo(17.4f, 10.6f)
        lineTo(16.2f, 14.2f)
        lineTo(7.8f, 14.2f)
        close()
        // Нижний.
        moveTo(4.4f, 16f)
        lineTo(19.6f, 16f)
        lineTo(18.2f, 19.6f)
        lineTo(5.8f, 19.6f)
        close()
    }

    /** Восходящая линия со стрелкой — линкеры и индексация. */
    val TrendingUp: ImageVector = strokeIcon("TrendingUp") {
        moveTo(4f, 17.4f)
        lineTo(9.6f, 11.6f)
        lineTo(13.4f, 15.2f)
        lineTo(19.4f, 7.4f)
        // Наконечник стрелки.
        moveTo(13.8f, 7.4f)
        lineTo(19.4f, 7.4f)
        lineTo(19.4f, 13f)
    }

    private fun strokeIcon(
        name: String,
        strokeWidth: Float = 1.9f,
        block: PathBuilder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block,
        )
    }.build()

    private fun filledIcon(name: String, block: PathBuilder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                stroke = null,
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathBuilder = block,
            )
        }.build()
}

/** Прямоугольник со скруглением: четыре прямых участка и четыре дуги. */
private fun PathBuilder.roundRect(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    radius: Float,
) {
    moveTo(left + radius, top)
    lineTo(right - radius, top)
    quadTo(right, top, right, top + radius)
    lineTo(right, bottom - radius)
    quadTo(right, bottom, right - radius, bottom)
    lineTo(left + radius, bottom)
    quadTo(left, bottom, left, bottom - radius)
    lineTo(left, top + radius)
    quadTo(left, top, left + radius, top)
    close()
}

private fun PathBuilder.circle(cx: Float, cy: Float, r: Float) {
    moveTo(cx - r, cy)
    arcTo(r, r, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = cx + r, y1 = cy)
    arcTo(r, r, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = cx - r, y1 = cy)
    close()
}

/** Точка: короткий штрих с круглым концом читается как точка. */
private fun PathBuilder.dot(cx: Float, cy: Float) {
    moveTo(cx, cy)
    lineTo(cx + 0.01f, cy)
}

private fun PathBuilder.star(cx: Float, cy: Float, outer: Float, inner: Float) {
    for (i in 0 until 10) {
        val radius = if (i % 2 == 0) outer else inner
        val angle = (-90.0 + i * 36.0) * PI / 180.0
        val x = (cx + radius * cos(angle)).toFloat()
        val y = (cy + radius * sin(angle)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}
