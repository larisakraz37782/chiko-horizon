package com.pOiUyTr.aSwDeFr.core.di

import android.content.Context
import com.pOiUyTr.aSwDeFr.data.local.ChikoPreferences
import com.pOiUyTr.aSwDeFr.data.repository.ProgressRepositoryImpl
import com.pOiUyTr.aSwDeFr.data.repository.RouteRepositoryImpl
import com.pOiUyTr.aSwDeFr.domain.usecase.EvaluateJumpUseCase
import com.pOiUyTr.aSwDeFr.domain.usecase.GenerateRouteUseCase
import com.pOiUyTr.aSwDeFr.domain.usecase.ScoreRunUseCase

object ServiceLocator {

    private var viewModelFactory: AppViewModelFactory? = null

    fun init(context: Context) {
        if (viewModelFactory == null) {
            val preferences = ChikoPreferences(context.applicationContext)
            viewModelFactory = AppViewModelFactory(
                progressRepository = ProgressRepositoryImpl(preferences),
                routeRepository = RouteRepositoryImpl(),
                generateRoute = GenerateRouteUseCase(),
                evaluateJump = EvaluateJumpUseCase(),
                scoreRun = ScoreRunUseCase()
            )
        }
    }

    fun factory(): AppViewModelFactory = checkNotNull(viewModelFactory)
}
