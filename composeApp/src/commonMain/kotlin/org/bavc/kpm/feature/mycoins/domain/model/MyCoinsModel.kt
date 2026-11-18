package org.bavc.kpm.feature.mycoins.domain.model

import org.bavc.kpm.core.domain.model.Coin

data class MyCoinsModel(
    val coins: List<MyCoinModel>,
    val isRefreshing: Boolean = false,
)

data class MyCoinModel(
    val coin: Coin,
    val price: Double? = null,
    val change24h: Double? = null,
)
