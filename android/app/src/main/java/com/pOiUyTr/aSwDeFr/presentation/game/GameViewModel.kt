package com.pOiUyTr.aSwDeFr.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pOiUyTr.aSwDeFr.core.config.GameConfig
import com.pOiUyTr.aSwDeFr.domain.model.Direction
import com.pOiUyTr.aSwDeFr.domain.model.GeneratedRoute
import com.pOiUyTr.aSwDeFr.domain.model.JumpResult
import com.pOiUyTr.aSwDeFr.domain.model.Outcome
import com.pOiUyTr.aSwDeFr.domain.repository.ProgressRepository
import com.pOiUyTr.aSwDeFr.domain.repository.RouteRepository
import com.pOiUyTr.aSwDeFr.domain.usecase.EvaluateJumpUseCase
import com.pOiUyTr.aSwDeFr.domain.usecase.GenerateRouteUseCase
import com.pOiUyTr.aSwDeFr.domain.usecase.ScoreRunUseCase
import com.pOiUyTr.aSwDeFr.domain.usecase.legLengthAt
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(
    private val progressRepository: ProgressRepository,
    private val routeRepository: RouteRepository,
    private val generateRoute: GenerateRouteUseCase,
    private val evaluateJump: EvaluateJumpUseCase,
    private val scoreRun: ScoreRunUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val _events = Channel<GameEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var route: GeneratedRoute? = null
    private val lostMarks = mutableSetOf<Int>()

    private var previewJob: Job? = null
    private var windowJob: Job? = null
    private var moveJob: Job? = null
    private var firstWindow = true

    fun startRun(routeId: Int) {
        cancelJobs()
        moveJob = viewModelScope.launch {
            val spec = routeRepository.route(routeId)
            val runIndex = progressRepository.nextRunIndex()
            val generated = generateRoute(spec, runIndex)
            route = generated
            lostMarks.clear()
            firstWindow = true
            _state.value = GameUiState(
                routeId = spec.id,
                totalSteps = spec.steps,
                totalMarks = spec.marks,
                phase = GamePhase.INTRO,
                hint = GameHint.WAKING,
                legLength = legLengthAt(0, spec),
                jumpLog = List(spec.steps) { 0 },
                jitterX = generated.jitterX,
                jitterY = generated.jitterY
            )
            delay(GameConfig.BOARD_SLIDE_MS)
            startLeg(0)
        }
    }

    fun pause() {
        cancelJobs()
    }

    fun onDirection(direction: Direction) {
        val current = _state.value
        val safe = route?.safeDirections ?: return
        if (current.phase != GamePhase.INPUT) {
            return
        }
        val index = current.legStart + current.legProgress
        if (index >= safe.size) {
            return
        }
        if (evaluateJump(safe[index], direction) == JumpResult.CORRECT) {
            onCorrect(direction, index)
        } else {
            onFumble(direction)
        }
    }

    fun onRecall() {
        val current = _state.value
        if (current.phase != GamePhase.INPUT || current.recallLeft <= 0) {
            return
        }
        _state.update {
            it.copy(
                recallLeft = it.recallLeft - 1,
                cleanChain = 0,
                multiplier = 1
            )
        }
        startLeg(current.legStart)
    }

    override fun onCleared() {
        cancelJobs()
        super.onCleared()
    }

    private fun cancelJobs() {
        previewJob?.cancel()
        windowJob?.cancel()
        moveJob?.cancel()
    }

    private fun startLeg(legStart: Int) {
        val generated = route ?: return
        previewJob?.cancel()
        windowJob?.cancel()
        val length = legLengthAt(legStart, generated.spec)
        _state.update {
            it.copy(
                phase = GamePhase.PREVIEW,
                hint = GameHint.WATCH,
                wrongDirection = null,
                stepIndex = legStart,
                legStart = legStart,
                legLength = length,
                legProgress = 0,
                previewIndex = -1,
                previewDirection = null,
                previewMark = false,
                pipsLeft = GameConfig.LIGHT_PIPS
            )
        }
        previewJob = viewModelScope.launch {
            for (position in 0 until length) {
                _state.update {
                    it.copy(
                        previewIndex = position,
                        previewDirection = generated.safeDirections[legStart + position],
                        previewMark = generated.marked[legStart + position]
                    )
                }
                delay(GameConfig.PREVIEW_STEP_MS)
                _state.update { it.copy(previewIndex = -1, previewDirection = null, previewMark = false) }
                delay(GameConfig.PREVIEW_GAP_MS)
            }
            delay(GameConfig.PREVIEW_FADE_MS)
            _state.update { it.copy(phase = GamePhase.INPUT, hint = hintFor(length)) }
            startWindow()
        }
    }

    private fun hintFor(length: Int): GameHint = when (length) {
        1 -> GameHint.PICK_ONE
        2 -> GameHint.ENTER_TWO
        else -> GameHint.ENTER_THREE
    }

    private fun startWindow() {
        windowJob?.cancel()
        val span = if (firstWindow) GameConfig.FIRST_MOVE_WINDOW_MS else GameConfig.MOVE_WINDOW_MS
        firstWindow = false
        val stepMs = span / GameConfig.LIGHT_PIPS
        _state.update { it.copy(pipsLeft = GameConfig.LIGHT_PIPS) }
        windowJob = viewModelScope.launch {
            var left = GameConfig.LIGHT_PIPS
            while (left > 0) {
                delay(stepMs)
                left -= 1
                _state.update { it.copy(pipsLeft = left) }
            }
            onFumble(null)
        }
    }

    private fun onCorrect(direction: Direction, index: Int) {
        val generated = route ?: return
        windowJob?.cancel()
        val gotMark = generated.marked[index] && !lostMarks.contains(index)
        _state.update { current ->
            val chain = current.cleanChain + 1
            val multiplier = scoreRun.multiplierFor(chain)
            val log = current.jumpLog.toMutableList()
            if (index < log.size) {
                log[index] = 1
            }
            current.copy(
                phase = GamePhase.JUMPING,
                lastDirection = direction,
                jumpTick = current.jumpTick + 1,
                cleanChain = chain,
                multiplier = multiplier,
                marksCollected = if (gotMark) current.marksCollected + 1 else current.marksCollected,
                markScore = if (gotMark) {
                    current.markScore + GameConfig.MARK_BASE_POINTS * multiplier
                } else {
                    current.markScore
                },
                markFlyTick = if (gotMark) current.markFlyTick + 1 else current.markFlyTick,
                stepIndex = index + 1,
                legProgress = current.legProgress + 1,
                jumpLog = log
            )
        }
        moveJob?.cancel()
        moveJob = viewModelScope.launch {
            delay(GameConfig.JUMP_ANIM_MS)
            val current = _state.value
            when {
                current.stepIndex >= current.totalSteps -> finishRun()
                current.legProgress >= current.legLength -> startLeg(current.stepIndex)
                else -> {
                    _state.update { it.copy(phase = GamePhase.INPUT) }
                    startWindow()
                }
            }
        }
    }

    private fun onFumble(wrong: Direction?) {
        val generated = route ?: return
        previewJob?.cancel()
        windowJob?.cancel()
        val current = _state.value
        var lost = 0
        for (index in (current.legStart + current.legProgress) until
            (current.legStart + current.legLength).coerceAtMost(generated.spec.steps)) {
            if (generated.marked[index] && lostMarks.add(index)) {
                lost += 1
            }
        }
        _state.update { state ->
            val log = state.jumpLog.toMutableList()
            val marker = (state.legStart + state.legProgress).coerceAtMost(log.size - 1)
            if (marker >= 0 && log.isNotEmpty()) {
                log[marker] = 2
            }
            state.copy(
                phase = GamePhase.FUMBLE,
                hint = GameHint.FUMBLE,
                attemptsLeft = (state.attemptsLeft - 1).coerceAtLeast(0),
                marksLost = state.marksLost + lost,
                cleanChain = 0,
                multiplier = 1,
                fumbleTick = state.fumbleTick + 1,
                wrongDirection = wrong,
                previewIndex = -1,
                previewDirection = null,
                previewMark = false,
                stepIndex = state.legStart,
                legProgress = 0,
                jumpLog = log
            )
        }
        moveJob?.cancel()
        moveJob = viewModelScope.launch {
            delay(GameConfig.FUMBLE_REPLAY_DELAY_MS)
            if (_state.value.attemptsLeft <= 0) {
                finishRun()
            } else {
                startLeg(_state.value.legStart)
            }
        }
    }

    private fun finishRun() {
        previewJob?.cancel()
        windowJob?.cancel()
        val current = _state.value
        val outcome = when {
            current.attemptsLeft <= 0 -> Outcome.LOSE
            current.marksLost <= 0 -> Outcome.WIN
            else -> Outcome.PARTIAL
        }
        val score = scoreRun(current.markScore, current.stepIndex, outcome)
        _state.update { it.copy(phase = GamePhase.FINISHED) }
        viewModelScope.launch {
            val previousBest = progressRepository.bestScore(current.routeId)
            val newRecord = score > previousBest
            progressRepository.saveBestScore(current.routeId, score)
            progressRepository.saveBestMarks(current.routeId, current.marksCollected)
            if (outcome == Outcome.WIN) {
                progressRepository.unlockRoutes(current.routeId + 1)
            }
            _events.send(
                GameEvent.Finished(
                    routeId = current.routeId,
                    outcome = outcome,
                    score = score,
                    marks = current.marksCollected,
                    totalMarks = current.totalMarks,
                    stepsCleared = current.stepIndex,
                    newRecord = newRecord,
                    log = current.jumpLog
                )
            )
        }
    }
}
