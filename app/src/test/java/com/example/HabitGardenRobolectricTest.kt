package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.HabitGardenDatabase
import com.example.data.local.HabitRepository
import com.example.domain.PlantHealth
import com.example.domain.PlantSpecies
import com.example.domain.PotStyle
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp-xxhdpi")
class HabitGardenRobolectricTest {

  @get:Rule
  val composeTestRule = createAndroidComposeRule<MainActivity>()

  @Test
  fun `room repository creates toggles and deletes habit`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val db = HabitGardenDatabase.createInMemory(context)
    try {
      var today = 20_100L
      val repo = HabitRepository(
        habitDao = db.habitDao(),
        reminderController = null,
        todayProvider = { today },
      )

      val id = repo.createHabit(
        name = "Morning Stretch",
        description = "5 minutes after waking up",
        species = PlantSpecies.SUNFLOWER,
        potStyle = PotStyle.TERRACOTTA,
        reminderEnabled = false,
        reminderHour = 8,
        reminderMinute = 0,
      )

      repo.toggleCompletion(id, today - 1L)
      repo.toggleCompletion(id, today)

      val afterWater = repo.observeHabits().first()
      assertEquals(1, afterWater.size)
      assertEquals(2, afterWater.first().stats.currentStreak)
      assertEquals(PlantHealth.THRIVING, afterWater.first().stats.health)

      // Advance 3 days without watering -> wilted
      today += 3L
      val afterMissed = repo.observeHabits().first()
      assertEquals(PlantHealth.WILTED, afterMissed.first().stats.health)
      assertEquals(0, afterMissed.first().stats.currentStreak)

      repo.deleteHabit(id)
      val afterDelete = repo.observeHabits().first()
      assertTrue(afterDelete.isEmpty())
    } finally {
      db.close()
    }
  }

  @Test
  fun `empty state allows planting and watering a habit`() {
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule
        .onAllNodes(androidx.compose.ui.test.hasText("Your windowsill is waiting"))
        .fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithText("Your windowsill is waiting").assertIsDisplayed()
    composeTestRule.onNodeWithTag("empty_add_habit_button").performClick()

    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule
        .onAllNodes(androidx.compose.ui.test.hasTestTag("habit_name_input"))
        .fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("habit_name_input").performTextInput("Read 20 pages")
    composeTestRule.onNodeWithTag("save_habit_button").performClick()

    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule
        .onAllNodes(androidx.compose.ui.test.hasText("Read 20 pages"))
        .fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithText("Read 20 pages").assertIsDisplayed()

    composeTestRule.onNodeWithTag("water_button_1").performClick()
    composeTestRule.waitUntil(timeoutMillis = 5_000) {
      composeTestRule
        .onAllNodes(androidx.compose.ui.test.hasText("1d"))
        .fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithText("1d").assertIsDisplayed()
  }
}
