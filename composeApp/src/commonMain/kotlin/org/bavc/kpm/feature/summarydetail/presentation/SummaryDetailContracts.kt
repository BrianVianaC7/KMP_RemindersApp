package org.bavc.kpm.feature.summarydetail.presentation

data class SummaryDetailUiState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val detail: SummaryDetailUi? = null,
)

data class SummaryDetailUi(
    val date: String,
    val time: String,
    val headline: String,
    val commentary: String,
    val coins: List<SummaryCoinUi>,
)

data class SummaryCoinUi(
    val coinId: String,
    val name: String,
    val symbol: String,
    val change4h: String,
    val change24h: String,
    val is4hPositive: Boolean,
    val is24hPositive: Boolean,
    val commentary: String,
    val scenario: String,
)

sealed interface SummaryDetailEvent {
    data object OnBackClick : SummaryDetailEvent
}

sealed interface SummaryDetailEffect {
    data object NavigateBack : SummaryDetailEffect
}
