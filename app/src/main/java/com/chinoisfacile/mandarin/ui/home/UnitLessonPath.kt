package com.chinoisfacile.mandarin.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chinoisfacile.mandarin.R
import com.chinoisfacile.mandarin.data.model.LearningUnit
import com.chinoisfacile.mandarin.data.model.LessonSummary
import com.chinoisfacile.mandarin.ui.theme.EditorialTextStyles
import com.chinoisfacile.mandarin.ui.theme.KyotoPersimmon
import com.chinoisfacile.mandarin.ui.theme.MandarinTheme
import java.util.Locale

internal const val UNIT_ACCORDION_DURATION_MS = 240
private val LESSON_CARD_HEIGHT = 180.dp
private val CAROUSEL_VERTICAL_PADDING = 12.dp
private val CAROUSEL_FIXED_HEIGHT = LESSON_CARD_HEIGHT + CAROUSEL_VERTICAL_PADDING * 2

@Composable
fun UnitBanner(
    unit: LearningUnit,
    isExpanded: Boolean,
    onToggleCollapse: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = MandarinTheme.extendedColors
    val uppercaseTitle = remember(unit.title) {
        unit.title.uppercase(Locale.getDefault())
    }
    val (completedCount, totalCount) = remember(unit.lessons) {
        unit.lessons.count { it.isCompleted } to unit.lessons.size
    }
    val allCompleted = totalCount > 0 && completedCount == totalCount
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 0f else -90f,
        animationSpec = tween(
            durationMillis = UNIT_ACCORDION_DURATION_MS,
            easing = FastOutSlowInEasing,
        ),
        label = "unit_chevron_rotation",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onToggleCollapse),
        shape = RoundedCornerShape(50),
        color = if (extended.isDark) {
            MaterialTheme.colorScheme.surface
        } else {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
        },
        border = BorderStroke(1.dp, extended.cardBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = uppercaseTitle,
                style = EditorialTextStyles.SectionPill.copy(fontWeight = FontWeight.SemiBold),
                color = if (extended.isDark) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (allCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = extended.success,
                        modifier = Modifier.size(13.dp),
                    )
                }
                Text(
                    text = "$completedCount/$totalCount",
                    style = EditorialTextStyles.Badge,
                    color = if (allCompleted) {
                        extended.success
                    } else if (extended.isDark) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    },
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = if (extended.isDark) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    },
                    modifier = Modifier
                        .size(16.dp)
                        .rotate(chevronRotation),
                )
            }
        }
    }
}

@Composable
fun UnitCarouselSection(
    unit: LearningUnit,
    isExpanded: Boolean,
    onToggleCollapse: () -> Unit,
    activeLessonId: String?,
    onLessonClick: (LessonSummary) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        UnitBanner(
            unit = unit,
            isExpanded = isExpanded,
            onToggleCollapse = onToggleCollapse,
            modifier = Modifier.padding(horizontal = 20.dp),
        )

        AnimatedVisibility(
            visible = isExpanded,
            modifier = Modifier.clipToBounds(),
            enter = expandVertically(
                animationSpec = tween(
                    durationMillis = UNIT_ACCORDION_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
                expandFrom = Alignment.Top,
            ) + fadeIn(animationSpec = tween(durationMillis = 180)),
            exit = shrinkVertically(
                animationSpec = tween(
                    durationMillis = UNIT_ACCORDION_DURATION_MS,
                    easing = FastOutSlowInEasing,
                ),
                shrinkTowards = Alignment.Top,
            ) + fadeOut(animationSpec = tween(durationMillis = 140)),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (unit.description.isNotBlank()) {
                    Text(
                        text = unit.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 26.dp, end = 26.dp, top = 6.dp),
                    )
                }

                UnitLessonCarousel(
                    unit = unit,
                    activeLessonId = activeLessonId,
                    onLessonClick = onLessonClick,
                )
            }
        }
    }
}

@Composable
fun UnitLessonCarousel(
    unit: LearningUnit,
    activeLessonId: String?,
    onLessonClick: (LessonSummary) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .height(CAROUSEL_FIXED_HEIGHT),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = CAROUSEL_VERTICAL_PADDING),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(
            items = unit.lessons,
            key = { it.id },
            contentType = { "lesson_carousel_card" },
        ) { lesson ->
            LessonCarouselCard(
                lesson = lesson,
                isActive = activeLessonId == lesson.id,
                onClick = { onLessonClick(lesson) },
            )
        }
    }
}

@Composable
fun LessonCarouselCard(
    lesson: LessonSummary,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = MandarinTheme.extendedColors
    val isCompleted = lesson.isCompleted
    val isUnlocked = lesson.isUnlocked ||
        lesson.isCompleted ||
        lesson.isStepLessonUnlocked ||
        lesson.isStepLessonCompleted
    val isLocked = !isUnlocked

    val keyHanzi = remember(lesson.previewHanzi) {
        lesson.previewHanzi.firstOrNull()?.firstOrNull()?.toString() ?: "汉"
    }

    val titleText = lesson.stepTheme.ifBlank {
        lesson.title.ifBlank {
            stringResource(R.string.home_step_lesson_label, lesson.orderIndex)
        }
    }

    val cardBackground = if (extended.isDark) {
        MaterialTheme.colorScheme.surfaceVariant
    } else {
        MaterialTheme.colorScheme.surface
    }

    val cardBorder = if (isActive) {
        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.72f))
    } else {
        BorderStroke(1.dp, extended.cardBorder)
    }

    val hanziContainerColor = when {
        isCompleted -> extended.successContainer
        isActive -> MaterialTheme.colorScheme.secondaryContainer
        isUnlocked -> MaterialTheme.colorScheme.primaryContainer
        extended.isDark -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val hanziContentColor = when {
        isCompleted -> extended.onSuccessContainer
        isActive -> MaterialTheme.colorScheme.onSecondaryContainer
        isUnlocked -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val statusContainerColor = when {
        isCompleted -> extended.success
        isActive -> KyotoPersimmon
        isUnlocked -> extended.ctaContainer
        extended.isDark -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val statusContentColor = when {
        isCompleted -> extended.onSuccess
        isActive -> Color.White
        isUnlocked -> extended.onCtaContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        onClick = onClick,
        modifier = modifier
            .width(155.dp)
            .height(180.dp)
            .alpha(if (isLocked) 0.70f else 1f),
        shape = RoundedCornerShape(20.dp),
        color = cardBackground,
        border = cardBorder,
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.home_step_lesson_label, lesson.orderIndex),
                    style = EditorialTextStyles.Badge,
                    color = if (isActive) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                if (isCompleted && lesson.bestScore > 0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = extended.successContainer,
                    ) {
                        Text(
                            text = stringResource(R.string.home_preview_score_badge, lesson.bestScore),
                            style = EditorialTextStyles.Badge.copy(fontSize = 10.sp),
                            color = extended.onSuccessContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = titleText,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 15.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = if (isLocked) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(R.string.home_lesson_word_count, lesson.wordCount),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = CircleShape,
                    color = hanziContainerColor,
                    contentColor = hanziContentColor,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = keyHanzi,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                Surface(
                    modifier = Modifier.size(32.dp),
                    shape = CircleShape,
                    color = statusContainerColor,
                    contentColor = statusContentColor,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        when {
                            isCompleted -> Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            isUnlocked -> Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            else -> Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
