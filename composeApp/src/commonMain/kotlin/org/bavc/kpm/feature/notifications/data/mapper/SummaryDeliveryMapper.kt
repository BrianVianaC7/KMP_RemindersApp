package org.bavc.kpm.feature.notifications.data.mapper

import org.bavc.kpm.feature.notifications.data.local.entities.SummaryDeliveryEntity
import org.bavc.kpm.feature.notifications.domain.model.SummaryNotification

fun SummaryDeliveryEntity.toDomain(): SummaryNotification = SummaryNotification(summaryId, title, body)
