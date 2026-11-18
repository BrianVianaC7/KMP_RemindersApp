package org.bavc.kpm.feature.mycoins.presentation.mapper

import org.bavc.kpm.core.util.formatFiat
import org.bavc.kpm.core.util.formatPercentage
import org.bavc.kpm.feature.mycoins.domain.model.MyCoinModel
import org.bavc.kpm.feature.mycoins.presentation.MyCoinUi

fun MyCoinModel.toUi(): MyCoinUi = MyCoinUi(
    id = coin.id,
    name = coin.name,
    symbol = coin.symbol,
    iconUrl = coin.iconUrl,
    price = price?.let { formatFiat(it) },
    change24h = change24h?.let { formatPercentage(it) },
    isPositive = (change24h ?: 0.0) >= 0,
)
