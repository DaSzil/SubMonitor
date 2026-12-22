package com.szil.submonitor

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.szil.submonitor.data.local.CostSnapshotDao
import com.szil.submonitor.data.local.SubscriptionDao
import com.szil.submonitor.data.local.SubscriptionEntity
import com.szil.submonitor.data.local.CostSnapshotEntity


val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS cost_snapshots (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                weekStartDate INTEGER NOT NULL,
                totalMonthlyCost REAL NOT NULL,
                currency TEXT NOT NULL,
                hoursWorkedPerMonth REAL NOT NULL
            )
            """.trimIndent()
        )
    }
}


@Database(entities = [SubscriptionEntity::class, CostSnapshotEntity::class], version = 4, exportSchema = true)
abstract class AppDatabase : RoomDatabase() {
    abstract fun subscriptionDao(): SubscriptionDao
    abstract fun costSnapshotDao(): CostSnapshotDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "submonitor_database"
                )
                    .fallbackToDestructiveMigrationFrom(2)
                    .addMigrations(MIGRATION_3_4)
                    .build().also { INSTANCE = it }
            }
        }
    }
}