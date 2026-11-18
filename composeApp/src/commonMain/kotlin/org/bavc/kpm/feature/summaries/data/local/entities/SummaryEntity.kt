package org.bavc.kpm.feature.summaries.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class SummaryEntity(
    @PrimaryKey val id: String,
    val createdAtEpochSeconds: Long,
    val headline: String,
    val preview: String,
    val coinCount: Int,
)
