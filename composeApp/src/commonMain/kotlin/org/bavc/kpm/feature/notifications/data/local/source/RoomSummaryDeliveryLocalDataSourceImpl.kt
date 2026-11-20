package org.bavc.kpm.feature.notifications.data.local.source

import org.bavc.kpm.feature.notifications.data.local.dao.SummaryDeliveryDao
import org.bavc.kpm.feature.summaries.data.local.entities.SummaryEntity
import org.bavc.kpm.feature.summarydetail.data.local.entities.SummaryDetailEntity
import org.bavc.kpm.feature.summarydetail.data.local.entities.SummaryCoinEntity
import org.bavc.kpm.feature.notifications.data.local.entities.SummaryDeliveryEntity
import org.bavc.kpm.feature.notifications.data.local.entities.SummaryScheduleEntity

class RoomSummaryDeliveryLocalDataSourceImpl(private val dao: SummaryDeliveryDao) : SummaryDeliveryLocalDataSource {
    override suspend fun saveReady(summary: SummaryEntity, detail: SummaryDetailEntity, coins: List<SummaryCoinEntity>, delivery: SummaryDeliveryEntity) =
        dao.saveReady(summary, detail, coins, delivery)
    override suspend fun getPending(): List<SummaryDeliveryEntity> = dao.getPending()
    override suspend fun getLastCompletedAt(): Long? = dao.getLastCompletedAt()
    override suspend fun markCompleted(at: Long) = dao.markCompleted(SummaryScheduleEntity(lastCompletedAt = at))
    override suspend fun isNotified(summaryId: String): Boolean = dao.isNotified(summaryId)
    override suspend fun markNotified(summaryId: String, at: Long) = dao.markNotified(summaryId, at)
}
