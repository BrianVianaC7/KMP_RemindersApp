package org.bavc.kpm.feature.followedcoins.data.impl

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.bavc.kpm.core.domain.model.Coin
import org.bavc.kpm.feature.followedcoins.data.local.source.FollowedCoinsLocalDataSource
import org.bavc.kpm.feature.followedcoins.data.mapper.toDomain
import org.bavc.kpm.feature.followedcoins.data.mapper.toDatabase
import org.bavc.kpm.feature.followedcoins.domain.repository.FollowedCoinsRepository

class FollowedCoinsRepositoryImpl(
    private val localDataSource: FollowedCoinsLocalDataSource,
) : FollowedCoinsRepository {
    override fun getFollowedCoins(): Flow<List<Coin>> = localDataSource.getFollowedCoins()
        .map { coins -> coins.map { it.toDomain() } }
    override fun isFollowing(coinId: String): Flow<Boolean> = localDataSource.isFollowing(coinId)
    override suspend fun follow(coin: Coin, limit: Int): Boolean = localDataSource.follow(coin.toDatabase(), limit)
    override suspend fun unfollow(coinId: String) = localDataSource.unfollow(coinId)
}
