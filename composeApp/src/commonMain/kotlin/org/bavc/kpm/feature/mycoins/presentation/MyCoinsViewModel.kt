package org.bavc.kpm.feature.mycoins.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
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
import org.bavc.kpm.feature.mycoins.domain.usecase.GetMyCoinsUseCase
import org.bavc.kpm.feature.mycoins.presentation.mapper.toUi

class MyCoinsViewModel(
    private val getMyCoinsUseCase: GetMyCoinsUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(MyCoinsUiState())
    val state: StateFlow<MyCoinsUiState> = _state.asStateFlow()

    private val _effect = Channel<MyCoinsEffect>(Channel.BUFFERED)
    val effect: Flow<MyCoinsEffect> = _effect.receiveAsFlow()

    private var observation: Job? = null

    init {
        observeMyCoins()
    }

    fun onEvent(event: MyCoinsEvent) {
        viewModelScope.launch {
            when (event) {
                is MyCoinsEvent.OnCoinClick -> _effect.send(MyCoinsEffect.NavigateToCoinDetail(event.coinId))
                MyCoinsEvent.OnReminderSettingsClick -> _effect.send(MyCoinsEffect.NavigateToReminderSettings)
                MyCoinsEvent.OnRetryClick -> {
                    if (!state.value.isRefreshing) observeMyCoins()
                }
            }
        }
    }

    private fun observeMyCoins() {
        observation?.cancel()
        reduce { it.copy(hasError = false, isRefreshing = true) }
        observation = getMyCoinsUseCase()
            .onEach { result ->
                reduce { it.copy(isLoading = false, hasError = false, isRefreshing = result.isRefreshing, coins = result.coins.map { coin -> coin.toUi() }) }
            }
            .catch { reduce { it.copy(isLoading = false, isRefreshing = false, hasError = true) } }
            .launchIn(viewModelScope)
    }

    private inline fun reduce(update: (MyCoinsUiState) -> MyCoinsUiState) {
        _state.update(update)
    }
}
