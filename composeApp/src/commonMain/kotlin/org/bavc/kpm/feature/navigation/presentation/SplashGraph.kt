package org.bavc.kpm.feature.navigation.presentation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import org.bavc.kpm.feature.navigation.presentation.route.AppRoute
import org.bavc.kpm.feature.splash.presentation.SplashScreen

fun NavGraphBuilder.splashGraph(navController: NavHostController) {
    composable<AppRoute.Splash> {
        SplashScreen(onOpenHome = {
            navController.navigate(AppRoute.MainGraph) {
                popUpTo<AppRoute.Splash> { inclusive = true }
                launchSingleTop = true
            }
        })
    }
}
