package com.pOiUyTr.aSwDeFr.presentation.app

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pOiUyTr.aSwDeFr.core.di.ServiceLocator
import com.pOiUyTr.aSwDeFr.core.navigation.Screen
import com.pOiUyTr.aSwDeFr.core.theme.Dusk
import com.pOiUyTr.aSwDeFr.presentation.game.GameScreen
import com.pOiUyTr.aSwDeFr.presentation.gameover.GameOverScreen
import com.pOiUyTr.aSwDeFr.presentation.map.RouteMapScreen
import com.pOiUyTr.aSwDeFr.presentation.menu.MenuScreen
import com.pOiUyTr.aSwDeFr.presentation.splash.SplashScreen
import com.pOiUyTr.aSwDeFr.presentation.tutorial.TutorialScreen

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = ServiceLocator.factory())
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val context = LocalContext.current

    BackHandler(enabled = true) {
        if (!appViewModel.back()) {
            (context as? Activity)?.finish()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Dusk)
    ) {
        AnimatedContent(
            targetState = screen,
            transitionSpec = {
                if (targetState is Screen.Game) {
                    (slideInVertically(animationSpec = tween(280)) { it / 6 } + fadeIn(tween(280)))
                        .togetherWith(fadeOut(tween(260)))
                } else {
                    fadeIn(tween(400)).togetherWith(fadeOut(tween(300)))
                }
            },
            label = "screenHost"
        ) { target ->
            when (target) {
                Screen.Splash -> SplashScreen(onFinished = { appViewModel.openMenu() })

                Screen.Menu -> MenuScreen(
                    onPlay = { routeId -> appViewModel.navigate(Screen.Game(routeId)) },
                    onOpenMap = { appViewModel.navigate(Screen.RouteMap) },
                    onOpenTutorial = { appViewModel.navigate(Screen.Tutorial) }
                )

                Screen.RouteMap -> RouteMapScreen(onBack = { appViewModel.back() })

                Screen.Tutorial -> TutorialScreen(onBack = { appViewModel.back() })

                is Screen.Game -> GameScreen(
                    routeId = target.routeId,
                    onExit = { appViewModel.back() },
                    onGameOver = { result -> appViewModel.replace(result) }
                )

                is Screen.GameOver -> GameOverScreen(
                    result = target,
                    onPlayAgain = { appViewModel.replace(Screen.Game(target.routeId)) },
                    onMenu = { appViewModel.openMenu() }
                )
            }
        }
    }
}
