package org.bavc.kpm.feature.notifications.data.impl

import org.bavc.kpm.feature.notifications.data.local.source.SummaryDeliveryLocalDataSource
import org.bavc.kpm.feature.notifications.data.mapper.toDomain
import org.bavc.kpm.feature.notifications.domain.model.SummaryNotification
import org.bavc.kpm.feature.notifications.domain.repository.SummaryDeliveryRepository

class SummaryDeliveryRepositoryImpl(private val localDataSource: SummaryDeliveryLocalDataSource) : SummaryDeliveryRepository {
    override suspend fun getPending(): List<SummaryNotification> = localDataSource.getPending().map { it.toDomain() }
    override suspend fun getLastCompletedAt(): Long? = localDataSource.getLastCompletedAt()
    override suspend fun markCompleted(at: Long) = localDataSource.markCompleted(at)
    override suspend fun isNotified(summaryId: String): Boolean = localDataSource.isNotified(summaryId)
    override suspend fun markNotified(summaryId: String, at: Long) = localDataSource.markNotified(summaryId, at)
}
