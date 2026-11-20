package org.bavc.kpm.core.data.database

import org.bavc.kpm.feature.summarydetail.data.local.dao.SummaryDetailDao
import org.bavc.kpm.feature.summarydetail.data.local.entities.SummaryDetailEntity
import org.bavc.kpm.feature.summarydetail.data.local.entities.SummaryCoinEntity
import org.bavc.kpm.feature.followedcoins.data.local.dao.FollowedCoinsDao
import org.bavc.kpm.feature.followedcoins.data.local.entities.FollowedCoinEntity
import org.bavc.kpm.feature.notifications.data.local.dao.SummaryDeliveryDao
import org.bavc.kpm.feature.notifications.data.local.entities.SummaryDeliveryEntity
import org.bavc.kpm.feature.notifications.data.local.entities.SummaryScheduleEntity
import androidx.room.AutoMigration
import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import org.bavc.kpm.feature.portfolio.data.local.dao.PortfolioDao
import org.bavc.kpm.feature.portfolio.data.local.dao.UserBalanceDao
import org.bavc.kpm.feature.portfolio.data.local.entities.PortfolioCoinEntity
import org.bavc.kpm.feature.portfolio.data.local.entities.UserBalanceEntity

import org.bavc.kpm.feature.summaries.data.local.dao.SummariesDao
import org.bavc.kpm.feature.summaries.data.local.entities.SummaryEntity

@Database(
    entities = [PortfolioCoinEntity::class, UserBalanceEntity::class, SummaryEntity::class, SummaryDetailEntity::class, SummaryCoinEntity::class, FollowedCoinEntity::class, SummaryDeliveryEntity::class, SummaryScheduleEntity::class],
    version = 7,
    autoMigrations = [AutoMigration(from = 1, to = 2), AutoMigration(from = 2, to = 3), AutoMigration(from = 3, to = 4), AutoMigration(from = 4, to = 5), AutoMigration(from = 5, to = 6)],
)
@ConstructedBy(PortfolioDatabaseCreator::class)
abstract class PortfolioDatabase : RoomDatabase() {
    abstract fun summaryDeliveryDao(): SummaryDeliveryDao

    abstract fun followedCoinsDao(): FollowedCoinsDao

    abstract fun summaryDetailDao(): SummaryDetailDao

    abstract fun summariesDao(): SummariesDao

    abstract fun portfolioDao(): PortfolioDao

    abstract fun userBalanceDao(): UserBalanceDao
}