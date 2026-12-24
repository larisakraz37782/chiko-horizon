package com.pOiUyTr.aSwDeFr.presentation.game

import com.pOiUyTr.aSwDeFr.core.config.GameConfig
import com.pOiUyTr.aSwDeFr.domain.model.Direction
import com.pOiUyTr.aSwDeFr.domain.model.Outcome

enum class GamePhase { INTRO, PREVIEW, INPUT, JUMPING, FUMBLE, FINISHED }

enum class GameHint { WAKING, WATCH, PICK_ONE, ENTER_TWO, ENTER_THREE, FUMBLE }

data class GameUiState(
    val routeId: Int = 1,
    val totalSteps: Int = 8,
    val totalMarks: Int = 6,
    val phase: GamePhase = GamePhase.INTRO,
    val hint: GameHint = GameHint.WAKING,
    val stepIndex: Int = 0,
    val legStart: Int = 0,
    val legLength: Int = 1,
    val legProgress: Int = 0,
    val previewIndex: Int = -1,
    val previewDirection: Direction? = null,
    val previewMark: Boolean = false,
    val lastDirection: Direction? = null,
    val wrongDirection: Direction? = null,
    val marksCollected: Int = 0,
    val marksLost: Int = 0,
    val attemptsLeft: Int = GameConfig.ATTEMPTS,
    val recallLeft: Int = GameConfig.RECALL_CHARGES,
    val cleanChain: Int = 0,
    val multiplier: Int = 1,
    val pipsLeft: Int = GameConfig.LIGHT_PIPS,
    val markScore: Int = 0,
    val jumpTick: Int = 0,
    val fumbleTick: Int = 0,
    val markFlyTick: Int = 0,
    val jumpLog: List<Int> = emptyList(),
    val jitterX: List<Int> = emptyList(),
    val jitterY: List<Int> = emptyList()
) {
    val nestProgress: Float
        get() = if (totalSteps <= 0) 0f else stepIndex.toFloat() / totalSteps

    val inputEnabled: Boolean
        get() = phase == GamePhase.INPUT
}

sealed interface GameEvent {
    data class Finished(
        val routeId: Int,
        val outcome: Outcome,
        val score: Int,
        val marks: Int,
        val totalMarks: Int,
        val stepsCleared: Int,
        val newRecord: Boolean,
        val log: List<Int>
    ) : GameEvent
}
