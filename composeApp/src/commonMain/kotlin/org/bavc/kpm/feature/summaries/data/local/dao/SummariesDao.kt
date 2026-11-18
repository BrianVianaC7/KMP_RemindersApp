package org.bavc.kpm.feature.summaries.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import org.bavc.kpm.feature.summaries.data.local.entities.SummaryEntity

@Dao
interface SummariesDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(summaries: List<SummaryEntity>)

    @Query("SELECT * FROM SummaryEntity ORDER BY createdAtEpochSeconds DESC, id DESC")
    fun getSummaries(): Flow<List<SummaryEntity>>
}
