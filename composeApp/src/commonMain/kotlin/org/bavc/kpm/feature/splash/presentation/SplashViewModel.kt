package org.bavc.kpm.feature.splash.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.bavc.kpm.feature.notifications.domain.model.NotificationPermission
import org.bavc.kpm.feature.notifications.domain.usecase.GetNotificationPermissionUseCase
import org.bavc.kpm.feature.notifications.domain.usecase.MarkNotificationPermissionPromptedUseCase

class SplashViewModel(
    private val getPermissionUseCase: GetNotificationPermissionUseCase,
    private val markPermissionPromptedUseCase: MarkNotificationPermissionPromptedUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(SplashUiState())
    val state: StateFlow<SplashUiState> = _state.asStateFlow()
    private val _effect = Channel<SplashEffect>(Channel.BUFFERED)
    val effect: Flow<SplashEffect> = _effect.receiveAsFlow()

    fun onEvent(event: SplashEvent) {
        viewModelScope.launch {
            when (event) {
                SplashEvent.OnAppResumed, SplashEvent.OnRetryClick -> checkPermission()
                SplashEvent.OnPermissionResult -> {
                    _state.update { it.copy(isRequestingPermission = false) }
                    checkPermission(showDeniedDialog = true)
                }
                SplashEvent.OnEnablePermissionClick -> {
                    if (state.value.isLoading || state.value.isRequestingPermission || state.value.hasNavigated) return@launch
                    _state.update { it.copy(showPermissionDialog = false) }
                    if (state.value.permission == NotificationPermission.NOT_REQUESTED) requestPermission()
                    else _effect.send(SplashEffect.OpenSettings)
                }
                SplashEvent.OnDismissPermissionDialog -> _state.update { it.copy(showPermissionDialog = false) }
            }
        }
    }

    private suspend fun checkPermission(showDeniedDialog: Boolean = false) {
        if (state.value.hasNavigated || state.value.isRequestingPermission) return
        // isLoading is initially true to render the brand before the first lifecycle event.
        if (state.value.isLoading && state.value.hasCheckedPermission) return
        val isFirstCheck = !state.value.hasCheckedPermission
        _state.update { it.copy(isLoading = true, hasCheckedPermission = true, hasError = false) }
        try {
            if (isFirstCheck) delay(650)
            val permission = getPermissionUseCase()
            _state.update { it.copy(permission = permission) }
            when (permission) {
                NotificationPermission.GRANTED -> {
                    _state.update { it.copy(hasNavigated = true, showPermissionDialog = false) }
                    _effect.send(SplashEffect.NavigateToHome)
                }
                NotificationPermission.NOT_REQUESTED -> {
                    if (!state.value.hasRequestedPermission) requestPermission()
                }
                NotificationPermission.DENIED -> _state.update {
                    it.copy(showPermissionDialog = isFirstCheck || showDeniedDialog)
                }
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            _state.update { it.copy(hasError = true) }
        } finally {
            _state.update { it.copy(isLoading = false) }
        }
    }

    private suspend fun requestPermission() {
        markPermissionPromptedUseCase()
        _state.update { it.copy(isRequestingPermission = true, hasRequestedPermission = true) }
        _effect.send(SplashEffect.RequestPermission)
    }
}
