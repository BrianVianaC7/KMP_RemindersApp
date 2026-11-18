package org.bavc.kpm.coins.presentation

import androidx.compose.runtime.Stable
import org.jetbrains.compose.resources.StringResource

@Stable
data class CoinsUiState(
    val error: StringResource? = null,
    val isLoading: Boolean = true,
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
    data class CoinClicked(val coinId: String) : CoinsEvent
}
