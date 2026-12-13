package com.example.ui.math

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.UserSettings
import com.example.domain.Fraction
import com.example.domain.FractionOp
import com.example.domain.MathToolsEngine
import com.example.domain.NumberFormatter
import com.example.ui.components.NumericInputField
import com.example.ui.components.ResultHighlightCard
import com.example.ui.components.ToolScreenContainer
import com.example.ui.components.ToolSelectorChips

enum class MathToolTab(val id: String, val label: String) {
  PERCENTAGE("math_percentage", "Percentage"),
  AVERAGE("math_average", "Average"),
  RATIO("math_ratio", "Ratio & Proportion"),
  LCM_GCD("math_lcm_gcd", "LCM & HCF"),
  PRIME("math_prime", "Prime & Factors"),
  SQUARE_CUBE("math_square_cube", "Square & Cube"),
  RANDOM("math_random", "Random"),
  FRACTION("math_fraction", "Fraction & Decimal"),
  BASE_CONVERTER("math_base", "Number Bases"),
}

@Composable
fun MathToolsScreen(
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
    mutableStateOf(MathToolTab.entries.firstOrNull { it.id == initialToolId } ?: MathToolTab.PERCENTAGE)
  }

  ToolScreenContainer(
    title = "Mathematics Tools",
    onBack = onBack,
    isFavorite = isFavorite,
    onToggleFavorite = onToggleFavorite,
    isPinned = isPinned,
    onTogglePin = onTogglePin,
  ) {
    ToolSelectorChips(
      items = MathToolTab.entries,
      selected = selectedTab,
      labelOf = { it.label },
      onSelect = { selectedTab = it },
    )

    when (selectedTab) {
      MathToolTab.PERCENTAGE -> PercentageSection(settings, onSaveHistory)
      MathToolTab.AVERAGE -> AverageSection(settings, onSaveHistory)
      MathToolTab.RATIO -> RatioSection(settings, onSaveHistory)
      MathToolTab.LCM_GCD -> LcmGcdSection(onSaveHistory)
      MathToolTab.PRIME -> PrimeSection(onSaveHistory)
      MathToolTab.SQUARE_CUBE -> SquareCubeSection(settings, onSaveHistory)
      MathToolTab.RANDOM -> RandomSection(onSaveHistory)
      MathToolTab.FRACTION -> FractionSection(settings, onSaveHistory)
      MathToolTab.BASE_CONVERTER -> BaseConverterSection(onSaveHistory)
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}

@Composable
private fun PercentageSection(settings: UserSettings, onSaveHistory: (String, String, String) -> Unit) {
  var mode by remember { mutableStateOf(0) }
  var xText by remember { mutableStateOf("25") }
  var yText by remember { mutableStateOf("400") }

  Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        listOf("X% of Y", "X is ?% of Y", "% Change").forEachIndexed { idx, label ->
          SegmentedButton(mode == idx, { mode = idx }, SegmentedButtonDefaults.itemShape(idx, 3)) {
            Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
          }
        }
      }
      NumericInputField(xText, { xText = it }, if (mode == 0) "Percentage (X%)" else "Value X", allowNegative = true)
      NumericInputField(yText, { yText = it }, "Value Y", allowNegative = true)
    }
  }

  val x = xText.toDoubleOrNull()
  val y = yText.toDoubleOrNull()
  if (x != null && y != null) {
    when (mode) {
      0 -> {
        val ans = (x / 100.0) * y
        val fmt = NumberFormatter.format(ans, settings.decimalPrecision, settings.useGroupingSeparator)
        ResultHighlightCard("$xText% of $yText", fmt, onSaveToHistory = { onSaveHistory("$xText% of $yText", fmt, "Math") })
      }
      1 -> if (y != 0.0) {
        val ans = (x / y) * 100.0
        val fmt = "${NumberFormatter.format(ans, settings.decimalPrecision, settings.useGroupingSeparator)}%"
        ResultHighlightCard("$xText is what % of $yText", fmt, onSaveToHistory = { onSaveHistory("$xText / $yText %", fmt, "Math") })
      }
      else -> if (x != 0.0) {
        val ans = ((y - x) / kotlin.math.abs(x)) * 100.0
        val fmt = "${if (ans >= 0) "+" else ""}${NumberFormatter.format(ans, settings.decimalPrecision, settings.useGroupingSeparator)}%"
        ResultHighlightCard("% Change ($xText → $yText)", fmt, onSaveToHistory = { onSaveHistory("% Change $xText→$yText", fmt, "Math") })
      }
    }
  }
}

@Composable
private fun AverageSection(settings: UserSettings, onSaveHistory: (String, String, String) -> Unit) {
  var rawList by remember { mutableStateOf("12, 18, 25, 18, 30, 42") }

  Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      OutlinedTextField(
        value = rawList,
        onValueChange = { rawList = it },
        label = { Text("Numbers (comma or space separated)") },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }

  val numbers = rawList.split(',', ' ', '\n').mapNotNull { it.trim().toDoubleOrNull() }
  val res = MathToolsEngine.calculateAverage(numbers)
  if (res != null) {
    val meanFmt = NumberFormatter.format(res.mean, settings.decimalPrecision, settings.useGroupingSeparator)
    val modesStr = if (res.modes.isEmpty()) "None" else res.modes.joinToString(", ") { NumberFormatter.format(it, settings.decimalPrecision, false) }
    ResultHighlightCard(
      title = "Mean (Average)",
      primaryValue = meanFmt,
      subtitle = "Count: ${res.count} numbers",
      rows = listOf(
        "Median" to NumberFormatter.format(res.median, settings.decimalPrecision, settings.useGroupingSeparator),
        "Mode" to modesStr,
        "Sum" to NumberFormatter.format(res.sum, settings.decimalPrecision, settings.useGroupingSeparator),
        "Min / Max" to "${NumberFormatter.format(res.min, 4, false)} / ${NumberFormatter.format(res.max, 4, false)}",
        "Range" to NumberFormatter.format(res.range, settings.decimalPrecision, settings.useGroupingSeparator),
      ),
      onSaveToHistory = { onSaveHistory("Avg(${numbers.size} items)", meanFmt, "Math") },
    )
  }
}

@Composable
private fun RatioSection(settings: UserSettings, onSaveHistory: (String, String, String) -> Unit) {
  var aText by remember { mutableStateOf("16") }
  var bText by remember { mutableStateOf("9") }
  var cText by remember { mutableStateOf("1920") }

  Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Text("Solve A : B = C : X", style = MaterialTheme.typography.titleSmall)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        NumericInputField(aText, { aText = it }, "A", modifier = Modifier.weight(1f))
        NumericInputField(bText, { bText = it }, "B", modifier = Modifier.weight(1f))
        NumericInputField(cText, { cText = it }, "C", modifier = Modifier.weight(1f))
      }
    }
  }

  val a = aText.toDoubleOrNull()
  val b = bText.toDoubleOrNull()
  val c = cText.toDoubleOrNull()
  val x = if (a != null && b != null && c != null) MathToolsEngine.solveProportion(a, b, c) else null
  val aLong = aText.toLongOrNull()
  val bLong = bText.toLongOrNull()
  val simplified = if (aLong != null && bLong != null) MathToolsEngine.simplifyRatio(aLong, bLong) else null
  if (x != null) {
    val xFmt = NumberFormatter.format(x, settings.decimalPrecision, settings.useGroupingSeparator)
    val rows = if (simplified != null) {
      listOf("Simplified Ratio (A:B)" to "${simplified.first} : ${simplified.second}")
    } else emptyList()
    ResultHighlightCard(
      title = "Proportion Solution (X)",
      primaryValue = xFmt,
      subtitle = "$aText : $bText = $cText : $xFmt",
      rows = rows,
      onSaveToHistory = { onSaveHistory("$aText:$bText = $cText:X", "X = $xFmt", "Math") },
    )
  }
}

@Composable
private fun LcmGcdSection(onSaveHistory: (String, String, String) -> Unit) {
  var rawNums by remember { mutableStateOf("12, 18, 24") }

  Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
    Column(modifier = Modifier.padding(16.dp)) {
      OutlinedTextField(
        value = rawNums,
        onValueChange = { rawNums = it },
        label = { Text("Integers (comma or space separated)") },
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }

  val nums = rawNums.split(',', ' ', '\n').mapNotNull { it.trim().toLongOrNull() }.filter { it > 0 }
  if (nums.size >= 2) {
    val lcm = MathToolsEngine.lcmList(nums)
    val gcd = MathToolsEngine.gcdList(nums)
    if (lcm != null && gcd != null) {
      ResultHighlightCard(
        title = "LCM & HCF / GCD",
        primaryValue = "LCM: $lcm",
        subtitle = "HCF / GCD: $gcd",
        rows = listOf(
          "Inputs" to nums.joinToString(", "),
          "Coprime?" to if (gcd == 1L) "Yes (GCD = 1)" else "No",
        ),
        onSaveToHistory = { onSaveHistory("LCM/GCD(${nums.joinToString(",")})", "LCM=$lcm, GCD=$gcd", "Math") },
      )
    }
  }
}

@Composable
private fun PrimeSection(onSaveHistory: (String, String, String) -> Unit) {
  var numText by remember { mutableStateOf("360") }

  Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
    Column(modifier = Modifier.padding(16.dp)) {
      NumericInputField(numText, { numText = it }, "Integer (2 to 10,000,000,000)", isInteger = true)
    }
  }

  val n = numText.toLongOrNull()
  val info = if (n != null) MathToolsEngine.analyzePrime(n) else null
  if (info != null) {
    val factorStr = info.primeFactors.entries.joinToString(" × ") { (p, exp) -> if (exp > 1) "$p^$exp" else "$p" }
    ResultHighlightCard(
      title = "Prime & Factorization",
      primaryValue = if (info.isPrime) "Prime" else "Composite",
      subtitle = "Prime factors: $factorStr",
      rows = listOf("Divisors (${info.divisors.size})" to info.divisors.take(24).joinToString(", ") + if (info.divisors.size > 24) "…" else ""),
      onSaveToHistory = { onSaveHistory("Factorize $n", factorStr, "Math") },
    )
  }
}

@Composable
private fun SquareCubeSection(settings: UserSettings, onSaveHistory: (String, String, String) -> Unit) {
  var numText by remember { mutableStateOf("16") }

  Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
    Column(modifier = Modifier.padding(16.dp)) {
      NumericInputField(numText, { numText = it }, "Number", allowNegative = true)
    }
  }

  val n = numText.toDoubleOrNull()
  if (n != null) {
    val (sq, cu, roots) = MathToolsEngine.squareAndCube(n)
    val sqStr = NumberFormatter.format(sq, settings.decimalPrecision, settings.useGroupingSeparator)
    val cuStr = NumberFormatter.format(cu, settings.decimalPrecision, settings.useGroupingSeparator)
    val sqrtStr = roots.first?.let { NumberFormatter.format(it, settings.decimalPrecision, settings.useGroupingSeparator) } ?: "Undefined (negative)"
    val cbrtStr = NumberFormatter.format(roots.second, settings.decimalPrecision, settings.useGroupingSeparator)
    ResultHighlightCard(
      title = "Powers & Roots of $numText",
      primaryValue = "x² = $sqStr",
      rows = listOf(
        "Cube (x³)" to cuStr,
        "Square Root (√x)" to sqrtStr,
        "Cube Root (∛x)" to cbrtStr,
      ),
      onSaveToHistory = { onSaveHistory("Powers($numText)", "x²=$sqStr, x³=$cuStr", "Math") },
    )
  }
}

@Composable
private fun RandomSection(onSaveHistory: (String, String, String) -> Unit) {
  var minText by remember { mutableStateOf("1") }
  var maxText by remember { mutableStateOf("100") }
  var countText by remember { mutableStateOf("5") }
  var allowDuplicates by remember { mutableStateOf(false) }
  var generated by remember { mutableStateOf(MathToolsEngine.generateRandomNumbers(1, 100, 5, false).orEmpty()) }
  var errorMsg by remember { mutableStateOf<String?>(null) }

  Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        NumericInputField(minText, { minText = it }, "Min", allowNegative = true, isInteger = true, modifier = Modifier.weight(1f))
        NumericInputField(maxText, { maxText = it }, "Max", allowNegative = true, isInteger = true, modifier = Modifier.weight(1f))
      }
      NumericInputField(countText, { countText = it }, "Count (1–100)", isInteger = true)
      Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = allowDuplicates, onCheckedChange = { allowDuplicates = it })
        Text("Allow duplicate numbers")
      }
      Button(
        onClick = {
          val mn = minText.toLongOrNull()
          val mx = maxText.toLongOrNull()
          val cnt = countText.toIntOrNull()
          val res = if (mn != null && mx != null && cnt != null) MathToolsEngine.generateRandomNumbers(mn, mx, cnt, allowDuplicates) else null
          if (res != null) {
            generated = res
            errorMsg = null
          } else {
            errorMsg = "Check min ≤ max and range size ≥ count"
          }
        },
        modifier = Modifier.fillMaxWidth(),
      ) { Text("Generate Random Numbers") }
    }
  }

  if (errorMsg != null) {
    ResultHighlightCard("Invalid Range", errorMsg!!)
  } else if (generated.isNotEmpty()) {
    val joined = generated.joinToString(", ")
    ResultHighlightCard(
      title = "Generated Numbers",
      primaryValue = joined,
      onSaveToHistory = { onSaveHistory("Random [$minText..$maxText] ×$countText", joined, "Math") },
    )
  }
}

@Composable
private fun FractionSection(settings: UserSettings, onSaveHistory: (String, String, String) -> Unit) {
  var isFractionOpMode by remember { mutableStateOf(true) }
  var n1 by remember { mutableStateOf("1") }
  var d1 by remember { mutableStateOf("2") }
  var n2 by remember { mutableStateOf("3") }
  var d2 by remember { mutableStateOf("4") }
  var op by remember { mutableStateOf(FractionOp.ADD) }
  var decimalInput by remember { mutableStateOf("0.625") }

  SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
    SegmentedButton(isFractionOpMode, { isFractionOpMode = true }, SegmentedButtonDefaults.itemShape(0, 2)) { Text("Fraction Calculator") }
    SegmentedButton(!isFractionOpMode, { isFractionOpMode = false }, SegmentedButtonDefaults.itemShape(1, 2)) { Text("Decimal → Fraction") }
  }

  if (isFractionOpMode) {
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          NumericInputField(n1, { n1 = it }, "Num 1", allowNegative = true, isInteger = true, modifier = Modifier.weight(1f))
          NumericInputField(d1, { d1 = it }, "Den 1", isInteger = true, modifier = Modifier.weight(1f))
        }
        ToolSelectorChips(FractionOp.entries, op, { it.symbol }) { op = it }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          NumericInputField(n2, { n2 = it }, "Num 2", allowNegative = true, isInteger = true, modifier = Modifier.weight(1f))
          NumericInputField(d2, { d2 = it }, "Den 2", isInteger = true, modifier = Modifier.weight(1f))
        }
      }
    }
    val f1 = n1.toLongOrNull()?.let { a -> d1.toLongOrNull()?.let { b -> Fraction(a, b) } }
    val f2 = n2.toLongOrNull()?.let { a -> d2.toLongOrNull()?.let { b -> Fraction(a, b) } }
    val res = if (f1 != null && f2 != null) MathToolsEngine.calculateFraction(f1, f2, op) else null
    if (res != null) {
      val fracStr = "${res.numerator}/${res.denominator}"
      ResultHighlightCard(
        title = "Simplified Fraction",
        primaryValue = fracStr,
        subtitle = "Mixed: ${res.toMixedString()}",
        rows = listOf("Decimal Value" to NumberFormatter.format(res.toDecimal(), settings.decimalPrecision, false)),
        onSaveToHistory = { onSaveHistory("$n1/$d1 ${op.symbol} $n2/$d2", fracStr, "Math") },
      )
    }
  } else {
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
      Column(modifier = Modifier.padding(16.dp)) {
        NumericInputField(decimalInput, { decimalInput = it }, "Decimal Number", allowNegative = true)
      }
    }
    val d = decimalInput.toDoubleOrNull()
    if (d != null) {
      val frac = MathToolsEngine.decimalToFraction(d)
      val fracStr = "${frac.numerator}/${frac.denominator}"
      ResultHighlightCard(
        title = "Fraction Equivalent",
        primaryValue = fracStr,
        subtitle = "Mixed Number: ${frac.toMixedString()}",
        onSaveToHistory = { onSaveHistory("Dec → Frac ($decimalInput)", fracStr, "Math") },
      )
    }
  }
}

@Composable
private fun BaseConverterSection(onSaveHistory: (String, String, String) -> Unit) {
  var radix by remember { mutableStateOf(10) }
  var rawInput by remember { mutableStateOf("255") }

  Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        listOf(10 to "DEC", 2 to "BIN", 8 to "OCT", 16 to "HEX").forEachIndexed { idx, (r, label) ->
          SegmentedButton(radix == r, { radix = r }, SegmentedButtonDefaults.itemShape(idx, 4)) {
            Text(label, style = MaterialTheme.typography.labelSmall)
          }
        }
      }
      OutlinedTextField(
        value = rawInput,
        onValueChange = { rawInput = it.uppercase() },
        label = { Text("Input (Base $radix)") },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }

  val res = MathToolsEngine.convertBase(rawInput, radix)
  if (res != null) {
    ResultHighlightCard(
      title = "Number Base Conversion",
      primaryValue = "HEX: ${res.hex}",
      rows = listOf(
        "Decimal (Base 10)" to res.decimal,
        "Binary (Base 2)" to res.binary,
        "Octal (Base 8)" to res.octal,
        "Hexadecimal (Base 16)" to res.hex,
      ),
      onSaveToHistory = { onSaveHistory("Base$radix($rawInput)", "DEC=${res.decimal}, BIN=${res.binary}, HEX=${res.hex}", "Math") },
    )
  } else if (rawInput.isNotBlank()) {
    ResultHighlightCard("Invalid Base $radix Input", "Please enter valid digits for base $radix.")
  }
}
