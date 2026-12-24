package com.pOiUyTr.aSwDeFr.domain.repository

import com.pOiUyTr.aSwDeFr.domain.model.RouteSpec

interface RouteRepository {
    fun routes(): List<RouteSpec>
    fun route(id: Int): RouteSpec
}
