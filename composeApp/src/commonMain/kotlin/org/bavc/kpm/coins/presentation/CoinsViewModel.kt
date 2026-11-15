package org.bavc.kpm.coins.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.bavc.kpm.coins.domain.model.PriceModel
import org.bavc.kpm.coins.domain.usecase.GetCoinPriceHistoryUseCase
import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.coins.domain.usecase.GetCoinsListUseCase
import org.bavc.kpm.core.util.formatFiat
import org.bavc.kpm.core.util.formatPercentage
import org.bavc.kpm.core.util.toUiText

class CoinsViewModel(
    private val getCoinsListUseCase: GetCoinsListUseCase,
    private val getCoinPriceHistoryUseCase: GetCoinPriceHistoryUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow(CoinsUiState())
    val state = _state
        .onStart {
            getAllCoins()
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CoinsUiState()
        )


    fun onEvent(event: CoinsEvent) {
        when (event) {
            is CoinsEvent.CoinClicked -> onCoinClicked()
            is CoinsEvent.CoinLongPressed -> onCoinLongPressed(event.coinId)
            CoinsEvent.DismissChart -> onDismissChart()
        }
    }

    private suspend fun getAllCoins() {
        when (val coinsResponse = getCoinsListUseCase()) {
            is Result.Success -> {
                reduce {
                    CoinsUiState(
                        coins = coinsResponse.data.map { coinItem ->
                            CoinUiState(
                                id = coinItem.coin.id,
                                name = coinItem.coin.name,
                                iconUrl = coinItem.coin.iconUrl,
                                symbol = coinItem.coin.symbol,
                                formattedPrice = formatFiat(coinItem.price),
                                formattedChange = formatPercentage(coinItem.change),
                                isPositive = coinItem.change >= 0,
                            )
                        }
                    )
                }
            }

            is Result.Error -> {
                reduce {
                    it.copy(
                        coins = emptyList(),
                        error = coinsResponse.error.toUiText()
                    )
                }
            }
        }
    }

    private fun onCoinClicked() {

    }

    private fun onCoinLongPressed(coinId: String) {
        reduce { it.copy(chartState = ChartUiState(isLoading = true)) }

        viewModelScope.launch {
            when (val priceHistory = getCoinPriceHistoryUseCase(coinId)) {
                is Result.Success -> onSuccessChart(coinId, priceHistory.data)
                is Result.Error -> onDismissChart()
            }
        }
    }


    private fun onSuccessChart(coinId: String, history: List<PriceModel>) {
        val sparkLine = history
            .sortedBy { it.timestamp }
            .map { it.price }

        reduce { state ->
            state.copy(
                chartState = ChartUiState(
                    sparkLine = sparkLine,
                    coinName = state.coins.find { it.id == coinId }?.name.orEmpty(),
                )
            )
        }
    }

    private fun onDismissChart() {
        _state.update {
            it.copy(chartState = null)
        }
    }


    private inline fun reduce(update: (CoinsUiState) -> CoinsUiState) {
        _state.update(update)
    }
}