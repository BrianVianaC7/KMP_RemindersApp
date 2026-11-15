package org.bavc.kpm.core.data.database.di

import androidx.room.RoomDatabase
import org.bavc.kpm.core.data.database.PortfolioDatabase
import org.bavc.kpm.core.data.database.getPortfolioDatabase
import org.koin.dsl.module

val roomModule = module {

    single {
        getPortfolioDatabase(get<RoomDatabase.Builder<PortfolioDatabase>>())
    }
}