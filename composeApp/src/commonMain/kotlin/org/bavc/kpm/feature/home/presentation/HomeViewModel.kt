package org.bavc.kpm.feature.home.presentation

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
import org.bavc.kpm.feature.home.domain.model.HomeMenuAction
import org.bavc.kpm.feature.home.domain.usecase.GetHomeMenuUseCase
import org.bavc.kpm.feature.home.presentation.mapper.toUi

class HomeViewModel(
    private val getHomeMenuUseCase: GetHomeMenuUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private val _effect = Channel<HomeEffect>(Channel.BUFFERED)
    val effect: Flow<HomeEffect> = _effect.receiveAsFlow()

    init {
        reduce { it.copy(menuItems = getHomeMenuUseCase().map { item -> item.toUi() }) }
    }

    fun onEvent(event: HomeEvent) {
        viewModelScope.launch {
            when (event) {
                is HomeEvent.OnMenuItemClick -> {
                    _effect.send(HomeEffect.NavigateTo(event.action))
                }
                HomeEvent.OnBackClick -> {
                    _effect.send(HomeEffect.NavigateTo(HomeMenuAction.MY_COINS))
                }
            }
        }
    }

    private inline fun reduce(update: (HomeUiState) -> HomeUiState) {
        _state.update(update)
    }
}
