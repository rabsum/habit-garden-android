package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.PlantHealth
import com.example.ui.GardenUiState
import com.example.ui.components.GardenRollingHeatMap

@Composable
fun CalendarStatsScreen(
  uiState: GardenUiState,
  onOpenHabit: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  val habits = uiState.habits
  val totalCompletions = habits.sumOf { it.stats.totalCompletions }
  val bestOverallStreak = habits.maxOfOrNull { it.stats.bestStreak } ?: 0
  val thrivingCount = habits.count { it.stats.health == PlantHealth.THRIVING }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 840.dp)
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Garden Stats Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        StatSummaryCard(
          value = "$totalCompletions",
          label = "Total Waterings",
          modifier = Modifier.weight(1f),
        )
        StatSummaryCard(
          value = "${bestOverallStreak}d",
          label = "Longest Streak",
          modifier = Modifier.weight(1f),
        )
        StatSummaryCard(
          value = "$thrivingCount/${habits.size}",
          label = "Thriving",
          modifier = Modifier.weight(1f),
        )
      }

      // 16-week Rolling Heat-Map Card
      Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(18.dp)) {
          Text(
            text = "Garden Heat-Map",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Tap any square to inspect which habits you watered.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          Spacer(modifier = Modifier.height(14.dp))
          GardenRollingHeatMap(
            habits = habits,
            todayEpochDay = uiState.todayEpochDay,
          )
        }
      }

      // Per-habit consistency breakdown
      if (habits.isNotEmpty()) {
        Surface(
          shape = RoundedCornerShape(24.dp),
          color = MaterialTheme.colorScheme.surfaceContainerLow,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
          ) {
            Text(
              text = "Last 30 Days Consistency",
              style = MaterialTheme.typography.titleLarge,
              color = MaterialTheme.colorScheme.onSurface,
            )

            val windowStart = uiState.todayEpochDay - 29L
            habits.forEach { habit ->
              val countLast30 = habit.completionDays.count {
                it in windowStart..uiState.todayEpochDay
              }
              val rate = (countLast30 / 30f).coerceIn(0f, 1f)
              val percent = (rate * 100).toInt()

              Surface(
                onClick = { onOpenHabit(habit.id) },
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(12.dp)) {
                  Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = habit.name,
                      style = MaterialTheme.typography.titleSmall,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                      text = "$countLast30/30d ($percent%)",
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                  Spacer(modifier = Modifier.height(8.dp))
                  LinearProgressIndicator(
                    progress = { rate },
                    color = Color(habit.species.primaryHex),
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(7.dp)
                      .clip(RoundedCornerShape(4.dp)),
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StatSummaryCard(
  value: String,
  label: String,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLow,
    modifier = modifier,
  ) {
    Column(
      modifier = Modifier.padding(vertical = 16.dp, horizontal = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(modifier = Modifier.height(2.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
