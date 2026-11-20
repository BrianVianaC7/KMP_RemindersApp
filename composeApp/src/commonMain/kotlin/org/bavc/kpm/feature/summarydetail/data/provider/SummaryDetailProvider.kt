package org.bavc.kpm.feature.summarydetail.data.provider

import org.bavc.kpm.feature.summarydetail.domain.model.SummaryCoinModel
import org.bavc.kpm.feature.summarydetail.domain.model.SummaryDetailModel

object SummaryDetailProvider {
    fun getSummaryDetail(summaryId: String): SummaryDetailModel? = when (summaryId) {
        "sample-3" -> SummaryDetailModel(
            summaryId = summaryId,
            createdAtEpochSeconds = 1795010400L,
            headline = "Un respiro después de la subida",
            commentary = "Tus monedas muestran movimientos mixtos. Bitcoin conserva parte de su recuperación y Ethereum se mueve con más calma. Las últimas cuatro horas no bastan para confirmar un cambio en la tendencia del día.",
            coins = coins(
                changes = listOf(1.2 to -2.8, 0.3 to -1.4, -0.8 to 2.1, 0.1 to 0.6, -1.1 to -3.2),
            ),
        )
        "sample-2" -> SummaryDetailModel(
            summaryId = summaryId,
            createdAtEpochSeconds = 1794996000L,
            headline = "Bitcoin toma impulso",
            commentary = "Bitcoin avanzó en las últimas cuatro horas, pero las demás monedas no acompañaron el movimiento con la misma fuerza. La recuperación es desigual y todavía conviene observar cómo evoluciona el conjunto.",
            coins = coins(
                changes = listOf(2.4 to -3.9, -0.2 to -1.7, 0.6 to 2.9, -0.1 to 0.5, 0.4 to -2.1),
            ),
        )
        "sample-1" -> SummaryDetailModel(
            summaryId = summaryId,
            createdAtEpochSeconds = 1794981600L,
            headline = "Un mercado con pocos cambios",
            commentary = "Las tres monedas de este resumen se mantuvieron cerca de sus precios anteriores. Los movimientos recientes son pequeños y no indican por sí solos una dirección clara.",
            coins = coins(changes = listOf(0.2 to -1.1, -0.1 to -0.8, 0.3 to 1.2)),
        )
        else -> null
    }

    private fun coins(changes: List<Pair<Double, Double>>): List<SummaryCoinModel> {
        val identities = listOf(
            Triple("Qwsogvtv82FCd", "Bitcoin", "BTC"),
            Triple("razxDUgYGNAdQ", "Ethereum", "ETH"),
            Triple("zNZHO_Sjf", "Solana", "SOL"),
            Triple("HIVsRcGKkPFtW", "Tether", "USDT"),
            Triple("a91GCGd_u96cF", "Dogecoin", "DOGE"),
        )
        return changes.mapIndexed { index, (periodChange, change24h) ->
            SummaryCoinModel(
                coinId = identities[index].first,
                name = identities[index].second,
                symbol = identities[index].third,
                periodChange = periodChange,
                change24h = change24h,
                commentary = when {
                    kotlin.math.abs(periodChange) < 0.5 -> "El movimiento de las últimas cuatro horas fue moderado. Todavía no hay una dirección reciente clara, y el resultado del día aporta el contexto más amplio."
                    periodChange > 0 && change24h < 0 -> "Se recuperó en las últimas cuatro horas, aunque sigue por debajo del precio de hace un día. El repunte reciente todavía no confirma una reversión."
                    periodChange < 0 && change24h > 0 -> "Retrocedió en las últimas cuatro horas, pero conserva una ganancia en el balance diario. Podría tratarse de una pausa dentro del avance."
                    else -> "Las últimas cuatro horas y el balance diario apuntan en la misma dirección. Eso describe el movimiento observado, sin asegurar que continúe."
                },
                scenario = when {
                    kotlin.math.abs(periodChange) < 0.5 -> "Podría mantenerse cerca de los niveles actuales. Un movimiento más amplio cambiaría este escenario."
                    periodChange > 0 -> "Si continúa el impulso reciente, podría avanzar más; si pierde fuerza, podría devolver parte de la recuperación."
                    else -> "Si persiste la presión reciente, podría seguir retrocediendo; también podría estabilizarse y recuperar parte de la caída."
                },
            )
        }
    }
}
