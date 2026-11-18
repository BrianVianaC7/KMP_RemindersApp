package org.bavc.kpm.summaries.domain.repository

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.summaries.domain.model.SummaryModel

interface SummariesRepository {
    fun getSummaries(): Flow<List<SummaryModel>>
    suspend fun refreshSummaries()
}
