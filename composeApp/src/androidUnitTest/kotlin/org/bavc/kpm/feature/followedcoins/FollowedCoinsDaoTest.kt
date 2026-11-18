package org.bavc.kpm.feature.followedcoins

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.assertEquals
import org.bavc.kpm.feature.followedcoins.data.local.dao.FollowedCoinsDao
import org.bavc.kpm.feature.followedcoins.data.local.entities.FollowedCoinEntity

class FollowedCoinsDaoTest {
    @Test
    fun sixthDistinctCoinIsRejected() = runBlocking {
        val dao = MemoryDao()
        repeat(5) { assertTrue(dao.follow(coin("coin-$it"), limit = 5)) }
        assertFalse(dao.follow(coin("sixth"), limit = 5))
        assertEquals(5, dao.count())
    }

    @Test
    fun followingAnExistingCoinAtTheLimitIsIdempotent() = runBlocking {
        val dao = MemoryDao()
        repeat(5) { dao.follow(coin("coin-$it"), limit = 5) }
        assertTrue(dao.follow(coin("coin-0"), limit = 5))
        assertEquals(5, dao.count())
    }

    @Test
    fun unfollowingFreesOneSlot() = runBlocking {
        val dao = MemoryDao()
        repeat(5) { dao.follow(coin("coin-$it"), limit = 5) }
        dao.unfollow("coin-0")
        assertTrue(dao.follow(coin("replacement"), limit = 5))
        assertFalse(dao.contains("coin-0"))
        assertEquals(5, dao.count())
    }

    private fun coin(id: String) = FollowedCoinEntity(id, id, "COIN", "", 0)

    // Exercise the real DAO's follow policy; replace only its SQL access for this unit test.
    private class MemoryDao : FollowedCoinsDao() {
        private val rows = mutableMapOf<String, FollowedCoinEntity>()
        override fun getFollowedCoins(): Flow<List<FollowedCoinEntity>> = flowOf(rows.values.toList())
        override fun isFollowing(coinId: String): Flow<Boolean> = flowOf(rows.containsKey(coinId))
        override suspend fun contains(coinId: String): Boolean = rows.containsKey(coinId)
        override suspend fun count(): Int = rows.size
        override suspend fun insert(coin: FollowedCoinEntity) { rows.putIfAbsent(coin.coinId, coin) }
        override suspend fun unfollow(coinId: String) { rows.remove(coinId) }
    }
}
