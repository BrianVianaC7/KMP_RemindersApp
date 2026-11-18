package org.bavc.kpm.coins.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.coins.domain.usecase.GetCoinsListUseCase
import org.bavc.kpm.core.util.formatFiat
import org.bavc.kpm.core.util.formatPercentage
import org.bavc.kpm.core.util.toUiText

class CoinsViewModel(
    private val getCoinsListUseCase: GetCoinsListUseCase,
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
        }
    }

    private suspend fun getAllCoins() {
        when (val coinsResponse = getCoinsListUseCase()) {
            is Result.Success -> {
                reduce {
                    CoinsUiState(
                        isLoading = false,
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
                        isLoading = false,
                        error = coinsResponse.error.toUiText()
                    )
                }
            }
        }
    }

    private fun onCoinClicked() {

    }

    private inline fun reduce(update: (CoinsUiState) -> CoinsUiState) {
        _state.update(update)
    }
}