package org.bavc.kpm.feature.summarydetail.domain.usecase

import org.bavc.kpm.feature.summarydetail.domain.repository.SummaryDetailRepository

class RefreshSummaryDetailUseCase(
    private val repository: SummaryDetailRepository,
) {
    suspend operator fun invoke(summaryId: String) = repository.refreshSummaryDetail(summaryId)
}
