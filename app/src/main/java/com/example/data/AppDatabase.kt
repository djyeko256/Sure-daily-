package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [BettingTipEntity::class], version = 3, exportSchema = false)
@TypeConverters(BettingTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {
  abstract fun bettingTipDao(): BettingTipDao

  companion object {
    @Volatile private var INSTANCE: AppDatabase? = null

    fun getInstance(context: Context): AppDatabase {
      return INSTANCE
        ?: synchronized(this) {
          val instance =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "apex_odds_db",
              )
              .fallbackToDestructiveMigration(true)
              .build()
          INSTANCE = instance
          instance
        }
    }
  }
}
