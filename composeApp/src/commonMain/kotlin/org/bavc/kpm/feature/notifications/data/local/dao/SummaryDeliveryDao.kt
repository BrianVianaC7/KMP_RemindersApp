package org.bavc.kpm.feature.notifications.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import org.bavc.kpm.feature.notifications.data.local.entities.SummaryDeliveryEntity
import org.bavc.kpm.feature.notifications.data.local.entities.SummaryScheduleEntity
import org.bavc.kpm.feature.summaries.data.local.entities.SummaryEntity
import org.bavc.kpm.feature.summarydetail.data.local.entities.SummaryDetailEntity
import org.bavc.kpm.feature.summarydetail.data.local.entities.SummaryCoinEntity

@Dao
abstract class SummaryDeliveryDao {
    @Query("SELECT * FROM SummaryDeliveryEntity WHERE status = 'READY' AND notifiedAt IS NULL ORDER BY readyAt ASC, summaryId ASC")
    abstract suspend fun getPending(): List<SummaryDeliveryEntity>

    @Query("SELECT lastCompletedAt FROM SummaryScheduleEntity WHERE id = 1")
    abstract suspend fun getLastCompletedAt(): Long?

    @Upsert
    abstract suspend fun markCompleted(schedule: SummaryScheduleEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM SummaryDeliveryEntity WHERE summaryId = :summaryId AND notifiedAt IS NOT NULL)")
    abstract suspend fun isNotified(summaryId: String): Boolean

    @Query("UPDATE SummaryDeliveryEntity SET notifiedAt = :at WHERE summaryId = :summaryId AND notifiedAt IS NULL")
    abstract suspend fun markNotified(summaryId: String, at: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertSummary(summary: SummaryEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertDetail(detail: SummaryDetailEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertCoins(coins: List<SummaryCoinEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertDelivery(delivery: SummaryDeliveryEntity)

    @Transaction
    open suspend fun saveReady(
        summary: SummaryEntity,
        detail: SummaryDetailEntity,
        coins: List<SummaryCoinEntity>,
        delivery: SummaryDeliveryEntity,
    ) {
        require(summary.id == detail.summaryId && summary.id == delivery.summaryId)
        require(summary.coinCount == coins.size && coins.all { it.summaryId == summary.id })
        insertSummary(summary)
        insertDetail(detail)
        insertCoins(coins)
        insertDelivery(delivery)
    }
}
