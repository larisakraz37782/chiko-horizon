package com.pOiUyTr.aSwDeFr.core.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pOiUyTr.aSwDeFr.R
import com.pOiUyTr.aSwDeFr.core.theme.Sand

@Composable
fun MarkCounter(
    text: String,
    markLabel: String,
    pulse: Float,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(R.drawable.sprite_3),
            contentDescription = markLabel,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(22.dp)
                .graphicsLayer {
                    scaleX = 1f + pulse * 0.3f
                    scaleY = 1f + pulse * 0.3f
                }
        )
        Text(
            text = text,
            color = Sand,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            letterSpacing = 1.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
