package com.pOiUyTr.aSwDeFr.presentation.tutorial

import com.pOiUyTr.aSwDeFr.domain.model.Direction

enum class TutorialPhase { PREVIEW, INPUT, WRONG, STEP_DONE, READY }

data class TutorialUiState(
    val step: Int = 1,
    val phase: TutorialPhase = TutorialPhase.PREVIEW,
    val previewIndex: Int = -1,
    val previewDirection: Direction? = null,
    val entered: Int = 0,
    val chainLength: Int = 1,
    val finished: Boolean = false
) {
    val inputEnabled: Boolean
        get() = phase == TutorialPhase.INPUT
}
