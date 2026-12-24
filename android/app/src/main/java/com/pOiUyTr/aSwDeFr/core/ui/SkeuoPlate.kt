package com.pOiUyTr.aSwDeFr.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pOiUyTr.aSwDeFr.core.theme.Clay
import com.pOiUyTr.aSwDeFr.core.theme.Sand

@Composable
fun SkeuoPlate(
    modifier: Modifier = Modifier,
    border: Color = Clay,
    radius: Dp = 18.dp,
    fill: Color = Sand,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(radius),
        color = fill,
        border = BorderStroke(2.dp, border),
        shadowElevation = 10.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val inset = 8.dp.toPx()
                    drawRoundRect(
                        color = Clay.copy(alpha = 0.7f),
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2, size.height - inset * 2),
                        cornerRadius = CornerRadius(radius.toPx() * 0.6f),
                        style = Stroke(width = 1.dp.toPx())
                    )
                }
                .padding(padding),
            content = content
        )
    }
}
