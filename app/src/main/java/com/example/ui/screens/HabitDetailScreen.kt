package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.GardenDate
import com.example.domain.HabitItem
import com.example.domain.PlantHealth
import com.example.ui.components.HabitMonthlyHeatMap
import com.example.ui.components.PlantIllustration

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitDetailScreen(
  habit: HabitItem,
  todayEpochDay: Long,
  onBack: () -> Unit,
  onToggleToday: () -> Unit,
  onToggleDate: (Long) -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit,
  onTestReminder: () -> Unit,
) {
  BackHandler(onBack = onBack)

  var showDeleteDialog by remember { mutableStateOf(false) }
  var testSentBanner by remember { mutableStateOf(false) }

  val stats = habit.stats
  val buttonScale by animateFloatAsState(
    targetValue = if (stats.completedToday) 1f else 1.02f,
    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
    label = "detailWaterButtonScale",
  )
  val buttonContainerColor by animateColorAsState(
    targetValue = if (stats.completedToday) {
      MaterialTheme.colorScheme.primaryContainer
    } else {
      MaterialTheme.colorScheme.primary
    },
    label = "detailWaterButtonBg",
  )
  val buttonContentColor by animateColorAsState(
    targetValue = if (stats.completedToday) {
      MaterialTheme.colorScheme.onPrimaryContainer
    } else {
      MaterialTheme.colorScheme.onPrimary
    },
    label = "detailWaterButtonFg",
  )

  Scaffold(
    topBar = {
      TopAppBar(
        title = {
          Text(
            text = habit.species.displayName,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = "Back to garden",
            )
          }
        },
        actions = {
          IconButton(
            onClick = onEdit,
            modifier = Modifier.testTag("edit_habit_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.Edit,
              contentDescription = "Edit habit",
            )
          }
          IconButton(
            onClick = { showDeleteDialog = true },
            modifier = Modifier.testTag("delete_habit_button"),
          ) {
            Icon(
              imageVector = Icons.Rounded.DeleteOutline,
              contentDescription = "Delete habit",
              tint = MaterialTheme.colorScheme.error,
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.background,
        ),
      )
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
          .widthIn(max = 640.dp)
          .fillMaxSize()
          .verticalScroll(rememberScrollState())
          .navigationBarsPadding()
          .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
      ) {
        // Botanical Showcase Card
        Surface(
          shape = RoundedCornerShape(28.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Box(
              modifier = Modifier
                .size(196.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(
                  when (stats.health) {
                    PlantHealth.THRIVING -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    PlantHealth.UNWATERED_SEED -> MaterialTheme.colorScheme.surfaceContainerHigh
                    PlantHealth.THIRSTY -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
                    PlantHealth.WILTED -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)
                  }
                ),
              contentAlignment = Alignment.Center,
            ) {
              PlantIllustration(
                species = habit.species,
                potStyle = habit.potStyle,
                stage = stats.visualStage,
                health = stats.health,
                completedToday = stats.completedToday,
                modifier = Modifier.size(176.dp),
              )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
              text = habit.name,
              style = MaterialTheme.typography.headlineMedium,
              color = MaterialTheme.colorScheme.onSurface,
            )

            if (habit.description.isNotBlank()) {
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = habit.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Growth & Health Progress
            val nextThreshold = stats.growthStage.nextThreshold
            val stageProgress = if (nextThreshold == null) {
              1f
            } else {
              val prev = stats.growthStage.minStreak
              ((stats.currentStreak - prev).toFloat() / (nextThreshold - prev).coerceAtLeast(1))
                .coerceIn(0f, 1f)
            }

            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surface,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(modifier = Modifier.padding(14.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = stats.growthStage.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                  )
                  HealthBadge(health = stats.health, missedDays = stats.missedDaysCount)
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                  progress = { stageProgress },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                  strokeCap = StrokeCap.Round,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                  text = when {
                    stats.health == PlantHealth.WILTED || stats.health == PlantHealth.THIRSTY ->
                      "Water today to revive your ${habit.species.displayName} and begin a fresh streak."
                    nextThreshold == null ->
                      "Full bloom achieved! Keep watering daily to stay radiant."
                    else -> {
                      val remaining = (nextThreshold - stats.currentStreak).coerceAtLeast(1)
                      "$remaining more day${if (remaining == 1) "" else "s"} to reach the next growth stage."
                    }
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
              onClick = onToggleToday,
              colors = ButtonDefaults.buttonColors(
                containerColor = buttonContainerColor,
                contentColor = buttonContentColor,
              ),
              shape = RoundedCornerShape(16.dp),
              modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .scale(buttonScale)
                .testTag("detail_water_button"),
            ) {
              Icon(
                imageVector = if (stats.completedToday) Icons.Rounded.CheckCircle else Icons.Rounded.WaterDrop,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
              )
              Spacer(modifier = Modifier.size(8.dp))
              Text(
                text = when {
                  stats.completedToday -> "Watered Today (Tap to Undo)"
                  stats.health == PlantHealth.WILTED || stats.health == PlantHealth.THIRSTY -> "Water & Revive Plant"
                  else -> "Water Plant Today"
                },
                style = MaterialTheme.typography.labelLarge,
              )
            }
          }
        }

        // Metrics Trio
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          MetricTile(
            icon = Icons.Rounded.LocalFireDepartment,
            value = "${stats.currentStreak}d",
            label = "Current Streak",
            modifier = Modifier.weight(1f),
          )
          MetricTile(
            icon = Icons.Rounded.Spa,
            value = "${stats.bestStreak}d",
            label = "Best Streak",
            modifier = Modifier.weight(1f),
          )
          MetricTile(
            icon = Icons.Rounded.WaterDrop,
            value = "${stats.totalCompletions}",
            label = "Waterings",
            modifier = Modifier.weight(1f),
          )
        }

        // Reminder Status Card
        Surface(
          shape = RoundedCornerShape(20.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                imageVector = if (habit.reminderEnabled) {
                  Icons.Rounded.NotificationsActive
                } else {
                  Icons.Rounded.NotificationsOff
                },
                contentDescription = null,
                tint = if (habit.reminderEnabled) {
                  MaterialTheme.colorScheme.primary
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant
                },
              )
              Column {
                Text(
                  text = if (habit.reminderEnabled) {
                    "Daily reminder at ${GardenDate.formatTime(habit.reminderHour, habit.reminderMinute)}"
                  } else {
                    "Reminders off"
                  },
                  style = MaterialTheme.typography.titleSmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                  text = if (testSentBanner) {
                    "Sample notification sent!"
                  } else if (habit.reminderEnabled) {
                    "Tap Edit to change reminder time"
                  } else {
                    "Tap Edit to schedule a daily nudge"
                  },
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            if (habit.reminderEnabled) {
              OutlinedButton(
                onClick = {
                  onTestReminder()
                  testSentBanner = true
                },
                shape = RoundedCornerShape(12.dp),
              ) {
                Text("Test")
              }
            }
          }
        }

        // Monthly Calendar Heat-Map
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(modifier = Modifier.padding(16.dp)) {
            Text(
              text = "Completion Calendar",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(8.dp))
            HabitMonthlyHeatMap(
              habit = habit,
              todayEpochDay = todayEpochDay,
              onToggleDay = onToggleDate,
            )
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }

  if (showDeleteDialog) {
    AlertDialog(
      onDismissRequest = { showDeleteDialog = false },
      title = { Text("Remove ${habit.name}?") },
      text = {
        Text("This will delete this habit, its ${habit.species.displayName} plant, and its completion history from your device.")
      },
      confirmButton = {
        TextButton(
          onClick = {
            showDeleteDialog = false
            onDelete()
          },
          modifier = Modifier.testTag("confirm_delete_button"),
        ) {
          Text("Delete", color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { showDeleteDialog = false }) {
          Text("Cancel")
        }
      },
    )
  }
}

@Composable
private fun MetricTile(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  value: String,
  label: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 14.dp, horizontal = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(20.dp),
      )
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
fun HealthBadge(
  health: PlantHealth,
  missedDays: Int,
  modifier: Modifier = Modifier,
) {
  val (label, bg, fg) = when (health) {
    PlantHealth.THRIVING -> Triple(
      "Thriving",
      MaterialTheme.colorScheme.primaryContainer,
      MaterialTheme.colorScheme.onPrimaryContainer,
    )
    PlantHealth.UNWATERED_SEED -> Triple(
      "New Seed",
      MaterialTheme.colorScheme.surfaceContainerHigh,
      MaterialTheme.colorScheme.onSurfaceVariant,
    )
    PlantHealth.THIRSTY -> Triple(
      "Thirsty • ${missedDays}d missed",
      MaterialTheme.colorScheme.tertiaryContainer,
      MaterialTheme.colorScheme.onTertiaryContainer,
    )
    PlantHealth.WILTED -> Triple(
      "Wilted • ${missedDays}d missed",
      MaterialTheme.colorScheme.secondaryContainer,
      MaterialTheme.colorScheme.onSecondaryContainer,
    )
  }

  Surface(
    shape = RoundedCornerShape(10.dp),
    color = bg,
    modifier = modifier,
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      color = fg,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}
