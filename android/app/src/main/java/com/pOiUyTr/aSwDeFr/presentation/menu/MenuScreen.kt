package com.pOiUyTr.aSwDeFr.presentation.menu

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.repeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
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
import com.pOiUyTr.aSwDeFr.core.theme.Amber
import com.pOiUyTr.aSwDeFr.core.theme.Clay
import com.pOiUyTr.aSwDeFr.core.theme.Dusk
import com.pOiUyTr.aSwDeFr.core.theme.Meadow
import com.pOiUyTr.aSwDeFr.core.theme.Sand
import com.pOiUyTr.aSwDeFr.core.theme.Sky
import com.pOiUyTr.aSwDeFr.core.theme.SlateText
import com.pOiUyTr.aSwDeFr.core.theme.Sun
import com.pOiUyTr.aSwDeFr.core.ui.PrimaryButton
import com.pOiUyTr.aSwDeFr.core.ui.ScreenBackground
import com.pOiUyTr.aSwDeFr.core.ui.SecondaryButton
import com.pOiUyTr.aSwDeFr.core.ui.StatCard
import com.pOiUyTr.aSwDeFr.core.ui.routeNameRes

private val MenuStops = arrayOf(
    0f to Color(0x4D4A9BD5),
    0.7f to Color(0x1A4A9BD5),
    1f to Color(0x00000000)
)

@Composable
fun MenuScreen(
    onPlay: (Int) -> Unit,
    onOpenMap: () -> Unit,
    onOpenTutorial: () -> Unit
) {
    val menuViewModel: MenuViewModel = viewModel(factory = ServiceLocator.factory())
    val state by menuViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        menuViewModel.refresh()
    }

    MenuContent(
        state = state,
        onPlay = { onPlay(state.selectedRoute) },
        onOpenMap = onOpenMap,
        onOpenTutorial = onOpenTutorial
    )
}

@Composable
private fun MenuContent(
    state: MenuUiState,
    onPlay: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenTutorial: () -> Unit
) {
    val bob = remember { Animatable(0f) }
    val twinkle = remember { Animatable(0.35f) }

    LaunchedEffect(Unit) {
        bob.animateTo(
            targetValue = 1f,
            animationSpec = repeatable(
                iterations = 6,
                animation = tween(1100, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            )
        )
        bob.snapTo(0f)
    }
    LaunchedEffect(Unit) {
        twinkle.animateTo(
            targetValue = 0.95f,
            animationSpec = repeatable(
                iterations = 4,
                animation = tween(700, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            )
        )
        twinkle.snapTo(0.5f)
    }

    ScreenBackground(stops = MenuStops) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
        ) {
            SkyStage(
                bob = bob.value,
                twinkle = twinkle.value,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )
            MenuSheet(
                state = state,
                onPlay = onPlay,
                onOpenMap = onOpenMap,
                onOpenTutorial = onOpenTutorial
            )
        }
    }
}

@Composable
private fun SkyStage(
    bob: Float,
    twinkle: Float,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier, contentAlignment = Alignment.BottomCenter) {
        Image(
            painter = painterResource(R.drawable.sprite_2),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(x = (-112).dp, y = (-56).dp)
                .size(96.dp)
                .graphicsLayer { alpha = 0.55f }
        )
        Image(
            painter = painterResource(R.drawable.sprite_2),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(x = 120.dp, y = (-18).dp)
                .size(72.dp)
                .graphicsLayer { alpha = 0.40f }
        )
        MenuMark(x = (-86).dp, y = (-120).dp, alpha = twinkle)
        MenuMark(x = 64.dp, y = (-150).dp, alpha = twinkle * 0.8f)
        MenuMark(x = 104.dp, y = (-70).dp, alpha = twinkle * 0.6f)

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 6.dp)
                .size(width = 160.dp, height = 220.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Image(
                painter = painterResource(R.drawable.sprite_2),
                contentDescription = stringResource(R.string.cd_island),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(150.dp)
            )
            Image(
                painter = painterResource(R.drawable.sprite_1),
                contentDescription = stringResource(R.string.cd_chiko),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (8 - bob * 8).dp)
                    .size(132.dp)
            )
        }
    }
}

@Composable
private fun MenuMark(
    x: androidx.compose.ui.unit.Dp,
    y: androidx.compose.ui.unit.Dp,
    alpha: Float
) {
    Image(
        painter = painterResource(R.drawable.sprite_3),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .offset(x = x, y = y)
            .size(28.dp)
            .graphicsLayer { this.alpha = alpha.coerceIn(0.2f, 1f) }
    )
}

@Composable
private fun MenuSheet(
    state: MenuUiState,
    onPlay: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenTutorial: () -> Unit
) {
    val shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    Surface(
        shape = shape,
        color = Sand,
        border = BorderStroke(2.dp, Sun),
        shadowElevation = 16.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val inset = 10.dp.toPx()
                    drawRoundRect(
                        color = Clay,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2, size.height - inset * 2),
                        cornerRadius = CornerRadius(20.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.cd_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.menu_title),
                    color = Dusk,
                    fontSize = 26.sp,
                    lineHeight = 32.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.menu_tagline),
                color = SlateText,
                fontSize = 14.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center
            )

            if (state.bestScore > 0) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        label = stringResource(R.string.stat_best),
                        value = state.bestScore.toString(),
                        accent = Sun,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        label = stringResource(R.string.stat_routes),
                        value = stringResource(
                            R.string.fraction,
                            state.unlockedRoutes,
                            state.totalRoutes
                        ),
                        accent = Meadow,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(
                    R.string.route_line,
                    state.selectedRoute,
                    stringResource(routeNameRes(state.selectedRoute))
                ),
                color = Amber,
                fontSize = 13.sp,
                lineHeight = 17.sp,
                letterSpacing = 1.5.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            PrimaryButton(
                text = stringResource(R.string.play),
                iconRes = R.drawable.ic_jump,
                modifier = Modifier.fillMaxWidth(),
                onClick = onPlay
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SecondaryButton(
                    text = stringResource(R.string.route_map),
                    accent = Sky,
                    iconRes = R.drawable.ic_map,
                    textColor = Dusk,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenMap
                )
                SecondaryButton(
                    text = stringResource(R.string.tutorial),
                    accent = Meadow,
                    iconRes = R.drawable.ic_feather,
                    textColor = Dusk,
                    modifier = Modifier.weight(1f),
                    onClick = onOpenTutorial
                )
            }
            if (state.tutorialSeen) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.tutorial_done_tag),
                    color = Meadow,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
