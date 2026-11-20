package org.bavc.kpm.feature.coindetail.presentation

import org.jetbrains.compose.resources.StringResource

data class CoinDetailUiState(
    val isLoading: Boolean = true,
    val error: StringResource? = null,
    val coin: CoinDetailUi? = null,
    val isFollowing: Boolean = false,
    val isFollowingReady: Boolean = false,
    val hasFollowingError: Boolean = false,
    val isChangingFollow: Boolean = false,
    val isSummaryLoading: Boolean = true,
    val hasSummaryError: Boolean = false,
    val latestSummary: CoinSummaryUi? = null,
)

data class CoinDetailUi(
    val id: String,
    val name: String,
    val symbol: String,
    val iconUrl: String,
    val price: String,
    val change24h: String,
    val isPositive: Boolean,
)

data class CoinSummaryUi(
    val summaryId: String,
    val dateTime: String,
    val headline: String,
    val commentary: String,
)

sealed interface CoinDetailEvent {
    data object OnBackClick : CoinDetailEvent
    data object OnRetryClick : CoinDetailEvent
    data object OnFollowClick : CoinDetailEvent
    data object OnSummaryClick : CoinDetailEvent
}

sealed interface CoinDetailEffect {
    data object NavigateBack : CoinDetailEffect
    data class NavigateToSummary(val summaryId: String) : CoinDetailEffect
    data class ShowMessage(val message: StringResource) : CoinDetailEffect
}
