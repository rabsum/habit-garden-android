package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {

  @Transaction
  @Query("SELECT * FROM habits ORDER BY id ASC")
  fun observeHabitsWithCompletions(): Flow<List<HabitWithCompletions>>

  @Transaction
  @Query("SELECT * FROM habits ORDER BY id ASC")
  suspend fun getHabitsWithCompletionsSync(): List<HabitWithCompletions>

  @Query("SELECT * FROM habits WHERE id = :habitId LIMIT 1")
  suspend fun getHabitByIdSync(habitId: Long): HabitEntity?

  @Query("SELECT EXISTS(SELECT 1 FROM habit_completions WHERE habitId = :habitId AND epochDay = :epochDay)")
  suspend fun isCompletedOnDaySync(habitId: Long, epochDay: Long): Boolean

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertHabit(habit: HabitEntity): Long

  @Update
  suspend fun updateHabit(habit: HabitEntity)

  @Query("DELETE FROM habits WHERE id = :habitId")
  suspend fun deleteHabitById(habitId: Long)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertCompletion(completion: HabitCompletionEntity)

  @Query("DELETE FROM habit_completions WHERE habitId = :habitId AND epochDay = :epochDay")
  suspend fun deleteCompletion(habitId: Long, epochDay: Long)
}
