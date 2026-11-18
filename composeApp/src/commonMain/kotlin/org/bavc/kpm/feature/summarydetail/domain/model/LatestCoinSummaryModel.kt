package org.bavc.kpm.feature.summarydetail.domain.model

data class LatestCoinSummaryModel(
    val summaryId: String,
    val createdAtEpochSeconds: Long,
    val headline: String,
    val commentary: String,
)
