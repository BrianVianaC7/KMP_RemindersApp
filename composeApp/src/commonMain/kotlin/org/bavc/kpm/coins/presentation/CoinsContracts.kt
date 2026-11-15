package org.bavc.kpm.coins.presentation

import androidx.compose.runtime.Stable
import org.bavc.kpm.core.domain.model.Coin
import org.jetbrains.compose.resources.StringResource

@Stable
data class CoinsUiState(
    val error: StringResource? = null,
    val coins: List<CoinUiState> = emptyList(),
    val chartState: ChartUiState? = null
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
    data object DismissChart : CoinsEvent
    data class CoinLongPressed(val coinId: String) : CoinsEvent
    data class CoinClicked(val coinId: String) : CoinsEvent
}


@Stable
data class ChartUiState(
    val sparkLine: List<Double> = emptyList(),
    val isLoading: Boolean = false,
    val coinName: String = "",
)