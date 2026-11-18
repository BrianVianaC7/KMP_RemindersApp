package org.bavc.kpm.feature.portfolio.data.mapper

import org.bavc.kpm.core.domain.model.Coin
import org.bavc.kpm.feature.portfolio.data.local.entities.PortfolioCoinEntity
import org.bavc.kpm.feature.portfolio.domain.model.PortfolioCoinModel
import kotlin.time.Clock

fun PortfolioCoinEntity.toDomain(currentPrice: Double): PortfolioCoinModel {
    return PortfolioCoinModel(
        coin = Coin(
            id = coinId,
            name = name,
            symbol = symbol,
            iconUrl = iconUrl
        ),
        performancePercent = ((currentPrice - averagePurchasePrice) / averagePurchasePrice) * 100,
        averagePurchasePrice = averagePurchasePrice,
        ownedAmountInUnit = amountOwned,
        ownedAmountInFiat = amountOwned * currentPrice
    )
}

fun PortfolioCoinModel.toDatabase(): PortfolioCoinEntity {
    return PortfolioCoinEntity(
        coinId = coin.id,
        name = coin.name,
        symbol = coin.symbol,
        iconUrl = coin.iconUrl,
        amountOwned = ownedAmountInUnit,
        averagePurchasePrice = averagePurchasePrice,
        timestamp = Clock.System.now().toEpochMilliseconds()
    )
}