package org.bavc.kpm.feature.summaries.domain.usecase

import org.bavc.kpm.feature.summaries.domain.repository.SummariesRepository

class RefreshSummariesUseCase(
    private val repository: SummariesRepository,
) {
    suspend operator fun invoke() = repository.refreshSummaries()
}
