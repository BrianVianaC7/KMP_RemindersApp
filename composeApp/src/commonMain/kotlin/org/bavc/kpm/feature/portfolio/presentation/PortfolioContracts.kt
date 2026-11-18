package org.bavc.kpm.feature.portfolio.presentation

import org.jetbrains.compose.resources.StringResource

data class PortfolioUiState(
    val portfolioValue: String = "",
    val cashBalance: String = "",
    val showBuyButton: Boolean = false,
    val isLoading: Boolean = false,
    val coins: List<UiPortfolioCoinItem> = emptyList(),
)

data class UiPortfolioCoinItem(
    val id: String,
    val name: String,
    val iconUrl: String,
    val amountInUnitText: String,
    val amountInFiatText: String,
    val performancePercentText: String,
    val isPositive: Boolean,
)

sealed interface PortfolioEvent {
    data class OnCoinClick(val coinId: String) : PortfolioEvent
    data object OnDiscoverCoinsClick : PortfolioEvent
}

sealed interface PortfolioEffect {
    data class NavigateToCoinDetail(val coinId: String) : PortfolioEffect
    data object NavigateToDiscoverCoins : PortfolioEffect
    data class ShowError(val message: StringResource) : PortfolioEffect
}