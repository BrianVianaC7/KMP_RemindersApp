package org.bavc.kpm.feature.summaries.presentation

import org.jetbrains.compose.resources.StringResource

data class SummariesUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val summaries: List<SummaryItemUi> = emptyList(),
)

data class SummaryItemUi(
    val id: String,
    val date: String,
    val time: String,
    val headline: String,
    val preview: String,
    val coinCount: Int,
)

sealed interface SummariesEvent {
    data class OnSummaryClick(val summaryId: String) : SummariesEvent
    data object OnRefreshClick : SummariesEvent
}

sealed interface SummariesEffect {
    data class NavigateToSummary(val summaryId: String) : SummariesEffect
    data class ShowMessage(val message: StringResource) : SummariesEffect
}
