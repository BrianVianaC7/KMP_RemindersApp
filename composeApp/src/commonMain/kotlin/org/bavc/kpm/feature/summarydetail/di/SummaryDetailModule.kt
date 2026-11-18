package org.bavc.kpm.feature.summarydetail.di

import org.bavc.kpm.core.data.database.PortfolioDatabase
import org.bavc.kpm.feature.summarydetail.data.impl.SummaryDetailRepositoryImpl
import org.bavc.kpm.feature.summarydetail.data.local.source.SummaryDetailLocalDataSource
import org.bavc.kpm.feature.summarydetail.data.local.source.RoomSummaryDetailLocalDataSourceImpl
import org.bavc.kpm.feature.summarydetail.data.provider.SummaryDetailProvider
import org.bavc.kpm.feature.summarydetail.domain.repository.SummaryDetailRepository
import org.bavc.kpm.feature.summarydetail.domain.usecase.GetSummaryDetailUseCase
import org.bavc.kpm.feature.summarydetail.domain.usecase.GetLatestCoinSummaryUseCase
import org.bavc.kpm.feature.summarydetail.domain.usecase.RefreshSummaryDetailUseCase
import org.bavc.kpm.feature.summarydetail.presentation.SummaryDetailViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.bind
import org.koin.dsl.module

val summaryDetailModule = module {
    single { SummaryDetailProvider }
    single { get<PortfolioDatabase>().summaryDetailDao() }
    singleOf(::RoomSummaryDetailLocalDataSourceImpl).bind<SummaryDetailLocalDataSource>()
    singleOf(::SummaryDetailRepositoryImpl).bind<SummaryDetailRepository>()
    singleOf(::GetSummaryDetailUseCase)
    singleOf(::GetLatestCoinSummaryUseCase)
    singleOf(::RefreshSummaryDetailUseCase)
    viewModel { (summaryId: String) -> SummaryDetailViewModel(summaryId, get(), get()) }
}
