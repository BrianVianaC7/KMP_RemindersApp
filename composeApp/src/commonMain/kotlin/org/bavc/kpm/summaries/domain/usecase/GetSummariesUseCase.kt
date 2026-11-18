package org.bavc.kpm.summaries.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.summaries.domain.model.SummaryModel
import org.bavc.kpm.summaries.domain.repository.SummariesRepository

class GetSummariesUseCase(
    private val repository: SummariesRepository,
) {
    operator fun invoke(): Flow<List<SummaryModel>> = repository.getSummaries()
}
