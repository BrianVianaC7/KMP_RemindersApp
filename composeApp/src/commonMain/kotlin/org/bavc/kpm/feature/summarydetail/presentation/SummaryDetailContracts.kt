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
    val analysisPeriodHours: Int,
    val isSample: Boolean,
)

data class SummaryCoinUi(
    val coinId: String,
    val name: String,
    val symbol: String,
    val periodChange: String,
    val analysisPeriodHours: Int,
    val change24h: String,
    val isPeriodPositive: Boolean,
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
