package org.bavc.kpm.feature.home.di

import org.bavc.kpm.feature.home.data.impl.HomeMenuRepositoryImpl
import org.bavc.kpm.feature.home.data.provider.HomeMenuProvider
import org.bavc.kpm.feature.home.domain.repository.HomeMenuRepository
import org.bavc.kpm.feature.home.domain.usecase.GetHomeMenuUseCase
import org.bavc.kpm.feature.home.presentation.HomeViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.bind
import org.koin.dsl.module

val homeModule = module {
    single { HomeMenuProvider }
    singleOf(::HomeMenuRepositoryImpl).bind<HomeMenuRepository>()
    singleOf(::GetHomeMenuUseCase)
    viewModel { HomeViewModel(get()) }
}
