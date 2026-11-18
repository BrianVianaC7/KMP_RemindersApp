package org.bavc.kpm.di

import org.bavc.kpm.coins.di.coinsModule
import org.bavc.kpm.home.di.homeModule
import org.bavc.kpm.summaries.di.summariesModule
import org.bavc.kpm.summarydetail.di.summaryDetailModule
import org.bavc.kpm.core.data.database.di.roomModule
import org.bavc.kpm.core.data.network.di.networkModule
import org.bavc.kpm.portfolio.di.portfolioModule
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

fun initKoin(config: KoinAppDeclaration? = null) =
    startKoin {
        config?.invoke(this)
        modules(
            sharedModule,
            platformModule,
        )
    }


expect val platformModule: Module

val sharedModule = module {

    // core
    includes(networkModule)

    // portfolio
    includes(roomModule)

    includes(portfolioModule)

    // coins list
    includes(coinsModule)

    includes(homeModule)
    includes(summariesModule)
    includes(summaryDetailModule)
}