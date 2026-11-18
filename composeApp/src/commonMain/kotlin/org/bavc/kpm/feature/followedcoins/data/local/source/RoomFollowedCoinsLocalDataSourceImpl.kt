package org.bavc.kpm.feature.followedcoins.data.local.source

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.feature.followedcoins.data.local.dao.FollowedCoinsDao
import org.bavc.kpm.feature.followedcoins.data.local.entities.FollowedCoinEntity

class RoomFollowedCoinsLocalDataSourceImpl(
    private val dao: FollowedCoinsDao,
) : FollowedCoinsLocalDataSource {
    override fun getFollowedCoins(): Flow<List<FollowedCoinEntity>> = dao.getFollowedCoins()
    override fun isFollowing(coinId: String): Flow<Boolean> = dao.isFollowing(coinId)
    override suspend fun follow(coin: FollowedCoinEntity, limit: Int): Boolean = dao.follow(coin, limit)
    override suspend fun unfollow(coinId: String) = dao.unfollow(coinId)
}
