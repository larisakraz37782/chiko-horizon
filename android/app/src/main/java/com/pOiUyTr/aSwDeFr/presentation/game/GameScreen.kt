package com.pOiUyTr.aSwDeFr.presentation.game

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.repeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pOiUyTr.aSwDeFr.R
import com.pOiUyTr.aSwDeFr.core.di.ServiceLocator
import com.pOiUyTr.aSwDeFr.core.navigation.Screen
import com.pOiUyTr.aSwDeFr.core.theme.Clay
import com.pOiUyTr.aSwDeFr.core.theme.Dusk
import com.pOiUyTr.aSwDeFr.core.theme.DuskDeep
import com.pOiUyTr.aSwDeFr.core.theme.Ember
import com.pOiUyTr.aSwDeFr.core.theme.Meadow
import com.pOiUyTr.aSwDeFr.core.theme.Sand
import com.pOiUyTr.aSwDeFr.core.theme.SandDim
import com.pOiUyTr.aSwDeFr.core.theme.Sky
import com.pOiUyTr.aSwDeFr.core.theme.Sun
import com.pOiUyTr.aSwDeFr.core.ui.AttemptPips
import com.pOiUyTr.aSwDeFr.core.ui.ChainChip
import com.pOiUyTr.aSwDeFr.core.ui.DirectionButton
import com.pOiUyTr.aSwDeFr.core.ui.HintLine
import com.pOiUyTr.aSwDeFr.core.ui.IslandNode
import com.pOiUyTr.aSwDeFr.core.ui.MarkCounter
import com.pOiUyTr.aSwDeFr.core.ui.LightWindowBar
import com.pOiUyTr.aSwDeFr.core.ui.ScreenBackground
import com.pOiUyTr.aSwDeFr.core.ui.SecondaryButton
import com.pOiUyTr.aSwDeFr.core.ui.routeNameRes
import com.pOiUyTr.aSwDeFr.core.config.GameConfig
import com.pOiUyTr.aSwDeFr.domain.model.Direction
import kotlin.math.PI
import kotlin.math.sin

private val GameStops = arrayOf(
    0f to Color(0xB32C374B),
    0.45f to Color(0x4D4A9BD5),
    1f to Color(0x992C374B)
)

@Composable
fun GameScreen(
    routeId: Int,
    onExit: () -> Unit,
    onGameOver: (Screen.GameOver) -> Unit
) {
    val gameViewModel: GameViewModel = viewModel(factory = ServiceLocator.factory())
    val state by gameViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(routeId) {
        gameViewModel.startRun(routeId)
    }

    LaunchedEffect(Unit) {
        gameViewModel.events.collect { event ->
            if (event is GameEvent.Finished) {
                onGameOver(
                    Screen.GameOver(
                        routeId = event.routeId,
                        outcome = event.outcome,
                        score = event.score,
                        marks = event.marks,
                        totalMarks = event.totalMarks,
                        stepsCleared = event.stepsCleared,
                        newRecord = event.newRecord,
                        log = event.log
                    )
                )
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { gameViewModel.pause() }
    }

    GameContent(
        state = state,
        onDirection = { gameViewModel.onDirection(it) },
        onRecall = { gameViewModel.onRecall() },
        onExit = onExit
    )
}

@Composable
private fun GameContent(
    state: GameUiState,
    onDirection: (Direction) -> Unit,
    onRecall: () -> Unit,
    onExit: () -> Unit
) {
    val jump = remember { Animatable(0f) }
    val shake = remember { Animatable(0f) }
    val glow = remember { Animatable(0f) }
    val pulse = remember { Animatable(0f) }

    LaunchedEffect(state.jumpTick) {
        if (state.jumpTick > 0) {
            jump.snapTo(0f)
            jump.animateTo(1f, tween(GameConfig.JUMP_ANIM_MS.toInt(), easing = FastOutSlowInEasing))
            jump.snapTo(0f)
        }
    }
    LaunchedEffect(state.fumbleTick) {
        if (state.fumbleTick > 0) {
            shake.snapTo(0f)
            shake.animateTo(1f, tween(220, easing = FastOutSlowInEasing))
            shake.snapTo(0f)
        }
    }
    LaunchedEffect(state.previewIndex) {
        if (state.previewIndex >= 0) {
            glow.snapTo(0f)
            glow.animateTo(
                targetValue = 1f,
                animationSpec = repeatable(
                    iterations = 2,
                    animation = tween(320, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
            glow.snapTo(0f)
        }
    }
    LaunchedEffect(state.markFlyTick) {
        if (state.markFlyTick > 0) {
            pulse.snapTo(0f)
            pulse.animateTo(
                targetValue = 1f,
                animationSpec = repeatable(
                    iterations = 2,
                    animation = tween(160, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                )
            )
            pulse.snapTo(0f)
        }
    }

    ScreenBackground(stops = GameStops) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            GameHeader(state = state, onExit = onExit)
            Spacer(modifier = Modifier.height(10.dp))
            LightWindowBar(
                pipsLeft = state.pipsLeft,
                total = GameConfig.LIGHT_PIPS,
                stateLabel = stringResource(R.string.state_light_window, state.pipsLeft),
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MarkCounter(
                    text = stringResource(
                        R.string.marks_counter,
                        state.marksCollected,
                        state.totalMarks
                    ),
                    markLabel = stringResource(R.string.cd_mark),
                    pulse = pulse.value
                )
                ChainChip(
                    multiplier = state.multiplier,
                    text = stringResource(R.string.chain_chip, state.multiplier)
                )
            }
            GameBoard(
                state = state,
                jump = jump.value,
                shake = shake.value,
                glow = glow.value,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
            ControlBar(
                state = state,
                onDirection = onDirection,
                onRecall = onRecall
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun GameHeader(
    state: GameUiState,
    onExit: () -> Unit
) {
    Surface(color = DuskDeep.copy(alpha = 0.55f), modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(76.dp)
                .drawBehind {
                    drawLine(
                        color = Sun.copy(alpha = 0.35f),
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val backLabel = stringResource(R.string.back)
            Button(
                onClick = onExit,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Sand.copy(alpha = 0.16f),
                    contentColor = Sand
                ),
                modifier = Modifier
                    .width(92.dp)
                    .height(48.dp)
                    .semantics { contentDescription = backLabel }
            ) {
                Image(
                    painter = painterResource(R.drawable.icon_pause),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.back),
                    color = Sand,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = stringResource(routeNameRes(state.routeId)),
                color = Sand,
                fontSize = 14.sp,
                lineHeight = 18.sp,
                letterSpacing = 1.5.sp,
                fontWeight = FontWeight.Medium
            )
            Column(horizontalAlignment = Alignment.End) {
                AttemptPips(
                    total = GameConfig.ATTEMPTS,
                    left = state.attemptsLeft,
                    stateLabel = stringResource(R.string.attempts, state.attemptsLeft)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.attempts, state.attemptsLeft),
                    color = SandDim,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
private fun GameBoard(
    state: GameUiState,
    jump: Float,
    shake: Float,
    glow: Float,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(modifier = modifier) {
        val boardMaxW = if (maxWidth - 32.dp < 380.dp) maxWidth - 32.dp else 380.dp
        val tile = ((boardMaxW.value - 56f) / 3f).toInt().dp
        val boardW = tile * 3 + 56.dp
        val nestSize = if (maxHeight * 0.17f < 76.dp) maxHeight * 0.17f else 76.dp
        val candidateSize = if (tile - 26.dp < maxHeight * 0.22f) tile - 26.dp else maxHeight * 0.22f
        val currentSize = if (maxHeight * 0.26f < 112.dp) maxHeight * 0.26f else 112.dp
        val wrongIndex = when (state.wrongDirection) {
            Direction.LEFT -> 0
            Direction.AHEAD -> 1
            Direction.RIGHT -> 2
            null -> -1
        }
        val litIndex = when (state.previewDirection) {
            Direction.LEFT -> 0
            Direction.AHEAD -> 1
            Direction.RIGHT -> 2
            null -> -1
        }
        val shakeOffset = (sin(shake * 4f * PI.toFloat()) * 8f).dp

        Column(
            modifier = Modifier
                .width(boardW)
                .align(Alignment.TopCenter)
                .offset(x = shakeOffset)
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Image(
                painter = painterResource(R.drawable.sprite_4),
                contentDescription = stringResource(R.string.cd_nest),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(nestSize * (0.65f + 0.35f * state.nestProgress))
                    .graphicsLayer { alpha = 0.35f + 0.65f * state.nestProgress }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                repeat(3) { index ->
                    Image(
                        painter = painterResource(R.drawable.sprite_2),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(26.dp)
                            .graphicsLayer { alpha = 0.35f - index * 0.08f }
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                repeat(3) { index ->
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        IslandNode(
                            size = candidateSize,
                            lit = litIndex == index,
                            dimmed = state.phase == GamePhase.FUMBLE && wrongIndex == index,
                            showMark = litIndex == index && state.previewMark,
                            glow = glow,
                            tilt = if (state.phase == GamePhase.FUMBLE && wrongIndex == index) 7f else 0f,
                            contentLabel = null,
                            modifier = Modifier.offset(
                                x = state.jitterX.getOrElse(index) { 0 }.dp,
                                y = state.jitterY.getOrElse(index) { 0 }.dp
                            )
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(currentSize * 1.45f),
                contentAlignment = Alignment.BottomCenter
            ) {
                Image(
                    painter = painterResource(R.drawable.sprite_2),
                    contentDescription = stringResource(R.string.cd_island),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(currentSize)
                )
                Image(
                    painter = painterResource(R.drawable.sprite_1),
                    contentDescription = stringResource(R.string.cd_chiko),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(
                            x = (jumpShift(state.lastDirection, tile) * jump).dp,
                            y = (-56f * sin(jump * PI.toFloat())).dp
                        )
                        .size(currentSize * 0.66f)
                        .graphicsLayer {
                            scaleX = if (state.lastDirection == Direction.LEFT) -1f else 1f
                        }
                )
            }
            HintLine(text = stringResource(hintRes(state.hint)))
        }
    }
}

private fun jumpShift(direction: Direction?, tile: androidx.compose.ui.unit.Dp): Float = when (direction) {
    Direction.LEFT -> -(tile.value + 14f) * 0.5f
    Direction.RIGHT -> (tile.value + 14f) * 0.5f
    else -> 0f
}

private fun hintRes(hint: GameHint): Int = when (hint) {
    GameHint.WAKING -> R.string.hint_waking
    GameHint.WATCH -> R.string.hint_watch
    GameHint.PICK_ONE -> R.string.hint_pick_one
    GameHint.ENTER_TWO -> R.string.hint_enter_two
    GameHint.ENTER_THREE -> R.string.hint_enter_three
    GameHint.FUMBLE -> R.string.hint_fumble
}

@Composable
private fun ControlBar(
    state: GameUiState,
    onDirection: (Direction) -> Unit,
    onRecall: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Sand.copy(alpha = 0.94f),
        border = BorderStroke(2.dp, Clay),
        shadowElevation = 14.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SecondaryButton(
                text = stringResource(R.string.recall, state.recallLeft),
                accent = Sun,
                textColor = Dusk,
                enabled = state.inputEnabled && state.recallLeft > 0,
                stateLabel = if (state.recallLeft > 0) {
                    stringResource(R.string.recall, state.recallLeft)
                } else {
                    stringResource(R.string.state_no_recall)
                },
                modifier = Modifier.width(180.dp),
                onClick = onRecall
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DirectionButton(
                    text = stringResource(R.string.go_left),
                    accent = Sky,
                    lockedLabel = stringResource(R.string.state_locked_light),
                    enabled = state.inputEnabled,
                    modifier = Modifier.weight(1f),
                    onClick = { onDirection(Direction.LEFT) }
                )
                DirectionButton(
                    text = stringResource(R.string.go_ahead),
                    accent = Meadow,
                    lockedLabel = stringResource(R.string.state_locked_light),
                    enabled = state.inputEnabled,
                    modifier = Modifier.weight(1f),
                    onClick = { onDirection(Direction.AHEAD) }
                )
                DirectionButton(
                    text = stringResource(R.string.go_right),
                    accent = Ember,
                    lockedLabel = stringResource(R.string.state_locked_light),
                    enabled = state.inputEnabled,
                    modifier = Modifier.weight(1f),
                    onClick = { onDirection(Direction.RIGHT) }
                )
            }
        }
    }
}
