package org.bavc.kpm.di

import org.bavc.kpm.feature.analysis.di.analysisModule
import org.bavc.kpm.feature.splash.di.splashModule
import org.bavc.kpm.feature.coins.di.coinsModule
import org.bavc.kpm.feature.coindetail.di.coinDetailModule
import org.bavc.kpm.feature.followedcoins.di.followedCoinsModule
import org.bavc.kpm.feature.home.di.homeModule
import org.bavc.kpm.feature.notifications.di.notificationsModule
import org.bavc.kpm.feature.mycoins.di.myCoinsModule
import org.bavc.kpm.feature.summaries.di.summariesModule
import org.bavc.kpm.feature.summarydetail.di.summaryDetailModule
import org.bavc.kpm.core.data.database.di.roomModule
import org.bavc.kpm.core.data.network.di.networkModule
import org.bavc.kpm.feature.portfolio.di.portfolioModule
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
    includes(analysisModule)

    // portfolio
    includes(roomModule)

    includes(portfolioModule)

    // coins list
    includes(coinsModule)
    includes(coinDetailModule)
    includes(followedCoinsModule)

    // Home
    includes(splashModule)
    includes(homeModule)
    includes(notificationsModule)
    includes(myCoinsModule)

    // summary
    includes(summariesModule)
    includes(summaryDetailModule)
}