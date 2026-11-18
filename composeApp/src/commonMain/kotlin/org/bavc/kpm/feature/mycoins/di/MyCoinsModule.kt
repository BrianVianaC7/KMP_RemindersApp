package org.bavc.kpm.feature.mycoins.di

import org.bavc.kpm.feature.mycoins.domain.usecase.GetMyCoinsUseCase
import org.bavc.kpm.feature.mycoins.presentation.MyCoinsViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val myCoinsModule = module {
    singleOf(::GetMyCoinsUseCase)
    viewModel { MyCoinsViewModel(get()) }
}
