package com.chinoisfacile.mandarin.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chinoisfacile.mandarin.R
import com.chinoisfacile.mandarin.data.model.LessonSummary
import com.chinoisfacile.mandarin.domain.progression.ActivePathTarget
import com.chinoisfacile.mandarin.domain.progression.HomePathFlattener
import com.chinoisfacile.mandarin.domain.progression.HomePathItem
import com.chinoisfacile.mandarin.domain.progression.UnitProgressionResolver
import com.chinoisfacile.mandarin.ui.components.HskLevelSelector
import com.chinoisfacile.mandarin.ui.theme.DarkSurfaceElevated
import com.chinoisfacile.mandarin.ui.theme.EditorialTextStyles
import com.chinoisfacile.mandarin.ui.theme.KyotoPersimmon
import com.chinoisfacile.mandarin.ui.theme.MandarinTheme
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenStepLesson: (String) -> Unit,
    onStartLesson: (String) -> Unit,
    onStartQuickReview: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var previewTarget by remember { mutableStateOf<LessonSummary?>(null) }
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    if (uiState.isLoading || (uiState.isSeeding && uiState.units.isEmpty())) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(
                        if (uiState.isSeeding) R.string.home_updating_catalog else R.string.home_loading,
                    ),
                )
            }
        }
        return
    }

    val showQuickReview = uiState.isQuickReviewAvailable
    val pathItems = remember(uiState.units) {
        HomePathFlattener.flatten(uiState.units)
    }
    val visiblePathItems = remember(pathItems, uiState.collapsedUnitIds) {
        pathItems.filter { item ->
            item !is HomePathItem.StepRow || item.unitId !in uiState.collapsedUnitIds
        }
    }
    val activeTarget = remember(uiState.units) {
        UnitProgressionResolver.findActiveTarget(uiState.units)
    }
    val activeLessonSummary = remember(uiState.units, activeTarget) {
        activeTarget?.let { target ->
            uiState.units
                .asSequence()
                .flatMap { it.lessons.asSequence() }
                .firstOrNull { it.id == target.lessonId }
        }
    }
    val showQuickActions = activeTarget != null || showQuickReview
    val activeStepKey = HomePathFlattener.activeStepKey(activeTarget)
    val activeStepItemIndex = remember(visiblePathItems, activeTarget, uiState.isSeeding, showQuickActions) {
        val headerCount = (if (uiState.isSeeding) 1 else 0) + 2 + (if (showQuickActions) 1 else 0)
        HomePathFlattener.findActiveItemIndex(
            items = visiblePathItems,
            activeTarget = activeTarget,
            headerItemCount = headerCount,
        )
    }
    val showResumeFab by remember(activeStepItemIndex, activeStepKey) {
        derivedStateOf {
            if (activeStepItemIndex < 0 || activeStepKey == null) return@derivedStateOf false
            listState.layoutInfo.visibleItemsInfo.none { it.key == activeStepKey }
        }
    }
    val isFabExpanded by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < 40
        }
    }

    previewTarget?.let { lesson ->
        LessonPreviewSheet(
            lesson = lesson,
            onOpenStepLesson = { onOpenStepLesson(lesson.id) },
            onStartLesson = onStartLesson,
            onDismiss = { previewTarget = null },
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 18.dp, bottom = 96.dp),
        ) {
            if (uiState.isSeeding) {
                item(key = "seeding_banner", contentType = "seeding_banner") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 14.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        border = BorderStroke(1.dp, MandarinTheme.extendedColors.cardBorder),
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                            Text(
                                text = stringResource(R.string.home_updating_catalog),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }

            item(key = "header_title", contentType = "header_title") {
                HomeEditorialHeader(
                    hskLevel = uiState.selectedHskLevel,
                    masteredCount = uiState.masteredCount,
                    totalWordsCount = uiState.totalWordsCount,
                    currentStreak = uiState.stats.currentStreak,
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 14.dp),
                )
            }

            item(key = "hsk_selector", contentType = "hsk_selector") {
                HskLevelSelector(
                    selectedLevel = uiState.selectedHskLevel,
                    onSelectLevel = viewModel::onSelectHskLevel,
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    modifier = Modifier.padding(bottom = 16.dp),
                )
            }

            if (showQuickActions) {
                item(key = "quick_actions", contentType = "quick_actions") {
                    QuickActionRow(
                        activeTarget = activeTarget,
                        dueWordsCount = uiState.dueWordsCount,
                        showQuickReview = showQuickReview,
                        onContinueClick = {
                            when (activeTarget) {
                                is ActivePathTarget.StepLesson -> onOpenStepLesson(activeTarget.lessonId)
                                is ActivePathTarget.Quiz -> {
                                    activeLessonSummary?.let { previewTarget = it }
                                }
                                null -> Unit
                            }
                        },
                        onQuickReviewClick = { onStartQuickReview(uiState.selectedHskLevel) },
                        modifier = Modifier
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 14.dp),
                    )
                }
            }

            items(
                items = visiblePathItems,
                key = { it.key },
                contentType = { it.contentType },
            ) { pathItem ->
                when (pathItem) {
                    is HomePathItem.UnitHeader -> {
                        UnitBanner(
                            unit = pathItem.unit,
                            isCollapsed = pathItem.unit.id in uiState.collapsedUnitIds,
                            onToggleCollapse = { viewModel.onToggleUnitCollapsed(pathItem.unit.id) },
                            modifier = Modifier
                                .padding(horizontal = 20.dp)
                                .padding(
                                    top = if (pathItem.isFirstUnit) 4.dp else 22.dp,
                                    bottom = 10.dp,
                                ),
                        )
                    }

                    is HomePathItem.StepRow -> {
                        StepPathRow(
                            item = pathItem,
                            activeTarget = activeTarget,
                            onStepLessonClick = { clickedStep ->
                                if (clickedStep.isStepLessonUnlocked || clickedStep.isStepLessonCompleted) {
                                    onOpenStepLesson(clickedStep.id)
                                } else {
                                    val previousQuizOrder = (clickedStep.orderIndex - 1).coerceAtLeast(1)
                                    val message = context.getString(
                                        R.string.home_step_lesson_locked,
                                        previousQuizOrder,
                                    )
                                    coroutineScope.launch {
                                        snackbarHostState.currentSnackbarData?.dismiss()
                                        snackbarHostState.showSnackbar(message)
                                    }
                                }
                            },
                            onQuizClick = { lesson -> previewTarget = lesson },
                            modifier = Modifier
                                .padding(horizontal = 20.dp)
                                .padding(bottom = 10.dp),
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showResumeFab,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
        ) {
            val extended = MandarinTheme.extendedColors
            ExtendedFloatingActionButton(
                expanded = isFabExpanded,
                onClick = {
                    if (activeStepItemIndex >= 0) {
                        coroutineScope.launch {
                            listState.animateScrollToItem(activeStepItemIndex)
                        }
                    }
                },
                shape = RoundedCornerShape(50),
                containerColor = extended.ctaContainer,
                contentColor = extended.onCtaContainer,
                elevation = FloatingActionButtonDefaults.elevation(
                    defaultElevation = 1.dp,
                    pressedElevation = 2.dp,
                ),
                icon = {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = stringResource(R.string.home_jump_to_active),
                    )
                },
                text = {
                    Text(text = stringResource(R.string.home_jump_to_active))
                },
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp),
        )
    }
}

@Composable
private fun HomeEditorialHeader(
    hskLevel: Int,
    masteredCount: Int,
    totalWordsCount: Int,
    currentStreak: Int,
    modifier: Modifier = Modifier,
) {
    val extended = MandarinTheme.extendedColors
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, extended.cardBorder),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.home_stat_mastered, masteredCount, totalWordsCount),
                        style = EditorialTextStyles.Counter,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = stringResource(R.string.home_stat_mastered_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = if (currentStreak > 0) {
                    extended.dueContainer
                } else {
                    MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (currentStreak > 0) {
                        extended.due.copy(alpha = 0.35f)
                    } else {
                        extended.cardBorder
                    },
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = if (currentStreak > 0) {
                            KyotoPersimmon
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.home_stat_streak, currentStreak),
                        style = EditorialTextStyles.Counter,
                        color = if (currentStreak > 0) {
                            extended.onDueContainer
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                }
            }
        }

        Text(
            text = stringResource(R.string.home_title_hsk, hskLevel),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Composable
private fun QuickActionRow(
    activeTarget: ActivePathTarget?,
    dueWordsCount: Int,
    showQuickReview: Boolean,
    onContinueClick: () -> Unit,
    onQuickReviewClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = MandarinTheme.extendedColors
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (activeTarget != null) {
            val targetMeta = when (activeTarget) {
                is ActivePathTarget.StepLesson -> stringResource(
                    R.string.home_step_lesson_label,
                    activeTarget.orderIndex,
                )
                is ActivePathTarget.Quiz -> stringResource(
                    R.string.home_step_quiz_label,
                    activeTarget.orderIndex,
                )
            }
            val actionIcon = when (activeTarget) {
                is ActivePathTarget.StepLesson -> Icons.AutoMirrored.Rounded.MenuBook
                is ActivePathTarget.Quiz -> Icons.Default.PlayArrow
            }
            val continueContainer = if (extended.isDark) {
                DarkSurfaceElevated
            } else {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            }
            val continueContent = if (extended.isDark) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onPrimaryContainer
            }
            val continueBadgeBg = if (extended.isDark) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
            }
            TactileQuickActionCard(
                title = stringResource(R.string.home_jump_to_active),
                meta = targetMeta,
                icon = actionIcon,
                containerColor = continueContainer,
                contentColor = continueContent,
                metaColor = if (extended.isDark) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    continueContent.copy(alpha = 0.78f)
                },
                iconBadgeColor = continueBadgeBg,
                iconTint = continueContent,
                borderColor = extended.cardBorder,
                onClick = onContinueClick,
                modifier = Modifier.weight(1f),
            )
        }

        if (showQuickReview) {
            val hasDue = dueWordsCount > 0
            val containerColor = when {
                extended.isDark && hasDue -> extended.due.copy(alpha = 0.10f).compositeOver(DarkSurfaceElevated)
                extended.isDark -> DarkSurfaceElevated
                hasDue -> extended.dueContainer
                else -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.72f)
            }
            val contentColor = when {
                extended.isDark -> MaterialTheme.colorScheme.onSurface
                hasDue -> extended.onDueContainer
                else -> MaterialTheme.colorScheme.onSecondaryContainer
            }
            val metaColor = when {
                extended.isDark && hasDue -> extended.due
                extended.isDark -> MaterialTheme.colorScheme.onSurfaceVariant
                else -> contentColor.copy(alpha = 0.78f)
            }
            val iconBadgeColor = when {
                extended.isDark && hasDue -> extended.due.copy(alpha = 0.16f)
                extended.isDark -> MaterialTheme.colorScheme.surfaceVariant
                else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
            }
            val iconTint = if (extended.isDark && hasDue) extended.due else contentColor
            val borderColor = when {
                extended.isDark && hasDue -> extended.due.copy(alpha = 0.48f)
                hasDue -> extended.due.copy(alpha = 0.35f)
                else -> extended.cardBorder
            }
            val metaText = if (hasDue) {
                stringResource(R.string.stats_due_count, dueWordsCount)
            } else {
                stringResource(R.string.home_lesson_status_available)
            }
            TactileQuickActionCard(
                title = stringResource(R.string.home_quick_review_title),
                meta = metaText,
                icon = Icons.Rounded.Refresh,
                containerColor = containerColor,
                contentColor = contentColor,
                metaColor = metaColor,
                iconBadgeColor = iconBadgeColor,
                iconTint = iconTint,
                borderColor = borderColor,
                onClick = onQuickReviewClick,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun TactileQuickActionCard(
    title: String,
    meta: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    metaColor: Color,
    iconBadgeColor: Color,
    iconTint: Color,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extended = MandarinTheme.extendedColors
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 108.dp),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = meta,
                    style = EditorialTextStyles.Badge,
                    color = metaColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.size(34.dp),
                    shape = CircleShape,
                    color = iconBadgeColor,
                    contentColor = iconTint,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                Surface(
                    modifier = Modifier.size(34.dp),
                    shape = CircleShape,
                    color = extended.ctaContainer,
                    contentColor = extended.onCtaContainer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}
