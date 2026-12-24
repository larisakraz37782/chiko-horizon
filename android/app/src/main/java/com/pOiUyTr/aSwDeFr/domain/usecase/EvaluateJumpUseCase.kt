package com.pOiUyTr.aSwDeFr.domain.usecase

import com.pOiUyTr.aSwDeFr.domain.model.Direction
import com.pOiUyTr.aSwDeFr.domain.model.JumpResult

class EvaluateJumpUseCase {
    operator fun invoke(expected: Direction, chosen: Direction): JumpResult =
        if (expected == chosen) JumpResult.CORRECT else JumpResult.FUMBLE
}
