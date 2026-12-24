package com.pOiUyTr.aSwDeFr.core.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.pOiUyTr.aSwDeFr.core.theme.Sand

@Composable
fun HintLine(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        color = Sand.copy(alpha = 0.85f),
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 1.sp,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth()
    )
}
