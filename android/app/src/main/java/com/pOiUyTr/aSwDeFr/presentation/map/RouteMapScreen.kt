package com.pOiUyTr.aSwDeFr.presentation.map

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pOiUyTr.aSwDeFr.R
import com.pOiUyTr.aSwDeFr.core.di.ServiceLocator
import com.pOiUyTr.aSwDeFr.core.theme.Ember
import com.pOiUyTr.aSwDeFr.core.theme.Sand
import com.pOiUyTr.aSwDeFr.core.theme.SandDim
import com.pOiUyTr.aSwDeFr.core.theme.Sky
import com.pOiUyTr.aSwDeFr.core.ui.RouteCard
import com.pOiUyTr.aSwDeFr.core.ui.ScreenBackground
import com.pOiUyTr.aSwDeFr.core.ui.SecondaryButton
import com.pOiUyTr.aSwDeFr.core.ui.routeNameRes

private val MapStops = arrayOf(
    0f to Color(0xD92C374B),
    0.5f to Color(0x994A9BD5),
    1f to Color(0xE62C374B)
)

@Composable
fun RouteMapScreen(onBack: () -> Unit) {
    val mapViewModel: RouteMapViewModel = viewModel(factory = ServiceLocator.factory())
    val state by mapViewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        mapViewModel.refresh()
    }

    RouteMapContent(
        state = state,
        onRouteTapped = { mapViewModel.onRouteTapped(it) },
        onBack = onBack
    )
}

@Composable
private fun RouteMapContent(
    state: RouteMapUiState,
    onRouteTapped: (Int) -> Unit,
    onBack: () -> Unit
) {
    ScreenBackground(stops = MapStops) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.map_title),
                color = Sand,
                fontSize = 24.sp,
                lineHeight = 30.sp,
                letterSpacing = 1.5.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.map_subtitle),
                color = SandDim,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                state.routes.forEach { route ->
                    RouteCard(
                        title = stringResource(routeNameRes(route.id)),
                        stepsLine = stringResource(R.string.route_steps_line, route.steps),
                        marksLine = stringResource(R.string.route_marks_line, route.marks),
                        nestLine = stringResource(R.string.route_nest),
                        bestLabel = stringResource(R.string.stat_best),
                        bestValue = route.best,
                        emptyLabel = stringResource(R.string.no_light_yet),
                        selectedLabel = stringResource(R.string.state_selected_route),
                        selectedMark = stringResource(R.string.selected_mark),
                        lockedLabel = stringResource(R.string.locked),
                        lockedHint = stringResource(R.string.locked_unlock_hint, route.id - 1),
                        nodes = route.steps,
                        nodesDone = route.bestMarks,
                        selected = route.selected,
                        locked = !route.unlocked,
                        onSelect = { onRouteTapped(route.id) }
                    )
                }
            }

            if (state.lockedHintFor > 0) {
                Text(
                    text = stringResource(R.string.locked_tap_hint),
                    color = Ember,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            SecondaryButton(
                text = stringResource(R.string.menu),
                accent = Sky,
                iconRes = R.drawable.icon_home,
                tintIcon = false,
                textColor = Sand,
                modifier = Modifier.fillMaxWidth(),
                onClick = onBack
            )
        }
    }
}
