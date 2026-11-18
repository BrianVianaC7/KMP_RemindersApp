package org.bavc.kpm.feature.summarydetail.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.feature.summarydetail.domain.model.SummaryDetailModel
import org.bavc.kpm.feature.summarydetail.domain.repository.SummaryDetailRepository

class GetSummaryDetailUseCase(
    private val repository: SummaryDetailRepository,
) {
    operator fun invoke(summaryId: String): Flow<SummaryDetailModel?> = repository.getSummaryDetail(summaryId)
}
