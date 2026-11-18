package org.bavc.kpm.feature.coins.domain.model

import org.bavc.kpm.core.domain.model.Coin

data class CoinModel(
    val coin: Coin,
    val price: Double,
    val change: Double,
)