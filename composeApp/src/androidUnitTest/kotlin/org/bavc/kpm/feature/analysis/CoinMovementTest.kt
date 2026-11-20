package org.bavc.kpm.feature.analysis

import kotlin.test.*
import org.bavc.kpm.core.domain.model.Coin
import org.bavc.kpm.feature.analysis.domain.usecase.CalculateCoinMovementUseCase
import org.bavc.kpm.feature.coins.domain.model.PriceModel

class CoinMovementTest {
    private val calculate = CalculateCoinMovementUseCase()
    private val coin = Coin("btc", "Bitcoin", "BTC", "")
    private val now = 1_800_000_000L
    private fun prices() = (0..30).map { hour -> PriceModel(100.0 + hour, now - (30 - hour) * 3600L) }

    @Test fun selectedPeriodAndDayAreCalculatedFromActualObservations() {
        for (period in listOf(4, 8, 12)) {
            val input = assertNotNull(calculate(coin, prices().reversed(), period, now))
            assertEquals((130.0 / (130 - period) - 1) * 100, input.periodChange, 0.000001)
            assertEquals((130.0 / 106 - 1) * 100, input.change24h, 0.000001)
            assertEquals(period, input.analysisPeriodHours)
            assertEquals(25, input.history.size)
        }
    }
    @Test fun futureBucketAndInvalidPricesCannotBecomeLatestQuote() {
        val invalid = listOf(PriceModel(999.0, now + 3600), PriceModel(Double.NaN, now), PriceModel(-10.0, now))
        val input = assertNotNull(calculate(coin, invalid + prices(), 8, now))
        assertEquals(130.0, input.latest.price)
        assertTrue(input.history.all { it.timestamp <= now && it.price > 0 && it.price.isFinite() })
    }
    @Test fun incompleteDayOrStalePricesAreRejected() {
        assertNull(calculate(coin, prices().takeLast(10), 8, now))
        assertNull(calculate(coin, prices().map { it.copy(timestamp = it.timestamp - 3 * 3600) }, 8, now))
    }
    @Test fun gapsAndUnsupportedPeriodsAreRejected() {
        assertNull(calculate(coin, prices().filterNot { it.timestamp == now - 5 * 3600 }, 8, now))
        assertNull(calculate(coin, prices(), 6, now))
    }
}
