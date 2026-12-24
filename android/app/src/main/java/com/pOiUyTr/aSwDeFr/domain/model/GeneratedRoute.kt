package com.pOiUyTr.aSwDeFr.domain.model

data class GeneratedRoute(
    val spec: RouteSpec,
    val seed: Long,
    val safeDirections: List<Direction>,
    val marked: List<Boolean>,
    val jitterX: List<Int>,
    val jitterY: List<Int>
)
