package org.bavc.kpm.feature.analysis

import kotlin.test.*
import org.bavc.kpm.feature.analysis.data.mapper.toDomain
import org.bavc.kpm.feature.analysis.data.remote.dto.AnalysisResponse
import org.bavc.kpm.feature.analysis.data.remote.dto.CoinCommentResponse
import org.bavc.kpm.feature.summarydetail.domain.model.SummaryDetailModel
import org.bavc.kpm.feature.summarydetail.presentation.mapper.toUi

class AnalysisResponseTest {
    private fun coin(id: String) = CoinCommentResponse(id, "Movimiento observado", "Escenario condicional")
    @Test fun outputMustContainExactlyRequestedCoins() {
        assertFailsWith<IllegalArgumentException> {
            AnalysisResponse("Resumen", "Comentario", listOf(coin("btc"), coin("btc"))).toDomain(listOf("btc", "eth"))
        }
        assertFailsWith<IllegalArgumentException> {
            AnalysisResponse("Resumen", "Comentario", listOf(coin("other"))).toDomain(listOf("btc"))
        }
        assertFailsWith<IllegalArgumentException> {
            AnalysisResponse("Resumen", "Comentario", emptyList()).toDomain(listOf("btc"))
        }
    }
    @Test fun blankOrTruncatedContentCannotProduceReadySummary() {
        assertFailsWith<IllegalArgumentException> {
            AnalysisResponse("", "Comentario", listOf(coin("btc"))).toDomain(listOf("btc"))
        }
        assertFailsWith<IllegalArgumentException> {
            AnalysisResponse("Resumen", "Comentario", listOf(coin("btc").copy(scenario = ""))).toDomain(listOf("btc"))
        }
    }
    @Test fun responseOrderDoesNotChangeFollowedCoinOrder() {
        val result = AnalysisResponse("Resumen", "Comentario", listOf(coin("eth"), coin("btc"))).toDomain(listOf("btc", "eth"))
        assertEquals(listOf("btc", "eth"), result.coins.map { it.coinId })
    }
    @Test fun savedPeriodIsUsedByDetailInsteadOfCurrentPreferences() {
        val detail = SummaryDetailModel("real", 1_800_000_000L, "Resumen", "Comentario", emptyList(), analysisPeriodHours = 12)
        assertEquals(12, detail.toUi().analysisPeriodHours)
        assertFalse(detail.toUi().isSample)
    }
}
