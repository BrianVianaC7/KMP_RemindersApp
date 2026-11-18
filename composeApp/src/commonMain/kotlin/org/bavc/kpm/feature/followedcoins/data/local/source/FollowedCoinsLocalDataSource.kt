package org.bavc.kpm.feature.followedcoins.data.local.source

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.feature.followedcoins.data.local.entities.FollowedCoinEntity

interface FollowedCoinsLocalDataSource {
    fun getFollowedCoins(): Flow<List<FollowedCoinEntity>>
    fun isFollowing(coinId: String): Flow<Boolean>
    suspend fun follow(coin: FollowedCoinEntity, limit: Int): Boolean
    suspend fun unfollow(coinId: String)
}
