package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "habits")
data class HabitEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val name: String,
  val description: String = "",
  val plantType: String,
  val potStyle: String,
  val reminderEnabled: Boolean = false,
  val reminderHour: Int = 9,
  val reminderMinute: Int = 0,
  val createdEpochDay: Long,
)
