package com.pOiUyTr.aSwDeFr.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pOiUyTr.aSwDeFr.R
import com.pOiUyTr.aSwDeFr.core.theme.Clay
import com.pOiUyTr.aSwDeFr.core.theme.Dusk
import com.pOiUyTr.aSwDeFr.core.theme.Meadow
import com.pOiUyTr.aSwDeFr.core.theme.Sand
import com.pOiUyTr.aSwDeFr.core.theme.SlateText
import com.pOiUyTr.aSwDeFr.core.theme.Sun

@Composable
fun RouteCard(
    title: String,
    stepsLine: String,
    marksLine: String,
    nestLine: String,
    bestLabel: String,
    bestValue: Int,
    emptyLabel: String,
    selectedLabel: String,
    selectedMark: String,
    lockedLabel: String,
    lockedHint: String,
    nodes: Int,
    nodesDone: Int,
    selected: Boolean,
    locked: Boolean,
    modifier: Modifier = Modifier,
    onSelect: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Sand.copy(alpha = 0.94f),
        border = BorderStroke(2.dp, if (selected) Meadow else Clay),
        shadowElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(134.dp)
            .semantics {
                contentDescription = title
                stateDescription = when {
                    locked -> lockedLabel
                    selected -> selectedLabel
                    else -> title
                }
            }
            .clickable(onClick = onSelect)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .graphicsLayer { alpha = if (locked) 0.5f else 1f },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.sprite_2),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(44.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        color = Dusk,
                        fontSize = 17.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (selected) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = selectedMark,
                            color = Meadow,
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Text(
                    text = stepsLine,
                    color = SlateText,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    letterSpacing = 0.8.sp
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.sprite_3),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = marksLine,
                        color = SlateText,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                    Image(
                        painter = painterResource(R.drawable.sprite_4),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = nestLine,
                        color = SlateText,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(14.dp)
                ) {
                    if (nodes > 1) {
                        val step = size.width / (nodes - 1)
                        val y = size.height / 2f
                        drawLine(
                            color = Clay,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 2.dp.toPx()
                        )
                        repeat(nodes) { index ->
                            val last = index == nodes - 1
                            val done = index < nodesDone
                            drawCircle(
                                color = if (last) Meadow else if (done) Sun else Clay,
                                radius = if (last) 7.dp.toPx() else 5.dp.toPx(),
                                center = Offset(step * index, y)
                            )
                        }
                    }
                }
                if (locked) {
                    Text(
                        text = lockedHint,
                        color = Dusk.copy(alpha = 0.75f),
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Medium
                    )
                } else if (bestValue <= 0) {
                    Text(
                        text = emptyLabel,
                        color = SlateText,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
            if (locked) {
                Spacer(modifier = Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .background(Dusk.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = lockedLabel,
                        color = Sand,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else if (bestValue > 0) {
                Spacer(modifier = Modifier.width(10.dp))
                StatCard(
                    label = bestLabel,
                    value = bestValue.toString(),
                    accent = Sun,
                    modifier = Modifier.width(84.dp)
                )
            }
        }
    }
}
