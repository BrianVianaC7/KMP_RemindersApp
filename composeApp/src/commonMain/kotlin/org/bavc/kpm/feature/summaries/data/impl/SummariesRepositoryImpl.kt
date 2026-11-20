package org.bavc.kpm.feature.summaries.data.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import org.bavc.kpm.feature.summaries.data.local.source.SummariesLocalDataSource
import org.bavc.kpm.feature.summaries.data.mapper.toDomain
import org.bavc.kpm.feature.summaries.domain.model.SummaryModel
import org.bavc.kpm.feature.summaries.domain.repository.SummariesRepository

class SummariesRepositoryImpl(
    private val localDataSource: SummariesLocalDataSource,
) : SummariesRepository {
    override fun getSummaries(): Flow<List<SummaryModel>> = localDataSource.getSummaries()
        .map { summaries -> summaries.map { it.toDomain() } }

    override suspend fun refreshSummaries() {
        localDataSource.getSummaries().first()
    }
}
