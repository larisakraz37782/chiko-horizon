package com.pOiUyTr.aSwDeFr.presentation.tutorial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pOiUyTr.aSwDeFr.core.config.GameConfig
import com.pOiUyTr.aSwDeFr.domain.model.DIRECTIONS
import com.pOiUyTr.aSwDeFr.domain.model.Direction
import com.pOiUyTr.aSwDeFr.domain.model.JumpResult
import com.pOiUyTr.aSwDeFr.domain.repository.ProgressRepository
import com.pOiUyTr.aSwDeFr.domain.usecase.EvaluateJumpUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class TutorialViewModel(
    private val progressRepository: ProgressRepository,
    private val evaluateJump: EvaluateJumpUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(TutorialUiState())
    val state: StateFlow<TutorialUiState> = _state.asStateFlow()

    private var sequence: List<Direction> = emptyList()
    private var previewJob: Job? = null
    private var stepJob: Job? = null
    private var round = 0

    fun restart() {
        previewJob?.cancel()
        stepJob?.cancel()
        _state.value = TutorialUiState()
        startStep(1)
    }

    fun onDirection(direction: Direction) {
        val current = _state.value
        if (current.phase != TutorialPhase.INPUT || current.entered >= sequence.size) {
            return
        }
        if (evaluateJump(sequence[current.entered], direction) == JumpResult.CORRECT) {
            val entered = current.entered + 1
            _state.update { it.copy(entered = entered) }
            if (entered >= current.chainLength) {
                completeStep(current.step)
            }
        } else {
            _state.update { it.copy(phase = TutorialPhase.WRONG, entered = 0) }
            stepJob?.cancel()
            stepJob = viewModelScope.launch {
                delay(GameConfig.TUTORIAL_REPLAY_DELAY_MS)
                startStep(_state.value.step)
            }
        }
    }

    override fun onCleared() {
        previewJob?.cancel()
        stepJob?.cancel()
        super.onCleared()
    }

    private fun completeStep(step: Int) {
        previewJob?.cancel()
        if (step < GameConfig.TUTORIAL_STEPS) {
            _state.update { it.copy(phase = TutorialPhase.STEP_DONE) }
            stepJob?.cancel()
            stepJob = viewModelScope.launch {
                delay(GameConfig.FUMBLE_REPLAY_DELAY_MS)
                startStep(step + 1)
            }
        } else {
            _state.update { it.copy(phase = TutorialPhase.READY, finished = true) }
            viewModelScope.launch {
                progressRepository.markTutorialSeen()
            }
        }
    }

    private fun startStep(step: Int) {
        previewJob?.cancel()
        round += 1
        val random = Random(step * 7919L + round * 104729L)
        val built = mutableListOf<Direction>()
        repeat(step) {
            val previous = built.lastOrNull()
            val choices = DIRECTIONS.filter { it != previous }
            built.add(choices[random.nextInt(choices.size)])
        }
        sequence = built
        _state.update {
            it.copy(
                step = step,
                phase = TutorialPhase.PREVIEW,
                previewIndex = -1,
                previewDirection = null,
                entered = 0,
                chainLength = step
            )
        }
        previewJob = viewModelScope.launch {
            for (position in built.indices) {
                _state.update {
                    it.copy(previewIndex = position, previewDirection = built[position])
                }
                delay(GameConfig.PREVIEW_STEP_MS)
                _state.update { it.copy(previewIndex = -1, previewDirection = null) }
                delay(GameConfig.PREVIEW_GAP_MS)
            }
            delay(GameConfig.PREVIEW_FADE_MS)
            _state.update { it.copy(phase = TutorialPhase.INPUT) }
        }
    }
}
