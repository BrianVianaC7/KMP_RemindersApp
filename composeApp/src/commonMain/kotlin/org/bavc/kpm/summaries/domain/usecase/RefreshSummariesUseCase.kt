package org.bavc.kpm.summaries.domain.usecase

import org.bavc.kpm.summaries.domain.repository.SummariesRepository

class RefreshSummariesUseCase(
    private val repository: SummariesRepository,
) {
    suspend operator fun invoke() = repository.refreshSummaries()
}
