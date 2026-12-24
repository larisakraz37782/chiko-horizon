package com.pOiUyTr.aSwDeFr.presentation.gameover

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pOiUyTr.aSwDeFr.domain.repository.ProgressRepository
import com.pOiUyTr.aSwDeFr.domain.repository.RouteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameOverViewModel(
    private val progressRepository: ProgressRepository,
    private val routeRepository: RouteRepository
) : ViewModel() {

    private val _state = MutableStateFlow(GameOverUiState())
    val state: StateFlow<GameOverUiState> = _state.asStateFlow()

    fun load(routeId: Int) {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    best = progressRepository.bestScore(routeId),
                    unlockedRoutes = progressRepository.unlockedRoutes(),
                    totalRoutes = routeRepository.routes().size
                )
            }
        }
    }
}
