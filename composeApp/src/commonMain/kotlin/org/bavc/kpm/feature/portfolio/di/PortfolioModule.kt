package org.bavc.kpm.feature.portfolio.di


import org.bavc.kpm.core.data.database.PortfolioDatabase
import org.bavc.kpm.feature.portfolio.data.impl.CashBalanceRepositoryImpl
import org.bavc.kpm.feature.portfolio.data.impl.PortfolioRepositoryImpl
import org.bavc.kpm.feature.portfolio.domain.repository.CashBalanceRepository
import org.bavc.kpm.feature.portfolio.domain.repository.PortfolioRepository
import org.bavc.kpm.feature.portfolio.domain.usecase.BalanceUseCases
import org.bavc.kpm.feature.portfolio.domain.usecase.GetCashBalanceUseCase
import org.bavc.kpm.feature.portfolio.domain.usecase.GetPortfolioCoinUseCase
import org.bavc.kpm.feature.portfolio.domain.usecase.GetPortfolioCoinsUseCase
import org.bavc.kpm.feature.portfolio.domain.usecase.GetTotalPortfolioValueUseCase
import org.bavc.kpm.feature.portfolio.domain.usecase.InitializeCashBalanceUseCase
import org.bavc.kpm.feature.portfolio.domain.usecase.PortfolioUseCases
import org.bavc.kpm.feature.portfolio.presentation.PortfolioViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val portfolioModule = module {


    singleOf(::PortfolioRepositoryImpl).bind<PortfolioRepository>()
    singleOf(::CashBalanceRepositoryImpl).bind<CashBalanceRepository>()

    single { get<PortfolioDatabase>().portfolioDao() }
    single { get<PortfolioDatabase>().userBalanceDao() }

    singleOf(::GetPortfolioCoinsUseCase)
    singleOf(::GetPortfolioCoinUseCase)
    singleOf(::GetTotalPortfolioValueUseCase)

    singleOf(::GetCashBalanceUseCase)
    singleOf(::InitializeCashBalanceUseCase)

    singleOf(::PortfolioUseCases)
    singleOf(::BalanceUseCases)

    viewModel { PortfolioViewModel(get(), get()) }
}