package org.bavc.kpm.feature.portfolio.domain.model

import org.bavc.kpm.core.domain.model.Coin

data class PortfolioCoinModel(
    val coin: Coin,
    val performancePercent: Double,
    val averagePurchasePrice: Double,
    val ownedAmountInUnit: Double,
    val ownedAmountInFiat: Double,
)