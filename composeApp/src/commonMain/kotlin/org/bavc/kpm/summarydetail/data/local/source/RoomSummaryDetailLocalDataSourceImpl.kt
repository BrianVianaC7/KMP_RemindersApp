package org.bavc.kpm.summarydetail.data.local.source

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.summarydetail.data.local.dao.SummaryDetailDao
import org.bavc.kpm.summarydetail.data.local.entities.SummaryDetailEntity
import org.bavc.kpm.summarydetail.data.local.entities.SummaryCoinEntity
import org.bavc.kpm.summarydetail.data.local.entities.SummaryDetailWithCoins

class RoomSummaryDetailLocalDataSourceImpl(
    private val dao: SummaryDetailDao,
) : SummaryDetailLocalDataSource {
    override fun getSummaryDetail(summaryId: String): Flow<SummaryDetailWithCoins?> = dao.getSummaryDetail(summaryId)

    override suspend fun insert(detail: SummaryDetailEntity, coins: List<SummaryCoinEntity>) {
        dao.insert(detail, coins)
    }
}
