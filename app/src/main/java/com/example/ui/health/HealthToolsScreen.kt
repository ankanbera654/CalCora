package com.example.ui.health

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.UserSettings
import com.example.domain.ActivityLevel
import com.example.domain.BiologicalSex
import com.example.domain.HealthCalculatorEngine
import com.example.domain.NumberFormatter
import com.example.ui.components.DisclaimerBanner
import com.example.ui.components.NumericInputField
import com.example.ui.components.ResultHighlightCard
import com.example.ui.components.ToolScreenContainer
import com.example.ui.components.ToolSelectorChips

enum class HealthToolTab(val id: String, val label: String) {
  BMI("bmi", "BMI"),
  BMR_CALORIES("bmr_calories", "BMR & Calories"),
  IDEAL_WEIGHT("ideal_weight", "Ideal Weight"),
  BODY_FAT("body_fat", "Body Fat %"),
  WATER_INTAKE("water_intake", "Water Intake"),
  WAIST_HEIGHT("waist_height", "Waist-to-Height"),
}

@Composable
fun HealthToolsScreen(
  initialToolId: String?,
  settings: UserSettings,
  isFavorite: Boolean,
  onToggleFavorite: () -> Unit,
  isPinned: Boolean,
  onTogglePin: () -> Unit,
  onSaveHistory: (String, String, String) -> Unit,
  onBack: (() -> Unit)? = null,
) {
  var selectedTab by remember(initialToolId) {
    mutableStateOf(HealthToolTab.entries.firstOrNull { it.id == initialToolId } ?: HealthToolTab.BMI)
  }

  ToolScreenContainer(
    title = "Health & Fitness",
    onBack = onBack,
    isFavorite = isFavorite,
    onToggleFavorite = onToggleFavorite,
    isPinned = isPinned,
    onTogglePin = onTogglePin,
  ) {
    ToolSelectorChips(
      items = HealthToolTab.entries,
      selected = selectedTab,
      labelOf = { it.label },
      onSelect = { selectedTab = it },
    )

    when (selectedTab) {
      HealthToolTab.BMI -> BmiCalculatorSection(settings, onSaveHistory)
      HealthToolTab.BMR_CALORIES -> BmrCalorieSection(settings, onSaveHistory)
      HealthToolTab.IDEAL_WEIGHT -> IdealWeightSection(settings, onSaveHistory)
      HealthToolTab.BODY_FAT -> BodyFatSection(settings, onSaveHistory)
      HealthToolTab.WATER_INTAKE -> WaterIntakeSection(settings, onSaveHistory)
      HealthToolTab.WAIST_HEIGHT -> WaistHeightSection(settings, onSaveHistory)
    }

    DisclaimerBanner(HealthCalculatorEngine.MEDICAL_DISCLAIMER)
    Spacer(modifier = Modifier.height(16.dp))
  }
}

@Composable
private fun BmiCalculatorSection(
  settings: UserSettings,
  onSaveHistory: (String, String, String) -> Unit,
) {
  var useMetric by remember { mutableStateOf(true) }
  var weightKgText by remember { mutableStateOf("70") }
  var heightCmText by remember { mutableStateOf("175") }
  var weightLbText by remember { mutableStateOf("154") }
  var heightFtText by remember { mutableStateOf("5") }
  var heightInText by remember { mutableStateOf("9") }

  SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
    SegmentedButton(
      selected = useMetric,
      onClick = { useMetric = true },
      shape = SegmentedButtonDefaults.itemShape(0, 2),
    ) { Text("Metric (kg / cm)") }
    SegmentedButton(
      selected = !useMetric,
      onClick = { useMetric = false },
      shape = SegmentedButtonDefaults.itemShape(1, 2),
    ) { Text("Imperial (lb / ft·in)") }
  }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      if (useMetric) {
        NumericInputField(weightKgText, { weightKgText = it }, "Weight", "kg", testTagName = "bmi_weight_input")
        NumericInputField(heightCmText, { heightCmText = it }, "Height", "cm", testTagName = "bmi_height_input")
      } else {
        NumericInputField(weightLbText, { weightLbText = it }, "Weight", "lb", testTagName = "bmi_weight_lb_input")
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          NumericInputField(heightFtText, { heightFtText = it }, "Height (ft)", "ft", modifier = Modifier.weight(1f))
          NumericInputField(heightInText, { heightInText = it }, "Inches", "in", modifier = Modifier.weight(1f))
        }
      }
    }
  }

  val weightKg = if (useMetric) weightKgText.toDoubleOrNull() else (weightLbText.toDoubleOrNull()?.times(0.45359237))
  val heightCm = if (useMetric) heightCmText.toDoubleOrNull() else {
    val ft = heightFtText.toDoubleOrNull() ?: 0.0
    val inch = heightInText.toDoubleOrNull() ?: 0.0
    (ft * 12.0 + inch) * 2.54
  }

  val result = if (weightKg != null && heightCm != null) HealthCalculatorEngine.calculateBmi(weightKg, heightCm) else null
  if (result != null) {
    val bmiStr = NumberFormatter.format(result.bmi, 1, false)
    val minW = if (useMetric) "${NumberFormatter.format(result.healthyWeightMinKg, 1, false)} kg" else "${NumberFormatter.format(result.healthyWeightMinKg / 0.45359237, 1, false)} lb"
    val maxW = if (useMetric) "${NumberFormatter.format(result.healthyWeightMaxKg, 1, false)} kg" else "${NumberFormatter.format(result.healthyWeightMaxKg / 0.45359237, 1, false)} lb"
    ResultHighlightCard(
      title = "Body Mass Index (BMI)",
      primaryValue = bmiStr,
      subtitle = "Category: ${result.category}",
      rows = listOf(
        "Healthy BMI Range" to result.healthyBmiRange,
        "Healthy Weight Range" to "$minW – $maxW",
      ),
      onSaveToHistory = {
        onSaveHistory("BMI (${NumberFormatter.format(weightKg!!, 1, false)}kg, ${NumberFormatter.format(heightCm!!, 1, false)}cm)", "$bmiStr (${result.category})", "Health")
      },
    )
  }
}

@Composable
private fun BmrCalorieSection(
  settings: UserSettings,
  onSaveHistory: (String, String, String) -> Unit,
) {
  var sex by remember { mutableStateOf(BiologicalSex.MALE) }
  var ageText by remember { mutableStateOf("28") }
  var heightText by remember { mutableStateOf("175") }
  var weightText by remember { mutableStateOf("70") }
  var activity by remember { mutableStateOf(ActivityLevel.MODERATE) }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        BiologicalSex.entries.forEachIndexed { idx, s ->
          SegmentedButton(
            selected = sex == s,
            onClick = { sex = s },
            shape = SegmentedButtonDefaults.itemShape(idx, BiologicalSex.entries.size),
          ) { Text(s.label) }
        }
      }
      NumericInputField(ageText, { ageText = it }, "Age", "years", isInteger = true)
      NumericInputField(heightText, { heightText = it }, "Height", "cm")
      NumericInputField(weightText, { weightText = it }, "Weight", "kg")
      Text("Activity Level", style = MaterialTheme.typography.labelLarge)
      ToolSelectorChips(
        items = ActivityLevel.entries,
        selected = activity,
        labelOf = { it.label.substringBefore(" (") },
        onSelect = { activity = it },
      )
    }
  }

  val age = ageText.toIntOrNull()
  val h = heightText.toDoubleOrNull()
  val w = weightText.toDoubleOrNull()
  val bmr = if (age != null && h != null && w != null) HealthCalculatorEngine.calculateBmr(sex, age, h, w) else null
  if (bmr != null) {
    val tdee = HealthCalculatorEngine.calculateDailyCalories(bmr, activity)
    val bmrStr = "${NumberFormatter.format(bmr, 0, settings.useGroupingSeparator)} kcal/day"
    val tdeeStr = "${NumberFormatter.format(tdee, 0, settings.useGroupingSeparator)} kcal/day"
    ResultHighlightCard(
      title = "Daily Calorie Requirement",
      primaryValue = tdeeStr,
      subtitle = "BMR (Resting): $bmrStr • ${activity.label}",
      rows = listOf(
        "Mild Weight Loss (-250 kcal)" to "${NumberFormatter.format((tdee - 250).coerceAtLeast(1200.0), 0, settings.useGroupingSeparator)} kcal/day",
        "Weight Loss (-500 kcal)" to "${NumberFormatter.format((tdee - 500).coerceAtLeast(1200.0), 0, settings.useGroupingSeparator)} kcal/day",
        "Weight Gain (+500 kcal)" to "${NumberFormatter.format(tdee + 500, 0, settings.useGroupingSeparator)} kcal/day",
      ),
      onSaveToHistory = {
        onSaveHistory("BMR/TDEE (${sex.label}, ${age}y, ${h}cm, ${w}kg)", tdeeStr, "Health")
      },
    )
  }
}

@Composable
private fun IdealWeightSection(
  settings: UserSettings,
  onSaveHistory: (String, String, String) -> Unit,
) {
  var sex by remember { mutableStateOf(BiologicalSex.MALE) }
  var heightText by remember { mutableStateOf("175") }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        BiologicalSex.entries.forEachIndexed { idx, s ->
          SegmentedButton(
            selected = sex == s,
            onClick = { sex = s },
            shape = SegmentedButtonDefaults.itemShape(idx, 2),
          ) { Text(s.label) }
        }
      }
      NumericInputField(heightText, { heightText = it }, "Height", "cm")
    }
  }

  val h = heightText.toDoubleOrNull()
  val res = if (h != null) HealthCalculatorEngine.calculateIdealWeight(sex, h) else null
  if (res != null) {
    val avgStr = "${NumberFormatter.format(res.averageKg, 1, false)} kg (${NumberFormatter.format(res.averageKg * 2.20462, 1, false)} lb)"
    ResultHighlightCard(
      title = "Estimated Ideal Weight",
      primaryValue = avgStr,
      subtitle = "Average across standard clinical formulas",
      rows = listOf(
        "Devine Formula" to "${NumberFormatter.format(res.devineKg, 1, false)} kg",
        "Robinson Formula" to "${NumberFormatter.format(res.robinsonKg, 1, false)} kg",
        "Miller Formula" to "${NumberFormatter.format(res.millerKg, 1, false)} kg",
        "Hamwi Formula" to "${NumberFormatter.format(res.hamwiKg, 1, false)} kg",
      ),
      onSaveToHistory = {
        onSaveHistory("Ideal Weight (${sex.label}, ${h}cm)", avgStr, "Health")
      },
    )
  }
}

@Composable
private fun BodyFatSection(
  settings: UserSettings,
  onSaveHistory: (String, String, String) -> Unit,
) {
  var sex by remember { mutableStateOf(BiologicalSex.MALE) }
  var heightText by remember { mutableStateOf("175") }
  var waistText by remember { mutableStateOf("82") }
  var neckText by remember { mutableStateOf("38") }
  var hipText by remember { mutableStateOf("95") }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        BiologicalSex.entries.forEachIndexed { idx, s ->
          SegmentedButton(
            selected = sex == s,
            onClick = { sex = s },
            shape = SegmentedButtonDefaults.itemShape(idx, 2),
          ) { Text(s.label) }
        }
      }
      NumericInputField(heightText, { heightText = it }, "Height", "cm")
      NumericInputField(waistText, { waistText = it }, "Waist Circumference", "cm")
      NumericInputField(neckText, { neckText = it }, "Neck Circumference", "cm")
      if (sex == BiologicalSex.FEMALE) {
        NumericInputField(hipText, { hipText = it }, "Hip Circumference", "cm")
      }
    }
  }

  val h = heightText.toDoubleOrNull()
  val w = waistText.toDoubleOrNull()
  val n = neckText.toDoubleOrNull()
  val hip = hipText.toDoubleOrNull() ?: 0.0
  val bf = if (h != null && w != null && n != null) HealthCalculatorEngine.calculateBodyFatPercent(sex, h, w, n, hip) else null
  if (bf != null) {
    val formatted = "${NumberFormatter.format(bf, 1, false)}%"
    val cat = if (sex == BiologicalSex.MALE) {
      when {
        bf < 6 -> "Essential Fat"
        bf < 14 -> "Athletes"
        bf < 18 -> "Fitness"
        bf < 25 -> "Average"
        else -> "Above Average"
      }
    } else {
      when {
        bf < 14 -> "Essential Fat"
        bf < 21 -> "Athletes"
        bf < 25 -> "Fitness"
        bf < 32 -> "Average"
        else -> "Above Average"
      }
    }
    ResultHighlightCard(
      title = "Body Fat Estimate (US Navy)",
      primaryValue = formatted,
      subtitle = "Range: $cat",
      onSaveToHistory = { onSaveHistory("Body Fat (${sex.label}, W=${w}cm)", "$formatted ($cat)", "Health") },
    )
  }
}

@Composable
private fun WaterIntakeSection(
  settings: UserSettings,
  onSaveHistory: (String, String, String) -> Unit,
) {
  var weightText by remember { mutableStateOf("70") }
  var exerciseMinsText by remember { mutableStateOf("30") }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      NumericInputField(weightText, { weightText = it }, "Body Weight", "kg")
      NumericInputField(exerciseMinsText, { exerciseMinsText = it }, "Daily Exercise", "min", isInteger = true)
    }
  }

  val w = weightText.toDoubleOrNull()
  val mins = exerciseMinsText.toIntOrNull()
  val liters = if (w != null && mins != null) HealthCalculatorEngine.calculateWaterIntakeLiters(w, mins) else null
  if (liters != null) {
    val litersStr = "${NumberFormatter.format(liters, 2, false)} L / day"
    val ozStr = "${NumberFormatter.format(liters * 33.814, 0, false)} fl oz"
    val glasses = NumberFormatter.format(liters / 0.25, 1, false)
    ResultHighlightCard(
      title = "Recommended Daily Water",
      primaryValue = litersStr,
      subtitle = "About $glasses glasses (250 mL each)",
      rows = listOf("Fluid Ounces (US)" to ozStr),
      onSaveToHistory = { onSaveHistory("Water Intake (${w}kg, ${mins}min)", litersStr, "Health") },
    )
  }
}

@Composable
private fun WaistHeightSection(
  settings: UserSettings,
  onSaveHistory: (String, String, String) -> Unit,
) {
  var waistText by remember { mutableStateOf("80") }
  var heightText by remember { mutableStateOf("175") }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      NumericInputField(waistText, { waistText = it }, "Waist Circumference", "cm")
      NumericInputField(heightText, { heightText = it }, "Height", "cm")
    }
  }

  val w = waistText.toDoubleOrNull()
  val h = heightText.toDoubleOrNull()
  val res = if (w != null && h != null) HealthCalculatorEngine.calculateWaistToHeight(w, h) else null
  if (res != null) {
    val ratioStr = NumberFormatter.format(res.ratio, 2, false)
    ResultHighlightCard(
      title = "Waist-to-Height Ratio",
      primaryValue = ratioStr,
      subtitle = "Status: ${res.category} (Target < 0.50)",
      onSaveToHistory = { onSaveHistory("Waist/Height (${w}cm/${h}cm)", "$ratioStr (${res.category})", "Health") },
    )
  }
}
