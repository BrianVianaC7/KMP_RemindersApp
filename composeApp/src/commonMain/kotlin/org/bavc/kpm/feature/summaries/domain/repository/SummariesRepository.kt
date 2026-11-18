package org.bavc.kpm.feature.summaries.domain.repository

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.feature.summaries.domain.model.SummaryModel

interface SummariesRepository {
    fun getSummaries(): Flow<List<SummaryModel>>
    suspend fun refreshSummaries()
}
