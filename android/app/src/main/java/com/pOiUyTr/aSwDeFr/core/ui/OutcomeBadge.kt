package com.pOiUyTr.aSwDeFr.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.pOiUyTr.aSwDeFr.R
import com.pOiUyTr.aSwDeFr.core.theme.Sun
import com.pOiUyTr.aSwDeFr.domain.model.Outcome

@Composable
fun OutcomeBadge(
    outcome: Outcome,
    marksCollected: Int,
    totalMarks: Int,
    glow: Float,
    fall: Float,
    nestLabel: String,
    chikoLabel: String,
    markLabel: String,
    featherLabel: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.height(168.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = size.minDimension * (0.46f + 0.08f * glow)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Sun.copy(alpha = 0.24f), Color.Transparent),
                    radius = radius
                ),
                radius = radius,
                center = center
            )
        }
        when (outcome) {
            Outcome.WIN -> {
                Image(
                    painter = painterResource(R.drawable.sprite_4),
                    contentDescription = nestLabel,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(136.dp)
                        .graphicsLayer {
                            scaleX = 1f + glow * 0.18f
                            scaleY = 1f + glow * 0.18f
                        }
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = (-6).dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    repeat(totalMarks.coerceAtMost(6)) {
                        Image(
                            painter = painterResource(R.drawable.sprite_3),
                            contentDescription = markLabel,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Outcome.PARTIAL -> {
                Image(
                    painter = painterResource(R.drawable.sprite_4),
                    contentDescription = nestLabel,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(126.dp)
                        .graphicsLayer { alpha = 0.78f }
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = (-6).dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    repeat(totalMarks.coerceAtMost(6)) { index ->
                        Image(
                            painter = painterResource(R.drawable.sprite_3),
                            contentDescription = markLabel,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer { alpha = if (index < marksCollected) 1f else 0.28f }
                        )
                    }
                }
            }

            Outcome.LOSE -> {
                Image(
                    painter = painterResource(R.drawable.sprite_1),
                    contentDescription = chikoLabel,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(118.dp)
                        .graphicsLayer { alpha = 0.62f }
                )
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = (12 + fall * 92).dp),
                    horizontalArrangement = Arrangement.spacedBy(26.dp)
                ) {
                    repeat(3) { index ->
                        Image(
                            painter = painterResource(R.drawable.sprite_5),
                            contentDescription = featherLabel,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(26.dp)
                                .graphicsLayer {
                                    rotationZ = -18f + index * 16f + fall * 30f
                                    alpha = 1f - fall * 0.55f
                                }
                        )
                    }
                }
            }
        }
    }
}
