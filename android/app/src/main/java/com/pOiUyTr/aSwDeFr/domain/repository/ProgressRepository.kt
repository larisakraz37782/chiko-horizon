package com.pOiUyTr.aSwDeFr.domain.repository

interface ProgressRepository {
    fun bestScore(routeId: Int): Int
    fun saveBestScore(routeId: Int, score: Int)
    fun bestMarks(routeId: Int): Int
    fun saveBestMarks(routeId: Int, marks: Int)
    fun unlockedRoutes(): Int
    fun unlockRoutes(count: Int)
    fun selectedRoute(): Int
    fun selectRoute(routeId: Int)
    fun tutorialSeen(): Boolean
    fun markTutorialSeen()
    fun nextRunIndex(): Int
}
