package org.bavc.kpm.feature.navigation.presentation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import org.bavc.kpm.feature.navigation.presentation.route.AppRoute

@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = AppRoute.MainGraph,
        enterTransition = {
            fadeIn(tween(240)) + slideInHorizontally(tween(240)) { it / 8 }
        },
        exitTransition = {
            fadeOut(tween(160)) + slideOutHorizontally(tween(240)) { -it / 8 }
        },
        popEnterTransition = {
            fadeIn(tween(240)) + slideInHorizontally(tween(240)) { -it / 8 }
        },
        popExitTransition = {
            fadeOut(tween(160)) + slideOutHorizontally(tween(240)) { it / 8 }
        },
    ) {
        mainGraph(navController)
    }
}
