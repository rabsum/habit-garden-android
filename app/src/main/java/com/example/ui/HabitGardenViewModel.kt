package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppearancePreferences
import com.example.data.local.HabitGardenDatabase
import com.example.data.local.HabitRepository
import com.example.data.local.ThemeMode
import com.example.data.local.ThemePreferencesRepository
import com.example.domain.GardenDate
import com.example.domain.HabitItem
import com.example.domain.PlantHealth
import com.example.domain.PlantSpecies
import com.example.domain.PotStyle
import com.example.notifications.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class GardenFilter(val label: String) {
  ALL("All Plants"),
  NEEDS_WATER("Needs Water"),
  THRIVING("Watered Today"),
}

data class GardenUiState(
  val habits: List<HabitItem> = emptyList(),
  val filter: GardenFilter = GardenFilter.ALL,
  val todayEpochDay: Long = GardenDate.todayEpochDay(),
  val isLoading: Boolean = true,
  val appearance: AppearancePreferences = AppearancePreferences(),
) {
  val completedTodayCount: Int
    get() = habits.count { it.stats.completedToday }

  val thirstyOrWiltedCount: Int
    get() = habits.count {
      it.stats.health == PlantHealth.THIRSTY || it.stats.health == PlantHealth.WILTED
    }

  val filteredHabits: List<HabitItem>
    get() = when (filter) {
      GardenFilter.ALL -> habits
      GardenFilter.NEEDS_WATER -> habits.filter { !it.stats.completedToday }
      GardenFilter.THRIVING -> habits.filter { it.stats.completedToday }
    }
}

class HabitGardenViewModel(application: Application) : AndroidViewModel(application) {

  private val reminderScheduler = ReminderScheduler(application)
  private val repository = HabitRepository(
    habitDao = HabitGardenDatabase.getInstance(application).habitDao(),
    reminderController = reminderScheduler,
  )
  private val themePreferences = ThemePreferencesRepository(application)

  private val selectedFilter = MutableStateFlow(GardenFilter.ALL)
  private val todayEpochDayFlow = MutableStateFlow(GardenDate.todayEpochDay())

  val uiState: StateFlow<GardenUiState> = combine(
    repository.observeHabits(),
    selectedFilter,
    todayEpochDayFlow,
    themePreferences.appearanceFlow,
  ) { habits, filter, today, appearance ->
    GardenUiState(
      habits = habits,
      filter = filter,
      todayEpochDay = today,
      isLoading = false,
      appearance = appearance,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000),
    initialValue = GardenUiState(),
  )

  fun refreshToday() {
    todayEpochDayFlow.value = GardenDate.todayEpochDay()
  }

  fun setFilter(filter: GardenFilter) {
    selectedFilter.value = filter
  }

  fun toggleHabitCompletion(habitId: Long, epochDay: Long = todayEpochDayFlow.value) {
    viewModelScope.launch {
      repository.toggleCompletion(habitId = habitId, epochDay = epochDay)
    }
  }

  fun saveHabit(
    editingHabitId: Long?,
    name: String,
    description: String,
    species: PlantSpecies,
    potStyle: PotStyle,
    reminderEnabled: Boolean,
    reminderHour: Int,
    reminderMinute: Int,
  ) {
    if (name.isBlank()) return
    viewModelScope.launch {
      if (editingHabitId == null) {
        repository.createHabit(
          name = name,
          description = description,
          species = species,
          potStyle = potStyle,
          reminderEnabled = reminderEnabled,
          reminderHour = reminderHour,
          reminderMinute = reminderMinute,
        )
      } else {
        repository.updateHabit(
          id = editingHabitId,
          name = name,
          description = description,
          species = species,
          potStyle = potStyle,
          reminderEnabled = reminderEnabled,
          reminderHour = reminderHour,
          reminderMinute = reminderMinute,
        )
      }
    }
  }

  fun deleteHabit(habitId: Long) {
    viewModelScope.launch {
      repository.deleteHabit(habitId)
    }
  }

  fun sendTestReminder(habitId: Long) {
    viewModelScope.launch {
      repository.sendTestNotification(habitId)
    }
  }

  fun setThemeMode(mode: ThemeMode) {
    viewModelScope.launch {
      themePreferences.setThemeMode(mode)
    }
  }

  fun setDynamicColor(enabled: Boolean) {
    viewModelScope.launch {
      themePreferences.setDynamicColor(enabled)
    }
  }
}
