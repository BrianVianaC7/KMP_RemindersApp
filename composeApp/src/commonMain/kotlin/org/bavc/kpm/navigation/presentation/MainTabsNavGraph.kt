package org.bavc.kpm.navigation.presentation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import org.bavc.kpm.coins.presentation.CoinsScreen
import org.bavc.kpm.home.domain.model.HomeMenuAction
import org.bavc.kpm.home.presentation.HomeScreen
import org.bavc.kpm.navigation.presentation.route.MainTabRoute
import org.bavc.kpm.summaries.presentation.SummariesScreen

@Composable
fun MainTabsNavGraph(
    navController: NavHostController,
    onOpenSummary: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = MainTabRoute.MyCoins,
        modifier = modifier,
        enterTransition = { fadeIn(tween(180)) },
        exitTransition = { fadeOut(tween(120)) },
        popEnterTransition = { fadeIn(tween(180)) },
        popExitTransition = { fadeOut(tween(120)) },
    ) {
        mainTabsGraph(onOpenSummary)
    }
}

fun NavGraphBuilder.mainTabsGraph(onOpenSummary: (String) -> Unit) {
    composable<MainTabRoute.MyCoins> { HomeScreen() }
    composable<MainTabRoute.Explore> { CoinsScreen() }
    composable<MainTabRoute.Summaries> { SummariesScreen(onOpenSummary = onOpenSummary) }
}

fun NavDestination?.homeMenuAction(): HomeMenuAction = when {
    this?.hierarchy?.any { it.hasRoute<MainTabRoute.Explore>() } == true -> HomeMenuAction.EXPLORE
    this?.hierarchy?.any { it.hasRoute<MainTabRoute.Summaries>() } == true -> HomeMenuAction.SUMMARIES
    else -> HomeMenuAction.MY_COINS
}

fun NavHostController.navigateToMainTab(action: HomeMenuAction) {
    if (currentDestination.homeMenuAction() == action) return

    val route = when (action) {
        HomeMenuAction.MY_COINS -> MainTabRoute.MyCoins
        HomeMenuAction.EXPLORE -> MainTabRoute.Explore
        HomeMenuAction.SUMMARIES -> MainTabRoute.Summaries
    }

    navigate(route) {
        popUpTo(graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
