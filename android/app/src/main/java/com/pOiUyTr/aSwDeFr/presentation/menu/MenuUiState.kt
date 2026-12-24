package com.pOiUyTr.aSwDeFr.presentation.menu

data class MenuUiState(
    val selectedRoute: Int = 1,
    val bestScore: Int = 0,
    val unlockedRoutes: Int = 1,
    val totalRoutes: Int = 3,
    val tutorialSeen: Boolean = false
)
