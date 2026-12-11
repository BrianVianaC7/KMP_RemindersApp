package org.bavc.kpm.core.data.database

import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.cinterop.ExperimentalForeignApi
import org.bavc.kpm.core.data.database.PortfolioDatabase
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSHomeDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
fun getPortfolioDatabaseBuilder(): RoomDatabase.Builder<PortfolioDatabase> {
    val support = NSSearchPathForDirectoriesInDomains(NSApplicationSupportDirectory, NSUserDomainMask, true)
        .first() as String
    val directory = "$support/TobixDatabase"
    val files = NSFileManager.defaultManager
    val legacy = NSHomeDirectory() + "/portfolio.db"
    val database = "$directory/portfolio.db"
    if (!files.fileExistsAtPath(database) && files.fileExistsAtPath(legacy)) {
        // Publish the old database and its WAL together; retain the originals until migration succeeds.
        val staging = "$directory.legacy-import"
        if (files.fileExistsAtPath(staging)) {
            check(files.removeItemAtPath(staging, error = null)) { "Unable to reset database import" }
        }
        check(files.createDirectoryAtPath(staging, true, null, null)) { "Unable to create database import directory" }
        for (suffix in listOf("", "-wal")) {
            val source = legacy + suffix
            if (files.fileExistsAtPath(source)) {
                check(files.copyItemAtPath(source, "$staging/portfolio.db$suffix", error = null)) {
                    "Unable to copy existing database"
                }
            }
        }
        if (files.fileExistsAtPath(directory)) {
            check(files.contentsOfDirectoryAtPath(directory, error = null)?.isEmpty() == true) {
                "Database destination is not empty"
            }
            check(files.removeItemAtPath(directory, error = null)) { "Unable to prepare database destination" }
        }
        check(files.moveItemAtPath(staging, directory, error = null)) { "Unable to finish database import" }
    } else {
        check(files.createDirectoryAtPath(directory, true, null, null)) { "Unable to create database directory" }
    }
    return Room.databaseBuilder<PortfolioDatabase>(name = database)
}
