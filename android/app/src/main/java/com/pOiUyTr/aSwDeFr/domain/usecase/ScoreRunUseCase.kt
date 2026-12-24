package com.pOiUyTr.aSwDeFr.domain.usecase

import com.pOiUyTr.aSwDeFr.core.config.GameConfig
import com.pOiUyTr.aSwDeFr.domain.model.Outcome

class ScoreRunUseCase {
    operator fun invoke(markScore: Int, stepsCleared: Int, outcome: Outcome): Int {
        val bonus = if (outcome == Outcome.WIN) GameConfig.WIN_BONUS else 0
        return markScore + stepsCleared * GameConfig.STEP_POINTS + bonus
    }

    fun multiplierFor(cleanChain: Int): Int = when {
        cleanChain >= GameConfig.CHAIN_STEP_X3 -> 3
        cleanChain >= GameConfig.CHAIN_STEP_X2 -> 2
        else -> 1
    }
}
