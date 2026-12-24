package com.pOiUyTr.aSwDeFr.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.pOiUyTr.aSwDeFr.domain.repository.ProgressRepository
import com.pOiUyTr.aSwDeFr.domain.repository.RouteRepository
import com.pOiUyTr.aSwDeFr.domain.usecase.EvaluateJumpUseCase
import com.pOiUyTr.aSwDeFr.domain.usecase.GenerateRouteUseCase
import com.pOiUyTr.aSwDeFr.domain.usecase.ScoreRunUseCase
import com.pOiUyTr.aSwDeFr.presentation.app.AppViewModel
import com.pOiUyTr.aSwDeFr.presentation.game.GameViewModel
import com.pOiUyTr.aSwDeFr.presentation.gameover.GameOverViewModel
import com.pOiUyTr.aSwDeFr.presentation.map.RouteMapViewModel
import com.pOiUyTr.aSwDeFr.presentation.menu.MenuViewModel
import com.pOiUyTr.aSwDeFr.presentation.splash.SplashViewModel
import com.pOiUyTr.aSwDeFr.presentation.tutorial.TutorialViewModel

class AppViewModelFactory(
    private val progressRepository: ProgressRepository,
    private val routeRepository: RouteRepository,
    private val generateRoute: GenerateRouteUseCase,
    private val evaluateJump: EvaluateJumpUseCase,
    private val scoreRun: ScoreRunUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) -> AppViewModel()
            modelClass.isAssignableFrom(SplashViewModel::class.java) -> SplashViewModel()
            modelClass.isAssignableFrom(MenuViewModel::class.java) ->
                MenuViewModel(progressRepository, routeRepository)
            modelClass.isAssignableFrom(RouteMapViewModel::class.java) ->
                RouteMapViewModel(progressRepository, routeRepository)
            modelClass.isAssignableFrom(TutorialViewModel::class.java) ->
                TutorialViewModel(progressRepository, evaluateJump)
            modelClass.isAssignableFrom(GameViewModel::class.java) ->
                GameViewModel(progressRepository, routeRepository, generateRoute, evaluateJump, scoreRun)
            modelClass.isAssignableFrom(GameOverViewModel::class.java) ->
                GameOverViewModel(progressRepository, routeRepository)
            else -> throw IllegalArgumentException(modelClass.name)
        }
        return created as T
    }
}
