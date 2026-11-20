package org.bavc.kpm.feature.notifications.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class SummaryDeliveryEntity(
    @PrimaryKey val summaryId: String,
    val title: String,
    val body: String,
    val status: String = "READY",
    val readyAt: Long,
    val notifiedAt: Long? = null,
)

@Entity
data class SummaryScheduleEntity(
    @PrimaryKey val id: Int = 1,
    val lastCompletedAt: Long,
)
