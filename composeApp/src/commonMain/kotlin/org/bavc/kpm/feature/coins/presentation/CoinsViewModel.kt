package org.bavc.kpm.feature.coins.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.bavc.kpm.feature.coins.domain.model.CoinModel
import org.bavc.kpm.feature.coins.domain.usecase.GetCoinsListUseCase
import org.bavc.kpm.feature.coins.domain.usecase.ObserveCoinPricesUseCase
import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.core.util.formatFiat
import org.bavc.kpm.core.util.formatPercentage
import org.bavc.kpm.core.util.toUiText

class CoinsViewModel(
    private val getCoinsListUseCase: GetCoinsListUseCase,
    private val observeCoinPricesUseCase: ObserveCoinPricesUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(CoinsUiState())
    val state: StateFlow<CoinsUiState> = _state.asStateFlow()

    private val _effect = Channel<CoinsEffect>(Channel.BUFFERED)
    val effect: Flow<CoinsEffect> = _effect.receiveAsFlow()

    init {
        observePrices()
        viewModelScope.launch { getAllCoins() }
    }

    fun onEvent(event: CoinsEvent) {
        viewModelScope.launch {
            when (event) {
                is CoinsEvent.CoinClicked -> _effect.send(CoinsEffect.NavigateToCoinDetail(event.coinId))
                CoinsEvent.OnRefreshClick -> {
                    if (!state.value.isRefreshing) getAllCoins()
                }
            }
        }
    }

    private suspend fun getAllCoins() {
        reduce { it.copy(isRefreshing = true, error = null) }
        when (val result = getCoinsListUseCase()) {
            is Result.Success -> reduce {
                it.copy(isLoading = false, isRefreshing = false, coins = result.data.map { coin -> coin.toUi() })
            }
            is Result.Error -> {
                reduce { it.copy(isLoading = false, isRefreshing = false, error = result.error.toUiText()) }
                if (state.value.coins.isNotEmpty()) {
                    _effect.send(CoinsEffect.ShowMessage(result.error.toUiText()))
                }
            }
        }
    }

    private fun observePrices() {
        observeCoinPricesUseCase()
            .onEach { prices ->
                reduce { it.copy(coins = it.coins.map { coin -> prices[coin.id]?.toUi() ?: coin }) }
            }
            .launchIn(viewModelScope)
    }

    private fun CoinModel.toUi(): CoinUiState = CoinUiState(
        id = coin.id,
        name = coin.name,
        iconUrl = coin.iconUrl,
        symbol = coin.symbol,
        formattedPrice = formatFiat(price),
        formattedChange = formatPercentage(change),
        isPositive = change >= 0,
    )

    private inline fun reduce(update: (CoinsUiState) -> CoinsUiState) {
        _state.update(update)
    }
}
