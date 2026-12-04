package com.chinoisfacile.mandarin.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chinoisfacile.mandarin.data.repository.MandarinRepository
import com.chinoisfacile.mandarin.domain.time.StudyTimeAggregator
import com.chinoisfacile.mandarin.domain.time.StudyTimePeriod
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StatsViewModel(
    private val repository: MandarinRepository,
) : ViewModel() {

    private val overviewFocusOverride = MutableStateFlow<Int?>(null)
    private val selectedStudyTimePeriod = MutableStateFlow(StudyTimePeriod.TODAY)

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    val uiState: StateFlow<StatsUiState> = combine(
        repository.observeGlobalStatsOverview(),
        overviewFocusOverride,
        selectedStudyTimePeriod,
    ) { overview, overrideLevel, studyTimePeriod ->
        val resolvedFocusLevel = overrideLevel
            ?.let { target -> overview.levels.firstOrNull { it.hskLevel == target } }
            ?: overview.focusLevel
        val studyTimeSummary = StudyTimeAggregator.summarize(
            entries = overview.dailyStudyTime,
            period = studyTimePeriod,
        )
        val totalStudyTimeSeconds = StudyTimeAggregator.totalAllTimeSeconds(overview.dailyStudyTime)

        StatsUiState(
            isLoading = false,
            stats = overview.stats,
            levels = overview.levels,
            totalWordsCount = overview.totalWordsCount,
            totalMasteredCount = overview.totalMasteredCount,
            totalLearningCount = overview.totalLearningCount,
            totalDueCount = overview.totalDueCount,
            selectedHskLevel = overview.selectedHskLevel,
            lastSevenDays = overview.lastSevenDays,
            averageAccuracyPercent = overview.averageAccuracyPercent,
            focusLevel = resolvedFocusLevel,
            quickReviewTargetLevel = overview.quickReviewTargetLevel,
            levelsWithDueCount = overview.levelsWithDueCount,
            selectedStudyTimePeriod = studyTimePeriod,
            studyTimeSummary = studyTimeSummary,
            totalStudyTimeSeconds = totalStudyTimeSeconds,
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = StatsUiState(),
        )

    fun onSelectOverviewFocusLevel(level: Int) {
        overviewFocusOverride.value = level.coerceIn(1, 6)
    }

    fun onSelectStudyTimePeriod(period: StudyTimePeriod) {
        selectedStudyTimePeriod.value = period
    }

    fun onSelectHskLevel(level: Int) {
        viewModelScope.launch {
            repository.setSelectedHskLevel(level)
        }
    }
}
