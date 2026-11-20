package org.bavc.kpm.feature.home.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import org.bavc.kpm.feature.home.domain.model.HomeMenuAction
import org.bavc.kpm.feature.home.presentation.component.MainBottomBar
import org.bavc.kpm.feature.navigation.presentation.MainTabsNavGraph
import org.bavc.kpm.feature.navigation.presentation.homeMenuAction
import org.bavc.kpm.feature.navigation.presentation.navigateToMainTab
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun MainScreen(
    onOpenSummary: (String) -> Unit,
    onOpenCoin: (String) -> Unit,
    onOpenReminderSettings: () -> Unit,
    homeViewModel: HomeViewModel = koinViewModel(),
) {
    val state by homeViewModel.state.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val selectedAction = backStackEntry?.destination.homeMenuAction()
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    LaunchedEffect(homeViewModel, lifecycle, navController) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            homeViewModel.effect.collect { effect ->
                when (effect) {
                    is HomeEffect.NavigateTo -> navController.navigateToMainTab(effect.action)
                }
            }
        }
    }

    MainContent(
        state = state,
        selectedAction = selectedAction,
        onEvent = homeViewModel::onEvent,
    ) { modifier ->
        MainTabsNavGraph(navController = navController, modifier = modifier, onOpenSummary = onOpenSummary, onOpenCoin = onOpenCoin, onOpenReminderSettings = onOpenReminderSettings)
    }

    BackHandler(enabled = selectedAction != HomeMenuAction.MY_COINS) {
        homeViewModel.onEvent(HomeEvent.OnBackClick)
    }
}

@Composable
fun MainContent(
    state: HomeUiState,
    selectedAction: HomeMenuAction,
    onEvent: (HomeEvent) -> Unit,
    content: @Composable (Modifier) -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing.only(
            WindowInsetsSides.Top + WindowInsetsSides.Horizontal
        ),
        bottomBar = {
            MainBottomBar(
                menuItems = state.menuItems,
                selectedAction = selectedAction,
                onEvent = onEvent,
            )
        },
    ) { paddingValues ->
        Box(
            modifier = Modifier.fillMaxSize()
                .padding(paddingValues)
                .consumeWindowInsets(paddingValues)
        ) {
            content(Modifier.fillMaxSize())
        }
    }
}
