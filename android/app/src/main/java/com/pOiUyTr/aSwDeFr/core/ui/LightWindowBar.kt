package com.pOiUyTr.aSwDeFr.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.pOiUyTr.aSwDeFr.core.theme.DuskSoft
import com.pOiUyTr.aSwDeFr.core.theme.Ember
import com.pOiUyTr.aSwDeFr.core.theme.Sun

@Composable
fun LightWindowBar(
    pipsLeft: Int,
    total: Int,
    stateLabel: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .semantics {
                stateDescription = stateLabel
                liveRegion = LiveRegionMode.Polite
            },
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        repeat(total) { index ->
            val on = index < pipsLeft
            val tone = lerp(Ember, Sun, if (total <= 1) 1f else index.toFloat() / (total - 1))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(
                        color = if (on) tone else DuskSoft,
                        shape = RoundedCornerShape(4.dp)
                    )
            )
        }
    }
}
