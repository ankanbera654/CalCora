package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AngleMode
import com.example.data.AppDatabase
import com.example.data.HistoryEntity
import com.example.data.HistoryRepository
import com.example.data.SettingsPreferences
import com.example.data.UserSettings
import com.example.ui.theme.AccentColorOption
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
  private val db = AppDatabase.getInstance(application)
  val historyRepository = HistoryRepository(db.historyDao())
  val settingsPreferences = SettingsPreferences(application)

  val settings: StateFlow<UserSettings> = settingsPreferences.settingsFlow
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = UserSettings(),
    )

  val history: StateFlow<List<HistoryEntity>> = historyRepository.allHistory
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { settingsPreferences.setThemeMode(mode) }
  fun setAccentColor(option: AccentColorOption) = viewModelScope.launch { settingsPreferences.setAccentColor(option) }
  fun setDecimalPrecision(precision: Int) = viewModelScope.launch { settingsPreferences.setDecimalPrecision(precision) }
  fun setUseGrouping(enabled: Boolean) = viewModelScope.launch { settingsPreferences.setUseGroupingSeparator(enabled) }
  fun setHapticFeedback(enabled: Boolean) = viewModelScope.launch { settingsPreferences.setHapticFeedback(enabled) }
  fun setSoundEffects(enabled: Boolean) = viewModelScope.launch { settingsPreferences.setSoundEffects(enabled) }
  fun setAngleMode(mode: AngleMode) = viewModelScope.launch { settingsPreferences.setAngleMode(mode) }
  fun toggleFavoriteTool(toolId: String) = viewModelScope.launch { settingsPreferences.toggleFavoriteTool(toolId) }
  fun togglePinnedTool(toolId: String) = viewModelScope.launch { settingsPreferences.togglePinnedTool(toolId) }
  fun recordRecentTool(toolId: String) = viewModelScope.launch { settingsPreferences.recordRecentTool(toolId) }
  fun resetSettings() = viewModelScope.launch { settingsPreferences.resetSettings() }

  fun saveHistory(expression: String, result: String, category: String = "Calculator") {
    viewModelScope.launch {
      historyRepository.saveCalculation(expression, result, category)
    }
  }

  fun toggleHistoryFavorite(id: Long, current: Boolean) {
    viewModelScope.launch {
      historyRepository.toggleFavorite(id, current)
    }
  }

  fun deleteHistoryItem(id: Long) {
    viewModelScope.launch {
      historyRepository.deleteById(id)
    }
  }

  fun clearHistory() {
    viewModelScope.launch {
      historyRepository.clearAll()
    }
  }
}
