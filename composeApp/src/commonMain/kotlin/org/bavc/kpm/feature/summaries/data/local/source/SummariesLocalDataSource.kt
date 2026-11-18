package org.bavc.kpm.feature.summaries.data.local.source

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.feature.summaries.data.local.entities.SummaryEntity

interface SummariesLocalDataSource {
    fun getSummaries(): Flow<List<SummaryEntity>>
    suspend fun insert(summaries: List<SummaryEntity>)
}
