package org.bavc.kpm.feature.navigation.presentation

import org.bavc.kpm.feature.notifications.presentation.settings.ReminderSettingsScreen
import org.bavc.kpm.feature.notifications.presentation.reminder.ReminderPreviewScreen
import org.bavc.kpm.feature.coindetail.presentation.CoinDetailScreen
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.toRoute
import org.bavc.kpm.feature.summarydetail.presentation.SummaryDetailScreen
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import org.bavc.kpm.feature.home.presentation.MainScreen
import org.bavc.kpm.feature.navigation.presentation.route.AppRoute

fun NavGraphBuilder.mainGraph(navController: NavHostController) {
    navigation<AppRoute.MainGraph>(startDestination = AppRoute.Main) {
        composable<AppRoute.Main> {
            MainScreen(
                onOpenReminderSettings = { navController.navigate(AppRoute.ReminderSettings) { launchSingleTop = true } },
                onOpenSummary = { summaryId ->
                    navController.navigate(AppRoute.SummaryDetail(summaryId)) { launchSingleTop = true }
                },
                onOpenCoin = { coinId ->
                    navController.navigate(AppRoute.CoinDetail(coinId)) { launchSingleTop = true }
                },
            )
        }
        composable<AppRoute.ReminderSettings> {
            ReminderSettingsScreen(
                onBack = { navController.popBackStack() },
                onOpenPreview = { navController.navigate(AppRoute.ReminderPreview) { launchSingleTop = true } },
            )
        }
        composable<AppRoute.ReminderPreview> {
            ReminderPreviewScreen(onClose = { navController.popBackStack() })
        }
        composable<AppRoute.CoinDetail> { entry ->
            CoinDetailScreen(
                coinId = entry.toRoute<AppRoute.CoinDetail>().coinId,
                onBack = { navController.popBackStack() },
                onOpenSummary = { summaryId ->
                    navController.navigate(AppRoute.SummaryDetail(summaryId)) { launchSingleTop = true }
                },
            )
        }
        composable<AppRoute.SummaryDetail> { entry ->
            SummaryDetailScreen(
                summaryId = entry.toRoute<AppRoute.SummaryDetail>().summaryId,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
