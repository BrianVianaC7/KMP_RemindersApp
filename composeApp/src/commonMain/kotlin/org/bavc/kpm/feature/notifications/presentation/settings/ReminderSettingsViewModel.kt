package org.bavc.kpm.feature.notifications.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.bavc.kpm.feature.notifications.domain.model.ReminderSettings
import org.bavc.kpm.feature.notifications.domain.usecase.GetNotificationPermissionUseCase
import org.bavc.kpm.feature.notifications.domain.usecase.GetReminderSettingsOptionsUseCase
import org.bavc.kpm.feature.notifications.domain.usecase.ObserveReminderSettingsUseCase
import org.bavc.kpm.feature.notifications.domain.usecase.UpdateReminderSettingsUseCase

class ReminderSettingsViewModel(
    private val observeSettingsUseCase: ObserveReminderSettingsUseCase,
    private val getOptionsUseCase: GetReminderSettingsOptionsUseCase,
    private val updateSettingsUseCase: UpdateReminderSettingsUseCase,
    private val getPermissionUseCase: GetNotificationPermissionUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(ReminderSettingsUiState())
    val state: StateFlow<ReminderSettingsUiState> = _state.asStateFlow()
    private val _effect = Channel<ReminderSettingsEffect>(Channel.BUFFERED)
    val effect: Flow<ReminderSettingsEffect> = _effect.receiveAsFlow()

    init {
        _state.update { it.copy(frequencies = getOptionsUseCase().frequencies) }
        observeSettingsUseCase()
            .onEach { settings -> _state.update { it.copy(settings = settings, isLoading = false) } }
            .catch { _state.update { it.copy(isLoading = false, hasError = true) } }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: ReminderSettingsEvent) {
        viewModelScope.launch {
            when (event) {
                ReminderSettingsEvent.OnBackClick -> _effect.send(ReminderSettingsEffect.Back)
                ReminderSettingsEvent.OnPreviewClick -> _effect.send(ReminderSettingsEffect.OpenPreview)
                ReminderSettingsEvent.OnOpenSettingsClick -> _effect.send(ReminderSettingsEffect.OpenPermissionSettings)
                ReminderSettingsEvent.OnAppResumed -> checkPermission()
                is ReminderSettingsEvent.OnEnabledChange -> save(state.value.settings.copy(enabled = event.enabled))
                is ReminderSettingsEvent.OnFrequencyClick -> {
                    if (event.frequency in state.value.frequencies) save(state.value.settings.copy(frequency = event.frequency))
                }
            }
        }
    }

    private suspend fun checkPermission() {
        try {
            val permission = getPermissionUseCase()
            _state.update { it.copy(permission = permission) }
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            _state.update { it.copy(permission = null, hasError = true) }
        }
    }

    private suspend fun save(settings: ReminderSettings) {
        if (state.value.isLoading || state.value.isSaving || settings == state.value.settings) return
        _state.update { it.copy(isSaving = true, hasError = false) }
        try {
            updateSettingsUseCase(settings)
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            _state.update { it.copy(hasError = true) }
        } finally {
            _state.update { it.copy(isSaving = false) }
        }
    }
}
