package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AccentColorOption
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "calchub_prefs")

enum class AngleMode(val label: String) {
  DEG("DEG"),
  RAD("RAD");

  companion object {
    fun fromName(name: String?): AngleMode = entries.firstOrNull { it.name == name } ?: DEG
  }
}

data class UserSettings(
  val themeMode: ThemeMode = ThemeMode.SYSTEM,
  val accentColor: AccentColorOption = AccentColorOption.OCEAN_BLUE,
  val decimalPrecision: Int = 6,
  val useGroupingSeparator: Boolean = true,
  val hapticFeedback: Boolean = true,
  val soundEffects: Boolean = false,
  val angleMode: AngleMode = AngleMode.DEG,
  val favoriteToolIds: Set<String> = setOf("normal_calc", "scientific_calc", "unit_converter"),
  val pinnedToolIds: Set<String> = setOf("normal_calc", "scientific_calc", "unit_converter", "bmi"),
  val recentToolIds: List<String> = emptyList(),
)

class SettingsPreferences(private val context: Context) {
  private object Keys {
    val THEME_MODE = stringPreferencesKey("theme_mode")
    val ACCENT_COLOR = stringPreferencesKey("accent_color")
    val DECIMAL_PRECISION = intPreferencesKey("decimal_precision")
    val USE_GROUPING = booleanPreferencesKey("use_grouping")
    val HAPTIC_FEEDBACK = booleanPreferencesKey("haptic_feedback")
    val SOUND_EFFECTS = booleanPreferencesKey("sound_effects")
    val ANGLE_MODE = stringPreferencesKey("angle_mode")
    val FAVORITE_TOOLS = stringSetPreferencesKey("favorite_tools")
    val PINNED_TOOLS = stringSetPreferencesKey("pinned_tools")
    val RECENT_TOOLS = stringPreferencesKey("recent_tools_csv")
  }

  val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
    val recentCsv = prefs[Keys.RECENT_TOOLS].orEmpty()
    val recentList = if (recentCsv.isBlank()) emptyList() else recentCsv.split(",").filter { it.isNotBlank() }
    UserSettings(
      themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
      accentColor = AccentColorOption.fromKey(prefs[Keys.ACCENT_COLOR]),
      decimalPrecision = (prefs[Keys.DECIMAL_PRECISION] ?: 6).coerceIn(0, 10),
      useGroupingSeparator = prefs[Keys.USE_GROUPING] ?: true,
      hapticFeedback = prefs[Keys.HAPTIC_FEEDBACK] ?: true,
      soundEffects = prefs[Keys.SOUND_EFFECTS] ?: false,
      angleMode = AngleMode.fromName(prefs[Keys.ANGLE_MODE]),
      favoriteToolIds = prefs[Keys.FAVORITE_TOOLS] ?: setOf("normal_calc", "scientific_calc", "unit_converter"),
      pinnedToolIds = prefs[Keys.PINNED_TOOLS] ?: setOf("normal_calc", "scientific_calc", "unit_converter", "bmi"),
      recentToolIds = recentList,
    )
  }

  suspend fun setThemeMode(mode: ThemeMode) {
    context.dataStore.edit { it[Keys.THEME_MODE] = mode.key }
  }

  suspend fun setAccentColor(option: AccentColorOption) {
    context.dataStore.edit { it[Keys.ACCENT_COLOR] = option.key }
  }

  suspend fun setDecimalPrecision(precision: Int) {
    context.dataStore.edit { it[Keys.DECIMAL_PRECISION] = precision.coerceIn(0, 10) }
  }

  suspend fun setUseGroupingSeparator(enabled: Boolean) {
    context.dataStore.edit { it[Keys.USE_GROUPING] = enabled }
  }

  suspend fun setHapticFeedback(enabled: Boolean) {
    context.dataStore.edit { it[Keys.HAPTIC_FEEDBACK] = enabled }
  }

  suspend fun setSoundEffects(enabled: Boolean) {
    context.dataStore.edit { it[Keys.SOUND_EFFECTS] = enabled }
  }

  suspend fun setAngleMode(mode: AngleMode) {
    context.dataStore.edit { it[Keys.ANGLE_MODE] = mode.name }
  }

  suspend fun toggleFavoriteTool(toolId: String) {
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.FAVORITE_TOOLS] ?: setOf("normal_calc", "scientific_calc", "unit_converter")
      prefs[Keys.FAVORITE_TOOLS] = if (toolId in current) current - toolId else current + toolId
    }
  }

  suspend fun togglePinnedTool(toolId: String) {
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.PINNED_TOOLS] ?: setOf("normal_calc", "scientific_calc", "unit_converter", "bmi")
      prefs[Keys.PINNED_TOOLS] = if (toolId in current) current - toolId else current + toolId
    }
  }

  suspend fun recordRecentTool(toolId: String) {
    context.dataStore.edit { prefs ->
      val current = prefs[Keys.RECENT_TOOLS].orEmpty().split(",").filter { it.isNotBlank() }
      val updated = (listOf(toolId) + current.filter { it != toolId }).take(6)
      prefs[Keys.RECENT_TOOLS] = updated.joinToString(",")
    }
  }

  suspend fun resetSettings() {
    context.dataStore.edit { it.clear() }
  }
}
