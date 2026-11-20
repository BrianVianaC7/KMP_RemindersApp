package org.bavc.kpm.feature.splash.presentation

import org.bavc.kpm.feature.notifications.domain.model.NotificationPermission

data class SplashUiState(
    val isLoading: Boolean = true,
    val permission: NotificationPermission = NotificationPermission.NOT_REQUESTED,
    val isRequestingPermission: Boolean = false,
    val hasCheckedPermission: Boolean = false,
    val hasRequestedPermission: Boolean = false,
    val hasNavigated: Boolean = false,
    val hasError: Boolean = false,
    val showPermissionDialog: Boolean = false,
)

sealed interface SplashEvent {
    data object OnAppResumed : SplashEvent
    data object OnPermissionResult : SplashEvent
    data object OnEnablePermissionClick : SplashEvent
    data object OnRetryClick : SplashEvent
    data object OnDismissPermissionDialog : SplashEvent
}

sealed interface SplashEffect {
    data object RequestPermission : SplashEffect
    data object OpenSettings : SplashEffect
    data object NavigateToHome : SplashEffect
}
