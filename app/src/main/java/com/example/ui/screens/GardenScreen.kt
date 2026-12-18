package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.GardenDate
import com.example.domain.HabitItem
import com.example.domain.PlantHealth
import com.example.ui.GardenFilter
import com.example.ui.GardenUiState
import com.example.ui.components.PlantIllustration

@Composable
fun GardenScreen(
  uiState: GardenUiState,
  onSelectFilter: (GardenFilter) -> Unit,
  onToggleHabit: (Long) -> Unit,
  onOpenHabit: (Long) -> Unit,
  onAddHabit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  if (uiState.isLoading) {
    Box(
      modifier = modifier.fillMaxSize(),
      contentAlignment = Alignment.Center,
    ) {
      CircularProgressIndicator()
    }
    return
  }

  if (uiState.habits.isEmpty()) {
    EmptyGardenState(
      onAddHabit = onAddHabit,
      modifier = modifier,
    )
    return
  }

  BoxWithConstraints(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    val columns = if (maxWidth >= 640.dp) 2 else 1

    LazyVerticalGrid(
      columns = GridCells.Fixed(columns),
      modifier = Modifier
        .widthIn(max = 900.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
      horizontalArrangement = Arrangement.spacedBy(14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item(span = { GridItemSpan(columns) }) {
        GardenSummaryHero(uiState = uiState)
      }

      item(span = { GridItemSpan(columns) }) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          GardenFilter.entries.forEach { filter ->
            FilterChip(
              selected = uiState.filter == filter,
              onClick = { onSelectFilter(filter) },
              label = { Text(filter.label) },
            )
          }
        }
      }

      if (uiState.filteredHabits.isEmpty()) {
        item(span = { GridItemSpan(columns) }) {
          Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier.padding(24.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              Text(
                text = if (uiState.filter == GardenFilter.NEEDS_WATER) {
                  "Every plant is watered today!"
                } else {
                  "No watered plants yet today."
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = "Tap 'All Plants' to view your full windowsill.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        items(
          items = uiState.filteredHabits,
          key = { it.id },
        ) { habit ->
          HabitPlantCard(
            habit = habit,
            onCardClick = { onOpenHabit(habit.id) },
            onWaterToggle = { onToggleHabit(habit.id) },
          )
        }
      }
    }
  }
}

@Composable
private fun GardenSummaryHero(uiState: GardenUiState) {
  val total = uiState.habits.size.coerceAtLeast(1)
  val completed = uiState.completedTodayCount
  val progressTarget = completed.toFloat() / total.toFloat()
  val animatedProgress by animateFloatAsState(
    targetValue = progressTarget,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioNoBouncy,
      stiffness = Spring.StiffnessMediumLow,
    ),
    label = "dailyGardenProgress",
  )

  Surface(
    shape = RoundedCornerShape(26.dp),
    color = MaterialTheme.colorScheme.primaryContainer,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(18.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = GardenDate.formatReadableDate(uiState.todayEpochDay),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = when {
            completed == uiState.habits.size -> "Garden in full bloom"
            uiState.thirstyOrWiltedCount > 0 -> "${uiState.thirstyOrWiltedCount} plant${if (uiState.thirstyOrWiltedCount == 1) "" else "s"} thirsty"
            else -> "$completed of ${uiState.habits.size} watered"
          },
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
          text = if (completed == uiState.habits.size) {
            "All daily habits completed today."
          } else {
            "Check in daily to grow stems, leaves, and blooms."
          },
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f),
        )
      }

      Spacer(modifier = Modifier.width(16.dp))

      Box(
        modifier = Modifier.size(68.dp),
        contentAlignment = Alignment.Center,
      ) {
        CircularProgressIndicator(
          progress = { animatedProgress },
          modifier = Modifier.size(68.dp),
          strokeWidth = 7.dp,
          trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.14f),
          color = MaterialTheme.colorScheme.primary,
          strokeCap = StrokeCap.Round,
        )
        Text(
          text = "$completed/${uiState.habits.size}",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
      }
    }
  }
}

@Composable
private fun HabitPlantCard(
  habit: HabitItem,
  onCardClick: () -> Unit,
  onWaterToggle: () -> Unit,
) {
  val stats = habit.stats
  val cardColor by animateColorAsState(
    targetValue = if (stats.completedToday) {
      MaterialTheme.colorScheme.surfaceContainerLow
    } else {
      MaterialTheme.colorScheme.surfaceContainer
    },
    label = "habitCardBg",
  )

  val checkButtonBg by animateColorAsState(
    targetValue = if (stats.completedToday) {
      MaterialTheme.colorScheme.primary
    } else {
      MaterialTheme.colorScheme.surface
    },
    label = "waterBtnBg",
  )

  val checkButtonFg by animateColorAsState(
    targetValue = if (stats.completedToday) {
      MaterialTheme.colorScheme.onPrimary
    } else {
      MaterialTheme.colorScheme.primary
    },
    label = "waterBtnFg",
  )

  val checkScale by animateFloatAsState(
    targetValue = if (stats.completedToday) 1.06f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMedium,
    ),
    label = "waterBtnScale",
  )

  Surface(
    onClick = onCardClick,
    shape = RoundedCornerShape(24.dp),
    color = cardColor,
    tonalElevation = if (stats.completedToday) 1.dp else 3.dp,
    modifier = Modifier
      .fillMaxWidth()
      .testTag("habit_card_${habit.id}"),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Botanical Alcove
      Box(
        modifier = Modifier
          .size(88.dp)
          .clip(RoundedCornerShape(18.dp))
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
          modifier = Modifier.size(80.dp),
        )
      }

      // Details Column
      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = habit.name,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )

        Text(
          text = "${habit.species.displayName} • ${stats.growthStage.label}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(2.dp))

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surface,
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = if (stats.currentStreak > 0) {
                  MaterialTheme.colorScheme.secondary
                } else {
                  MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier.size(14.dp),
              )
              Text(
                text = "${stats.currentStreak}d",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }

          AnimatedVisibility(
            visible = stats.health == PlantHealth.THIRSTY || stats.health == PlantHealth.WILTED,
            enter = fadeIn(),
            exit = fadeOut(),
          ) {
            HealthBadge(health = stats.health, missedDays = stats.missedDaysCount)
          }

          if (habit.reminderEnabled && stats.health != PlantHealth.THIRSTY && stats.health != PlantHealth.WILTED) {
            Icon(
              imageVector = Icons.Rounded.NotificationsActive,
              contentDescription = "Reminder enabled",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(15.dp),
            )
          }
        }
      }

      // Water / Check-in Tactile Button (>= 48dp touch target)
      Surface(
        onClick = onWaterToggle,
        shape = CircleShape,
        color = checkButtonBg,
        tonalElevation = 2.dp,
        modifier = Modifier
          .size(52.dp)
          .scale(checkScale)
          .testTag("water_button_${habit.id}"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = if (stats.completedToday) Icons.Rounded.Check else Icons.Rounded.WaterDrop,
            contentDescription = if (stats.completedToday) {
              "Completed ${habit.name} today"
            } else {
              "Water ${habit.name} today"
            },
            tint = checkButtonFg,
            modifier = Modifier.size(24.dp),
          )
        }
      }
    }
  }
}

@Composable
private fun EmptyGardenState(
  onAddHabit: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Box(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 24.dp, vertical = 20.dp),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.widthIn(max = 460.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_empty_garden_1797580782047),
          contentDescription = "Empty sunny windowsill with terracotta pots and watering can",
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .fillMaxWidth()
            .height(230.dp),
        )
      }

      Spacer(modifier = Modifier.height(24.dp))

      Text(
        text = "Your windowsill is waiting",
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(8.dp))

      Text(
        text = "Plant a daily habit and watch it grow from a tiny sprout into full bloom as your streak builds. Miss a day and it gets thirsty—water it to revive.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(24.dp))

      Button(
        onClick = onAddHabit,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
          .height(52.dp)
          .testTag("empty_add_habit_button"),
      ) {
        Icon(
          imageVector = Icons.Rounded.Add,
          contentDescription = null,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Plant Your First Habit",
          style = MaterialTheme.typography.labelLarge,
        )
      }
    }
  }
}
