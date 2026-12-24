package com.pOiUyTr.aSwDeFr.presentation.tutorial

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.repeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pOiUyTr.aSwDeFr.R
import com.pOiUyTr.aSwDeFr.core.di.ServiceLocator
import com.pOiUyTr.aSwDeFr.core.theme.Dusk
import com.pOiUyTr.aSwDeFr.core.theme.Ember
import com.pOiUyTr.aSwDeFr.core.theme.Meadow
import com.pOiUyTr.aSwDeFr.core.theme.Sand
import com.pOiUyTr.aSwDeFr.core.theme.SandDim
import com.pOiUyTr.aSwDeFr.core.theme.Sky
import com.pOiUyTr.aSwDeFr.core.theme.Sun
import com.pOiUyTr.aSwDeFr.core.ui.DirectionButton
import com.pOiUyTr.aSwDeFr.core.ui.IslandNode
import com.pOiUyTr.aSwDeFr.core.ui.ScreenBackground
import com.pOiUyTr.aSwDeFr.core.ui.SecondaryButton
import com.pOiUyTr.aSwDeFr.core.ui.SkeuoPlate
import com.pOiUyTr.aSwDeFr.domain.model.Direction

private val TutorialStops = arrayOf(
    0f to Color(0xC22C374B),
    0.6f to Color(0x8C62BD69),
    1f to Color(0xD92C374B)
)

@Composable
fun TutorialScreen(onBack: () -> Unit) {
    val tutorialViewModel: TutorialViewModel = viewModel(factory = ServiceLocator.factory())
    val state by tutorialViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        tutorialViewModel.restart()
    }

    TutorialContent(
        state = state,
        onDirection = { tutorialViewModel.onDirection(it) },
        onBack = onBack
    )
}

@Composable
private fun TutorialContent(
    state: TutorialUiState,
    onDirection: (Direction) -> Unit,
    onBack: () -> Unit
) {
    val glow = remember { Animatable(0f) }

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

    val litIndex = when (state.previewDirection) {
        Direction.LEFT -> 0
        Direction.AHEAD -> 1
        Direction.RIGHT -> 2
        null -> -1
    }

    ScreenBackground(stops = TutorialStops) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.tutorial_title),
                color = Sand,
                fontSize = 24.sp,
                lineHeight = 30.sp,
                letterSpacing = 1.5.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.tutorial_step, state.step),
                color = Sun,
                fontSize = 13.sp,
                lineHeight = 17.sp,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.Medium
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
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
                                size = 78.dp,
                                lit = litIndex == index,
                                showMark = litIndex == index,
                                glow = glow.value,
                                contentLabel = null
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Image(
                        painter = painterResource(R.drawable.sprite_2),
                        contentDescription = stringResource(R.string.cd_island),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(104.dp)
                    )
                    Image(
                        painter = painterResource(R.drawable.sprite_1),
                        contentDescription = stringResource(R.string.cd_chiko),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .size(66.dp)
                    )
                }
                SkeuoPlate(
                    border = Sun,
                    radius = 18.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(plateRes(state.phase)),
                        color = Dusk,
                        fontSize = 14.sp,
                        lineHeight = 19.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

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
            Spacer(modifier = Modifier.height(12.dp))
            SecondaryButton(
                text = stringResource(R.string.menu),
                accent = SandDim,
                iconRes = R.drawable.icon_home,
                tintIcon = false,
                textColor = Sand,
                modifier = Modifier.fillMaxWidth(),
                onClick = onBack
            )
        }
    }
}

private fun plateRes(phase: TutorialPhase): Int = when (phase) {
    TutorialPhase.PREVIEW -> R.string.tutorial_watch
    TutorialPhase.INPUT -> R.string.tutorial_pick
    TutorialPhase.WRONG -> R.string.tutorial_wrong
    TutorialPhase.STEP_DONE -> R.string.tutorial_good
    TutorialPhase.READY -> R.string.tutorial_ready
}
