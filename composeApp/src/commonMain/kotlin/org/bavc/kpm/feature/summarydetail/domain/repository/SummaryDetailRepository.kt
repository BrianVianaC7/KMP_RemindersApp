package org.bavc.kpm.feature.summarydetail.domain.repository

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.feature.summarydetail.domain.model.SummaryDetailModel

interface SummaryDetailRepository {
    fun getSummaryDetail(summaryId: String): Flow<SummaryDetailModel?>
    fun getLatestForCoin(coinId: String): Flow<SummaryDetailModel?>
    suspend fun refreshSummaryDetail(summaryId: String)
}
