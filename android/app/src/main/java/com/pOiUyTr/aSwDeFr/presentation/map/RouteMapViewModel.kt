package com.pOiUyTr.aSwDeFr.presentation.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pOiUyTr.aSwDeFr.core.config.GameConfig
import com.pOiUyTr.aSwDeFr.domain.repository.ProgressRepository
import com.pOiUyTr.aSwDeFr.domain.repository.RouteRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RouteMapViewModel(
    private val progressRepository: ProgressRepository,
    private val routeRepository: RouteRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RouteMapUiState())
    val state: StateFlow<RouteMapUiState> = _state.asStateFlow()

    private var hintJob: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(routes = buildRoutes(), lockedHintFor = 0) }
        }
    }

    fun onRouteTapped(routeId: Int) {
        viewModelScope.launch {
            val unlocked = progressRepository.unlockedRoutes()
            if (routeId <= unlocked) {
                progressRepository.selectRoute(routeId)
                hintJob?.cancel()
                _state.update { it.copy(routes = buildRoutes(), lockedHintFor = 0) }
            } else {
                _state.update { it.copy(lockedHintFor = routeId) }
                hintJob?.cancel()
                hintJob = viewModelScope.launch {
                    delay(GameConfig.LOCKED_HINT_MS)
                    _state.update { it.copy(lockedHintFor = 0) }
                }
            }
        }
    }

    private fun buildRoutes(): List<RouteItemUi> {
        val unlocked = progressRepository.unlockedRoutes()
        val selected = progressRepository.selectedRoute()
        return routeRepository.routes().map { spec ->
            RouteItemUi(
                id = spec.id,
                steps = spec.steps,
                marks = spec.marks,
                best = progressRepository.bestScore(spec.id),
                bestMarks = progressRepository.bestMarks(spec.id),
                unlocked = spec.id <= unlocked,
                selected = spec.id == selected
            )
        }
    }
}
