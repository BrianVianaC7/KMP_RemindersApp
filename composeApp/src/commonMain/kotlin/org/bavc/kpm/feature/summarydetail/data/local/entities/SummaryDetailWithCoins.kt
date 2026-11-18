package org.bavc.kpm.feature.summarydetail.data.local.entities

import androidx.room.Embedded
import androidx.room.Relation

data class SummaryDetailWithCoins(
    @Embedded val detail: SummaryDetailEntity,
    @Relation(parentColumn = "summaryId", entityColumn = "summaryId")
    val coins: List<SummaryCoinEntity>,
)
