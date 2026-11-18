package org.bavc.kpm.summarydetail.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.summarydetail.data.local.entities.SummaryDetailEntity
import org.bavc.kpm.summarydetail.data.local.entities.SummaryCoinEntity
import org.bavc.kpm.summarydetail.data.local.entities.SummaryDetailWithCoins

@Dao
abstract class SummaryDetailDao {
    @Transaction
    @Query("SELECT * FROM SummaryDetailEntity WHERE summaryId = :summaryId")
    abstract fun getSummaryDetail(summaryId: String): Flow<SummaryDetailWithCoins?>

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
