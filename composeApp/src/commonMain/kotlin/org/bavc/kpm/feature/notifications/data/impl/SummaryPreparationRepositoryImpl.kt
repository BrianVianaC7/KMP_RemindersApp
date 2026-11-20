package org.bavc.kpm.feature.notifications.data.impl

import kotlin.time.Clock
import kmp.composeapp.generated.resources.Res
import kmp.composeapp.generated.resources.notification_summary_title
import kmp.composeapp.generated.resources.notification_summary_body
import org.jetbrains.compose.resources.getString
import org.bavc.kpm.core.domain.model.Coin
import org.bavc.kpm.feature.notifications.data.source.SummaryPreparationDataSource
import org.bavc.kpm.feature.notifications.data.local.source.SummaryDeliveryLocalDataSource
import org.bavc.kpm.feature.notifications.data.local.entities.SummaryDeliveryEntity
import org.bavc.kpm.feature.notifications.domain.model.SummaryNotification
import org.bavc.kpm.feature.notifications.domain.repository.SummaryPreparationRepository
import org.bavc.kpm.feature.summaries.data.mapper.toDatabase
import org.bavc.kpm.feature.summarydetail.data.mapper.toDatabase

class SummaryPreparationRepositoryImpl(
    private val source: SummaryPreparationDataSource,
    private val localDataSource: SummaryDeliveryLocalDataSource,
) : SummaryPreparationRepository {
    override suspend fun prepare(coins: List<Coin>): SummaryNotification? {
        val prepared = source.prepare(coins) ?: return null
        val notification = SummaryNotification(
            summaryId = prepared.summary.id,
            title = getString(Res.string.notification_summary_title),
            body = getString(Res.string.notification_summary_body),
        )
        localDataSource.saveReady(
            summary = prepared.summary.toDatabase(),
            detail = prepared.detail.toDatabase(),
            coins = prepared.detail.coins.mapIndexed { index, coin -> coin.toDatabase(prepared.summary.id, index) },
            delivery = SummaryDeliveryEntity(
                summaryId = prepared.summary.id,
                title = notification.title,
                body = notification.body,
                readyAt = Clock.System.now().epochSeconds,
            ),
        )
        return notification
    }
}
