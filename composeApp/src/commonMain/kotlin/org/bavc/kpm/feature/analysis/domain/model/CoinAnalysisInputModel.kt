package org.bavc.kpm.feature.analysis.domain.model

import org.bavc.kpm.core.domain.model.Coin
import org.bavc.kpm.feature.coins.domain.model.PriceModel

data class CoinAnalysisInputModel(
    val coin: Coin,
    val analysisPeriodHours: Int,
    val latest: PriceModel,
    val periodStart: PriceModel,
    val dayStart: PriceModel,
    val periodChange: Double,
    val change24h: Double,
    val history: List<PriceModel>,
)

data class AnalysisResultModel(
    val headline: String,
    val commentary: String,
    val coins: List<CoinAnalysisCommentModel>,
)

data class CoinAnalysisCommentModel(
    val coinId: String,
    val commentary: String,
    val scenario: String,
)
