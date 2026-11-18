package org.bavc.kpm.navigation.presentation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.toRoute
import org.bavc.kpm.summarydetail.presentation.SummaryDetailScreen
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import org.bavc.kpm.home.presentation.MainScreen
import org.bavc.kpm.navigation.presentation.route.AppRoute

fun NavGraphBuilder.mainGraph(navController: NavHostController) {
    navigation<AppRoute.MainGraph>(startDestination = AppRoute.Main) {
        composable<AppRoute.Main> {
            MainScreen(onOpenSummary = { summaryId ->
                navController.navigate(AppRoute.SummaryDetail(summaryId)) { launchSingleTop = true }
            })
        }
        composable<AppRoute.SummaryDetail> { entry ->
            SummaryDetailScreen(
                summaryId = entry.toRoute<AppRoute.SummaryDetail>().summaryId,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
