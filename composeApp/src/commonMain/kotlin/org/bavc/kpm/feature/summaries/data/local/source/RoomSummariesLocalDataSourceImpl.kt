package org.bavc.kpm.feature.summaries.data.local.source

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.feature.summaries.data.local.dao.SummariesDao
import org.bavc.kpm.feature.summaries.data.local.entities.SummaryEntity

class RoomSummariesLocalDataSourceImpl(
    private val summariesDao: SummariesDao,
) : SummariesLocalDataSource {
    override fun getSummaries(): Flow<List<SummaryEntity>> = summariesDao.getSummaries()

    override suspend fun insert(summaries: List<SummaryEntity>) {
        summariesDao.insert(summaries)
    }
}
