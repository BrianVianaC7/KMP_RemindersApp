package org.bavc.kpm.feature.notifications.data.local.source

import org.bavc.kpm.feature.summaries.data.local.entities.SummaryEntity
import org.bavc.kpm.feature.summarydetail.data.local.entities.SummaryDetailEntity
import org.bavc.kpm.feature.summarydetail.data.local.entities.SummaryCoinEntity
import org.bavc.kpm.feature.notifications.data.local.entities.SummaryDeliveryEntity

interface SummaryDeliveryLocalDataSource {
    suspend fun saveReady(summary: SummaryEntity, detail: SummaryDetailEntity, coins: List<SummaryCoinEntity>, delivery: SummaryDeliveryEntity)
    suspend fun getPending(): List<SummaryDeliveryEntity>
    suspend fun getLastCompletedAt(): Long?
    suspend fun markCompleted(at: Long)
    suspend fun isNotified(summaryId: String): Boolean
    suspend fun markNotified(summaryId: String, at: Long)
}
