package org.bavc.kpm.core.data.database

import org.bavc.kpm.summarydetail.data.local.dao.SummaryDetailDao
import org.bavc.kpm.summarydetail.data.local.entities.SummaryDetailEntity
import org.bavc.kpm.summarydetail.data.local.entities.SummaryCoinEntity
import androidx.room.AutoMigration
import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import org.bavc.kpm.portfolio.data.local.dao.PortfolioDao
import org.bavc.kpm.portfolio.data.local.dao.UserBalanceDao
import org.bavc.kpm.portfolio.data.local.entities.PortfolioCoinEntity
import org.bavc.kpm.portfolio.data.local.entities.UserBalanceEntity

import org.bavc.kpm.summaries.data.local.dao.SummariesDao
import org.bavc.kpm.summaries.data.local.entities.SummaryEntity

@Database(
    entities = [PortfolioCoinEntity::class, UserBalanceEntity::class, SummaryEntity::class, SummaryDetailEntity::class, SummaryCoinEntity::class],
    version = 4,
    autoMigrations = [AutoMigration(from = 2, to = 3), AutoMigration(from = 3, to = 4)],
)
@ConstructedBy(PortfolioDatabaseCreator::class)
abstract class PortfolioDatabase : RoomDatabase() {
    abstract fun summaryDetailDao(): SummaryDetailDao

    abstract fun summariesDao(): SummariesDao

    abstract fun portfolioDao(): PortfolioDao

    abstract fun userBalanceDao(): UserBalanceDao
}