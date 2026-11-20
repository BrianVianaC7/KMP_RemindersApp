package org.bavc.kpm.feature.summarydetail.data.local.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class SummaryDetailEntity(
    @PrimaryKey val summaryId: String,
    val createdAtEpochSeconds: Long,
    val headline: String,
    val commentary: String,
    @ColumnInfo(defaultValue = "4") val analysisPeriodHours: Int = 4,
)
