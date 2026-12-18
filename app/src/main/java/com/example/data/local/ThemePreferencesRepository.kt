package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode(val label: String) {
  SYSTEM("System"),
  LIGHT("Light"),
  DARK("Dark"),
}

data class AppearancePreferences(
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val dynamicColor: Boolean = true,
)

private val Context.appearanceDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "habit_garden_appearance"
)

class ThemePreferencesRepository(private val context: Context) {

  private object Keys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
  }

  val appearanceFlow: Flow<AppearancePreferences> =
    context.appearanceDataStore.data.map { prefs ->
      val modeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
      val mode = ThemeMode.entries.firstOrNull { it.name == modeName } ?: ThemeMode.SYSTEM
      val dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: true
      AppearancePreferences(themeMode = mode, dynamicColor = dynamicColor)
    }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.appearanceDataStore.edit { prefs ->
      prefs[Keys.THEME_MODE] = mode.name
    }
  }

  suspend fun setDynamicColor(enabled: Boolean) {
    context.appearanceDataStore.edit { prefs ->
      prefs[Keys.DYNAMIC_COLOR] = enabled
    }
  }
}
