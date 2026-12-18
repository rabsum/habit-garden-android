package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.HabitEntity
import com.example.domain.PlantSpecies
import java.util.Calendar

interface ReminderController {
  fun scheduleReminder(habit: HabitEntity)
  fun cancelReminder(habitId: Long)
  fun showReminderNotification(habit: HabitEntity)
  fun cancelNotification(habitId: Long)
}

class ReminderScheduler(private val context: Context) : ReminderController {

  companion object {
    const val CHANNEL_ID = "habit_garden_reminders"
    const val ACTION_REMIND = "com.example.habitgarden.ACTION_REMIND"
    const val ACTION_COMPLETE_HABIT = "com.example.habitgarden.ACTION_COMPLETE_HABIT"
    const val EXTRA_HABIT_ID = "extra_habit_id"

    fun hasNotificationPermission(context: Context): Boolean {
      return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
          context,
          Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
      } else {
        true
      }
    }
  }

  fun ensureNotificationChannel() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      if (manager.getNotificationChannel(CHANNEL_ID) == null) {
        val channel = NotificationChannel(
          CHANNEL_ID,
          context.getString(R.string.notification_channel_name),
          NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
          description = context.getString(R.string.notification_channel_description)
        }
        manager.createNotificationChannel(channel)
      }
    }
  }

  override fun scheduleReminder(habit: HabitEntity) {
    if (!habit.reminderEnabled || habit.id <= 0L) {
      cancelReminder(habit.id)
      return
    }
    ensureNotificationChannel()

    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val pendingIntent = buildAlarmPendingIntent(habit.id)
    val triggerAtMillis = nextTriggerTimeMillis(habit.reminderHour, habit.reminderMinute)

    alarmManager.setAndAllowWhileIdle(
      AlarmManager.RTC_WAKEUP,
      triggerAtMillis,
      pendingIntent,
    )
  }

  fun scheduleNextDayReminder(habit: HabitEntity) {
    if (!habit.reminderEnabled || habit.id <= 0L) return
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val pendingIntent = buildAlarmPendingIntent(habit.id)
    val cal = Calendar.getInstance().apply {
      add(Calendar.DAY_OF_YEAR, 1)
      set(Calendar.HOUR_OF_DAY, habit.reminderHour)
      set(Calendar.MINUTE, habit.reminderMinute)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
    alarmManager.setAndAllowWhileIdle(
      AlarmManager.RTC_WAKEUP,
      cal.timeInMillis,
      pendingIntent,
    )
  }

  override fun cancelReminder(habitId: Long) {
    if (habitId <= 0L) return
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val intent = Intent(context, HabitReminderReceiver::class.java).apply {
      action = ACTION_REMIND
    }
    val pendingIntent = PendingIntent.getBroadcast(
      context,
      habitId.toInt(),
      intent,
      PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
    )
    if (pendingIntent != null) {
      alarmManager.cancel(pendingIntent)
      pendingIntent.cancel()
    }
  }

  override fun showReminderNotification(habit: HabitEntity) {
    if (!hasNotificationPermission(context)) return
    ensureNotificationChannel()

    val species = PlantSpecies.fromKey(habit.plantType)
    val openIntent = Intent(context, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      putExtra(EXTRA_HABIT_ID, habit.id)
    }
    val openPendingIntent = PendingIntent.getActivity(
      context,
      habit.id.toInt(),
      openIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    val waterIntent = Intent(context, HabitReminderReceiver::class.java).apply {
      action = ACTION_COMPLETE_HABIT
      putExtra(EXTRA_HABIT_ID, habit.id)
    }
    val waterPendingIntent = PendingIntent.getBroadcast(
      context,
      (habit.id.toInt() * 31) + 7,
      waterIntent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
      .setSmallIcon(R.drawable.ic_notification_sprout)
      .setContentTitle("Water ${habit.name}")
      .setContentText("Check in today to keep your ${species.displayName} thriving.")
      .setPriority(NotificationCompat.PRIORITY_DEFAULT)
      .setAutoCancel(true)
      .setContentIntent(openPendingIntent)
      .addAction(
        R.drawable.ic_notification_sprout,
        "Water Now",
        waterPendingIntent,
      )
      .build()

    NotificationManagerCompat.from(context).notify(habit.id.toInt(), notification)
  }

  override fun cancelNotification(habitId: Long) {
    NotificationManagerCompat.from(context).cancel(habitId.toInt())
  }

  private fun buildAlarmPendingIntent(habitId: Long): PendingIntent {
    val intent = Intent(context, HabitReminderReceiver::class.java).apply {
      action = ACTION_REMIND
      putExtra(EXTRA_HABIT_ID, habitId)
    }
    return PendingIntent.getBroadcast(
      context,
      habitId.toInt(),
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }

  private fun nextTriggerTimeMillis(hour: Int, minute: Int): Long {
    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply {
      set(Calendar.HOUR_OF_DAY, hour)
      set(Calendar.MINUTE, minute)
      set(Calendar.SECOND, 0)
      set(Calendar.MILLISECOND, 0)
    }
    if (target.timeInMillis <= now.timeInMillis) {
      target.add(Calendar.DAY_OF_YEAR, 1)
    }
    return target.timeInMillis
  }
}
