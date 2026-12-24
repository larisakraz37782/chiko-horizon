package com.pOiUyTr.aSwDeFr.presentation.map

data class RouteItemUi(
    val id: Int,
    val steps: Int,
    val marks: Int,
    val best: Int,
    val bestMarks: Int,
    val unlocked: Boolean,
    val selected: Boolean
)

data class RouteMapUiState(
    val routes: List<RouteItemUi> = emptyList(),
    val lockedHintFor: Int = 0
)
