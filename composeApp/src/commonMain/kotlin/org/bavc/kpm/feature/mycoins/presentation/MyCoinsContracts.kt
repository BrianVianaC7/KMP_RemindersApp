package org.bavc.kpm.feature.mycoins.presentation

data class MyCoinsUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val hasError: Boolean = false,
    val coins: List<MyCoinUi> = emptyList(),
)

data class MyCoinUi(
    val id: String,
    val name: String,
    val symbol: String,
    val iconUrl: String,
    val price: String? = null,
    val change24h: String? = null,
    val isPositive: Boolean = true,
)

sealed interface MyCoinsEvent {
    data class OnCoinClick(val coinId: String) : MyCoinsEvent
    data object OnReminderSettingsClick : MyCoinsEvent
    data object OnRetryClick : MyCoinsEvent
}

sealed interface MyCoinsEffect {
    data object NavigateToReminderSettings : MyCoinsEffect
    data class NavigateToCoinDetail(val coinId: String) : MyCoinsEffect
}
