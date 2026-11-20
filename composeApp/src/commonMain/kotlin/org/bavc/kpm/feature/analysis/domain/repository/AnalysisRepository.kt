package org.bavc.kpm.feature.analysis.domain.repository

import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.core.domain.error.DataError
import org.bavc.kpm.feature.analysis.domain.model.AnalysisResultModel
import org.bavc.kpm.feature.analysis.domain.model.CoinAnalysisInputModel

interface AnalysisRepository {
    suspend fun generate(coins: List<CoinAnalysisInputModel>): Result<AnalysisResultModel, DataError.Remote>
}
