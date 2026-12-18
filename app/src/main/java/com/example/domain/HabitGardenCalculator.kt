package com.example.domain

object HabitGardenCalculator {

  fun computeStats(
    completionDays: Set<Long>,
    todayEpochDay: Long,
  ): HabitStats {
    if (completionDays.isEmpty()) {
      return HabitStats(
        currentStreak = 0,
        bestStreak = 0,
        totalCompletions = 0,
        completedToday = false,
        growthStage = GrowthStage.SEED,
        visualStage = GrowthStage.SEED,
        health = PlantHealth.UNWATERED_SEED,
        missedDaysCount = 0,
        lastCompletedEpochDay = null,
      )
    }

    val completedToday = todayEpochDay in completionDays
    val bestStreak = computeBestStreak(completionDays)
    val lastCompleted = completionDays.maxOrNull()

    // Active streak counts consecutive days ending today (if checked today)
    // or ending yesterday (still alive today, waiting to be watered).
    val currentStreak = when {
      completedToday -> countConsecutiveEndingAt(completionDays, todayEpochDay)
      (todayEpochDay - 1L) in completionDays ->
        countConsecutiveEndingAt(completionDays, todayEpochDay - 1L)
      else -> 0
    }

    val missedDaysCount = if (completedToday || lastCompleted == null) {
      0
    } else {
      (todayEpochDay - lastCompleted - 1L).coerceAtLeast(0L).toInt()
    }

    val health = when {
      currentStreak > 0 -> PlantHealth.THRIVING
      missedDaysCount == 1 -> PlantHealth.THIRSTY
      else -> PlantHealth.WILTED
    }

    val growthStage = GrowthStage.forStreak(currentStreak)

    // When a plant has missed days, keep displaying the wilted form of the streak
    // it had achieved right before the gap so wilting is visually expressive.
    val visualStage = if (currentStreak > 0) {
      growthStage
    } else if (lastCompleted != null) {
      val priorStreak = countConsecutiveEndingAt(completionDays, lastCompleted)
      GrowthStage.forStreak(priorStreak)
    } else {
      GrowthStage.SEED
    }

    return HabitStats(
      currentStreak = currentStreak,
      bestStreak = bestStreak,
      totalCompletions = completionDays.size,
      completedToday = completedToday,
      growthStage = growthStage,
      visualStage = visualStage,
      health = health,
      missedDaysCount = missedDaysCount,
      lastCompletedEpochDay = lastCompleted,
    )
  }

  private fun countConsecutiveEndingAt(days: Set<Long>, endDay: Long): Int {
    var count = 0
    var cursor = endDay
    while (cursor in days) {
      count++
      cursor -= 1L
    }
    return count
  }

  private fun computeBestStreak(days: Set<Long>): Int {
    if (days.isEmpty()) return 0
    val sorted = days.sorted()
    var best = 1
    var run = 1
    for (i in 1 until sorted.size) {
      if (sorted[i] == sorted[i - 1] + 1L) {
        run++
        if (run > best) best = run
      } else if (sorted[i] != sorted[i - 1]) {
        run = 1
      }
    }
    return best
  }
}
