package org.bavc.kpm.coins.di

import org.bavc.kpm.coins.data.impl.CoinsRepositoryImpl
import org.bavc.kpm.coins.data.remote.api.CoinsRemoteDataSource
import org.bavc.kpm.coins.data.remote.api.KtorCoinsRemoteDataSourceImpl
import org.bavc.kpm.coins.domain.repository.CoinsRepository
import org.bavc.kpm.coins.domain.usecase.GetCoinDetailsUseCase
import org.bavc.kpm.coins.domain.usecase.GetCoinPriceHistoryUseCase
import org.bavc.kpm.coins.domain.usecase.GetCoinsListUseCase
import org.bavc.kpm.coins.presentation.CoinsViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.bind
import org.koin.dsl.module

val coinsModule = module {

    singleOf(::KtorCoinsRemoteDataSourceImpl).bind<CoinsRemoteDataSource>()
    singleOf(::CoinsRepositoryImpl).bind<CoinsRepository>()


    singleOf(::GetCoinsListUseCase)
    singleOf(::GetCoinDetailsUseCase)
    singleOf(::GetCoinPriceHistoryUseCase)

    viewModel { CoinsViewModel(get(), get()) }

}