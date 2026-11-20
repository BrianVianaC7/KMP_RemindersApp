package org.bavc.kpm.feature.notifications.presentation.reminder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.bavc.kpm.feature.notifications.domain.usecase.DismissReminderUseCase

class ReminderViewModel(private val dismissReminderUseCase: DismissReminderUseCase) : ViewModel() {
    private val _state = MutableStateFlow(ReminderUiState())
    val state: StateFlow<ReminderUiState> = _state.asStateFlow()
    private val _effect = Channel<ReminderEffect>(Channel.BUFFERED)
    val effect: Flow<ReminderEffect> = _effect.receiveAsFlow()

    fun onEvent(event: ReminderEvent) {
        viewModelScope.launch {
            when (event) {
                is ReminderEvent.OnLoad -> {
                    if (state.value.summaryId != event.summaryId || state.value.isPreview != event.isPreview) {
                        _state.value = ReminderUiState(summaryId = event.summaryId, title = event.title, isPreview = event.isPreview)
                    }
                }
                ReminderEvent.OnStopClick, ReminderEvent.OnOpenSummaryClick -> {
                    if (state.value.isClosing || state.value.summaryId.isBlank()) return@launch
                    _state.update { it.copy(isClosing = true) }
                    if (state.value.isPreview) {
                        _effect.send(ReminderEffect.Close)
                        return@launch
                    }
                    dismissReminderUseCase(state.value.summaryId)
                    when (event) {
                        ReminderEvent.OnOpenSummaryClick -> _effect.send(ReminderEffect.OpenSummary(state.value.summaryId))
                        else -> _effect.send(ReminderEffect.Close)
                    }
                }
            }
        }
    }
}
