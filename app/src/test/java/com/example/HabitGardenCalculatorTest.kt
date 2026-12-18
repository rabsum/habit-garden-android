package com.example

import com.example.domain.GardenDate
import com.example.domain.GrowthStage
import com.example.domain.HabitGardenCalculator
import com.example.domain.PlantHealth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HabitGardenCalculatorTest {

  @Test
  fun `empty completions returns unwatered seed`() {
    val stats = HabitGardenCalculator.computeStats(
      completionDays = emptySet(),
      todayEpochDay = 20_000L,
    )
    assertEquals(0, stats.currentStreak)
    assertEquals(0, stats.bestStreak)
    assertEquals(0, stats.totalCompletions)
    assertFalse(stats.completedToday)
    assertEquals(GrowthStage.SEED, stats.growthStage)
    assertEquals(PlantHealth.UNWATERED_SEED, stats.health)
  }

  @Test
  fun `consecutive days ending today produces thriving streak and growth stage`() {
    val today = 20_000L
    val completions = (0L until 14L).map { today - it }.toSet()
    val stats = HabitGardenCalculator.computeStats(completions, today)

    assertEquals(14, stats.currentStreak)
    assertEquals(14, stats.bestStreak)
    assertTrue(stats.completedToday)
    assertEquals(GrowthStage.BUDDING, stats.growthStage)
    assertEquals(GrowthStage.BUDDING, stats.visualStage)
    assertEquals(PlantHealth.THRIVING, stats.health)
  }

  @Test
  fun `completed yesterday but not yet today keeps streak thriving`() {
    val today = 20_000L
    val completions = setOf(today - 1L, today - 2L, today - 3L)
    val stats = HabitGardenCalculator.computeStats(completions, today)

    assertEquals(3, stats.currentStreak)
    assertFalse(stats.completedToday)
    assertEquals(GrowthStage.SAPLING, stats.growthStage)
    assertEquals(PlantHealth.THRIVING, stats.health)
  }

  @Test
  fun `missing one day marks plant thirsty while retaining visual stage`() {
    val today = 20_000L
    // Completed 7 days ending 2 days ago -> yesterday was missed (1 missed day)
    val completions = (2L..8L).map { today - it }.toSet()
    val stats = HabitGardenCalculator.computeStats(completions, today)

    assertEquals(0, stats.currentStreak)
    assertEquals(7, stats.bestStreak)
    assertEquals(1, stats.missedDaysCount)
    assertEquals(PlantHealth.THIRSTY, stats.health)
    assertEquals(GrowthStage.LEAFY, stats.visualStage)
  }

  @Test
  fun `missing multiple days marks plant wilted and preserves best streak`() {
    val today = 20_000L
    val completions = setOf(today - 4L, today - 5L, today - 6L, today - 15L, today - 16L)
    val stats = HabitGardenCalculator.computeStats(completions, today)

    assertEquals(0, stats.currentStreak)
    assertEquals(3, stats.bestStreak)
    assertEquals(3, stats.missedDaysCount)
    assertEquals(PlantHealth.WILTED, stats.health)
    assertEquals(GrowthStage.SAPLING, stats.visualStage)
  }

  @Test
  fun `garden date civil conversion round-trips across leap year`() {
    val epochDay = GardenDate.toEpochDay(2024, 2, 29)
    val civil = GardenDate.fromEpochDay(epochDay)
    assertEquals(2024, civil.year)
    assertEquals(2, civil.month)
    assertEquals(29, civil.dayOfMonth)
    assertEquals(29, GardenDate.daysInMonth(2024, 2))
    assertEquals(28, GardenDate.daysInMonth(2025, 2))
  }
}
