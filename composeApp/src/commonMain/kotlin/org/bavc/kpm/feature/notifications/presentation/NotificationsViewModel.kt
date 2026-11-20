package org.bavc.kpm.feature.notifications.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.bavc.kpm.feature.notifications.domain.model.NotificationPermission
import org.bavc.kpm.feature.notifications.domain.usecase.NotificationsUseCases

class NotificationsViewModel(private val useCases: NotificationsUseCases) : ViewModel() {
    private val _state = MutableStateFlow(NotificationsUiState())
    val state: StateFlow<NotificationsUiState> = _state.asStateFlow()
    private val _effect = Channel<NotificationsEffect>(Channel.BUFFERED)
    val effect: Flow<NotificationsEffect> = _effect.receiveAsFlow()

    init {
        useCases.observeOpens().onEach { summaryId ->
            if (summaryId != null) _effect.send(NotificationsEffect.OpenSummary(summaryId))
        }.launchIn(viewModelScope)
    }

    fun onEvent(event: NotificationsEvent) {
        viewModelScope.launch {
            when (event) {
                NotificationsEvent.OnAppResumed -> checkPermission()
                is NotificationsEvent.OnNavigationHandled -> useCases.acknowledgeOpen(event.summaryId)
            }
        }
    }

    private suspend fun checkPermission() {
        if (state.value.isChecking) return
        reduce { it.copy(isChecking = true) }
        try {
            val permission = useCases.getPermission()
            reduce { it.copy(permission = permission) }
            if (permission == NotificationPermission.GRANTED) {
                useCases.schedule()
                useCases.runCycle()
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (_: Exception) {
            // The persisted pending summary is retried by the background task or next foreground check.
        } finally {
            reduce { it.copy(isChecking = false) }
        }
    }

    private inline fun reduce(update: (NotificationsUiState) -> NotificationsUiState) {
        _state.update(update)
    }
}
