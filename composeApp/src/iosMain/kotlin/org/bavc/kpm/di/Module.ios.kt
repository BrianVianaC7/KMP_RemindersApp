package org.bavc.kpm.di

import org.bavc.kpm.feature.notifications.di.iosNotificationsModule
import androidx.room.RoomDatabase
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin
import org.bavc.kpm.core.data.database.PortfolioDatabase
import org.bavc.kpm.core.data.database.getPortfolioDatabaseBuilder
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.core.qualifier.named

actual val platformModule = module {
    includes(iosNotificationsModule)
    single<HttpClientEngine> { Darwin.create() }
    single<HttpClientEngine>(named("geminiEngine")) { Darwin.create() }

    singleOf(::getPortfolioDatabaseBuilder).bind<RoomDatabase.Builder<PortfolioDatabase>>()

}