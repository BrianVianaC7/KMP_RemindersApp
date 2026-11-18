package org.bavc.kpm.feature.summaries.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.feature.summaries.domain.model.SummaryModel
import org.bavc.kpm.feature.summaries.domain.repository.SummariesRepository

class GetSummariesUseCase(
    private val repository: SummariesRepository,
) {
    operator fun invoke(): Flow<List<SummaryModel>> = repository.getSummaries()
}
