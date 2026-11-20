package org.bavc.kpm.feature.navigation.presentation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import org.bavc.kpm.feature.notifications.domain.model.ReminderPreview
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import org.bavc.kpm.feature.notifications.presentation.NotificationsHost
import org.bavc.kpm.feature.navigation.presentation.route.AppRoute.SummaryDetail
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import org.bavc.kpm.feature.navigation.presentation.route.AppRoute

@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController(),
) {
    val entry by navController.currentBackStackEntryAsState()
    NavHost(
        navController = navController,
        startDestination = AppRoute.Splash,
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
        splashGraph(navController)
        mainGraph(navController)
    }
    if (entry != null && entry?.destination?.hasRoute<AppRoute.Splash>() == false) {
        NotificationsHost(onOpenSummary = { summaryId ->
            if (summaryId == ReminderPreview.SUMMARY_ID) {
                navController.navigate(AppRoute.ReminderPreview) { launchSingleTop = true }
            } else {
                navController.navigate(SummaryDetail(summaryId)) { launchSingleTop = true }
            }
        })
    }
}
