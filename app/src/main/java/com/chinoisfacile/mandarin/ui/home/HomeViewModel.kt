package com.chinoisfacile.mandarin.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chinoisfacile.mandarin.data.repository.MandarinRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val repository: MandarinRepository,
) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private val optimisticCollapsedOverrides = MutableStateFlow<Map<String, Boolean>>(emptyMap())

    private val effectiveCollapsedUnitIds = combine(
        repository.observeCollapsedUnitIds(),
        optimisticCollapsedOverrides,
    ) { persisted, overrides ->
        if (overrides.isEmpty()) {
            persisted
        } else {
            buildSet {
                addAll(persisted)
                overrides.forEach { (key, collapsed) ->
                    if (collapsed) add(key) else remove(key)
                }
            }
        }
    }.distinctUntilChanged()

    private val homeDataFlow = repository.observeSelectedHskLevel()
        .flatMapLatest { level ->
            repository.observeHomeData(hskLevel = level)
        }

    val uiState: StateFlow<HomeUiState> = combine(
        homeDataFlow,
        repository.observeIsSeeding(),
        effectiveCollapsedUnitIds,
    ) { data, isSeeding, collapsedUnitIds ->
        HomeUiState(
            isLoading = false,
            isSeeding = isSeeding,
            selectedHskLevel = data.hskLevel,
            units = data.units,
            stats = data.stats,
            masteredCount = data.masteredCount,
            totalWordsCount = data.totalWordsCount,
            dueWordsCount = data.dueWordsCount,
            seenWordsCount = data.seenWordsCount,
            collapsedUnitIds = collapsedUnitIds,
        )
    }
        .distinctUntilChanged()
        .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )

    fun onSelectHskLevel(level: Int) {
        viewModelScope.launch {
            repository.setSelectedHskLevel(level)
        }
    }

    fun onToggleUnitCollapsed(unitId: String) {
        val nextCollapsed = unitId !in uiState.value.collapsedUnitIds
        optimisticCollapsedOverrides.update { it + (unitId to nextCollapsed) }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.setUnitCollapsed(unitId, nextCollapsed)
            } finally {
                optimisticCollapsedOverrides.update { current ->
                    if (current[unitId] == nextCollapsed) current - unitId else current
                }
            }
        }
    }
}
