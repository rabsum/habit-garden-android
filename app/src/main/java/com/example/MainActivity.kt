package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Yard
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Yard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.ThemeMode
import com.example.notifications.ReminderScheduler
import com.example.ui.HabitGardenViewModel
import com.example.ui.screens.CalendarStatsScreen
import com.example.ui.screens.GardenScreen
import com.example.ui.screens.HabitDetailScreen
import com.example.ui.screens.HabitEditorScreen
import com.example.ui.screens.SettingsDialog
import com.example.ui.theme.HabitGardenTheme

private enum class MainTab(val label: String) {
  GARDEN("Garden"),
  CALENDAR("Calendar"),
}

class MainActivity : ComponentActivity() {

  private val deepLinkHabitId = mutableStateOf<Long?>(null)

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    extractHabitExtra(intent)

    setContent {
      val viewModel: HabitGardenViewModel = viewModel()
      val uiState by viewModel.uiState.collectAsStateWithLifecycle()

      val darkTheme = when (uiState.appearance.themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
      }

      HabitGardenTheme(
        darkTheme = darkTheme,
        dynamicColor = uiState.appearance.dynamicColor,
      ) {
        HabitGardenApp(
          viewModel = viewModel,
          deepLinkHabitId = deepLinkHabitId.value,
          onConsumedDeepLink = { deepLinkHabitId.value = null },
        )
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    extractHabitExtra(intent)
  }

  private fun extractHabitExtra(intent: Intent?) {
    val id = intent?.getLongExtra(ReminderScheduler.EXTRA_HABIT_ID, -1L) ?: -1L
    if (id > 0L) {
      deepLinkHabitId.value = id
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitGardenApp(
  viewModel: HabitGardenViewModel,
  deepLinkHabitId: Long? = null,
  onConsumedDeepLink: () -> Unit = {},
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  var activeTab by rememberSaveable { mutableStateOf(MainTab.GARDEN) }
  var selectedHabitId by rememberSaveable { mutableStateOf<Long?>(null) }
  var isEditorOpen by rememberSaveable { mutableStateOf(false) }
  var editingHabitId by rememberSaveable { mutableStateOf<Long?>(null) }
  var showSettings by rememberSaveable { mutableStateOf(false) }

  LaunchedEffect(deepLinkHabitId) {
    if (deepLinkHabitId != null) {
      selectedHabitId = deepLinkHabitId
      onConsumedDeepLink()
    }
  }

  val selectedHabit = remember(uiState.habits, selectedHabitId) {
    uiState.habits.firstOrNull { it.id == selectedHabitId }
  }
  val editingHabit = remember(uiState.habits, editingHabitId) {
    uiState.habits.firstOrNull { it.id == editingHabitId }
  }

  when {
    isEditorOpen -> {
      HabitEditorScreen(
        existingHabit = editingHabit,
        onDismiss = {
          isEditorOpen = false
          editingHabitId = null
        },
        onSave = { name, desc, species, pot, remEnabled, remHour, remMin ->
          viewModel.saveHabit(
            editingHabitId = editingHabitId,
            name = name,
            description = desc,
            species = species,
            potStyle = pot,
            reminderEnabled = remEnabled,
            reminderHour = remHour,
            reminderMinute = remMin,
          )
          isEditorOpen = false
          editingHabitId = null
        },
      )
    }

    selectedHabit != null -> {
      HabitDetailScreen(
        habit = selectedHabit,
        todayEpochDay = uiState.todayEpochDay,
        onBack = { selectedHabitId = null },
        onToggleToday = { viewModel.toggleHabitCompletion(selectedHabit.id) },
        onToggleDate = { day -> viewModel.toggleHabitCompletion(selectedHabit.id, day) },
        onEdit = {
          editingHabitId = selectedHabit.id
          isEditorOpen = true
        },
        onDelete = {
          val idToDelete = selectedHabit.id
          selectedHabitId = null
          viewModel.deleteHabit(idToDelete)
        },
        onTestReminder = { viewModel.sendTestReminder(selectedHabit.id) },
      )
    }

    else -> {
      BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Row(modifier = Modifier.fillMaxSize()) {
          if (useRail) {
            NavigationRail {
              NavigationRailItem(
                selected = activeTab == MainTab.GARDEN,
                onClick = { activeTab = MainTab.GARDEN },
                icon = {
                  Icon(
                    imageVector = if (activeTab == MainTab.GARDEN) Icons.Rounded.Yard else Icons.Outlined.Yard,
                    contentDescription = MainTab.GARDEN.label,
                  )
                },
                label = { Text(MainTab.GARDEN.label) },
                modifier = Modifier.testTag("nav_garden"),
              )
              NavigationRailItem(
                selected = activeTab == MainTab.CALENDAR,
                onClick = { activeTab = MainTab.CALENDAR },
                icon = {
                  Icon(
                    imageVector = if (activeTab == MainTab.CALENDAR) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth,
                    contentDescription = MainTab.CALENDAR.label,
                  )
                },
                label = { Text(MainTab.CALENDAR.label) },
                modifier = Modifier.testTag("nav_calendar"),
              )
            }
          }

          Scaffold(
            modifier = Modifier.weight(1f),
            topBar = {
              TopAppBar(
                title = {
                  Text(
                    text = if (activeTab == MainTab.GARDEN) "Habit Garden" else "Garden Calendar",
                    style = MaterialTheme.typography.headlineMedium,
                  )
                },
                actions = {
                  IconButton(
                    onClick = { showSettings = true },
                    modifier = Modifier.testTag("settings_button"),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.Tune,
                      contentDescription = "Appearance settings",
                    )
                  }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                  containerColor = MaterialTheme.colorScheme.background,
                ),
              )
            },
            floatingActionButton = {
              if (activeTab == MainTab.GARDEN) {
                FloatingActionButton(
                  onClick = {
                    editingHabitId = null
                    isEditorOpen = true
                  },
                  containerColor = MaterialTheme.colorScheme.primary,
                  contentColor = MaterialTheme.colorScheme.onPrimary,
                  modifier = Modifier.testTag("add_habit_fab"),
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Plant new habit",
                  )
                }
              }
            },
            bottomBar = {
              if (!useRail) {
                NavigationBar {
                  NavigationBarItem(
                    selected = activeTab == MainTab.GARDEN,
                    onClick = { activeTab = MainTab.GARDEN },
                    icon = {
                      Icon(
                        imageVector = if (activeTab == MainTab.GARDEN) Icons.Rounded.Yard else Icons.Outlined.Yard,
                        contentDescription = null,
                      )
                    },
                    label = { Text(MainTab.GARDEN.label) },
                    modifier = Modifier.testTag("nav_garden"),
                  )
                  NavigationBarItem(
                    selected = activeTab == MainTab.CALENDAR,
                    onClick = { activeTab = MainTab.CALENDAR },
                    icon = {
                      Icon(
                        imageVector = if (activeTab == MainTab.CALENDAR) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth,
                        contentDescription = null,
                      )
                    },
                    label = { Text(MainTab.CALENDAR.label) },
                    modifier = Modifier.testTag("nav_calendar"),
                  )
                }
              }
            },
          ) { innerPadding ->
            AnimatedContent(
              targetState = activeTab,
              modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
              label = "mainTabContent",
            ) { tab ->
              when (tab) {
                MainTab.GARDEN -> GardenScreen(
                  uiState = uiState,
                  onSelectFilter = viewModel::setFilter,
                  onToggleHabit = { id -> viewModel.toggleHabitCompletion(id) },
                  onOpenHabit = { id -> selectedHabitId = id },
                  onAddHabit = {
                    editingHabitId = null
                    isEditorOpen = true
                  },
                )

                MainTab.CALENDAR -> CalendarStatsScreen(
                  uiState = uiState,
                  onOpenHabit = { id -> selectedHabitId = id },
                )
              }
            }
          }
        }
      }
    }
  }

  if (showSettings) {
    SettingsDialog(
      appearance = uiState.appearance,
      onSelectThemeMode = viewModel::setThemeMode,
      onToggleDynamicColor = viewModel::setDynamicColor,
      onDismiss = { showSettings = false },
    )
  }
}
