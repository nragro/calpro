package com.bengalbytes.calpro.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TapeEntryEntity::class,
        TaskEntity::class,
        CurrencyRateEntity::class,
        SavedSolutionEntity::class,
        FieldProfileEntity::class,
        FarmLogEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class CalProDatabase : RoomDatabase() {
    abstract fun tapeEntryDao(): TapeEntryDao
    abstract fun taskDao(): TaskDao
    abstract fun currencyRateDao(): CurrencyRateDao
    abstract fun savedSolutionDao(): SavedSolutionDao
    abstract fun fieldProfileDao(): FieldProfileDao
    abstract fun farmLogDao(): FarmLogDao

    companion object {
        @Volatile
        private var INSTANCE: CalProDatabase? = null

        fun getInstance(context: Context): CalProDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CalProDatabase::class.java,
                    "calpro_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
