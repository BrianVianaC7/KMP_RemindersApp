package org.bavc.kpm.feature.analysis.data.impl

import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.core.domain.error.DataError
import org.bavc.kpm.feature.analysis.data.mapper.toDomain
import org.bavc.kpm.feature.analysis.data.mapper.toRequest
import org.bavc.kpm.feature.analysis.data.remote.source.GeminiRemoteDataSource
import org.bavc.kpm.feature.analysis.domain.model.AnalysisResultModel
import org.bavc.kpm.feature.analysis.domain.model.CoinAnalysisInputModel
import org.bavc.kpm.feature.analysis.domain.repository.AnalysisRepository

class AnalysisRepositoryImpl(private val source: GeminiRemoteDataSource) : AnalysisRepository {
    override suspend fun generate(coins: List<CoinAnalysisInputModel>): Result<AnalysisResultModel, DataError.Remote> =
        when (val response = source.generate(coins.map { it.toRequest() })) {
            is Result.Error -> response
            is Result.Success -> try {
                Result.Success(response.data.toDomain(coins.map { it.coin.id }))
            } catch (_: IllegalArgumentException) {
                Result.Error(DataError.Remote.SERIALIZATION)
            }
        }
}
