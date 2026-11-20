package org.bavc.kpm.feature.analysis.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class GeminiRequest(val contents: List<GeminiContent>, val generationConfig: GeminiGenerationConfig = GeminiGenerationConfig())
@Serializable
data class GeminiContent(val parts: List<GeminiPart>)
@Serializable
data class GeminiPart(val text: String = "", val thought: Boolean = false)
@Serializable
data class GeminiGenerationConfig(val maxOutputTokens: Int = 4096, val responseMimeType: String = "application/json")
@Serializable
data class GeminiResponse(val candidates: List<GeminiCandidate> = emptyList())
@Serializable
data class GeminiCandidate(val content: GeminiContent? = null, val finishReason: String = "")
@Serializable
data class AnalysisResponse(val headline: String, val commentary: String, val coins: List<CoinCommentResponse>)
@Serializable
data class CoinCommentResponse(val coinId: String, val commentary: String, val scenario: String)

@Serializable
data class AnalysisCoinRequest(
    val coinId: String,
    val name: String,
    val symbol: String,
    val currency: String = "USD",
    val analysisPeriodHours: Int,
    val latestPrice: Double,
    val latestAtEpochSeconds: Long,
    val periodStartPrice: Double,
    val periodStartAtEpochSeconds: Long,
    val dayStartPrice: Double,
    val dayStartAtEpochSeconds: Long,
    val periodChangePercent: Double,
    val change24hPercent: Double,
    val history: List<AnalysisPriceRequest>,
)
@Serializable
data class AnalysisPriceRequest(val timestamp: Long, val price: Double)
