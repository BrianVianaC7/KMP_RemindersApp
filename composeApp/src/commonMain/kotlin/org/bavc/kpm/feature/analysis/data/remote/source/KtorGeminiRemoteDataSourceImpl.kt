package org.bavc.kpm.feature.analysis.data.remote.source

import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import org.bavc.kpm.core.data.config.GeminiConfig
import org.bavc.kpm.core.data.locale.getAppLanguageTag
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import org.bavc.kpm.core.common.result.Result
import org.bavc.kpm.core.data.network.safeCall
import org.bavc.kpm.core.domain.error.DataError
import org.bavc.kpm.feature.analysis.data.provider.AnalysisPromptProvider
import org.bavc.kpm.feature.analysis.data.remote.dto.*

class KtorGeminiRemoteDataSourceImpl(private val httpClient: HttpClient) : GeminiRemoteDataSource {
    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun generate(coins: List<AnalysisCoinRequest>): Result<AnalysisResponse, DataError.Remote> {
        if (GeminiConfig.apiKey.isBlank()) return Result.Error(DataError.Remote.UNKNOWN)
        return when (val response = safeCall<GeminiResponse> {
            httpClient.post("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent") {
                setBody(GeminiRequest(listOf(GeminiContent(listOf(GeminiPart(
                    text = AnalysisPromptProvider.instructions(getAppLanguageTag()) + "\nData:\n" + json.encodeToString(coins),
                ))))))
            }
        }) {
            is Result.Error -> {
                currentCoroutineContext().ensureActive()
                response
            }
            is Result.Success -> try {
                val candidate = response.data.candidates.single()
                require(candidate.finishReason == "STOP")
                val text = candidate.content?.parts?.filterNot { it.thought }?.joinToString("") { it.text }.orEmpty()
                Result.Success(json.decodeFromString<AnalysisResponse>(text))
            } catch (exception: CancellationException) {
                throw exception
            } catch (_: Exception) {
                Result.Error(DataError.Remote.SERIALIZATION)
            }
        }
    }
}
