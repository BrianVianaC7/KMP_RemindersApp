package org.bavc.kpm.feature.followedcoins.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.feature.followedcoins.data.local.entities.FollowedCoinEntity

@Dao
abstract class FollowedCoinsDao {
    @Query("SELECT * FROM FollowedCoinEntity ORDER BY followedAtEpochSeconds DESC, coinId ASC")
    abstract fun getFollowedCoins(): Flow<List<FollowedCoinEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM FollowedCoinEntity WHERE coinId = :coinId)")
    abstract fun isFollowing(coinId: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM FollowedCoinEntity WHERE coinId = :coinId)")
    abstract suspend fun contains(coinId: String): Boolean

    @Query("SELECT COUNT(*) FROM FollowedCoinEntity")
    abstract suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insert(coin: FollowedCoinEntity)

    @Query("DELETE FROM FollowedCoinEntity WHERE coinId = :coinId")
    abstract suspend fun unfollow(coinId: String)

    @Transaction
    open suspend fun follow(coin: FollowedCoinEntity, limit: Int): Boolean {
        if (contains(coin.coinId)) return true
        if (count() >= limit) return false
        insert(coin)
        return true
    }
}
