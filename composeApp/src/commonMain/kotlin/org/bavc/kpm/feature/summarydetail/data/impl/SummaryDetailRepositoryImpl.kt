package org.bavc.kpm.feature.summarydetail.data.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.first
import org.bavc.kpm.feature.summarydetail.data.local.source.SummaryDetailLocalDataSource
import org.bavc.kpm.feature.summarydetail.data.mapper.toDomain
import org.bavc.kpm.feature.summarydetail.domain.model.SummaryDetailModel
import org.bavc.kpm.feature.summarydetail.domain.repository.SummaryDetailRepository

class SummaryDetailRepositoryImpl(
    private val localDataSource: SummaryDetailLocalDataSource,
) : SummaryDetailRepository {
    override fun getSummaryDetail(summaryId: String): Flow<SummaryDetailModel?> =
        localDataSource.getSummaryDetail(summaryId).map { it?.toDomain() }

    override fun getLatestForCoin(coinId: String): Flow<SummaryDetailModel?> =
        localDataSource.getLatestForCoin(coinId).map { it?.toDomain() }

    override suspend fun refreshSummaryDetail(summaryId: String) {
        localDataSource.getSummaryDetail(summaryId).first()
    }
}
