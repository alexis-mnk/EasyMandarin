package com.chinoisfacile.mandarin.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.chinoisfacile.mandarin.R
import com.chinoisfacile.mandarin.data.model.LessonSummary
import com.chinoisfacile.mandarin.ui.components.PrimaryPillButton
import com.chinoisfacile.mandarin.ui.components.SecondaryPillButton
import com.chinoisfacile.mandarin.ui.theme.CjkTextStyles
import com.chinoisfacile.mandarin.ui.theme.EditorialTextStyles
import com.chinoisfacile.mandarin.ui.theme.MandarinTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun LessonPreviewSheet(
    lesson: LessonSummary,
    onStartLesson: (String) -> Unit,
    onOpenStepLesson: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extended = MandarinTheme.extendedColors
    val prevQuizOrder = (lesson.orderIndex - 1).coerceAtLeast(1)
    val lockedMessage = if (lesson.isStepLessonUnlocked) {
        stringResource(R.string.home_quiz_locked_step_lesson, lesson.orderIndex)
    } else {
        stringResource(R.string.home_quiz_locked_prev_quiz, prevQuizOrder)
    }

    val (badgeBg, badgeFg, statusText) = when {
        lesson.isCompleted -> Triple(
            extended.successContainer,
            extended.onSuccessContainer,
            stringResource(R.string.home_lesson_status_completed, lesson.bestScore),
        )
        lesson.isUnlocked -> Triple(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.onPrimaryContainer,
            stringResource(R.string.home_lesson_status_available),
        )
        else -> Triple(
            extended.neutralContainer,
            extended.onNeutralContainer,
            lockedMessage,
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, extended.cardBorder),
                ) {
                    Text(
                        text = stringResource(R.string.hsk_level_chip, lesson.hskLevel),
                        style = EditorialTextStyles.Badge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = badgeBg,
                ) {
                    Text(
                        text = statusText,
                        style = EditorialTextStyles.Badge,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = lesson.title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = stringResource(R.string.home_preview_words_label, lesson.wordCount),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            if (lesson.previewHanzi.isNotEmpty()) {
                Spacer(modifier = Modifier.height(14.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    lesson.previewHanzi.forEach { hanzi ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            border = BorderStroke(1.dp, extended.cardBorder),
                        ) {
                            Text(
                                text = hanzi,
                                style = CjkTextStyles.HanziListItem,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            when {
                lesson.isUnlocked -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        PrimaryPillButton(
                            text = stringResource(
                                if (lesson.isCompleted) R.string.home_lesson_replay else R.string.home_lesson_start,
                            ),
                            icon = if (lesson.isCompleted) {
                                Icons.Default.Replay
                            } else {
                                Icons.Default.PlayArrow
                            },
                            onClick = {
                                onDismiss()
                                onStartLesson(lesson.id)
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )

                        if (lesson.isStepLessonUnlocked || lesson.isStepLessonCompleted) {
                            SecondaryPillButton(
                                text = stringResource(
                                    R.string.home_review_step_lesson,
                                    lesson.orderIndex,
                                ),
                                icon = Icons.AutoMirrored.Rounded.MenuBook,
                                onClick = {
                                    onDismiss()
                                    onOpenStepLesson()
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }

                lesson.isStepLessonUnlocked -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = extended.lessonNodeContainer,
                            border = BorderStroke(1.dp, extended.cardBorder),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = extended.onLessonNodeContainer,
                                )
                                Text(
                                    text = lockedMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = extended.onLessonNodeContainer,
                                )
                            }
                        }

                        PrimaryPillButton(
                            text = stringResource(
                                R.string.home_open_step_lesson,
                                lesson.orderIndex,
                            ),
                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                            onClick = {
                                onDismiss()
                                onOpenStepLesson()
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                else -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = extended.neutralContainer,
                        border = BorderStroke(1.dp, extended.cardBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = extended.neutral,
                            )
                            Text(
                                text = lockedMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = extended.onNeutralContainer,
                            )
                        }
                    }
                }
            }
        }
    }
}
