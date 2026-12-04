package com.chinoisfacile.mandarin.ui.stats

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chinoisfacile.mandarin.R
import com.chinoisfacile.mandarin.data.model.HskLevelMastery
import com.chinoisfacile.mandarin.domain.srs.StudyDayStatus
import com.chinoisfacile.mandarin.domain.time.StudyTimeAggregator
import com.chinoisfacile.mandarin.domain.time.StudyTimePeriod
import com.chinoisfacile.mandarin.domain.time.StudyTimeSummary
import com.chinoisfacile.mandarin.ui.components.MetricPillRow
import com.chinoisfacile.mandarin.ui.theme.DarkSageSuccess
import com.chinoisfacile.mandarin.ui.theme.EditorialTextStyles
import com.chinoisfacile.mandarin.ui.theme.KyotoPersimmon
import com.chinoisfacile.mandarin.ui.theme.MandarinTheme
import java.text.NumberFormat
import java.util.Locale

@Composable
fun StatsScreen(
    viewModel: StatsViewModel,
    onOpenLevelInLexicon: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    if (uiState.isLoading) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }
        return
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "stats_header", contentType = "header") {
            Text(
                text = stringResource(R.string.stats_title),
                style = MaterialTheme.typography.headlineMedium,
            )
        }

        item(key = "stats_hero", contentType = "hero") {
            ProgressHeroCard(
                currentStreak = uiState.stats.currentStreak,
                longestStreak = uiState.stats.longestStreak,
                lastSevenDays = uiState.lastSevenDays,
                selectedPeriod = uiState.selectedStudyTimePeriod,
                studyTimeSummary = uiState.studyTimeSummary,
                totalStudyTimeSeconds = uiState.totalStudyTimeSeconds,
                onSelectPeriod = viewModel::onSelectStudyTimePeriod,
                averageAccuracyPercent = uiState.averageAccuracyPercent,
                sessionsCompleted = uiState.stats.sessionsCompleted,
            )
        }

        val focusLevel = uiState.focusLevel ?: uiState.levels.firstOrNull()
        if (focusLevel != null) {
            item(key = "stats_vocab_overview", contentType = "vocab_overview") {
                VocabularyOverviewCard(
                    focusLevel = focusLevel,
                    availableLevels = uiState.levels,
                    onSelectFocusLevel = viewModel::onSelectOverviewFocusLevel,
                    onOpenInLexicon = { level ->
                        viewModel.onSelectHskLevel(level)
                        onOpenLevelInLexicon(level)
                    },
                    totalStartedCount = uiState.totalMasteredCount + uiState.totalLearningCount,
                    totalCatalogCount = uiState.totalWordsCount,
                )
            }
        }
    }
}

@Composable
private fun ProgressHeroCard(
    currentStreak: Int,
    longestStreak: Int,
    lastSevenDays: List<StudyDayStatus>,
    selectedPeriod: StudyTimePeriod,
    studyTimeSummary: StudyTimeSummary,
    totalStudyTimeSeconds: Long,
    onSelectPeriod: (StudyTimePeriod) -> Unit,
    averageAccuracyPercent: Int?,
    sessionsCompleted: Int,
) {
    val extended = MandarinTheme.extendedColors
    val streakActive = currentStreak > 0
    val formattedPeriodDuration = remember(studyTimeSummary.totalSeconds) {
        StudyTimeAggregator.formatDuration(studyTimeSummary.totalSeconds)
    }
    val formattedTotalDuration = remember(totalStudyTimeSeconds) {
        StudyTimeAggregator.formatDuration(totalStudyTimeSeconds)
    }
    val periodOptions = remember {
        listOf(
            StudyTimePeriod.TODAY to R.string.stats_study_time_period_today,
            StudyTimePeriod.WEEK to R.string.stats_study_time_period_week,
            StudyTimePeriod.MONTH to R.string.stats_study_time_period_month,
            StudyTimePeriod.YEAR to R.string.stats_study_time_period_year,
            StudyTimePeriod.ALL_TIME to R.string.stats_study_time_period_all,
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        border = BorderStroke(
            width = 1.dp,
            color = if (extended.isDark) {
                extended.cardBorder
            } else {
                extended.bannerAccent.copy(alpha = 0.28f)
            },
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            extended.bannerGradientStart,
                            extended.bannerGradientEnd,
                        ),
                    ),
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = if (streakActive) KyotoPersimmon else extended.onBanner.copy(alpha = 0.6f),
                        modifier = Modifier.size(26.dp),
                    )
                    Text(
                        text = stringResource(R.string.stats_streak_days_title, currentStreak),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = extended.onBanner,
                    )
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, extended.bannerAccent.copy(alpha = 0.45f)),
                ) {
                    Text(
                        text = stringResource(R.string.stats_best_streak_short, longestStreak),
                        style = EditorialTextStyles.Badge,
                        color = extended.bannerAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                lastSevenDays.forEach { day ->
                    SevenDayBadge(day = day)
                }
            }

            HorizontalDivider(thickness = 1.dp, color = Color.White.copy(alpha = 0.14f))

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = formattedPeriodDuration,
                        style = EditorialTextStyles.StatValue.copy(
                            fontSize = 28.sp,
                            lineHeight = 34.sp,
                        ),
                        color = extended.bannerAccent,
                    )

                    val avgSeconds = studyTimeSummary.averagePerDaySeconds
                    val secondaryText = if (avgSeconds != null) {
                        stringResource(
                            R.string.stats_study_time_avg_per_day,
                            StudyTimeAggregator.formatDuration(avgSeconds),
                        )
                    } else {
                        stringResource(R.string.stats_study_time_today_hint)
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = secondaryText,
                            style = EditorialTextStyles.Counter,
                            color = extended.onBanner.copy(alpha = 0.78f),
                        )
                        if (selectedPeriod != StudyTimePeriod.TODAY && studyTimeSummary.activeDaysCount > 0) {
                            Text(
                                text = stringResource(
                                    R.string.stats_study_time_active_days,
                                    studyTimeSummary.activeDaysCount,
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = extended.onBanner.copy(alpha = 0.65f),
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    periodOptions.forEach { (period, labelRes) ->
                        val selected = period == selectedPeriod
                        Surface(
                            onClick = { onSelectPeriod(period) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(50),
                            color = if (selected) {
                                extended.bannerAccent.copy(alpha = 0.22f)
                            } else {
                                Color.White.copy(alpha = 0.08f)
                            },
                            contentColor = if (selected) {
                                extended.bannerAccent
                            } else {
                                extended.onBanner.copy(alpha = 0.78f)
                            },
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (selected) {
                                    extended.bannerAccent.copy(alpha = 0.75f)
                                } else {
                                    Color.White.copy(alpha = 0.12f)
                                },
                            ),
                        ) {
                            Box(
                                modifier = Modifier.padding(horizontal = 2.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = stringResource(labelRes),
                                    style = EditorialTextStyles.Badge,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = Color.White.copy(alpha = 0.14f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                HeroMicroStat(
                    icon = Icons.Rounded.TrackChanges,
                    iconTint = DarkSageSuccess,
                    value = averageAccuracyPercent?.let {
                        stringResource(R.string.summary_accuracy_value, it)
                    } ?: stringResource(R.string.stats_no_accuracy_placeholder),
                    label = stringResource(R.string.stats_avg_accuracy_label),
                    modifier = Modifier.weight(1f),
                )
                HeroMicroStat(
                    icon = Icons.Rounded.EventAvailable,
                    iconTint = KyotoPersimmon,
                    value = sessionsCompleted.toString(),
                    label = stringResource(R.string.stats_sessions_label),
                    modifier = Modifier.weight(1f),
                )
                HeroMicroStat(
                    icon = Icons.Rounded.Schedule,
                    iconTint = extended.bannerAccent,
                    value = formattedTotalDuration,
                    label = stringResource(R.string.stats_study_time_total_label),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SevenDayBadge(day: StudyDayStatus) {
    val extended = MandarinTheme.extendedColors
    val circleColor = if (day.isActive) {
        KyotoPersimmon
    } else {
        Color.White.copy(alpha = 0.12f)
    }
    val todayRingModifier = if (day.isToday) {
        Modifier.border(
            width = 1.5.dp,
            color = extended.bannerAccent,
            shape = CircleShape,
        )
    } else {
        Modifier
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(circleColor)
                .then(todayRingModifier),
            contentAlignment = Alignment.Center,
        ) {
            if (day.isActive) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Text(
            text = day.shortLabel,
            style = EditorialTextStyles.Badge,
            fontWeight = if (day.isToday) FontWeight.Bold else FontWeight.Medium,
            color = if (day.isToday) {
                extended.bannerAccent
            } else {
                extended.onBanner.copy(alpha = 0.78f)
            },
        )
    }
}

@Composable
private fun HeroMicroStat(
    icon: ImageVector,
    iconTint: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    val extended = MandarinTheme.extendedColors
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = value,
                style = EditorialTextStyles.StatValue,
                color = extended.onBanner,
                maxLines = 1,
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = extended.onBanner.copy(alpha = 0.78f),
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VocabularyOverviewCard(
    focusLevel: HskLevelMastery,
    availableLevels: List<HskLevelMastery>,
    onSelectFocusLevel: (Int) -> Unit,
    onOpenInLexicon: (Int) -> Unit,
    totalStartedCount: Int,
    totalCatalogCount: Int,
) {
    val extended = MandarinTheme.extendedColors
    val focusStarted = focusLevel.masteredCount + focusLevel.learningCount
    val focusPercent = if (focusLevel.totalCount > 0) {
        (focusStarted * 100) / focusLevel.totalCount
    } else {
        0
    }
    val numberFormatter = remember { NumberFormat.getIntegerInstance(Locale.US) }
    val selectableLevels = remember(availableLevels) {
        if (availableLevels.isNotEmpty()) availableLevels.map { it.hskLevel } else (1..6).toList()
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, extended.cardBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(R.string.stats_vocab_overview_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )

            OverviewHskLevelSelectorRow(
                levels = selectableLevels,
                selectedLevel = focusLevel.hskLevel,
                onSelectLevel = onSelectFocusLevel,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                VocabProgressRing(
                    masteredCount = focusLevel.masteredCount,
                    learningCount = focusLevel.learningCount,
                    totalCount = focusLevel.totalCount,
                    centerPercent = focusPercent,
                    size = 84.dp,
                    strokeWidth = 9.dp,
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(
                            R.string.stats_vocab_started_ratio,
                            focusStarted,
                            focusLevel.totalCount,
                        ),
                        style = EditorialTextStyles.Counter,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    MetricPillRow(
                        label = stringResource(R.string.stats_badge_mastered),
                        value = focusLevel.masteredCount.toString(),
                        valueContainerColor = extended.successContainer.copy(alpha = 0.72f),
                        valueContentColor = extended.onSuccessContainer,
                    )
                    MetricPillRow(
                        label = stringResource(R.string.stats_badge_learning),
                        value = focusLevel.learningCount.toString(),
                        valueContainerColor = extended.learningContainer.copy(alpha = 0.72f),
                        valueContentColor = extended.onLearningContainer,
                    )
                    MetricPillRow(
                        label = stringResource(R.string.lexicon_filter_due),
                        value = focusLevel.dueCount.toString(),
                        valueContainerColor = if (focusLevel.dueCount > 0) {
                            extended.dueContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                        valueContentColor = if (focusLevel.dueCount > 0) {
                            extended.onDueContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                    MetricPillRow(
                        label = stringResource(R.string.stats_badge_new),
                        value = focusLevel.newCount.toString(),
                        valueContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        valueContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            HorizontalDivider(
                thickness = 0.75.dp,
                color = extended.cardBorder.copy(alpha = 0.65f),
            )

            MetricPillRow(
                label = stringResource(R.string.stats_overview_hsk_prefix),
                value = "${numberFormatter.format(totalStartedCount)} / ${numberFormatter.format(totalCatalogCount)}",
                valueContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                valueContentColor = MaterialTheme.colorScheme.onSurface,
            )

            Surface(
                onClick = { onOpenInLexicon(focusLevel.hskLevel) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, extended.cardBorder),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = stringResource(R.string.stats_view_in_lexicon, focusLevel.hskLevel),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun OverviewHskLevelSelectorRow(
    levels: List<Int>,
    selectedLevel: Int,
    onSelectLevel: (Int) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = stringResource(R.string.stats_overview_hsk_prefix),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.SemiBold,
        )
        levels.forEach { level ->
            val selected = level == selectedLevel
            Surface(
                onClick = { onSelectLevel(level) },
                modifier = Modifier
                    .weight(1f)
                    .height(30.dp),
                shape = RoundedCornerShape(50),
                color = if (selected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                },
                contentColor = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MandarinTheme.extendedColors.cardBorder
                    },
                ),
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = level.toString(),
                        style = EditorialTextStyles.Badge,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
private fun VocabProgressRing(
    masteredCount: Int,
    learningCount: Int,
    totalCount: Int,
    centerPercent: Int,
    size: Dp,
    strokeWidth: Dp,
) {
    val extended = MandarinTheme.extendedColors
    val safeTotal = totalCount.coerceAtLeast(1).toFloat()
    val masteredSweep = ((masteredCount / safeTotal) * 360f).coerceIn(0f, 360f)
    val learningSweep = ((learningCount / safeTotal) * 360f).coerceIn(0f, 360f - masteredSweep)

    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = androidx.compose.ui.geometry.Size(
                width = this.size.width - strokePx,
                height = this.size.height - strokePx,
            )
            val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)

            drawArc(
                color = extended.neutralContainer,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx),
            )

            if (learningSweep > 0f) {
                drawArc(
                    color = extended.learning,
                    startAngle = -90f + masteredSweep,
                    sweepAngle = learningSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(
                        width = strokePx,
                        cap = if (masteredSweep == 0f) StrokeCap.Round else StrokeCap.Butt,
                    ),
                )
            }

            if (masteredSweep > 0f) {
                drawArc(
                    color = extended.success,
                    startAngle = -90f,
                    sweepAngle = masteredSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(
                        width = strokePx,
                        cap = if (learningSweep == 0f) StrokeCap.Round else StrokeCap.Butt,
                    ),
                )
            }
        }

        Text(
            text = stringResource(R.string.summary_accuracy_value, centerPercent),
            style = EditorialTextStyles.StatValue,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
