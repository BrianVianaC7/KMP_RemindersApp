package org.bavc.kpm.feature.coindetail.presentation.mapper

import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.bavc.kpm.feature.coins.domain.model.CoinModel
import org.bavc.kpm.core.domain.model.Coin
import org.bavc.kpm.core.util.formatFiat
import org.bavc.kpm.core.util.formatPercentage
import org.bavc.kpm.feature.coindetail.presentation.CoinDetailUi
import org.bavc.kpm.feature.coindetail.presentation.CoinSummaryUi
import org.bavc.kpm.feature.summarydetail.domain.model.LatestCoinSummaryModel

fun CoinModel.toUi(): CoinDetailUi = CoinDetailUi(
    id = coin.id,
    name = coin.name,
    symbol = coin.symbol,
    iconUrl = coin.iconUrl,
    price = formatFiat(price),
    change24h = formatPercentage(change),
    isPositive = change >= 0,
)

fun CoinDetailUi.toDomain(): Coin = Coin(id = id, name = name, symbol = symbol, iconUrl = iconUrl)

fun LatestCoinSummaryModel.toUi(): CoinSummaryUi {
    val date = Instant.fromEpochSeconds(createdAtEpochSeconds).toLocalDateTime(TimeZone.currentSystemDefault())
    return CoinSummaryUi(
        summaryId = summaryId,
        dateTime = "${date.day.toString().padStart(2, '0')}/${(date.month.ordinal + 1).toString().padStart(2, '0')}/${date.year} · ${date.hour.toString().padStart(2, '0')}:${date.minute.toString().padStart(2, '0')}",
        headline = headline,
        commentary = commentary,
    )
}
