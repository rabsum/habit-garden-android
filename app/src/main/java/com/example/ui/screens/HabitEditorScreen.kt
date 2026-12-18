package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.GardenDate
import com.example.domain.GrowthStage
import com.example.domain.HabitItem
import com.example.domain.PlantHealth
import com.example.domain.PlantSpecies
import com.example.domain.PotStyle
import com.example.notifications.ReminderScheduler
import com.example.ui.components.PlantIllustration

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitEditorScreen(
  existingHabit: HabitItem?,
  onDismiss: () -> Unit,
  onSave: (
    name: String,
    description: String,
    species: PlantSpecies,
    potStyle: PotStyle,
    reminderEnabled: Boolean,
    reminderHour: Int,
    reminderMinute: Int,
  ) -> Unit,
) {
  BackHandler(onBack = onDismiss)

  val context = LocalContext.current
  var name by remember(existingHabit) { mutableStateOf(existingHabit?.name.orEmpty()) }
  var description by remember(existingHabit) { mutableStateOf(existingHabit?.description.orEmpty()) }
  var species by remember(existingHabit) { mutableStateOf(existingHabit?.species ?: PlantSpecies.MONSTERA) }
  var potStyle by remember(existingHabit) { mutableStateOf(existingHabit?.potStyle ?: PotStyle.TERRACOTTA) }
  var reminderEnabled by remember(existingHabit) { mutableStateOf(existingHabit?.reminderEnabled ?: false) }
  var reminderHour by remember(existingHabit) { mutableIntStateOf(existingHabit?.reminderHour ?: 9) }
  var reminderMinute by remember(existingHabit) { mutableIntStateOf(existingHabit?.reminderMinute ?: 0) }
  var showTimePicker by remember { mutableStateOf(false) }
  var permissionDeniedHint by remember { mutableStateOf(false) }

  val notificationPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission(),
  ) { granted ->
    if (granted) {
      reminderEnabled = true
      permissionDeniedHint = false
    } else {
      reminderEnabled = false
      permissionDeniedHint = true
    }
  }

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = if (existingHabit == null) "Plant a New Habit" else "Edit Habit",
            style = MaterialTheme.typography.titleLarge,
          )
        },
        navigationIcon = {
          IconButton(onClick = onDismiss) {
            Icon(
              imageVector = Icons.Rounded.Close,
              contentDescription = "Close editor",
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.background,
        ),
      )
    },
    bottomBar = {
      Surface(
        tonalElevation = 3.dp,
        color = MaterialTheme.colorScheme.surface,
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
          contentAlignment = Alignment.Center,
        ) {
          Button(
            onClick = {
              onSave(
                name,
                description,
                species,
                potStyle,
                reminderEnabled,
                reminderHour,
                reminderMinute,
              )
            },
            enabled = name.isNotBlank(),
            modifier = Modifier
              .widthIn(max = 560.dp)
              .fillMaxWidth()
              .height(52.dp)
              .testTag("save_habit_button"),
            shape = RoundedCornerShape(16.dp),
          ) {
            Text(
              text = if (existingHabit == null) "Plant in Garden" else "Save Changes",
              style = MaterialTheme.typography.labelLarge,
            )
          }
        }
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .widthIn(max = 600.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
      ) {
        // Live Botanical Preview Card
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
          ) {
            Box(
              modifier = Modifier
                .size(116.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
              contentAlignment = Alignment.Center,
            ) {
              PlantIllustration(
                species = species,
                potStyle = potStyle,
                stage = existingHabit?.stats?.visualStage ?: GrowthStage.LEAFY,
                health = existingHabit?.stats?.health ?: PlantHealth.THRIVING,
                completedToday = true,
                modifier = Modifier.size(104.dp),
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = species.displayName,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Text(
                text = species.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = "Pot: ${potStyle.displayName}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
              )
            }
          }
        }

        // Habit Name & Note
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          OutlinedTextField(
            value = name,
            onValueChange = { if (it.length <= 48) name = it },
            label = { Text("Habit name") },
            placeholder = { Text("e.g., Morning walk, Read 20 pages") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("habit_name_input"),
          )

          OutlinedTextField(
            value = description,
            onValueChange = { if (it.length <= 120) description = it },
            label = { Text("Daily intention (optional)") },
            placeholder = { Text("Why this habit matters to you") },
            maxLines = 2,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
          )
        }

        // Plant Species Selector
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Choose a Plant",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            PlantSpecies.entries.forEach { item ->
              val selected = item == species
              Surface(
                onClick = { species = item },
                shape = RoundedCornerShape(18.dp),
                color = if (selected) {
                  MaterialTheme.colorScheme.primaryContainer
                } else {
                  MaterialTheme.colorScheme.surfaceContainerLow
                },
                modifier = Modifier
                  .width(104.dp)
                  .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) {
                      MaterialTheme.colorScheme.primary
                    } else {
                      MaterialTheme.colorScheme.outlineVariant
                    },
                    shape = RoundedCornerShape(18.dp),
                  ),
              ) {
                Column(
                  modifier = Modifier.padding(10.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  PlantIllustration(
                    species = item,
                    potStyle = potStyle,
                    stage = GrowthStage.BLOOMING,
                    health = PlantHealth.THRIVING,
                    completedToday = true,
                    modifier = Modifier.size(56.dp),
                  )
                  Spacer(modifier = Modifier.height(6.dp))
                  Text(
                    text = item.displayName,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) {
                      MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                      MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                  )
                }
              }
            }
          }
        }

        // Pot Finish Selector
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Pot Style",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            PotStyle.entries.forEach { pot ->
              val selected = pot == potStyle
              Surface(
                onClick = { potStyle = pot },
                shape = RoundedCornerShape(14.dp),
                color = if (selected) {
                  MaterialTheme.colorScheme.secondaryContainer
                } else {
                  MaterialTheme.colorScheme.surfaceContainerLow
                },
                modifier = Modifier
                  .weight(1f)
                  .height(56.dp)
                  .border(
                    width = if (selected) 2.dp else 1.dp,
                    color = if (selected) {
                      MaterialTheme.colorScheme.secondary
                    } else {
                      MaterialTheme.colorScheme.outlineVariant
                    },
                    shape = RoundedCornerShape(14.dp),
                  ),
              ) {
                Column(
                  modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp),
                  verticalArrangement = Arrangement.Center,
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Box(
                    modifier = Modifier
                      .size(16.dp)
                      .clip(CircleShape)
                      .background(Color(pot.bodyHex)),
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = pot.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                  )
                }
              }
            }
          }
        }

        // Daily Reminder Card
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f),
              ) {
                Icon(
                  imageVector = Icons.Rounded.NotificationsActive,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                )
                Column {
                  Text(
                    text = "Daily Reminder",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  Text(
                    text = "Gentle notification to water your plant",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
              Switch(
                checked = reminderEnabled,
                onCheckedChange = { enable ->
                  if (enable) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                      !ReminderScheduler.hasNotificationPermission(context)
                    ) {
                      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                      reminderEnabled = true
                      permissionDeniedHint = false
                    }
                  } else {
                    reminderEnabled = false
                  }
                },
              )
            }

            AnimatedVisibility(visible = reminderEnabled) {
              Column {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                  onClick = { showTimePicker = true },
                  shape = RoundedCornerShape(14.dp),
                  color = MaterialTheme.colorScheme.surfaceContainerHigh,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Row(
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                      Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                      )
                      Text(
                        text = "Reminder Time",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                      )
                    }
                    Text(
                      text = GardenDate.formatTime(reminderHour, reminderMinute),
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.primary,
                    )
                  }
                }
              }
            }

            AnimatedVisibility(visible = permissionDeniedHint) {
              Text(
                text = "Notification permission was denied. Enable notifications in device settings to receive daily reminders.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 10.dp),
              )
            }
          }
        }

        Spacer(modifier = Modifier.height(24.dp))
      }
    }
  }

  if (showTimePicker) {
    val timePickerState = rememberTimePickerState(
      initialHour = reminderHour,
      initialMinute = reminderMinute,
      is24Hour = false,
    )
    AlertDialog(
      onDismissRequest = { showTimePicker = false },
      title = { Text("Choose reminder time") },
      text = {
        Box(
          modifier = Modifier.fillMaxWidth(),
          contentAlignment = Alignment.Center,
        ) {
          TimePicker(state = timePickerState)
        }
      },
      confirmButton = {
        TextButton(
          onClick = {
            reminderHour = timePickerState.hour
            reminderMinute = timePickerState.minute
            showTimePicker = false
          },
        ) {
          Text("Set Time")
        }
      },
      dismissButton = {
        TextButton(onClick = { showTimePicker = false }) {
          Text("Cancel")
        }
      },
    )
  }
}
