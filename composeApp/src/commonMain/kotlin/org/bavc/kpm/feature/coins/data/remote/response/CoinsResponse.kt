package org.bavc.kpm.feature.coins.data.remote.response

import kotlinx.serialization.Serializable

@Serializable
data class CoinsResponse(
    val data: CoinsListResponse
)

@Serializable
data class CoinsListResponse(
    val coins: List<CoinItemResponse>
)

@Serializable
data class CoinItemResponse(
    val uuid: String,
    val symbol: String,
    val name: String,
    val iconUrl: String,
    val price: Double,
    val rank: Int,
    val change: Double,
)