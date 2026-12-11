package org.bavc.kpm.core.data.database.migration

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

object RemovePortfolioTablesMigration : Migration(7, 8) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS PortfolioCoinEntity")
        connection.execSQL("DROP TABLE IF EXISTS UserBalanceEntity")
    }
}
