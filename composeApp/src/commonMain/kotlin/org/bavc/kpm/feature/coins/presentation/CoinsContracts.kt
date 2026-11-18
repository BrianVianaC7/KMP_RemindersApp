package org.bavc.kpm.feature.coins.presentation

import androidx.compose.runtime.Stable
import org.jetbrains.compose.resources.StringResource

@Stable
data class CoinsUiState(
    val error: StringResource? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val coins: List<CoinUiState> = emptyList(),
)


data class CoinUiState(
    val id: String,
    val name: String,
    val symbol: String,
    val iconUrl: String,
    val formattedPrice: String,
    val formattedChange: String,
    val isPositive: Boolean,
)


sealed interface CoinsEvent {
    data object OnRefreshClick : CoinsEvent
    data class CoinClicked(val coinId: String) : CoinsEvent
}

sealed interface CoinsEffect {
    data class ShowMessage(val message: StringResource) : CoinsEffect
    data class NavigateToCoinDetail(val coinId: String) : CoinsEffect
}
