package org.bavc.kpm.summarydetail.domain.repository

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.summarydetail.domain.model.SummaryDetailModel

interface SummaryDetailRepository {
    fun getSummaryDetail(summaryId: String): Flow<SummaryDetailModel?>
    suspend fun refreshSummaryDetail(summaryId: String)
}
