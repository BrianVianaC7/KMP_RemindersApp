package org.bavc.kpm.feature.coins.data.mapper

import org.bavc.kpm.feature.coins.data.remote.response.CoinItemResponse
import org.bavc.kpm.feature.coins.domain.model.CoinModel
import org.bavc.kpm.core.domain.model.Coin

fun CoinItemResponse.toDomain() = CoinModel(
    coin = Coin(
        id = uuid,
        name = name,
        symbol = symbol,
        iconUrl = iconUrl,
    ),
    price = price,
    change = change,
)