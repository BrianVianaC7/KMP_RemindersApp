package org.bavc.kpm.feature.followedcoins.di

import org.bavc.kpm.core.data.database.PortfolioDatabase
import org.bavc.kpm.feature.followedcoins.data.impl.FollowedCoinsRepositoryImpl
import org.bavc.kpm.feature.followedcoins.data.local.source.FollowedCoinsLocalDataSource
import org.bavc.kpm.feature.followedcoins.data.local.source.RoomFollowedCoinsLocalDataSourceImpl
import org.bavc.kpm.feature.followedcoins.domain.repository.FollowedCoinsRepository
import org.bavc.kpm.feature.followedcoins.domain.usecase.GetFollowedCoinsUseCase
import org.bavc.kpm.feature.followedcoins.domain.usecase.FollowCoinUseCase
import org.bavc.kpm.feature.followedcoins.domain.usecase.UnfollowCoinUseCase
import org.bavc.kpm.feature.followedcoins.domain.usecase.IsFollowingCoinUseCase
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val followedCoinsModule = module {
    single { get<PortfolioDatabase>().followedCoinsDao() }
    singleOf(::RoomFollowedCoinsLocalDataSourceImpl).bind<FollowedCoinsLocalDataSource>()
    singleOf(::FollowedCoinsRepositoryImpl).bind<FollowedCoinsRepository>()
    singleOf(::GetFollowedCoinsUseCase)
    singleOf(::FollowCoinUseCase)
    singleOf(::UnfollowCoinUseCase)
    singleOf(::IsFollowingCoinUseCase)
}
