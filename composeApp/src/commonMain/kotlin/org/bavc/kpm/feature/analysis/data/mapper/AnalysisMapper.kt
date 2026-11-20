package org.bavc.kpm.feature.analysis.data.mapper

import org.bavc.kpm.feature.analysis.data.remote.dto.AnalysisCoinRequest
import org.bavc.kpm.feature.analysis.data.remote.dto.AnalysisPriceRequest
import org.bavc.kpm.feature.analysis.data.remote.dto.AnalysisResponse
import org.bavc.kpm.feature.analysis.domain.model.AnalysisResultModel
import org.bavc.kpm.feature.analysis.domain.model.CoinAnalysisCommentModel
import org.bavc.kpm.feature.analysis.domain.model.CoinAnalysisInputModel

fun CoinAnalysisInputModel.toRequest(): AnalysisCoinRequest = AnalysisCoinRequest(
    coinId = coin.id, name = coin.name, symbol = coin.symbol,
    analysisPeriodHours = analysisPeriodHours,
    latestPrice = latest.price, latestAtEpochSeconds = latest.timestamp,
    periodStartPrice = periodStart.price, periodStartAtEpochSeconds = periodStart.timestamp,
    dayStartPrice = dayStart.price, dayStartAtEpochSeconds = dayStart.timestamp,
    periodChangePercent = periodChange, change24hPercent = change24h,
    history = history.map { AnalysisPriceRequest(it.timestamp, it.price) },
)

fun AnalysisResponse.toDomain(expectedCoinIds: List<String>): AnalysisResultModel {
    require(headline.isNotBlank() && headline.length <= 240)
    require(commentary.isNotBlank() && commentary.length <= 3000)
    require(coins.size == expectedCoinIds.size && coins.map { it.coinId }.toSet() == expectedCoinIds.toSet())
    require(coins.all { it.commentary.isNotBlank() && it.commentary.length <= 3000 && it.scenario.isNotBlank() && it.scenario.length <= 2000 })
    return AnalysisResultModel(headline.trim(), commentary.trim(), expectedCoinIds.map { id ->
        val coin = coins.single { it.coinId == id }
        CoinAnalysisCommentModel(id, coin.commentary.trim(), coin.scenario.trim())
    })
}
