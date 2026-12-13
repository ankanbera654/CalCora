package com.example.ui.date

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.domain.DateAddUnit
import com.example.domain.DateCalculatorEngine
import com.example.domain.NumberFormatter
import com.example.domain.SimpleDate
import com.example.ui.components.NumericInputField
import com.example.ui.components.ResultHighlightCard
import com.example.ui.components.ToolScreenContainer
import com.example.ui.components.ToolSelectorChips
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.TimeZone

enum class DateToolTab(val id: String, val label: String) {
  DATE_DIFF("date_diff", "Date Difference"),
  ADD_SUB("date_add_sub", "Add / Subtract"),
  AGE("age_calc", "Age Calculator"),
  COUNTDOWN("countdown", "Countdown"),
  TIME_DURATION("time_duration", "Time Duration"),
  WORKING_DAYS("working_days", "Working Days"),
}

@Composable
fun DateToolsScreen(
  initialToolId: String?,
  isFavorite: Boolean,
  onToggleFavorite: () -> Unit,
  isPinned: Boolean,
  onTogglePin: () -> Unit,
  onSaveHistory: (String, String, String) -> Unit,
  onBack: (() -> Unit)? = null,
) {
  var selectedTab by remember(initialToolId) {
    mutableStateOf(DateToolTab.entries.firstOrNull { it.id == initialToolId } ?: DateToolTab.DATE_DIFF)
  }

  ToolScreenContainer(
    title = "Date & Time",
    onBack = onBack,
    isFavorite = isFavorite,
    onToggleFavorite = onToggleFavorite,
    isPinned = isPinned,
    onTogglePin = onTogglePin,
  ) {
    ToolSelectorChips(
      items = DateToolTab.entries,
      selected = selectedTab,
      labelOf = { it.label },
      onSelect = { selectedTab = it },
    )

    when (selectedTab) {
      DateToolTab.DATE_DIFF -> DateDifferenceSection(onSaveHistory)
      DateToolTab.ADD_SUB -> AddSubtractDateSection(onSaveHistory)
      DateToolTab.AGE -> AgeCalculatorSection(onSaveHistory)
      DateToolTab.COUNTDOWN -> CountdownSection(onSaveHistory)
      DateToolTab.TIME_DURATION -> TimeDurationSection(onSaveHistory)
      DateToolTab.WORKING_DAYS -> WorkingDaysSection(onSaveHistory)
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerField(
  label: String,
  date: SimpleDate,
  onDateSelected: (SimpleDate) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showDialog by remember { mutableStateOf(false) }

  OutlinedButton(
    onClick = { showDialog = true },
    shape = RoundedCornerShape(14.dp),
    modifier = modifier.fillMaxWidth(),
  ) {
    Icon(Icons.Rounded.CalendarToday, contentDescription = null)
    Column(
      modifier = Modifier
        .weight(1f)
        .padding(start = 10.dp),
    ) {
      Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text("${date.formatDisplay()} (${DateCalculatorEngine.dayOfWeekName(date)})", style = MaterialTheme.typography.bodyMedium)
    }
  }

  if (showDialog) {
    val utcCal = GregorianCalendar(TimeZone.getTimeZone("UTC")).apply {
      set(date.year, date.month - 1, date.day, 0, 0, 0)
      set(Calendar.MILLISECOND, 0)
    }
    val pickerState = rememberDatePickerState(initialSelectedDateMillis = utcCal.timeInMillis)
    DatePickerDialog(
      onDismissRequest = { showDialog = false },
      confirmButton = {
        TextButton(
          onClick = {
            pickerState.selectedDateMillis?.let { millis ->
              val picked = GregorianCalendar(TimeZone.getTimeZone("UTC")).apply { timeInMillis = millis }
              onDateSelected(
                SimpleDate(
                  year = picked.get(Calendar.YEAR),
                  month = picked.get(Calendar.MONTH) + 1,
                  day = picked.get(Calendar.DAY_OF_MONTH),
                )
              )
            }
            showDialog = false
          }
        ) { Text("OK") }
      },
      dismissButton = {
        TextButton(onClick = { showDialog = false }) { Text("Cancel") }
      },
    ) {
      DatePicker(state = pickerState)
    }
  }
}

@Composable
private fun DateDifferenceSection(onSaveHistory: (String, String, String) -> Unit) {
  val today = remember { SimpleDate.today() }
  var startDate by remember { mutableStateOf(SimpleDate(today.year, 1, 1)) }
  var endDate by remember { mutableStateOf(today) }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      DatePickerField("Start Date", startDate, { startDate = it })
      DatePickerField("End Date", endDate, { endDate = it })
    }
  }

  val diff = DateCalculatorEngine.calculateDateDifference(startDate, endDate)
  val summary = "${diff.years}y ${diff.months}m ${diff.days}d"
  ResultHighlightCard(
    title = "Date Difference",
    primaryValue = "${diff.totalDays} days",
    subtitle = "$summary • ${diff.weeks} weeks, ${diff.remainingDaysAfterWeeks} days",
    rows = listOf(
      "Years / Months / Days" to "${diff.years} years, ${diff.months} months, ${diff.days} days",
      "Weekdays (Mon–Fri)" to "${diff.weekdays} days",
      "Weekend Days" to "${diff.weekendDays} days",
    ),
    onSaveToHistory = {
      onSaveHistory("${startDate.formatIso()} to ${endDate.formatIso()}", "${diff.totalDays} days ($summary)", "Date")
    },
  )
}

@Composable
private fun AddSubtractDateSection(onSaveHistory: (String, String, String) -> Unit) {
  var baseDate by remember { mutableStateOf(SimpleDate.today()) }
  var isAdd by remember { mutableStateOf(true) }
  var amountText by remember { mutableStateOf("30") }
  var unit by remember { mutableStateOf(DateAddUnit.DAYS) }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      DatePickerField("Starting Date", baseDate, { baseDate = it })
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(selected = isAdd, onClick = { isAdd = true }, shape = SegmentedButtonDefaults.itemShape(0, 2)) { Text("Add (+)") }
        SegmentedButton(selected = !isAdd, onClick = { isAdd = false }, shape = SegmentedButtonDefaults.itemShape(1, 2)) { Text("Subtract (−)") }
      }
      NumericInputField(amountText, { amountText = it }, "Amount", isInteger = true)
      ToolSelectorChips(DateAddUnit.entries, unit, { it.label }) { unit = it }
    }
  }

  val amount = amountText.toIntOrNull() ?: 0
  val resultDate = DateCalculatorEngine.addOrSubtract(baseDate, amount, unit, isAdd)
  val dow = DateCalculatorEngine.dayOfWeekName(resultDate)
  val opSign = if (isAdd) "+" else "−"
  ResultHighlightCard(
    title = "Resulting Date",
    primaryValue = resultDate.formatDisplay(),
    subtitle = "Day of week: $dow",
    rows = listOf("ISO Format" to resultDate.formatIso()),
    onSaveToHistory = {
      onSaveHistory("${baseDate.formatIso()} $opSign $amount ${unit.label}", "${resultDate.formatDisplay()} ($dow)", "Date")
    },
  )
}

@Composable
private fun AgeCalculatorSection(onSaveHistory: (String, String, String) -> Unit) {
  var dob by remember { mutableStateOf(SimpleDate(1998, 6, 15)) }
  val today = remember { SimpleDate.today() }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      DatePickerField("Date of Birth", dob, { dob = it })
    }
  }

  val age = DateCalculatorEngine.calculateAge(dob, today)
  if (age == null) {
    ResultHighlightCard(
      title = "Age Calculator",
      primaryValue = "Future Date",
      subtitle = "Date of birth cannot be in the future.",
    )
  } else {
    val ageStr = "${age.years} yrs, ${age.months} mos, ${age.days} days"
    ResultHighlightCard(
      title = "Exact Age",
      primaryValue = "${age.years} years",
      subtitle = "$ageStr",
      rows = listOf(
        "Born On" to age.bornDayOfWeek,
        "Next Birthday In" to "${age.nextBirthdayDays} days (${age.nextBirthdayMonths}m ${age.nextBirthdayRemDays}d)",
        "Total Days Lived" to "${age.totalDaysLived} days",
        "Total Weeks Lived" to "${age.totalDaysLived / 7} weeks",
      ),
      onSaveToHistory = { onSaveHistory("DOB ${dob.formatIso()}", ageStr, "Date") },
    )
  }
}

@Composable
private fun CountdownSection(onSaveHistory: (String, String, String) -> Unit) {
  val today = remember { SimpleDate.today() }
  var targetDate by remember { mutableStateOf(DateCalculatorEngine.addOrSubtract(today, 30, DateAddUnit.DAYS, true)) }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      DatePickerField("Target Date", targetDate, { targetDate = it })
    }
  }

  val days = DateCalculatorEngine.daysUntilTarget(targetDate, today)
  val titleText = if (days >= 0) "$days days remaining" else "${-days} days ago"
  val diff = DateCalculatorEngine.calculateDateDifference(today, targetDate)
  ResultHighlightCard(
    title = "Countdown",
    primaryValue = titleText,
    subtitle = "Target: ${targetDate.formatDisplay()} (${DateCalculatorEngine.dayOfWeekName(targetDate)})",
    rows = listOf(
      "Weeks & Days" to "${diff.weeks} weeks, ${diff.remainingDaysAfterWeeks} days",
      "Weekdays Between" to "${diff.weekdays} days",
    ),
    onSaveToHistory = { onSaveHistory("Countdown to ${targetDate.formatIso()}", titleText, "Date") },
  )
}

@Composable
private fun TimeDurationSection(onSaveHistory: (String, String, String) -> Unit) {
  var startHour by remember { mutableStateOf("09") }
  var startMin by remember { mutableStateOf("30") }
  var endHour by remember { mutableStateOf("17") }
  var endMin by remember { mutableStateOf("45") }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Text("Start Time (24-hour)", style = MaterialTheme.typography.labelLarge)
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        NumericInputField(startHour, { startHour = it }, "Hour (0-23)", isInteger = true, modifier = Modifier.weight(1f))
        NumericInputField(startMin, { startMin = it }, "Min (0-59)", isInteger = true, modifier = Modifier.weight(1f))
      }
      Text("End Time (24-hour)", style = MaterialTheme.typography.labelLarge)
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        NumericInputField(endHour, { endHour = it }, "Hour (0-23)", isInteger = true, modifier = Modifier.weight(1f))
        NumericInputField(endMin, { endMin = it }, "Min (0-59)", isInteger = true, modifier = Modifier.weight(1f))
      }
    }
  }

  val sh = (startHour.toIntOrNull() ?: 0).coerceIn(0, 23)
  val sm = (startMin.toIntOrNull() ?: 0).coerceIn(0, 59)
  val eh = (endHour.toIntOrNull() ?: 0).coerceIn(0, 23)
  val em = (endMin.toIntOrNull() ?: 0).coerceIn(0, 59)
  val dur = DateCalculatorEngine.calculateTimeDuration(sh, sm, eh, em)
  val durStr = "${dur.hours}h ${dur.minutes}m"
  ResultHighlightCard(
    title = "Time Duration",
    primaryValue = durStr,
    subtitle = if (dur.crossesMidnight) "Spans across midnight (next day)" else "Same day duration",
    rows = listOf(
      "Total Minutes" to "${dur.totalMinutes} min",
      "Decimal Hours" to "${NumberFormatter.format(dur.decimalHours, 2, false)} hrs",
    ),
    onSaveToHistory = {
      onSaveHistory("${sh}:${sm.toString().padStart(2, '0')} → ${eh}:${em.toString().padStart(2, '0')}", durStr, "Time")
    },
  )
}

@Composable
private fun WorkingDaysSection(onSaveHistory: (String, String, String) -> Unit) {
  val today = remember { SimpleDate.today() }
  var startDate by remember { mutableStateOf(today) }
  var endDate by remember { mutableStateOf(DateCalculatorEngine.addOrSubtract(today, 14, DateAddUnit.DAYS, true)) }
  var includeEnd by remember { mutableStateOf(true) }

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      DatePickerField("Start Date", startDate, { startDate = it })
      DatePickerField("End Date", endDate, { endDate = it })
      Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = includeEnd, onCheckedChange = { includeEnd = it })
        Text("Include end date in count", style = MaterialTheme.typography.bodyMedium)
      }
    }
  }

  val working = DateCalculatorEngine.calculateWorkingDays(startDate, endDate, includeEnd)
  val diff = DateCalculatorEngine.calculateDateDifference(startDate, endDate)
  val total = if (includeEnd) diff.totalDays + 1 else diff.totalDays
  ResultHighlightCard(
    title = "Working Days (Mon–Fri)",
    primaryValue = "$working business days",
    subtitle = "Out of $total total calendar days",
    rows = listOf("Weekend Days" to "${(total - working).coerceAtLeast(0)} days"),
    onSaveToHistory = {
      onSaveHistory("Workdays ${startDate.formatIso()}..${endDate.formatIso()}", "$working days", "Date")
    },
  )
}
