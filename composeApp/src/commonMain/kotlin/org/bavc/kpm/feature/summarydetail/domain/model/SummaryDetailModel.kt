package org.bavc.kpm.feature.summarydetail.domain.model

data class SummaryDetailModel(
    val summaryId: String,
    val createdAtEpochSeconds: Long,
    val headline: String,
    val commentary: String,
    val coins: List<SummaryCoinModel>,
)

data class SummaryCoinModel(
    val coinId: String,
    val name: String,
    val symbol: String,
    val change4h: Double,
    val change24h: Double,
    val commentary: String,
    val scenario: String,
)
