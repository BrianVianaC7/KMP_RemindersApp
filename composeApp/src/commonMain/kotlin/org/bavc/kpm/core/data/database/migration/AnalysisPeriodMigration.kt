package org.bavc.kpm.core.data.database.migration

import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

object AnalysisPeriodMigration : Migration(6, 7) {
    override fun migrate(connection: SQLiteConnection) {
        connection.execSQL("ALTER TABLE SummaryCoinEntity RENAME COLUMN change4h TO periodChange")
        connection.execSQL("ALTER TABLE SummaryDetailEntity ADD COLUMN analysisPeriodHours INTEGER NOT NULL DEFAULT 4")
    }
}
