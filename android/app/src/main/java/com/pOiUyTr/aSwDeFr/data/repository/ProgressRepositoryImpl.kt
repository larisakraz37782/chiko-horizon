package com.pOiUyTr.aSwDeFr.data.repository

import com.pOiUyTr.aSwDeFr.data.local.ChikoPreferences
import com.pOiUyTr.aSwDeFr.data.sample.SampleData
import com.pOiUyTr.aSwDeFr.domain.repository.ProgressRepository

class ProgressRepositoryImpl(private val preferences: ChikoPreferences) : ProgressRepository {

    override fun bestScore(routeId: Int): Int =
        preferences.readInt(ChikoPreferences.KEY_BEST_SCORE + routeId, 0)

    override fun saveBestScore(routeId: Int, score: Int) {
        if (score > bestScore(routeId)) {
            preferences.writeInt(ChikoPreferences.KEY_BEST_SCORE + routeId, score)
        }
    }

    override fun bestMarks(routeId: Int): Int =
        preferences.readInt(ChikoPreferences.KEY_BEST_MARKS + routeId, 0)

    override fun saveBestMarks(routeId: Int, marks: Int) {
        if (marks > bestMarks(routeId)) {
            preferences.writeInt(ChikoPreferences.KEY_BEST_MARKS + routeId, marks)
        }
    }

    override fun unlockedRoutes(): Int =
        preferences.readInt(ChikoPreferences.KEY_UNLOCKED, 1).coerceIn(1, SampleData.routes.size)

    override fun unlockRoutes(count: Int) {
        val target = count.coerceIn(1, SampleData.routes.size)
        if (target > unlockedRoutes()) {
            preferences.writeInt(ChikoPreferences.KEY_UNLOCKED, target)
        }
    }

    override fun selectedRoute(): Int =
        preferences.readInt(ChikoPreferences.KEY_SELECTED, 1).coerceIn(1, unlockedRoutes())

    override fun selectRoute(routeId: Int) {
        preferences.writeInt(ChikoPreferences.KEY_SELECTED, routeId.coerceIn(1, SampleData.routes.size))
    }

    override fun tutorialSeen(): Boolean =
        preferences.readBoolean(ChikoPreferences.KEY_TUTORIAL, false)

    override fun markTutorialSeen() {
        preferences.writeBoolean(ChikoPreferences.KEY_TUTORIAL, true)
    }

    override fun nextRunIndex(): Int {
        val next = preferences.readInt(ChikoPreferences.KEY_RUN_INDEX, 0) + 1
        preferences.writeInt(ChikoPreferences.KEY_RUN_INDEX, next)
        return next
    }
}
