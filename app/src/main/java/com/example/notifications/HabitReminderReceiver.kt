package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.local.HabitCompletionEntity
import com.example.data.local.HabitGardenDatabase
import com.example.domain.GardenDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HabitReminderReceiver : BroadcastReceiver() {

  override fun onReceive(context: Context, intent: Intent) {
    val action = intent.action ?: return
    val pendingResult = goAsync()
    val appContext = context.applicationContext
    val scheduler = ReminderScheduler(appContext)
    val dao = HabitGardenDatabase.getInstance(appContext).habitDao()

    CoroutineScope(Dispatchers.IO).launch {
      try {
        when (action) {
          ReminderScheduler.ACTION_REMIND -> {
            val habitId = intent.getLongExtra(ReminderScheduler.EXTRA_HABIT_ID, -1L)
            if (habitId > 0L) {
              val habit = dao.getHabitByIdSync(habitId)
              if (habit != null && habit.reminderEnabled) {
                val today = GardenDate.todayEpochDay()
                val alreadyDone = dao.isCompletedOnDaySync(habitId, today)
                if (!alreadyDone) {
                  scheduler.showReminderNotification(habit)
                }
                scheduler.scheduleNextDayReminder(habit)
              }
            }
          }

          ReminderScheduler.ACTION_COMPLETE_HABIT -> {
            val habitId = intent.getLongExtra(ReminderScheduler.EXTRA_HABIT_ID, -1L)
            if (habitId > 0L) {
              val today = GardenDate.todayEpochDay()
              dao.insertCompletion(
                HabitCompletionEntity(
                  habitId = habitId,
                  epochDay = today,
                )
              )
              scheduler.cancelNotification(habitId)
            }
          }

          Intent.ACTION_BOOT_COMPLETED,
          Intent.ACTION_TIME_CHANGED,
          Intent.ACTION_TIMEZONE_CHANGED -> {
            val allHabits = dao.getHabitsWithCompletionsSync()
            allHabits.forEach { item ->
              if (item.habit.reminderEnabled) {
                scheduler.scheduleReminder(item.habit)
              }
            }
          }
        }
      } finally {
        pendingResult.finish()
      }
    }
  }
}
