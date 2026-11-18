package org.bavc.kpm.summarydetail.data.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.bavc.kpm.summarydetail.data.local.source.SummaryDetailLocalDataSource
import org.bavc.kpm.summarydetail.data.mapper.toDomain
import org.bavc.kpm.summarydetail.data.mapper.toDatabase
import org.bavc.kpm.summarydetail.data.provider.SummaryDetailProvider
import org.bavc.kpm.summarydetail.domain.model.SummaryDetailModel
import org.bavc.kpm.summarydetail.domain.repository.SummaryDetailRepository

class SummaryDetailRepositoryImpl(
    private val provider: SummaryDetailProvider,
    private val localDataSource: SummaryDetailLocalDataSource,
) : SummaryDetailRepository {
    override fun getSummaryDetail(summaryId: String): Flow<SummaryDetailModel?> =
        localDataSource.getSummaryDetail(summaryId).map { it?.toDomain() }

    override suspend fun refreshSummaryDetail(summaryId: String) {
        provider.getSummaryDetail(summaryId)?.let { detail ->
            localDataSource.insert(
                detail.toDatabase(),
                detail.coins.mapIndexed { index, coin -> coin.toDatabase(detail.summaryId, index) },
            )
        }
    }
}
