package org.bavc.kpm.summarydetail.data.local.source

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.summarydetail.data.local.entities.SummaryDetailEntity
import org.bavc.kpm.summarydetail.data.local.entities.SummaryCoinEntity
import org.bavc.kpm.summarydetail.data.local.entities.SummaryDetailWithCoins

interface SummaryDetailLocalDataSource {
    fun getSummaryDetail(summaryId: String): Flow<SummaryDetailWithCoins?>
    suspend fun insert(detail: SummaryDetailEntity, coins: List<SummaryCoinEntity>)
}
