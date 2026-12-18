package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.GardenDate
import com.example.domain.HabitItem

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GardenRollingHeatMap(
  habits: List<HabitItem>,
  todayEpochDay: Long,
  modifier: Modifier = Modifier,
  weeksCount: Int = 16,
) {
  val todayDow = GardenDate.dayOfWeekSundayZero(todayEpochDay) // 0=Sun..6=Sat
  val endOfCurrentWeek = todayEpochDay + (6 - todayDow)
  val totalDays = weeksCount * 7
  val startDay = endOfCurrentWeek - totalDays + 1L

  var selectedDay by remember(todayEpochDay) { mutableStateOf(todayEpochDay) }
  val scrollState = rememberScrollState(initial = Int.MAX_VALUE)

  val activeHabitCount = habits.size.coerceAtLeast(1)

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Last $weeksCount weeks",
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      HeatMapLegend()
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(modifier = Modifier.fillMaxWidth()) {
      // Day-of-week labels
      Column(
        modifier = Modifier.padding(top = 20.dp, end = 6.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        val dayLetters = listOf("S", "M", "T", "W", "T", "F", "S")
        dayLetters.forEachIndexed { idx, letter ->
          Box(
            modifier = Modifier.height(18.dp),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = if (idx % 2 == 1) letter else "",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }

      Row(
        modifier = Modifier
          .weight(1f)
          .horizontalScroll(scrollState),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        for (week in 0 until weeksCount) {
          val weekStartDay = startDay + week * 7L
          val firstCivil = GardenDate.fromEpochDay(weekStartDay)
          val prevWeekCivil = GardenDate.fromEpochDay(weekStartDay - 7L)
          val showMonthLabel = week == 0 || firstCivil.month != prevWeekCivil.month

          Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Box(modifier = Modifier.height(16.dp)) {
              if (showMonthLabel) {
                Text(
                  text = GardenDate.formatShortMonth(firstCivil.month),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }

            for (row in 0 until 7) {
              val day = weekStartDay + row
              val isFuture = day > todayEpochDay
              val completedCount = if (isFuture) 0 else habits.count { day in it.completionDays }
              val ratio = if (isFuture || habits.isEmpty()) 0f else completedCount.toFloat() / activeHabitCount
              val isSelected = day == selectedDay
              val isToday = day == todayEpochDay

              val cellColor = when {
                isFuture -> Color.Transparent
                completedCount == 0 -> MaterialTheme.colorScheme.surfaceContainerHigh
                else -> lerp(
                  MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                  MaterialTheme.colorScheme.primary,
                  ratio.coerceIn(0.25f, 1f),
                )
              }

              val cellDesc = if (isFuture) {
                "Future date"
              } else {
                "${GardenDate.formatReadableDate(day)}: $completedCount of ${habits.size} habits completed"
              }

              Box(
                modifier = Modifier
                  .size(18.dp)
                  .clip(RoundedCornerShape(4.dp))
                  .background(cellColor)
                  .then(
                    when {
                      isSelected -> Modifier.border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.secondary,
                        shape = RoundedCornerShape(4.dp),
                      )
                      isToday -> Modifier.border(
                        width = 1.5.dp,
                        color = MaterialTheme.colorScheme.onSurface,
                        shape = RoundedCornerShape(4.dp),
                      )
                      else -> Modifier
                    }
                  )
                  .then(
                    if (!isFuture) {
                      Modifier
                        .clickable { selectedDay = day }
                        .semantics { contentDescription = cellDesc }
                    } else {
                      Modifier
                    }
                  ),
              )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Selected day inspector
    AnimatedContent(targetState = selectedDay, label = "selectedDaySummary") { day ->
      val completedHabits = habits.filter { day in it.completionDays }
      Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = if (day == todayEpochDay) "Today • ${GardenDate.formatReadableDate(day)}" else GardenDate.formatReadableDate(day),
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
              text = "${completedHabits.size} / ${habits.size} watered",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.primary,
            )
          }

          if (completedHabits.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              completedHabits.forEach { habit ->
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Icon(
                      imageVector = Icons.Rounded.WaterDrop,
                      contentDescription = null,
                      modifier = Modifier.size(14.dp),
                      tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                      text = habit.name,
                      style = MaterialTheme.typography.labelMedium,
                      color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                  }
                }
              }
            }
          } else {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = if (habits.isEmpty()) "Plant a habit to start tracking daily growth." else "No habits watered on this day.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      }
    }
  }
}

@Composable
fun HabitMonthlyHeatMap(
  habit: HabitItem,
  todayEpochDay: Long,
  onToggleDay: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  val todayCivil = remember(todayEpochDay) { GardenDate.fromEpochDay(todayEpochDay) }
  var monthOffset by remember { mutableIntStateOf(0) }
  val (displayYear, displayMonth) = remember(todayCivil, monthOffset) {
    GardenDate.shiftMonth(todayCivil.year, todayCivil.month, monthOffset)
  }

  val daysInMonth = GardenDate.daysInMonth(displayYear, displayMonth)
  val firstDayEpoch = GardenDate.toEpochDay(displayYear, displayMonth, 1)
  val leadingBlanks = GardenDate.dayOfWeekSundayZero(firstDayEpoch)
  val accentColor = Color(habit.species.primaryHex)

  Column(modifier = modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      IconButton(onClick = { monthOffset -= 1 }) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
          contentDescription = "Previous month",
        )
      }
      Text(
        text = GardenDate.formatMonthYear(displayYear, displayMonth),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )
      IconButton(
        onClick = { if (monthOffset < 0) monthOffset += 1 },
        enabled = monthOffset < 0,
      ) {
        Icon(
          imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
          contentDescription = "Next month",
        )
      }
    }

    Spacer(modifier = Modifier.height(6.dp))

    // Weekday header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { label ->
        Text(
          text = label,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier.weight(1f),
        )
      }
    }

    Spacer(modifier = Modifier.height(8.dp))

    val totalCells = leadingBlanks + daysInMonth
    val rows = (totalCells + 6) / 7
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      for (r in 0 until rows) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          for (c in 0 until 7) {
            val cellIndex = r * 7 + c
            val dayNum = cellIndex - leadingBlanks + 1
            if (dayNum < 1 || dayNum > daysInMonth) {
              Spacer(modifier = Modifier.weight(1f))
            } else {
              val epochDay = GardenDate.toEpochDay(displayYear, displayMonth, dayNum)
              val isFuture = epochDay > todayEpochDay
              val isCompleted = epochDay in habit.completionDays
              val isToday = epochDay == todayEpochDay

              val bgColor = when {
                isCompleted -> accentColor
                isFuture -> MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.45f)
                else -> MaterialTheme.colorScheme.surfaceContainerHigh
              }
              val textColor = when {
                isCompleted -> Color.White
                isFuture -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                else -> MaterialTheme.colorScheme.onSurface
              }

              Box(
                modifier = Modifier
                  .weight(1f)
                  .minimumInteractiveComponentSize()
                  .aspectRatio(1f)
                  .clip(RoundedCornerShape(10.dp))
                  .background(bgColor)
                  .then(
                    if (isToday) {
                      Modifier.border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.secondary,
                        shape = RoundedCornerShape(10.dp),
                      )
                    } else {
                      Modifier
                    }
                  )
                  .then(
                    if (!isFuture) {
                      Modifier.clickable { onToggleDay(epochDay) }
                    } else {
                      Modifier
                    }
                  ),
                contentAlignment = Alignment.Center,
              ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                  Text(
                    text = dayNum.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isToday || isCompleted) FontWeight.Bold else FontWeight.Medium,
                    color = textColor,
                  )
                  if (isCompleted) {
                    Icon(
                      imageVector = Icons.Rounded.Check,
                      contentDescription = "Watered",
                      tint = Color.White,
                      modifier = Modifier.size(10.dp),
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(10.dp))
    Text(
      text = "Tap any past day or today to log or undo a watering.",
      style = MaterialTheme.typography.bodySmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun HeatMapLegend() {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    Text(
      text = "Less",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    listOf(0f, 0.3f, 0.55f, 0.8f, 1f).forEach { level ->
      val color = if (level == 0f) {
        MaterialTheme.colorScheme.surfaceContainerHigh
      } else {
        lerp(
          MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
          MaterialTheme.colorScheme.primary,
          level,
        )
      }
      Box(
        modifier = Modifier
          .size(11.dp)
          .clip(RoundedCornerShape(3.dp))
          .background(color),
      )
    }
    Text(
      text = "More",
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
