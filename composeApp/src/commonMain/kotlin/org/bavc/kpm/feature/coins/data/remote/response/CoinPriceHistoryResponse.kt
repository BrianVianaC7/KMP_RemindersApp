package org.bavc.kpm.feature.coins.data.remote.response

import kotlinx.serialization.Serializable

@Serializable
data class CoinPriceHistoryResponse(
    val data: CoinPriceHistory
)

@Serializable
data class CoinPriceHistory(
    val history: List<CoinPriceResponse>
)

@Serializable
data class CoinPriceResponse(
    val price: Double?,
    val timestamp: Long
)