package org.bavc.kpm.feature.portfolio.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.core.domain.error.DataError
import org.bavc.kpm.core.util.formatCoinUnit
import org.bavc.kpm.core.util.formatFiat
import org.bavc.kpm.core.util.formatPercentage
import org.bavc.kpm.core.util.toUiText
import org.bavc.kpm.feature.portfolio.domain.model.PortfolioCoinModel
import org.bavc.kpm.feature.portfolio.domain.usecase.BalanceUseCases
import org.bavc.kpm.feature.portfolio.domain.usecase.PortfolioUseCases

class PortfolioViewModel(
    private val portfolioUseCases: PortfolioUseCases,
    private val balanceUseCases: BalanceUseCases,
) : ViewModel() {

    private val _state = MutableStateFlow(PortfolioUiState(isLoading = true))
    val state: StateFlow<PortfolioUiState> = _state.asStateFlow()

    private val _effect = Channel<PortfolioEffect>(Channel.BUFFERED)
    val effect: Flow<PortfolioEffect> = _effect.receiveAsFlow()

    init {
        observePortfolio()
    }

    fun onEvent(event: PortfolioEvent) {
        viewModelScope.launch {
            when (event) {
                is PortfolioEvent.OnCoinClick -> {
                    _effect.send(PortfolioEffect.NavigateToCoinDetail(event.coinId))
                }

                PortfolioEvent.OnDiscoverCoinsClick -> {
                    _effect.send(PortfolioEffect.NavigateToDiscoverCoins)
                }
            }
        }
    }

    private fun observePortfolio() {
        combine(
            portfolioUseCases.getPortfolioCoinsUseCase(),
            balanceUseCases.getCashBalanceUseCase(),
        ) { coinsResult, cashBalance ->
            when (coinsResult) {
                is Result.Success -> onPortfolioSuccess(coinsResult.data, cashBalance)
                is Result.Error -> onPortfolioError(coinsResult.error)
            }
        }
            .onStart {
                balanceUseCases.initializeCashBalanceUseCase()
            }
            .catch {
                onPortfolioError(DataError.Local.UNKNOWN)
            }
            .launchIn(viewModelScope)
    }

    private fun onPortfolioSuccess(
        coins: List<PortfolioCoinModel>,
        cashBalance: Double,
    ) {
        val total = portfolioUseCases.getTotalPortfolioValueUseCase(
            coins = coins,
            cashBalance = cashBalance,
        )

        reduce {
            it.copy(
                coins = coins.map { coin -> coin.toUiPortfolioCoinItem() },
                portfolioValue = formatFiat(total),
                cashBalance = formatFiat(cashBalance),
                showBuyButton = coins.isNotEmpty(),
                isLoading = false,
            )
        }
    }

    private suspend fun onPortfolioError(error: DataError) {
        reduce { it.copy(isLoading = false) }
        _effect.send(PortfolioEffect.ShowError(error.toUiText()))
    }

    private fun PortfolioCoinModel.toUiPortfolioCoinItem() = UiPortfolioCoinItem(
        id = coin.id,
        name = coin.name,
        iconUrl = coin.iconUrl,
        amountInUnitText = formatCoinUnit(ownedAmountInUnit, coin.symbol),
        amountInFiatText = formatFiat(ownedAmountInFiat),
        performancePercentText = formatPercentage(performancePercent),
        isPositive = performancePercent >= 0,
    )

    private inline fun reduce(update: (PortfolioUiState) -> PortfolioUiState) {
        _state.update(update)
    }
}
