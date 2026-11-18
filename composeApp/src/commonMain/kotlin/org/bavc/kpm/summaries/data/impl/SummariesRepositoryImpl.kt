package org.bavc.kpm.summaries.data.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.bavc.kpm.summaries.data.local.source.SummariesLocalDataSource
import org.bavc.kpm.summaries.data.mapper.toDatabase
import org.bavc.kpm.summaries.data.mapper.toDomain
import org.bavc.kpm.summaries.data.provider.SummariesProvider
import org.bavc.kpm.summaries.domain.model.SummaryModel
import org.bavc.kpm.summaries.domain.repository.SummariesRepository

class SummariesRepositoryImpl(
    private val provider: SummariesProvider,
    private val localDataSource: SummariesLocalDataSource,
) : SummariesRepository {
    override fun getSummaries(): Flow<List<SummaryModel>> = localDataSource.getSummaries()
        .map { summaries -> summaries.map { it.toDomain() } }

    override suspend fun refreshSummaries() {
        localDataSource.insert(provider.getSummaries().map { it.toDatabase() })
    }
}
