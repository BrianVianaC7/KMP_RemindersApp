package org.bavc.kpm.summarydetail.domain.usecase

import org.bavc.kpm.summarydetail.domain.repository.SummaryDetailRepository

class RefreshSummaryDetailUseCase(
    private val repository: SummaryDetailRepository,
) {
    suspend operator fun invoke(summaryId: String) = repository.refreshSummaryDetail(summaryId)
}
