package org.bavc.kpm.feature.summarydetail.data.local.entities

import androidx.room.Entity
import androidx.room.ForeignKey

@Entity(
    primaryKeys = ["summaryId", "coinId"],
    foreignKeys = [ForeignKey(
        entity = SummaryDetailEntity::class,
        parentColumns = ["summaryId"],
        childColumns = ["summaryId"],
        onDelete = ForeignKey.CASCADE,
    )],
)
data class SummaryCoinEntity(
    val summaryId: String,
    val coinId: String,
    val position: Int,
    val name: String,
    val symbol: String,
    val periodChange: Double,
    val change24h: Double,
    val commentary: String,
    val scenario: String,
)
