package com.pOiUyTr.aSwDeFr.presentation.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.pOiUyTr.aSwDeFr.core.theme.DuskSoft
import com.pOiUyTr.aSwDeFr.core.theme.Sand
import com.pOiUyTr.aSwDeFr.core.theme.SandDim
import com.pOiUyTr.aSwDeFr.core.theme.Sun
import com.pOiUyTr.aSwDeFr.core.ui.ScreenBackground

private val SplashStops = arrayOf(
    0f to Color(0xEB1B2434),
    0.55f to Color(0xD92C374B),
    1f to Color(0x8C4A9BD5)
)

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val splashViewModel: SplashViewModel = viewModel(factory = ServiceLocator.factory())
    val ready by splashViewModel.finished.collectAsStateWithLifecycle()

    LaunchedEffect(ready) {
        if (ready) {
            onFinished()
        }
    }

    SplashContent()
}

@Composable
private fun SplashContent() {
    val transition = rememberInfiniteTransition(label = "splash")
    val breathe by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breathe"
    )
    val sweepWide by transition.animateFloat(
        initialValue = -28f,
        targetValue = 28f,
        animationSpec = infiniteRepeatable(tween(3200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sweepWide"
    )
    val sweepMid by transition.animateFloat(
        initialValue = 28f,
        targetValue = -28f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sweepMid"
    )
    val sweepNarrow by transition.animateFloat(
        initialValue = -22f,
        targetValue = 22f,
        animationSpec = infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sweepNarrow"
    )
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Restart),
        label = "drift"
    )

    ScreenBackground(stops = SplashStops) {
        Box(modifier = Modifier.fillMaxSize()) {
            repeat(5) { index ->
                val phase = (drift + index * 0.2f) % 1f
                Image(
                    painter = painterResource(R.drawable.sprite_3),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(x = (-110 + index * 56).dp, y = (-60 - phase * 320).dp)
                        .size(18.dp)
                        .graphicsLayer { alpha = 0.2f + 0.5f * (1f - phase) }
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(228.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = size.minDimension * 0.62f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Sun.copy(alpha = 0.22f), Color.Transparent),
                            radius = radius
                        ),
                        radius = radius,
                        center = center
                    )
                }
                Image(
                    painter = painterResource(R.drawable.logo),
                    contentDescription = stringResource(R.string.cd_logo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(168.dp)
                        .graphicsLayer {
                            scaleX = breathe
                            scaleY = breathe
                        }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizonBar(width = 220.dp, alpha = 0.45f, shift = sweepWide)
            Spacer(modifier = Modifier.height(5.dp))
            HorizonBar(width = 160.dp, alpha = 0.30f, shift = sweepMid)
            Spacer(modifier = Modifier.height(5.dp))
            HorizonBar(width = 120.dp, alpha = 0.20f, shift = sweepNarrow)

            Spacer(modifier = Modifier.height(26.dp))
            Text(
                text = stringResource(R.string.splash_title),
                color = Sand,
                fontSize = 34.sp,
                lineHeight = 40.sp,
                letterSpacing = 4.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(R.string.splash_subtitle),
                color = SandDim,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                letterSpacing = 2.5.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(34.dp))
            LinearProgressIndicator(
                color = Sun,
                trackColor = DuskSoft,
                modifier = Modifier
                    .width(190.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.loading),
                color = SandDim.copy(alpha = 0.85f),
                fontSize = 11.sp,
                lineHeight = 15.sp,
                letterSpacing = 4.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun HorizonBar(
    width: androidx.compose.ui.unit.Dp,
    alpha: Float,
    shift: Float
) {
    Box(
        modifier = Modifier
            .width(width)
            .height(3.dp)
            .offset(x = shift.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(Sun.copy(alpha = alpha))
    )
}
