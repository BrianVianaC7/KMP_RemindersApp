package org.bavc.kpm.summaries.di

import org.bavc.kpm.core.data.database.PortfolioDatabase
import org.bavc.kpm.summaries.data.local.source.SummariesLocalDataSource
import org.bavc.kpm.summaries.data.local.source.RoomSummariesLocalDataSourceImpl
import org.bavc.kpm.summaries.domain.usecase.RefreshSummariesUseCase
import org.bavc.kpm.summaries.data.impl.SummariesRepositoryImpl
import org.bavc.kpm.summaries.data.provider.SummariesProvider
import org.bavc.kpm.summaries.domain.repository.SummariesRepository
import org.bavc.kpm.summaries.domain.usecase.GetSummariesUseCase
import org.bavc.kpm.summaries.presentation.SummariesViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.bind
import org.koin.dsl.module

val summariesModule = module {
    single { SummariesProvider }
    single { get<PortfolioDatabase>().summariesDao() }
    singleOf(::RoomSummariesLocalDataSourceImpl).bind<SummariesLocalDataSource>()
    singleOf(::SummariesRepositoryImpl).bind<SummariesRepository>()
    singleOf(::GetSummariesUseCase)
    singleOf(::RefreshSummariesUseCase)
    viewModel { SummariesViewModel(get(), get()) }
}
