package com.example.ui.converter

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.UserSettings
import com.example.domain.MeasureUnit
import com.example.domain.NumberFormatter
import com.example.domain.UnitCategory
import com.example.domain.UnitConverterEngine
import com.example.ui.components.NumericInputField
import com.example.ui.components.ResultHighlightCard
import com.example.ui.components.ToolScreenContainer
import com.example.ui.components.ToolSelectorChips
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun UnitConverterScreen(
  initialCategoryId: String?,
  settings: UserSettings,
  isFavorite: Boolean,
  onToggleFavorite: () -> Unit,
  isPinned: Boolean,
  onTogglePin: () -> Unit,
  onSaveHistory: (String, String, String) -> Unit,
  onBack: (() -> Unit)? = null,
) {
  var selectedCategory by remember(initialCategoryId) {
    mutableStateOf(
      UnitCategory.entries.firstOrNull { it.id == initialCategoryId } ?: UnitCategory.LENGTH
    )
  }

  val units = remember(selectedCategory) { UnitConverterEngine.unitsFor(selectedCategory) }
  var fromUnit by remember(selectedCategory) { mutableStateOf(units.first()) }
  var toUnit by remember(selectedCategory) { mutableStateOf(units.getOrElse(1) { units.first() }) }
  var inputText by remember { mutableStateOf("1") }

  // Height-specific composite mode
  var heightFeetInput by remember { mutableStateOf("5") }
  var heightInchesInput by remember { mutableStateOf("9") }
  var heightCmInput by remember { mutableStateOf("175") }
  var heightCompositeMode by remember { mutableStateOf(true) }

  LaunchedEffect(selectedCategory) {
    val list = UnitConverterEngine.unitsFor(selectedCategory)
    fromUnit = list.first()
    toUnit = list.getOrElse(1) { list.first() }
  }

  ToolScreenContainer(
    title = "Unit Converter",
    onBack = onBack,
    isFavorite = isFavorite,
    onToggleFavorite = onToggleFavorite,
    isPinned = isPinned,
    onTogglePin = onTogglePin,
  ) {
    ToolSelectorChips(
      items = UnitCategory.entries,
      selected = selectedCategory,
      labelOf = { it.title },
      onSelect = { selectedCategory = it },
    )

    if (selectedCategory == UnitCategory.HEIGHT) {
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(
          selected = heightCompositeMode,
          onClick = { heightCompositeMode = true },
          shape = SegmentedButtonDefaults.itemShape(0, 2),
        ) { Text("Feet + Inches → cm/m") }
        SegmentedButton(
          selected = !heightCompositeMode,
          onClick = { heightCompositeMode = false },
          shape = SegmentedButtonDefaults.itemShape(1, 2),
        ) { Text("cm → Feet + Inches") }
      }

      if (heightCompositeMode) {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            NumericInputField(
              value = heightFeetInput,
              onValueChange = { heightFeetInput = it },
              label = "Feet",
              suffix = "ft",
              modifier = Modifier.weight(1f),
            )
            NumericInputField(
              value = heightInchesInput,
              onValueChange = { heightInchesInput = it },
              label = "Inches",
              suffix = "in",
              modifier = Modifier.weight(1f),
            )
          }
        }
        val ft = heightFeetInput.toDoubleOrNull() ?: 0.0
        val inch = heightInchesInput.toDoubleOrNull() ?: 0.0
        val breakdown = UnitConverterEngine.heightFromFeetInches(ft, inch)
        val cmFormatted = NumberFormatter.format(breakdown.centimeters, settings.decimalPrecision, settings.useGroupingSeparator)
        ResultHighlightCard(
          title = "Height Conversion",
          primaryValue = "$cmFormatted cm",
          subtitle = "${ft.toInt()} ft ${NumberFormatter.format(inch, 1, false)} in",
          rows = listOf(
            "Meters" to "${NumberFormatter.format(breakdown.meters, settings.decimalPrecision, settings.useGroupingSeparator)} m",
            "Total Inches" to "${NumberFormatter.format(breakdown.totalInches, 2, settings.useGroupingSeparator)} in",
            "Total Feet" to "${NumberFormatter.format(breakdown.totalInches / 12.0, 3, settings.useGroupingSeparator)} ft",
          ),
          onSaveToHistory = {
            onSaveHistory("${ft}ft ${inch}in", "$cmFormatted cm", "Height Converter")
          },
        )
      } else {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          Box(modifier = Modifier.padding(16.dp)) {
            NumericInputField(
              value = heightCmInput,
              onValueChange = { heightCmInput = it },
              label = "Centimeters",
              suffix = "cm",
            )
          }
        }
        val cm = heightCmInput.toDoubleOrNull() ?: 0.0
        val breakdown = UnitConverterEngine.heightFromCm(cm)
        val ftInStr = "${breakdown.feetPart} ft ${NumberFormatter.format(breakdown.inchesPart, 2, false)} in"
        ResultHighlightCard(
          title = "Height Conversion",
          primaryValue = ftInStr,
          subtitle = "$cm cm",
          rows = listOf(
            "Meters" to "${NumberFormatter.format(breakdown.meters, settings.decimalPrecision, settings.useGroupingSeparator)} m",
            "Total Inches" to "${NumberFormatter.format(breakdown.totalInches, 2, settings.useGroupingSeparator)} in",
            "Meter to Feet" to "${NumberFormatter.format(breakdown.meters * 3.28084, 3, settings.useGroupingSeparator)} ft",
          ),
          onSaveToHistory = {
            onSaveHistory("$cm cm", ftInStr, "Height Converter")
          },
        )
      }
    }

    // Standard Unit Converter Card (available for all categories including Height standard units)
    Card(
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        NumericInputField(
          value = inputText,
          onValueChange = { inputText = it },
          label = "Value (${fromUnit.symbol})",
          allowNegative = selectedCategory == UnitCategory.TEMPERATURE,
          testTagName = "converter_value_input",
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          UnitDropdown(
            label = "From",
            selected = fromUnit,
            units = units,
            onSelect = { fromUnit = it },
            modifier = Modifier.weight(1f),
          )
          FilledTonalIconButton(
            onClick = {
              val tmp = fromUnit
              fromUnit = toUnit
              toUnit = tmp
            },
            modifier = Modifier.testTag("converter_swap_btn"),
          ) {
            Icon(Icons.Rounded.SwapVert, contentDescription = "Swap units")
          }
          UnitDropdown(
            label = "To",
            selected = toUnit,
            units = units,
            onSelect = { toUnit = it },
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    val parsed = inputText.toDoubleOrNull()
    if (parsed != null) {
      val converted = UnitConverterEngine.convert(selectedCategory, parsed, fromUnit, toUnit)
      val formattedResult = NumberFormatter.format(converted, settings.decimalPrecision, settings.useGroupingSeparator)
      val allRows = units.filter { it.id != fromUnit.id }.map { target ->
        val valTarget = UnitConverterEngine.convert(selectedCategory, parsed, fromUnit, target)
        target.name to "${NumberFormatter.format(valTarget, settings.decimalPrecision, settings.useGroupingSeparator)} ${target.symbol}"
      }
      ResultHighlightCard(
        title = "${selectedCategory.title} Result",
        primaryValue = "$formattedResult ${toUnit.symbol}",
        subtitle = "$inputText ${fromUnit.symbol} = $formattedResult ${toUnit.symbol}",
        rows = allRows,
        onSaveToHistory = {
          onSaveHistory("$inputText ${fromUnit.symbol} → ${toUnit.symbol}", "$formattedResult ${toUnit.symbol}", "Unit Converter")
        },
      )
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}

@Composable
private fun UnitDropdown(
  label: String,
  selected: MeasureUnit,
  units: List<MeasureUnit>,
  onSelect: (MeasureUnit) -> Unit,
  modifier: Modifier = Modifier,
) {
  var expanded by remember { mutableStateOf(false) }
  Box(modifier = modifier) {
    OutlinedButton(
      onClick = { expanded = true },
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
          "${selected.name} (${selected.symbol})",
          style = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
          maxLines = 1,
        )
      }
      Icon(Icons.Rounded.ArrowDropDown, contentDescription = "Select $label unit")
    }
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
      units.forEach { unit ->
        DropdownMenuItem(
          text = { Text("${unit.name} (${unit.symbol})") },
          onClick = {
            onSelect(unit)
            expanded = false
          },
        )
      }
    }
  }
}
