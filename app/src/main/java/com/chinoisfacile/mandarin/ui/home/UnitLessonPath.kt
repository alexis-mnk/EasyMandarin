package com.chinoisfacile.mandarin.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.chinoisfacile.mandarin.R
import com.chinoisfacile.mandarin.data.model.LearningUnit
import com.chinoisfacile.mandarin.data.model.LessonSummary
import com.chinoisfacile.mandarin.domain.progression.ActivePathTarget
import com.chinoisfacile.mandarin.domain.progression.HomePathItem
import com.chinoisfacile.mandarin.ui.components.CircularStatusRing
import com.chinoisfacile.mandarin.ui.theme.EditorialTextStyles
import com.chinoisfacile.mandarin.ui.theme.MandarinTheme
import java.util.Locale

@Composable
fun UnitBanner(
    unit: LearningUnit,
    isCollapsed: Boolean,
    onToggleCollapse: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = MandarinTheme.extendedColors
    val completedCount = unit.lessons.count { it.isCompleted }
    val totalCount = unit.lessons.size
    val allCompleted = totalCount > 0 && completedCount == totalCount
    val chevronRotation by animateFloatAsState(
        targetValue = if (isCollapsed) -90f else 0f,
        label = "unit_chevron_rotation",
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Surface(
            onClick = onToggleCollapse,
            shape = RoundedCornerShape(50),
            color = if (extended.isDark) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
            },
            border = BorderStroke(1.dp, extended.cardBorder),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = unit.title.uppercase(Locale.getDefault()),
                    style = EditorialTextStyles.SectionPill,
                    color = if (extended.isDark) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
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
                }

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

        AnimatedVisibility(visible = !isCollapsed && unit.description.isNotBlank()) {
            Text(
                text = unit.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StepPathRow(
    item: HomePathItem.StepRow,
    activeTarget: ActivePathTarget?,
    onStepLessonClick: (LessonSummary) -> Unit,
    onQuizClick: (LessonSummary) -> Unit,
    modifier: Modifier = Modifier,
) {
    val step = item.step
    val extended = MandarinTheme.extendedColors

    val isStepActive = activeTarget?.lessonId == step.id
    val isLocked = !step.isStepLessonUnlocked && !step.isStepLessonCompleted && !step.isUnlocked && !step.isCompleted
    val isPartiallyDone = step.isStepLessonCompleted && !step.isCompleted

    val badgeContainer = when {
        step.isCompleted -> extended.successContainer
        step.isStepLessonUnlocked || step.isUnlocked -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val badgeContent = when {
        step.isCompleted -> extended.onSuccessContainer
        step.isStepLessonUnlocked || step.isUnlocked -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val cardBorder = if (isStepActive) {
        BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
    } else {
        BorderStroke(1.dp, extended.cardBorder)
    }

    val titleText = step.stepTheme.ifBlank {
        stringResource(R.string.home_step_lesson_label, step.orderIndex)
    }

    val cardClick: () -> Unit = {
        when {
            !step.isStepLessonCompleted && (step.isStepLessonUnlocked || !step.isUnlocked) ->
                onStepLessonClick(step)
            else -> onQuizClick(step)
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = cardClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = cardBorder,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                color = badgeContainer,
                contentColor = badgeContent,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isLocked) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    } else {
                        Text(
                            text = String.format(Locale.US, "%02d", step.orderIndex),
                            style = EditorialTextStyles.Counter,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isLocked) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )

                    if (step.isCompleted && step.bestScore > 0) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = extended.successContainer,
                        ) {
                            Text(
                                text = stringResource(R.string.home_preview_score_badge, step.bestScore),
                                style = EditorialTextStyles.Badge,
                                color = extended.onSuccessContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.home_lesson_word_count, step.wordCount),
                    style = EditorialTextStyles.Counter,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ChecklistStepPill(
                        label = stringResource(R.string.home_step_lesson_label, step.orderIndex),
                        icon = when {
                            step.isStepLessonCompleted -> Icons.Default.Check
                            step.isStepLessonUnlocked -> Icons.AutoMirrored.Rounded.MenuBook
                            else -> Icons.Default.Lock
                        },
                        isHighlighted = step.isStepLessonUnlocked || step.isStepLessonCompleted,
                        isCompleted = step.isStepLessonCompleted,
                        isActive = activeTarget == ActivePathTarget.StepLesson(
                            item.unitId,
                            step.id,
                            step.orderIndex,
                        ),
                        onClick = { onStepLessonClick(step) },
                    )

                    ChecklistStepPill(
                        label = stringResource(R.string.home_step_quiz_label, step.orderIndex),
                        icon = when {
                            step.isCompleted -> Icons.Default.Check
                            step.isUnlocked -> Icons.Default.PlayArrow
                            else -> Icons.Default.Lock
                        },
                        isHighlighted = step.isUnlocked || step.isCompleted,
                        isCompleted = step.isCompleted,
                        isActive = activeTarget == ActivePathTarget.Quiz(
                            item.unitId,
                            step.id,
                            step.orderIndex,
                        ),
                        onClick = { onQuizClick(step) },
                    )
                }
            }

            CircularStatusRing(
                isCompleted = step.isCompleted,
                isPartiallyDone = isPartiallyDone,
                isLocked = isLocked,
                accentColor = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun ChecklistStepPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isHighlighted: Boolean,
    isCompleted: Boolean,
    isActive: Boolean,
    onClick: () -> Unit,
) {
    val extended = MandarinTheme.extendedColors
    val bgColor = when {
        isCompleted -> extended.successContainer.copy(alpha = 0.72f)
        isActive -> MaterialTheme.colorScheme.primaryContainer
        isHighlighted -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    }
    val fgColor = when {
        isCompleted -> extended.onSuccessContainer
        isActive -> MaterialTheme.colorScheme.onPrimaryContainer
        isHighlighted -> MaterialTheme.colorScheme.onSurface
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val borderColor = when {
        isActive -> MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
        isCompleted -> extended.success.copy(alpha = 0.35f)
        else -> extended.cardBorder
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = bgColor,
        contentColor = fgColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = label,
                style = EditorialTextStyles.Badge,
                fontWeight = if (isActive || isCompleted) FontWeight.Bold else FontWeight.Medium,
            )
        }
    }
}
