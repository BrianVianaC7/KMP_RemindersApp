package org.bavc.kpm.feature.notifications.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import org.koin.compose.viewmodel.koinViewModel

@Composable
expect fun rememberNotificationPermissionRequest(onResult: () -> Unit): () -> Unit

@Composable
fun NotificationsHost(
    onOpenSummary: (String) -> Unit,
    viewModel: NotificationsViewModel = koinViewModel(),
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onEvent(NotificationsEvent.OnAppResumed)
    }
    LaunchedEffect(viewModel, lifecycle, onOpenSummary) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.effect.collect { effect ->
                when (effect) {
                    is NotificationsEffect.OpenSummary -> {
                        onOpenSummary(effect.summaryId)
                        viewModel.onEvent(NotificationsEvent.OnNavigationHandled(effect.summaryId))
                    }
                }
            }
        }
    }
}
