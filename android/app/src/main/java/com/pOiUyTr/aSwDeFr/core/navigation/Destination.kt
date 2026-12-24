package com.pOiUyTr.aSwDeFr.core.navigation

import com.pOiUyTr.aSwDeFr.domain.model.Outcome

sealed interface Screen {

    data object Splash : Screen

    data object Menu : Screen

    data object RouteMap : Screen

    data object Tutorial : Screen

    data class Game(val routeId: Int) : Screen

    data class GameOver(
        val routeId: Int,
        val outcome: Outcome,
        val score: Int,
        val marks: Int,
        val totalMarks: Int,
        val stepsCleared: Int,
        val newRecord: Boolean,
        val log: List<Int>
    ) : Screen
}
