package com.chinoisfacile.mandarin.ui.navigation

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

private const val NAV_STROKE_INACTIVE = 1.75f
private const val NAV_STROKE_ACTIVE = 2.1f

val NavIconPath: ImageVector by lazy {
    ImageVector.Builder(
        name = "NavIconPath",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = NAV_STROKE_INACTIVE,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(12f, 2f)
            arcToRelative(10f, 10f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 0f, dy1 = 20f)
            arcToRelative(10f, 10f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 0f, dy1 = -20f)
            close()
        }
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = NAV_STROKE_INACTIVE,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(16.24f, 7.76f)
            lineTo(14.12f, 14.12f)
            lineTo(7.76f, 16.24f)
            lineTo(9.88f, 9.88f)
            close()
        }
    }.build()
}

val NavIconPathActive: ImageVector by lazy {
    ImageVector.Builder(
        name = "NavIconPathActive",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = NAV_STROKE_ACTIVE,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(12f, 2f)
            arcToRelative(10f, 10f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 0f, dy1 = 20f)
            arcToRelative(10f, 10f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 0f, dy1 = -20f)
            close()
        }
        path(
            fill = SolidColor(Color.Black),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.4f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(16.24f, 7.76f)
            lineTo(14.12f, 14.12f)
            lineTo(7.76f, 16.24f)
            lineTo(9.88f, 9.88f)
            close()
        }
    }.build()
}

val NavIconLexicon: ImageVector by lazy {
    buildLexiconIcon(
        name = "NavIconLexicon",
        strokeWidth = NAV_STROKE_INACTIVE,
        filled = false,
    )
}

val NavIconLexiconActive: ImageVector by lazy {
    buildLexiconIcon(
        name = "NavIconLexiconActive",
        strokeWidth = NAV_STROKE_ACTIVE,
        filled = true,
    )
}

private fun buildLexiconIcon(
    name: String,
    strokeWidth: Float,
    filled: Boolean,
): ImageVector {
    return ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = if (filled) SolidColor(Color.Black) else null,
            fillAlpha = if (filled) 0.14f else 1f,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(2f, 4f)
            horizontalLineTo(8f)
            arcToRelative(4f, 4f, 0f, isMoreThanHalf = false, isPositiveArc = true, dx1 = 4f, dy1 = 4f)
            arcToRelative(4f, 4f, 0f, isMoreThanHalf = false, isPositiveArc = true, dx1 = 4f, dy1 = -4f)
            horizontalLineTo(22f)
            verticalLineTo(18f)
            horizontalLineTo(16f)
            arcToRelative(4f, 4f, 0f, isMoreThanHalf = false, isPositiveArc = false, dx1 = -4f, dy1 = 4f)
            arcToRelative(4f, 4f, 0f, isMoreThanHalf = false, isPositiveArc = false, dx1 = -4f, dy1 = -4f)
            horizontalLineTo(2f)
            close()
        }
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(12f, 7f)
            lineTo(12f, 20f)
        }
    }.build()
}

val NavIconProgress: ImageVector by lazy {
    buildProgressIcon(name = "NavIconProgress", strokeWidth = NAV_STROKE_INACTIVE)
}

val NavIconProgressActive: ImageVector by lazy {
    buildProgressIcon(name = "NavIconProgressActive", strokeWidth = 2.6f)
}

private fun buildProgressIcon(name: String, strokeWidth: Float): ImageVector {
    return ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(6f, 20f)
            lineTo(6f, 14f)
            moveTo(12f, 20f)
            lineTo(12f, 8f)
            moveTo(18f, 20f)
            lineTo(18f, 4f)
        }
    }.build()
}

val NavIconSettings: ImageVector by lazy {
    buildSettingsIcon(
        name = "NavIconSettings",
        strokeWidth = NAV_STROKE_INACTIVE,
        fillHandles = false,
    )
}

val NavIconSettingsActive: ImageVector by lazy {
    buildSettingsIcon(
        name = "NavIconSettingsActive",
        strokeWidth = NAV_STROKE_ACTIVE,
        fillHandles = true,
    )
}

private fun buildSettingsIcon(
    name: String,
    strokeWidth: Float,
    fillHandles: Boolean,
): ImageVector {
    return ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(4f, 6f)
            lineTo(8f, 6f)
            moveTo(12f, 6f)
            lineTo(20f, 6f)
            moveTo(4f, 12f)
            lineTo(14f, 12f)
            moveTo(18f, 12f)
            lineTo(20f, 12f)
            moveTo(4f, 18f)
            lineTo(7f, 18f)
            moveTo(11f, 18f)
            lineTo(20f, 18f)
        }
        val handleFill = if (fillHandles) SolidColor(Color.Black) else null
        path(
            fill = handleFill,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(10f, 4f)
            arcToRelative(2f, 2f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 0f, dy1 = 4f)
            arcToRelative(2f, 2f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 0f, dy1 = -4f)
            close()
        }
        path(
            fill = handleFill,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(16f, 10f)
            arcToRelative(2f, 2f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 0f, dy1 = 4f)
            arcToRelative(2f, 2f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 0f, dy1 = -4f)
            close()
        }
        path(
            fill = handleFill,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        ) {
            moveTo(9f, 16f)
            arcToRelative(2f, 2f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 0f, dy1 = 4f)
            arcToRelative(2f, 2f, 0f, isMoreThanHalf = true, isPositiveArc = true, dx1 = 0f, dy1 = -4f)
            close()
        }
    }.build()
}
