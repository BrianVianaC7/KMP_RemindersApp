package org.bavc.kpm.core.data.database

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import org.bavc.kpm.portfolio.data.local.dao.PortfolioDao
import org.bavc.kpm.portfolio.data.local.entities.PortfolioCoinEntity
import org.bavc.kpm.portfolio.data.local.entities.UserBalanceEntity

@Database(entities = [PortfolioCoinEntity::class, UserBalanceEntity::class], version = 2)
@ConstructedBy(PortfolioDatabaseCreator::class)
abstract class PortfolioDatabase : RoomDatabase() {
    abstract fun portfolioDao(): PortfolioDao
}