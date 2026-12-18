package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [HabitEntity::class, HabitCompletionEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class HabitGardenDatabase : RoomDatabase() {
  abstract fun habitDao(): HabitDao

  companion object {
    @Volatile private var instance: HabitGardenDatabase? = null

    fun getInstance(context: Context): HabitGardenDatabase {
      return instance ?: synchronized(this) {
        instance ?: Room.databaseBuilder(
          context.applicationContext,
          HabitGardenDatabase::class.java,
          "habit_garden.db",
        ).build().also { instance = it }
      }
    }

    fun createInMemory(context: Context): HabitGardenDatabase {
      return Room.inMemoryDatabaseBuilder(
        context.applicationContext,
        HabitGardenDatabase::class.java,
      ).allowMainThreadQueries().build()
    }
  }
}
