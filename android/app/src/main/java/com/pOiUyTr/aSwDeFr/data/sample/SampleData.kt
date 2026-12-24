package com.pOiUyTr.aSwDeFr.data.sample

import com.pOiUyTr.aSwDeFr.domain.model.RouteSpec

object SampleData {

    val sunriseMeadow = RouteSpec(id = 1, steps = 8, marks = 6, maxChain = 2, unlockAfter = 0)
    val amberRidge = RouteSpec(id = 2, steps = 10, marks = 8, maxChain = 2, unlockAfter = 1)
    val lanternNest = RouteSpec(id = 3, steps = 12, marks = 10, maxChain = 3, unlockAfter = 2)

    val routes: List<RouteSpec> = listOf(sunriseMeadow, amberRidge, lanternNest)
}
