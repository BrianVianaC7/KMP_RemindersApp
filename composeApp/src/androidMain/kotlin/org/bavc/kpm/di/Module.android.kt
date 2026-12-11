package org.bavc.kpm.di

import org.bavc.kpm.feature.notifications.di.androidNotificationsModule
import androidx.room.RoomDatabase
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.android.Android
import org.bavc.kpm.core.data.database.PortfolioDatabase
import org.bavc.kpm.core.data.database.getPortfolioDatabaseBuilder
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module
import org.koin.core.qualifier.named

actual val platformModule = module {
    includes(androidNotificationsModule)

    // core
    single<HttpClientEngine> { Android.create() }
    single<HttpClientEngine>(named("geminiEngine")) { Android.create() }

    singleOf(::getPortfolioDatabaseBuilder).bind<RoomDatabase.Builder<PortfolioDatabase>>()
}