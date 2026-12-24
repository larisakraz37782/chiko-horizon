package com.pOiUyTr.aSwDeFr.presentation.gameover

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.repeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pOiUyTr.aSwDeFr.R
import com.pOiUyTr.aSwDeFr.core.di.ServiceLocator
import com.pOiUyTr.aSwDeFr.core.navigation.Screen
import com.pOiUyTr.aSwDeFr.core.theme.Clay
import com.pOiUyTr.aSwDeFr.core.theme.Dusk
import com.pOiUyTr.aSwDeFr.core.theme.Ember
import com.pOiUyTr.aSwDeFr.core.theme.Meadow
import com.pOiUyTr.aSwDeFr.core.theme.Sand
import com.pOiUyTr.aSwDeFr.core.theme.SlateText
import com.pOiUyTr.aSwDeFr.core.theme.Sun
import com.pOiUyTr.aSwDeFr.core.ui.OutcomeBadge
import com.pOiUyTr.aSwDeFr.core.ui.PrimaryButton
import com.pOiUyTr.aSwDeFr.core.ui.ScreenBackground
import com.pOiUyTr.aSwDeFr.core.ui.SecondaryButton
import com.pOiUyTr.aSwDeFr.core.ui.SkeuoPlate
import com.pOiUyTr.aSwDeFr.core.ui.StatCard
import com.pOiUyTr.aSwDeFr.core.ui.routeNameRes
import com.pOiUyTr.aSwDeFr.domain.model.Outcome

private val ResultStops = arrayOf(
    0f to Color(0xDB2C374B),
    1f to Color(0xEB1B2434)
)

@Composable
fun GameOverScreen(
    result: Screen.GameOver,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val gameOverViewModel: GameOverViewModel = viewModel(factory = ServiceLocator.factory())
    val state by gameOverViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(result.routeId) {
        gameOverViewModel.load(result.routeId)
    }

    GameOverContent(
        result = result,
        state = state,
        onPlayAgain = onPlayAgain,
        onMenu = onMenu
    )
}

@Composable
private fun GameOverContent(
    result: Screen.GameOver,
    state: GameOverUiState,
    onPlayAgain: () -> Unit,
    onMenu: () -> Unit
) {
    val glow = remember { Animatable(0f) }
    val fall = remember { Animatable(0f) }

    LaunchedEffect(result.outcome) {
        glow.snapTo(0f)
        glow.animateTo(
            targetValue = 1f,
            animationSpec = repeatable(
                iterations = 4,
                animation = tween(420, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            )
        )
        glow.snapTo(0f)
    }
    LaunchedEffect(result.outcome) {
        fall.snapTo(0f)
        fall.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
    }

    ScreenBackground(stops = ResultStops) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            OutcomeBadge(
                outcome = result.outcome,
                marksCollected = result.marks,
                totalMarks = result.totalMarks,
                glow = glow.value,
                fall = fall.value,
                nestLabel = stringResource(R.string.cd_nest),
                chikoLabel = stringResource(R.string.cd_chiko),
                markLabel = stringResource(R.string.cd_mark),
                featherLabel = stringResource(R.string.cd_feather),
                modifier = Modifier.fillMaxWidth()
            )

            SkeuoPlate(
                border = Sun,
                radius = 24.dp,
                padding = 18.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(outcomeTitleRes(result.outcome)),
                    color = Dusk,
                    fontSize = 23.sp,
                    lineHeight = 29.sp,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(
                        R.string.route_line,
                        result.routeId,
                        stringResource(routeNameRes(result.routeId))
                    ),
                    color = SlateText,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        label = stringResource(R.string.stat_score),
                        value = result.score.toString(),
                        accent = Ember,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = stringResource(R.string.stat_marks),
                        value = stringResource(
                            R.string.fraction,
                            result.marks,
                            result.totalMarks
                        ),
                        accent = Sun,
                        modifier = Modifier.weight(1f)
                    )
                    if (state.best > 0) {
                        StatCard(
                            label = stringResource(R.string.stat_best),
                            value = state.best.toString(),
                            accent = Meadow,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (result.newRecord) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.new_record),
                        color = Sand,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .background(Meadow, RoundedCornerShape(10.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                ) {
                    val count = result.log.size
                    if (count > 1) {
                        val step = size.width / (count - 1)
                        val y = size.height / 2f
                        result.log.forEachIndexed { index, value ->
                            drawCircle(
                                color = when (value) {
                                    1 -> Meadow
                                    2 -> Ember
                                    else -> Clay
                                },
                                radius = 5.dp.toPx(),
                                center = Offset(step * index, y)
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PrimaryButton(
                    text = stringResource(R.string.play_again),
                    iconRes = R.drawable.ic_jump,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onPlayAgain
                )
                Spacer(modifier = Modifier.height(12.dp))
                SecondaryButton(
                    text = stringResource(R.string.menu),
                    accent = Sun,
                    iconRes = R.drawable.icon_home,
                    tintIcon = false,
                    textColor = Sand,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = onMenu
                )
            }
        }
    }
}

private fun outcomeTitleRes(outcome: Outcome): Int = when (outcome) {
    Outcome.WIN -> R.string.result_win
    Outcome.PARTIAL -> R.string.result_partial
    Outcome.LOSE -> R.string.result_lose
}
