package org.bavc.kpm.feature.analysis.domain.usecase

import org.bavc.kpm.core.domain.model.Coin
import org.bavc.kpm.feature.analysis.domain.model.CoinAnalysisInputModel
import org.bavc.kpm.feature.coins.domain.model.PriceModel

class CalculateCoinMovementUseCase {
    operator fun invoke(coin: Coin, history: List<PriceModel>, periodHours: Int, now: Long): CoinAnalysisInputModel? {
        if (periodHours !in listOf(4, 8, 12)) return null
        val prices = history.filter { it.price.isFinite() && it.price > 0 && it.timestamp in 1..now }
            .distinctBy { it.timestamp }.sortedBy { it.timestamp }
        val latest = prices.lastOrNull() ?: return null
        if (now - latest.timestamp > 2 * 3600) return null
        // Hourly CoinRanking points: use actual observations, never pretend they are exact live quotes.
        fun start(hours: Int): PriceModel? {
            val target = latest.timestamp - hours * 3600L
            return prices.lastOrNull { it.timestamp <= target }
                ?.takeIf { target - it.timestamp <= 90 * 60 }
        }
        val periodStart = start(periodHours) ?: return null
        val dayStart = start(24) ?: return null
        val window = prices.filter { it.timestamp >= dayStart.timestamp }
        if (window.zipWithNext().any { (first, second) -> second.timestamp - first.timestamp > 90 * 60 }) return null
        val periodChange = (latest.price / periodStart.price - 1) * 100
        val dayChange = (latest.price / dayStart.price - 1) * 100
        if (!periodChange.isFinite() || !dayChange.isFinite()) return null
        return CoinAnalysisInputModel(coin, periodHours, latest, periodStart, dayStart, periodChange, dayChange, window)
    }
}
