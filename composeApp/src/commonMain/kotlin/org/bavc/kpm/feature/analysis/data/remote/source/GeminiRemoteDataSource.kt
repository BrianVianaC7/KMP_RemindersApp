package org.bavc.kpm.feature.analysis.data.remote.source

import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.core.domain.error.DataError
import org.bavc.kpm.feature.analysis.data.remote.dto.AnalysisCoinRequest
import org.bavc.kpm.feature.analysis.data.remote.dto.AnalysisResponse

interface GeminiRemoteDataSource {
    suspend fun generate(coins: List<AnalysisCoinRequest>): Result<AnalysisResponse, DataError.Remote>
}
