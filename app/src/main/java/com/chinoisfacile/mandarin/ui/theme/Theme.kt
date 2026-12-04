package com.chinoisfacile.mandarin.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class MandarinExtendedColors(
    val isDark: Boolean,
    val success: Color,
    val onSuccess: Color,
    val successShadow: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val learning: Color,
    val learningContainer: Color,
    val onLearningContainer: Color,
    val due: Color,
    val dueContainer: Color,
    val onDueContainer: Color,
    val errorAccent: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val neutral: Color,
    val neutralShadow: Color,
    val pathLocked: Color,
    val neutralContainer: Color,
    val onNeutralContainer: Color,
    val lessonNode: Color,
    val onLessonNode: Color,
    val lessonNodeShadow: Color,
    val lessonNodeContainer: Color,
    val onLessonNodeContainer: Color,
    val cardBorder: Color,
    val bannerGradientStart: Color,
    val bannerGradientEnd: Color,
    val bannerAccent: Color,
    val onBanner: Color,
    val progressGradientStart: Color,
    val progressGradientEnd: Color,
    val ctaContainer: Color,
    val onCtaContainer: Color,
    val tone1: Color,
    val tone2: Color,
    val tone3: Color,
    val tone4: Color,
    val tone5: Color,
) {
    fun toneColor(tone: Int): Color = when (tone) {
        1 -> tone1
        2 -> tone2
        3 -> tone3
        4 -> tone4
        else -> tone5
    }
}

private val LightExtendedColors = MandarinExtendedColors(
    isDark = false,
    success = SageSuccess,
    onSuccess = Color.White,
    successShadow = SageSuccessShadow,
    successContainer = SageSuccessContainer,
    onSuccessContainer = OnSageSuccessContainer,
    learning = LightLearning,
    learningContainer = LightLearningContainer,
    onLearningContainer = LightOnLearningContainer,
    due = LightDue,
    dueContainer = LightDueContainer,
    onDueContainer = LightOnDueContainer,
    errorAccent = VermilionError,
    errorContainer = VermilionErrorContainer,
    onErrorContainer = OnVermilionErrorContainer,
    neutral = LightOnSurfaceVariant,
    neutralShadow = LightNeutralShadow,
    pathLocked = LightPathLocked,
    neutralContainer = LightSurfaceVariant,
    onNeutralContainer = LightOnSurfaceVariant,
    lessonNode = LightLessonNode,
    onLessonNode = Color.White,
    lessonNodeShadow = LightLessonNodeShadow,
    lessonNodeContainer = LightLessonNodeContainer,
    onLessonNodeContainer = LightOnLessonNodeContainer,
    cardBorder = LightCardBorder,
    bannerGradientStart = KyotoMidnight,
    bannerGradientEnd = KyotoDuskBlue,
    bannerAccent = KyotoWarmSand,
    onBanner = Color(0xFFF4F1EA),
    progressGradientStart = KyotoDuskBlue,
    progressGradientEnd = KyotoPersimmon,
    ctaContainer = KyotoMidnight,
    onCtaContainer = Color.White,
    tone1 = Tone1Light,
    tone2 = Tone2Light,
    tone3 = Tone3Light,
    tone4 = Tone4Light,
    tone5 = Tone5Light,
)

private val DarkExtendedColors = MandarinExtendedColors(
    isDark = true,
    success = DarkSageSuccess,
    onSuccess = DarkOnSageSuccess,
    successShadow = DarkSageSuccessShadow,
    successContainer = DarkSageSuccessContainer,
    onSuccessContainer = DarkOnSageSuccessContainer,
    learning = DarkLearning,
    learningContainer = DarkLearningContainer,
    onLearningContainer = DarkOnLearningContainer,
    due = DarkDue,
    dueContainer = DarkDueContainer,
    onDueContainer = DarkOnDueContainer,
    errorAccent = DarkVermilionError,
    errorContainer = DarkVermilionErrorContainer,
    onErrorContainer = DarkOnVermilionErrorContainer,
    neutral = DarkOnSurfaceVariant,
    neutralShadow = DarkNeutralShadow,
    pathLocked = DarkPathLocked,
    neutralContainer = DarkSurfaceVariant,
    onNeutralContainer = DarkOnSurfaceVariant,
    lessonNode = DarkLessonNode,
    onLessonNode = DarkOnLessonNode,
    lessonNodeShadow = DarkLessonNodeShadow,
    lessonNodeContainer = DarkLessonNodeContainer,
    onLessonNodeContainer = DarkOnLessonNodeContainer,
    cardBorder = DarkCardBorder,
    bannerGradientStart = DarkSurfaceElevated,
    bannerGradientEnd = DarkSurface,
    bannerAccent = KyotoWarmSand,
    onBanner = DarkOnSurface,
    progressGradientStart = KyotoWarmSand,
    progressGradientEnd = KyotoPersimmon,
    ctaContainer = KyotoWarmSand,
    onCtaContainer = Color(0xFF09090B),
    tone1 = Tone1Dark,
    tone2 = Tone2Dark,
    tone3 = Tone3Dark,
    tone4 = Tone4Dark,
    tone5 = Tone5Dark,
)

private val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

object MandarinTheme {
    val extendedColors: MandarinExtendedColors
        @Composable get() = LocalExtendedColors.current
}

private val LightColors = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = Color.White,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = KyotoMidnight,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    error = VermilionError,
    onError = Color.White,
    errorContainer = VermilionErrorContainer,
    onErrorContainer = OnVermilionErrorContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkVermilionError,
    onError = DarkOnVermilionError,
    errorContainer = DarkVermilionErrorContainer,
    onErrorContainer = DarkOnVermilionErrorContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
)

@Composable
fun ChinoisFacileTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MandarinTypography,
            content = content,
        )
    }
}
