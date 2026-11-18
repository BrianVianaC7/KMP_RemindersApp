package org.bavc.kpm.summaries.domain.model

data class SummaryModel(
    val id: String,
    val createdAtEpochSeconds: Long,
    val headline: String,
    val preview: String,
    val coinCount: Int,
)
