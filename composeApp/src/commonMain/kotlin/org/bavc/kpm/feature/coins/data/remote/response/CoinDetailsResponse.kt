package org.bavc.kpm.feature.coins.data.remote.response

import kotlinx.serialization.Serializable

@Serializable
data class CoinDetailsResponse(
    val data: CoinResponse,
)

@Serializable
data class CoinResponse(
    val coin: CoinItemResponse,
)