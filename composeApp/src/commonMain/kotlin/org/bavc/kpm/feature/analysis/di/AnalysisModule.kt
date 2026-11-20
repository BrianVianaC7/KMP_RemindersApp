package org.bavc.kpm.feature.analysis.di

import io.ktor.client.HttpClient
import org.bavc.kpm.feature.analysis.data.impl.AnalysisRepositoryImpl
import org.bavc.kpm.feature.analysis.data.network.GeminiHttpClientFactory
import org.bavc.kpm.feature.analysis.data.remote.source.GeminiRemoteDataSource
import org.bavc.kpm.feature.analysis.data.remote.source.KtorGeminiRemoteDataSourceImpl
import org.bavc.kpm.feature.analysis.domain.repository.AnalysisRepository
import org.bavc.kpm.feature.analysis.domain.usecase.CalculateCoinMovementUseCase
import org.bavc.kpm.feature.analysis.domain.usecase.GenerateAnalysisUseCase
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.bind
import org.koin.dsl.module

val analysisModule = module {
    // A separate engine keeps ownership and client configuration independent from CoinRanking.
    single<HttpClient>(named("gemini")) { GeminiHttpClientFactory.create(get(named("geminiEngine"))) }
    single<GeminiRemoteDataSource> { KtorGeminiRemoteDataSourceImpl(get(named("gemini"))) }
    singleOf(::AnalysisRepositoryImpl).bind<AnalysisRepository>()
    singleOf(::CalculateCoinMovementUseCase)
    singleOf(::GenerateAnalysisUseCase)
}
