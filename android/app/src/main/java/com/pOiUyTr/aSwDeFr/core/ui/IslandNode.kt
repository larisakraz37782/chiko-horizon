package com.pOiUyTr.aSwDeFr.core.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pOiUyTr.aSwDeFr.R
import com.pOiUyTr.aSwDeFr.core.theme.Dusk
import com.pOiUyTr.aSwDeFr.core.theme.Sand
import com.pOiUyTr.aSwDeFr.core.theme.Sun

@Composable
fun IslandNode(
    size: Dp,
    modifier: Modifier = Modifier,
    lit: Boolean = false,
    dimmed: Boolean = false,
    showMark: Boolean = false,
    glow: Float = 0f,
    tilt: Float = 0f,
    contentLabel: String? = null
) {
    Box(
        modifier = modifier.size(width = size, height = size * 1.4f),
        contentAlignment = Alignment.BottomCenter
    ) {
        if (lit) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = this.size.minDimension * (0.52f + 0.1f * glow)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Sun.copy(alpha = 0.42f), Color.Transparent),
                        radius = radius
                    ),
                    radius = radius,
                    center = center
                )
            }
        }
        if (showMark) {
            Image(
                painter = painterResource(R.drawable.sprite_3),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .size(size * 0.34f)
            )
        }
        Image(
            painter = painterResource(R.drawable.sprite_2),
            contentDescription = contentLabel,
            contentScale = ContentScale.Fit,
            colorFilter = if (dimmed) ColorFilter.tint(Dusk.copy(alpha = 0.55f)) else null,
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    rotationZ = tilt
                    alpha = if (dimmed) 0.65f else 1f
                }
        )
        if (lit) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(width = size * 0.7f, height = 3.dp)
                    .offset(y = (-2).dp)
                    .graphicsLayer { alpha = 0.6f + 0.4f * glow }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRect(brush = Brush.horizontalGradient(listOf(Color.Transparent, Sand, Color.Transparent)))
                }
            }
        }
    }
}
