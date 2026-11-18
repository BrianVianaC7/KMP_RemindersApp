package org.bavc.kpm.feature.followedcoins.domain.repository

import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.core.domain.model.Coin

interface FollowedCoinsRepository {
    fun getFollowedCoins(): Flow<List<Coin>>
    fun isFollowing(coinId: String): Flow<Boolean>
    suspend fun follow(coin: Coin, limit: Int): Boolean
    suspend fun unfollow(coinId: String)
}
