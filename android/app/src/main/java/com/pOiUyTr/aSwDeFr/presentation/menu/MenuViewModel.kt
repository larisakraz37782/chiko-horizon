package com.pOiUyTr.aSwDeFr.presentation.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pOiUyTr.aSwDeFr.domain.repository.ProgressRepository
import com.pOiUyTr.aSwDeFr.domain.repository.RouteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MenuViewModel(
    private val progressRepository: ProgressRepository,
    private val routeRepository: RouteRepository
) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            val selected = progressRepository.selectedRoute()
            _state.update {
                it.copy(
                    selectedRoute = selected,
                    bestScore = progressRepository.bestScore(selected),
                    unlockedRoutes = progressRepository.unlockedRoutes(),
                    totalRoutes = routeRepository.routes().size,
                    tutorialSeen = progressRepository.tutorialSeen()
                )
            }
        }
    }
}
