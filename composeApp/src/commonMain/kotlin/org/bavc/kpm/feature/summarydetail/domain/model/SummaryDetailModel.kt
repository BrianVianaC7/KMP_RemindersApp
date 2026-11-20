package org.bavc.kpm.feature.summarydetail.domain.model

data class SummaryDetailModel(
    val summaryId: String,
    val createdAtEpochSeconds: Long,
    val headline: String,
    val commentary: String,
    val coins: List<SummaryCoinModel>,
    val analysisPeriodHours: Int = 4,
)

data class SummaryCoinModel(
    val coinId: String,
    val name: String,
    val symbol: String,
    val periodChange: Double,
    val change24h: Double,
    val commentary: String,
    val scenario: String,
)
