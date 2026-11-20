package org.bavc.kpm.feature.notifications.data.platform

import org.bavc.kpm.feature.notifications.domain.model.NotificationPermission
import org.bavc.kpm.feature.notifications.domain.model.SummaryNotification

interface NotificationsPlatformDataSource {
    suspend fun getPermission(): NotificationPermission
    fun markPermissionPrompted()
    fun dismiss(summaryId: String)
    fun schedule(intervalSeconds: Long)
    fun cancelSchedule()
    suspend fun show(notification: SummaryNotification): Boolean
}
