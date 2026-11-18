package org.bavc.kpm.feature.summarydetail.data.local.source

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.feature.summarydetail.data.local.dao.SummaryDetailDao
import org.bavc.kpm.feature.summarydetail.data.local.entities.SummaryDetailEntity
import org.bavc.kpm.feature.summarydetail.data.local.entities.SummaryCoinEntity
import org.bavc.kpm.feature.summarydetail.data.local.entities.SummaryDetailWithCoins

class RoomSummaryDetailLocalDataSourceImpl(
    private val dao: SummaryDetailDao,
) : SummaryDetailLocalDataSource {
    override fun getSummaryDetail(summaryId: String): Flow<SummaryDetailWithCoins?> = dao.getSummaryDetail(summaryId)

    override fun getLatestForCoin(coinId: String): Flow<SummaryDetailWithCoins?> = dao.getLatestForCoin(coinId)

    override suspend fun insert(detail: SummaryDetailEntity, coins: List<SummaryCoinEntity>) {
        dao.insert(detail, coins)
    }
}
