package org.bavc.kpm.feature.coindetail.di

import org.bavc.kpm.feature.coindetail.domain.usecase.CoinDetailUseCases
import org.bavc.kpm.feature.coindetail.presentation.CoinDetailViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val coinDetailModule = module {
    singleOf(::CoinDetailUseCases)
    viewModel { (coinId: String) -> CoinDetailViewModel(coinId, get()) }
}
