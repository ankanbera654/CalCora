package com.example.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AngleMode
import com.example.data.UserSettings
import com.example.domain.NumberFormatter
import com.example.ui.components.ToolScreenContainer
import com.example.ui.theme.AccentColorOption
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ThemeMode
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
  settings: UserSettings,
  onSetThemeMode: (ThemeMode) -> Unit,
  onSetAccentColor: (AccentColorOption) -> Unit,
  onSetDecimalPrecision: (Int) -> Unit,
  onSetUseGrouping: (Boolean) -> Unit,
  onSetHaptic: (Boolean) -> Unit,
  onSetSound: (Boolean) -> Unit,
  onSetAngleMode: (AngleMode) -> Unit,
  onClearHistory: () -> Unit,
  onResetSettings: () -> Unit,
) {
  var showClearHistoryDialog by remember { mutableStateOf(false) }
  var showResetDialog by remember { mutableStateOf(false) }

  ToolScreenContainer(title = "Settings & Personalization") {
    // Appearance
    Card(
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Appearance", style = MaterialTheme.typography.titleMedium)

        Text("Theme", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          ThemeMode.entries.forEachIndexed { idx, mode ->
            SegmentedButton(
              selected = settings.themeMode == mode,
              onClick = { onSetThemeMode(mode) },
              shape = SegmentedButtonDefaults.itemShape(idx, ThemeMode.entries.size),
              modifier = Modifier.testTag("theme_${mode.key}"),
            ) {
              Text(
                when (mode) {
                  ThemeMode.SYSTEM -> "System"
                  ThemeMode.LIGHT -> "Light"
                  ThemeMode.DARK -> "Dark"
                },
                maxLines = 1,
              )
            }
          }
        }

        Text("Accent Color", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          AccentColorOption.entries.forEach { option ->
            val selected = settings.accentColor == option
            Box(
              modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(option.primaryLight)
                .then(
                  if (selected) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier
                )
                .clickable { onSetAccentColor(option) }
                .testTag("accent_${option.key}"),
              contentAlignment = Alignment.Center,
            ) {
              if (selected) {
                Icon(
                  imageVector = Icons.Rounded.Check,
                  contentDescription = option.label,
                  tint = option.onPrimaryLight,
                  modifier = Modifier.size(20.dp),
                )
              }
            }
          }
        }
      }
    }

    // Calculation Formatting & Angle Mode
    Card(
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Calculation Preferences", style = MaterialTheme.typography.titleMedium)

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Decimal Precision", style = MaterialTheme.typography.bodyLarge)
          Text(
            text = "${settings.decimalPrecision} digits",
            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
            color = MaterialTheme.colorScheme.primary,
          )
        }
        Slider(
          value = settings.decimalPrecision.toFloat(),
          onValueChange = { onSetDecimalPrecision(it.roundToInt()) },
          valueRange = 0f..10f,
          steps = 9,
        )
        Text(
          text = "Preview: ${NumberFormatter.format(12345.67890123, settings.decimalPrecision, settings.useGroupingSeparator)}",
          style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        SettingSwitchRow(
          title = "Thousands Grouping",
          subtitle = "Format large numbers like 1,234.56",
          checked = settings.useGroupingSeparator,
          onCheckedChange = onSetUseGrouping,
        )

        Text("Scientific Angle Unit", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
          AngleMode.entries.forEachIndexed { idx, mode ->
            SegmentedButton(
              selected = settings.angleMode == mode,
              onClick = { onSetAngleMode(mode) },
              shape = SegmentedButtonDefaults.itemShape(idx, 2),
            ) {
              Text(if (mode == AngleMode.DEG) "Degrees (DEG)" else "Radians (RAD)")
            }
          }
        }
      }
    }

    // Interaction Feedback
    Card(
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Feedback", style = MaterialTheme.typography.titleMedium)
        SettingSwitchRow(
          title = "Haptic Feedback",
          subtitle = "Subtle vibration on keypad taps",
          checked = settings.hapticFeedback,
          onCheckedChange = onSetHaptic,
        )
        SettingSwitchRow(
          title = "Key Click Sound",
          subtitle = "Play subtle click sound on button press",
          checked = settings.soundEffects,
          onCheckedChange = onSetSound,
        )
      }
    }

    // Data & Reset
    Card(
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Data & Reset", style = MaterialTheme.typography.titleMedium)
        OutlinedButton(
          onClick = { showClearHistoryDialog = true },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Icon(Icons.Rounded.DeleteSweep, contentDescription = null)
          Spacer(modifier = Modifier.size(8.dp))
          Text("Clear Calculation History")
        }
        OutlinedButton(
          onClick = { showResetDialog = true },
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Icon(Icons.Rounded.RestartAlt, contentDescription = null)
          Spacer(modifier = Modifier.size(8.dp))
          Text("Reset All Settings to Default")
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
  }

  if (showClearHistoryDialog) {
    AlertDialog(
      onDismissRequest = { showClearHistoryDialog = false },
      title = { Text("Clear history?") },
      text = { Text("All saved calculation history items will be removed.") },
      confirmButton = {
        TextButton(onClick = { onClearHistory(); showClearHistoryDialog = false }) {
          Text("Clear", color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { showClearHistoryDialog = false }) { Text("Cancel") }
      },
    )
  }

  if (showResetDialog) {
    AlertDialog(
      onDismissRequest = { showResetDialog = false },
      title = { Text("Reset settings?") },
      text = { Text("Restores theme, accent color, precision, and shortcuts to defaults.") },
      confirmButton = {
        TextButton(onClick = { onResetSettings(); showResetDialog = false }) {
          Text("Reset", color = MaterialTheme.colorScheme.error)
        }
      },
      dismissButton = {
        TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun SettingSwitchRow(
  title: String,
  subtitle: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
      Text(title, style = MaterialTheme.typography.bodyLarge)
      Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}
