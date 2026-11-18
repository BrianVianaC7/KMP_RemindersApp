package org.bavc.kpm.feature.summaries.data.provider

import org.bavc.kpm.feature.summaries.domain.model.SummaryModel

object SummariesProvider {
    fun getSummaries(): List<SummaryModel> = listOf(
        SummaryModel(
            id = "sample-3",
            createdAtEpochSeconds = 1795010400L,
            headline = "Un respiro después de la subida",
            preview = "Bitcoin mantiene parte de sus ganancias, mientras Ethereum muestra un movimiento más tranquilo. La tendencia del día todavía es mixta.",
            coinCount = 5,
        ),
        SummaryModel(
            id = "sample-2",
            createdAtEpochSeconds = 1794996000L,
            headline = "Bitcoin toma impulso",
            preview = "En las últimas cuatro horas Bitcoin avanzó, aunque el resto de tus monedas no siguió el mismo ritmo. Un repunte aislado no confirma una tendencia.",
            coinCount = 5,
        ),
        SummaryModel(
            id = "sample-1",
            createdAtEpochSeconds = 1794981600L,
            headline = "Un mercado con pocos cambios",
            preview = "Tus monedas se mantuvieron cerca de sus precios anteriores. El historial de las últimas 24 horas muestra movimientos moderados.",
            coinCount = 3,
        ),
    )
}
