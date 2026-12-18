package com.example.data.local

import com.example.domain.GardenDate
import com.example.domain.HabitGardenCalculator
import com.example.domain.HabitItem
import com.example.domain.PlantSpecies
import com.example.domain.PotStyle
import com.example.notifications.ReminderController
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HabitRepository(
  private val habitDao: HabitDao,
  private val reminderController: ReminderController? = null,
  private val todayProvider: () -> Long = { GardenDate.todayEpochDay() },
) {

  fun observeHabits(): Flow<List<HabitItem>> {
    return habitDao.observeHabitsWithCompletions().map { list ->
      val today = todayProvider()
      list.map { relation ->
        relation.toDomain(today)
      }
    }
  }

  suspend fun createHabit(
    name: String,
    description: String,
    species: PlantSpecies,
    potStyle: PotStyle,
    reminderEnabled: Boolean,
    reminderHour: Int,
    reminderMinute: Int,
  ): Long {
    val entity = HabitEntity(
      name = name.trim(),
      description = description.trim(),
      plantType = species.name,
      potStyle = potStyle.name,
      reminderEnabled = reminderEnabled,
      reminderHour = reminderHour,
      reminderMinute = reminderMinute,
      createdEpochDay = todayProvider(),
    )
    val id = habitDao.insertHabit(entity)
    val saved = entity.copy(id = id)
    if (reminderEnabled) {
      reminderController?.scheduleReminder(saved)
    }
    return id
  }

  suspend fun updateHabit(
    id: Long,
    name: String,
    description: String,
    species: PlantSpecies,
    potStyle: PotStyle,
    reminderEnabled: Boolean,
    reminderHour: Int,
    reminderMinute: Int,
  ) {
    val existing = habitDao.getHabitByIdSync(id) ?: return
    val updated = existing.copy(
      name = name.trim(),
      description = description.trim(),
      plantType = species.name,
      potStyle = potStyle.name,
      reminderEnabled = reminderEnabled,
      reminderHour = reminderHour,
      reminderMinute = reminderMinute,
    )
    habitDao.updateHabit(updated)
    if (reminderEnabled) {
      reminderController?.scheduleReminder(updated)
    } else {
      reminderController?.cancelReminder(id)
    }
  }

  suspend fun deleteHabit(id: Long) {
    reminderController?.cancelReminder(id)
    reminderController?.cancelNotification(id)
    habitDao.deleteHabitById(id)
  }

  suspend fun toggleCompletion(habitId: Long, epochDay: Long = todayProvider()): Boolean {
    val alreadyCompleted = habitDao.isCompletedOnDaySync(habitId, epochDay)
    return if (alreadyCompleted) {
      habitDao.deleteCompletion(habitId, epochDay)
      false
    } else {
      habitDao.insertCompletion(
        HabitCompletionEntity(
          habitId = habitId,
          epochDay = epochDay,
        )
      )
      if (epochDay == todayProvider()) {
        reminderController?.cancelNotification(habitId)
      }
      true
    }
  }

  suspend fun sendTestNotification(habitId: Long) {
    val habit = habitDao.getHabitByIdSync(habitId) ?: return
    reminderController?.showReminderNotification(habit)
  }

  private fun HabitWithCompletions.toDomain(todayEpochDay: Long): HabitItem {
    val completionDays = completions.mapTo(HashSet()) { it.epochDay }
    val stats = HabitGardenCalculator.computeStats(
      completionDays = completionDays,
      todayEpochDay = todayEpochDay,
    )
    return HabitItem(
      id = habit.id,
      name = habit.name,
      description = habit.description,
      species = PlantSpecies.fromKey(habit.plantType),
      potStyle = PotStyle.fromKey(habit.potStyle),
      reminderEnabled = habit.reminderEnabled,
      reminderHour = habit.reminderHour,
      reminderMinute = habit.reminderMinute,
      createdEpochDay = habit.createdEpochDay,
      completionDays = completionDays,
      stats = stats,
    )
  }
}
