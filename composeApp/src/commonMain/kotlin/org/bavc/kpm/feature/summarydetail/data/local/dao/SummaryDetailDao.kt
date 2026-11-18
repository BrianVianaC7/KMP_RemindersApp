package org.bavc.kpm.feature.summarydetail.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.feature.summarydetail.data.local.entities.SummaryDetailEntity
import org.bavc.kpm.feature.summarydetail.data.local.entities.SummaryCoinEntity
import org.bavc.kpm.feature.summarydetail.data.local.entities.SummaryDetailWithCoins

@Dao
abstract class SummaryDetailDao {
    @Transaction
    @Query("SELECT * FROM SummaryDetailEntity WHERE summaryId = :summaryId")
    abstract fun getSummaryDetail(summaryId: String): Flow<SummaryDetailWithCoins?>

    @Transaction
    @Query("SELECT * FROM SummaryDetailEntity WHERE summaryId IN (SELECT summaryId FROM SummaryCoinEntity WHERE coinId = :coinId) ORDER BY createdAtEpochSeconds DESC, summaryId DESC LIMIT 1")
    abstract fun getLatestForCoin(coinId: String): Flow<SummaryDetailWithCoins?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertDetail(detail: SummaryDetailEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertCoins(coins: List<SummaryCoinEntity>)

    @Transaction
    open suspend fun insert(detail: SummaryDetailEntity, coins: List<SummaryCoinEntity>) {
        insertDetail(detail)
        insertCoins(coins)
    }
}
