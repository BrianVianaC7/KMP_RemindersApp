package org.bavc.kpm.feature.coins.data.mapper

import org.bavc.kpm.feature.coins.data.remote.response.CoinPriceResponse
import org.bavc.kpm.feature.coins.domain.model.PriceModel

fun CoinPriceResponse.toDomain() = PriceModel(
    price = price ?: 0.0,
    timestamp = timestamp,
)