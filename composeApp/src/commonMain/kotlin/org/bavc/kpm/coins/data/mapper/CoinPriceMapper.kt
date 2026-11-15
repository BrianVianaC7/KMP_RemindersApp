package org.bavc.kpm.coins.data.mapper

import org.bavc.kpm.coins.data.remote.response.CoinPriceResponse
import org.bavc.kpm.coins.domain.model.PriceModel

fun CoinPriceResponse.toDomain() = PriceModel(
    price = price ?: 0.0,
    timestamp = timestamp,
)