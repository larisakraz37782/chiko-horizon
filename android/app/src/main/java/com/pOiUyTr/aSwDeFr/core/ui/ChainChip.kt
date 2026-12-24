package com.pOiUyTr.aSwDeFr.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pOiUyTr.aSwDeFr.core.theme.Meadow
import com.pOiUyTr.aSwDeFr.core.theme.Sand

@Composable
fun ChainChip(
    multiplier: Int,
    text: String,
    modifier: Modifier = Modifier
) {
    if (multiplier <= 1) {
        return
    }
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Meadow.copy(alpha = 0.25f),
        border = BorderStroke(1.5.dp, Meadow),
        modifier = modifier
    ) {
        Text(
            text = text,
            color = Sand,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 1.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}
