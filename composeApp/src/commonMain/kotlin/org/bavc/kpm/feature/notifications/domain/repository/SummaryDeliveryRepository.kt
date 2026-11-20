package org.bavc.kpm.feature.notifications.domain.repository

import org.bavc.kpm.feature.notifications.domain.model.SummaryNotification

interface SummaryDeliveryRepository {
    suspend fun getPending(): List<SummaryNotification>
    suspend fun getLastCompletedAt(): Long?
    suspend fun markCompleted(at: Long)
    suspend fun isNotified(summaryId: String): Boolean
    suspend fun markNotified(summaryId: String, at: Long)
}
