package com.pOiUyTr.aSwDeFr.data.repository

import com.pOiUyTr.aSwDeFr.data.sample.SampleData
import com.pOiUyTr.aSwDeFr.domain.model.RouteSpec
import com.pOiUyTr.aSwDeFr.domain.repository.RouteRepository

class RouteRepositoryImpl : RouteRepository {

    override fun routes(): List<RouteSpec> = SampleData.routes

    override fun route(id: Int): RouteSpec =
        SampleData.routes.firstOrNull { it.id == id } ?: SampleData.sunriseMeadow
}
