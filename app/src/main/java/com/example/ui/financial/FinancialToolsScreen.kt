package com.example.ui.financial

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
import androidx.compose.material3.FilterChip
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
import com.example.domain.CompoundingFrequency
import com.example.domain.FinancialCalculatorEngine
import com.example.domain.NumberFormatter
import com.example.ui.components.NumericInputField
import com.example.ui.components.ResultHighlightCard
import com.example.ui.components.ToolScreenContainer
import com.example.ui.components.ToolSelectorChips

enum class FinancialToolTab(val id: String, val label: String) {
  EMI("emi", "EMI"),
  SIMPLE_INTEREST("simple_interest", "Simple Interest"),
  COMPOUND_INTEREST("compound_interest", "Compound Interest"),
  LOAN_REPAYMENT("loan_repayment", "Loan Repayment"),
  GST("gst", "GST"),
  DISCOUNT("discount", "Discount"),
  PROFIT_LOSS("profit_loss", "Profit & Loss"),
  PERCENT_CHANGE("percent_change", "% Increase / Decrease"),
  TIP_SPLIT("tip_split", "Tip & Split Bill"),
  SAVINGS("savings", "Savings"),
}

@Composable
fun FinancialToolsScreen(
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
    mutableStateOf(FinancialToolTab.entries.firstOrNull { it.id == initialToolId } ?: FinancialToolTab.EMI)
  }

  ToolScreenContainer(
    title = "Financial Calculators",
    onBack = onBack,
    isFavorite = isFavorite,
    onToggleFavorite = onToggleFavorite,
    isPinned = isPinned,
    onTogglePin = onTogglePin,
  ) {
    ToolSelectorChips(
      items = FinancialToolTab.entries,
      selected = selectedTab,
      labelOf = { it.label },
      onSelect = { selectedTab = it },
    )

    when (selectedTab) {
      FinancialToolTab.EMI -> EmiSection(settings, onSaveHistory)
      FinancialToolTab.SIMPLE_INTEREST -> SimpleInterestSection(settings, onSaveHistory)
      FinancialToolTab.COMPOUND_INTEREST -> CompoundInterestSection(settings, onSaveHistory)
      FinancialToolTab.LOAN_REPAYMENT -> LoanRepaymentSection(settings, onSaveHistory)
      FinancialToolTab.GST -> GstSection(settings, onSaveHistory)
      FinancialToolTab.DISCOUNT -> DiscountSection(settings, onSaveHistory)
      FinancialToolTab.PROFIT_LOSS -> ProfitLossSection(settings, onSaveHistory)
      FinancialToolTab.PERCENT_CHANGE -> PercentChangeSection(settings, onSaveHistory)
      FinancialToolTab.TIP_SPLIT -> TipSplitSection(settings, onSaveHistory)
      FinancialToolTab.SAVINGS -> SavingsSection(settings, onSaveHistory)
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}

private fun fmtMoney(value: Double, settings: UserSettings): String =
  NumberFormatter.format(value, 2.coerceAtMost(settings.decimalPrecision.coerceAtLeast(2)), settings.useGroupingSeparator)

@Composable
private fun EmiSection(settings: UserSettings, onSaveHistory: (String, String, String) -> Unit) {
  var principalText by remember { mutableStateOf("500000") }
  var rateText by remember { mutableStateOf("8.5") }
  var tenureText by remember { mutableStateOf("60") }
  var inYears by remember { mutableStateOf(false) }

  Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      NumericInputField(principalText, { principalText = it }, "Loan Amount")
      NumericInputField(rateText, { rateText = it }, "Annual Interest Rate", "%")
      NumericInputField(tenureText, { tenureText = it }, if (inYears) "Tenure (Years)" else "Tenure (Months)", isInteger = true)
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(!inYears, { inYears = false }, SegmentedButtonDefaults.itemShape(0, 2)) { Text("Months") }
        SegmentedButton(inYears, { inYears = true }, SegmentedButtonDefaults.itemShape(1, 2)) { Text("Years") }
      }
    }
  }

  val p = principalText.toDoubleOrNull()
  val r = rateText.toDoubleOrNull()
  val rawT = tenureText.toIntOrNull()
  val months = if (rawT != null) if (inYears) rawT * 12 else rawT else null
  val res = if (p != null && r != null && months != null) FinancialCalculatorEngine.calculateEmi(p, r, months) else null
  if (res != null) {
    val emiStr = fmtMoney(res.monthlyEmi, settings)
    ResultHighlightCard(
      title = "Monthly EMI",
      primaryValue = emiStr,
      subtitle = "Over $months months at $rateText% p.a.",
      rows = listOf(
        "Principal Amount" to fmtMoney(p!!, settings),
        "Total Interest" to fmtMoney(res.totalInterest, settings),
        "Total Payment" to fmtMoney(res.totalPayment, settings),
      ),
      onSaveToHistory = { onSaveHistory("EMI ($principalText @ $rateText% × ${months}m)", emiStr, "Finance") },
    )
  }
}

@Composable
private fun SimpleInterestSection(settings: UserSettings, onSaveHistory: (String, String, String) -> Unit) {
  var principal by remember { mutableStateOf("10000") }
  var rate by remember { mutableStateOf("6.5") }
  var years by remember { mutableStateOf("3") }

  Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      NumericInputField(principal, { principal = it }, "Principal Amount")
      NumericInputField(rate, { rate = it }, "Annual Interest Rate", "%")
      NumericInputField(years, { years = it }, "Time Period", "years")
    }
  }

  val p = principal.toDoubleOrNull()
  val r = rate.toDoubleOrNull()
  val t = years.toDoubleOrNull()
  val res = if (p != null && r != null && t != null) FinancialCalculatorEngine.simpleInterest(p, r, t) else null
  if (res != null) {
    val totalStr = fmtMoney(res.totalAmount, settings)
    ResultHighlightCard(
      title = "Simple Interest Total",
      primaryValue = totalStr,
      rows = listOf(
        "Principal" to fmtMoney(res.principal, settings),
        "Interest Earned" to fmtMoney(res.interest, settings),
      ),
      onSaveToHistory = { onSaveHistory("SI ($principal @ $rate% × ${years}y)", totalStr, "Finance") },
    )
  }
}

@Composable
private fun CompoundInterestSection(settings: UserSettings, onSaveHistory: (String, String, String) -> Unit) {
  var principal by remember { mutableStateOf("10000") }
  var rate by remember { mutableStateOf("7") }
  var years by remember { mutableStateOf("5") }
  var freq by remember { mutableStateOf(CompoundingFrequency.MONTHLY) }

  Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      NumericInputField(principal, { principal = it }, "Principal Amount")
      NumericInputField(rate, { rate = it }, "Annual Rate", "%")
      NumericInputField(years, { years = it }, "Time Period", "years")
      Text("Compounding Frequency", style = MaterialTheme.typography.labelLarge)
      ToolSelectorChips(CompoundingFrequency.entries, freq, { it.label }) { freq = it }
    }
  }

  val p = principal.toDoubleOrNull()
  val r = rate.toDoubleOrNull()
  val t = years.toDoubleOrNull()
  val res = if (p != null && r != null && t != null) FinancialCalculatorEngine.compoundInterest(p, r, t, freq) else null
  if (res != null) {
    val totalStr = fmtMoney(res.totalAmount, settings)
    ResultHighlightCard(
      title = "Compound Interest Total",
      primaryValue = totalStr,
      subtitle = "Compounded ${freq.label}",
      rows = listOf(
        "Principal" to fmtMoney(res.principal, settings),
        "Interest Earned" to fmtMoney(res.interest, settings),
      ),
      onSaveToHistory = { onSaveHistory("CI ($principal @ $rate% × ${years}y)", totalStr, "Finance") },
    )
  }
}

@Composable
private fun LoanRepaymentSection(settings: UserSettings, onSaveHistory: (String, String, String) -> Unit) {
  var loanText by remember { mutableStateOf("25000") }
  var rateText by remember { mutableStateOf("7.5") }
  var paymentText by remember { mutableStateOf("600") }

  Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      NumericInputField(loanText, { loanText = it }, "Loan Balance")
      NumericInputField(rateText, { rateText = it }, "Annual Interest Rate", "%")
      NumericInputField(paymentText, { paymentText = it }, "Monthly Payment")
    }
  }

  val p = loanText.toDoubleOrNull()
  val r = rateText.toDoubleOrNull()
  val pay = paymentText.toDoubleOrNull()
  val res = if (p != null && r != null && pay != null) FinancialCalculatorEngine.calculateLoanRepayment(p, r, pay) else null
  if (p != null && r != null && pay != null && res == null) {
    ResultHighlightCard(
      title = "Loan Repayment",
      primaryValue = "Payment too low",
      subtitle = "Monthly payment must exceed monthly interest (${fmtMoney(p * (r / 12.0 / 100.0), settings)}) to reduce principal.",
    )
  } else if (res != null) {
    val durStr = "${res.monthsToPayOff} months (${res.yearsPart}y ${res.remMonthsPart}m)"
    ResultHighlightCard(
      title = "Payoff Timeline",
      primaryValue = durStr,
      rows = listOf(
        "Total Interest" to fmtMoney(res.totalInterest, settings),
        "Total Paid" to fmtMoney(res.totalPaid, settings),
      ),
      onSaveToHistory = { onSaveHistory("Loan $loanText @ $paymentText/mo", durStr, "Finance") },
    )
  }
}

@Composable
private fun GstSection(settings: UserSettings, onSaveHistory: (String, String, String) -> Unit) {
  var amountText by remember { mutableStateOf("1000") }
  var gstText by remember { mutableStateOf("18") }
  var inclusive by remember { mutableStateOf(false) }

  Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        SegmentedButton(!inclusive, { inclusive = false }, SegmentedButtonDefaults.itemShape(0, 2)) { Text("GST Exclusive (+)") }
        SegmentedButton(inclusive, { inclusive = true }, SegmentedButtonDefaults.itemShape(1, 2)) { Text("GST Inclusive (−)") }
      }
      NumericInputField(amountText, { amountText = it }, "Amount")
      NumericInputField(gstText, { gstText = it }, "GST Rate", "%")
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("5", "12", "18", "28").forEach { preset ->
          FilterChip(selected = gstText == preset, onClick = { gstText = preset }, label = { Text("$preset%") })
        }
      }
    }
  }

  val amt = amountText.toDoubleOrNull()
  val rate = gstText.toDoubleOrNull()
  val res = if (amt != null && rate != null) FinancialCalculatorEngine.calculateGst(amt, rate, inclusive) else null
  if (res != null) {
    val totalStr = fmtMoney(res.totalAmount, settings)
    ResultHighlightCard(
      title = if (inclusive) "Net Amount (Pre-GST)" else "Total Amount (With GST)",
      primaryValue = if (inclusive) fmtMoney(res.netAmount, settings) else totalStr,
      rows = listOf(
        "Net Price" to fmtMoney(res.netAmount, settings),
        "Total GST ($gstText%)" to fmtMoney(res.gstAmount, settings),
        "CGST (${rate!! / 2}%)" to fmtMoney(res.cgstAmount, settings),
        "SGST (${rate / 2}%)" to fmtMoney(res.sgstAmount, settings),
        "Gross Total" to totalStr,
      ),
      onSaveToHistory = { onSaveHistory("GST $amountText @ $gstText%", totalStr, "Finance") },
    )
  }
}

@Composable
private fun DiscountSection(settings: UserSettings, onSaveHistory: (String, String, String) -> Unit) {
  var priceText by remember { mutableStateOf("120") }
  var discText by remember { mutableStateOf("25") }
  var taxText by remember { mutableStateOf("0") }

  Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      NumericInputField(priceText, { priceText = it }, "Original Price")
      NumericInputField(discText, { discText = it }, "Discount", "%")
      NumericInputField(taxText, { taxText = it }, "Additional Tax (Optional)", "%")
    }
  }

  val p = priceText.toDoubleOrNull()
  val d = discText.toDoubleOrNull()
  val t = taxText.toDoubleOrNull() ?: 0.0
  val res = if (p != null && d != null) FinancialCalculatorEngine.calculateDiscount(p, d, t) else null
  if (res != null) {
    val finalStr = fmtMoney(res.finalPrice, settings)
    ResultHighlightCard(
      title = "Final Price",
      primaryValue = finalStr,
      subtitle = "You save ${fmtMoney(res.savings, settings)} ($discText% off)",
      rows = listOf(
        "Discounted Price" to fmtMoney(res.priceAfterDiscount, settings),
        "Tax" to fmtMoney(res.taxAmount, settings),
      ),
      onSaveToHistory = { onSaveHistory("Discount $priceText - $discText%", finalStr, "Finance") },
    )
  }
}

@Composable
private fun ProfitLossSection(settings: UserSettings, onSaveHistory: (String, String, String) -> Unit) {
  var costText by remember { mutableStateOf("500") }
  var sellText by remember { mutableStateOf("650") }

  Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      NumericInputField(costText, { costText = it }, "Cost Price")
      NumericInputField(sellText, { sellText = it }, "Selling Price")
    }
  }

  val c = costText.toDoubleOrNull()
  val s = sellText.toDoubleOrNull()
  val res = if (c != null && s != null) FinancialCalculatorEngine.calculateProfitLoss(c, s) else null
  if (res != null) {
    val label = if (res.isProfit) "Net Profit" else "Net Loss"
    val valStr = fmtMoney(res.amount, settings)
    ResultHighlightCard(
      title = label,
      primaryValue = valStr,
      subtitle = "${NumberFormatter.format(res.percentage, 2, false)}% ${if (res.isProfit) "markup / profit" else "loss"}",
      rows = listOf("Gross Margin" to "${NumberFormatter.format(res.marginPercent, 2, false)}%"),
      onSaveToHistory = { onSaveHistory("P&L (Cost $costText → Sell $sellText)", "$label: $valStr", "Finance") },
    )
  }
}

@Composable
private fun PercentChangeSection(settings: UserSettings, onSaveHistory: (String, String, String) -> Unit) {
  var initialText by remember { mutableStateOf("200") }
  var finalText by remember { mutableStateOf("250") }

  Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      NumericInputField(initialText, { initialText = it }, "Initial Value", allowNegative = true)
      NumericInputField(finalText, { finalText = it }, "Final Value", allowNegative = true)
    }
  }

  val a = initialText.toDoubleOrNull()
  val b = finalText.toDoubleOrNull()
  val res = if (a != null && b != null) FinancialCalculatorEngine.calculatePercentChange(a, b) else null
  if (res != null) {
    val (diff, pct) = res
    val direction = if (pct >= 0) "Increase" else "Decrease"
    val pctStr = "${if (pct >= 0) "+" else ""}${NumberFormatter.format(pct, 2, false)}%"
    ResultHighlightCard(
      title = "Percentage $direction",
      primaryValue = pctStr,
      rows = listOf("Absolute Change" to NumberFormatter.format(diff, settings.decimalPrecision, settings.useGroupingSeparator)),
      onSaveToHistory = { onSaveHistory("% Change ($initialText → $finalText)", pctStr, "Finance") },
    )
  }
}

@Composable
private fun TipSplitSection(settings: UserSettings, onSaveHistory: (String, String, String) -> Unit) {
  var billText by remember { mutableStateOf("84.50") }
  var tipText by remember { mutableStateOf("15") }
  var peopleText by remember { mutableStateOf("3") }

  Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      NumericInputField(billText, { billText = it }, "Bill Amount")
      NumericInputField(tipText, { tipText = it }, "Tip Percentage", "%")
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("10", "15", "18", "20").forEach { pct ->
          FilterChip(selected = tipText == pct, onClick = { tipText = pct }, label = { Text("$pct%") })
        }
      }
      NumericInputField(peopleText, { peopleText = it }, "Split Between (People)", isInteger = true)
    }
  }

  val bill = billText.toDoubleOrNull()
  val tip = tipText.toDoubleOrNull()
  val people = peopleText.toIntOrNull()
  val res = if (bill != null && tip != null && people != null) FinancialCalculatorEngine.calculateTipAndSplit(bill, tip, people) else null
  if (res != null) {
    val perPersonStr = fmtMoney(res.perPerson, settings)
    ResultHighlightCard(
      title = "Each Person Pays",
      primaryValue = perPersonStr,
      subtitle = "Total Bill: ${fmtMoney(res.totalBill, settings)}",
      rows = listOf(
        "Total Tip" to fmtMoney(res.tipAmount, settings),
        "Tip Per Person" to fmtMoney(res.tipPerPerson, settings),
      ),
      onSaveToHistory = { onSaveHistory("Bill $billText + $tipText% ÷ $peopleText", "$perPersonStr / person", "Finance") },
    )
  }
}

@Composable
private fun SavingsSection(settings: UserSettings, onSaveHistory: (String, String, String) -> Unit) {
  var initialText by remember { mutableStateOf("5000") }
  var monthlyText by remember { mutableStateOf("300") }
  var rateText by remember { mutableStateOf("6") }
  var yearsText by remember { mutableStateOf("10") }

  Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      NumericInputField(initialText, { initialText = it }, "Initial Deposit")
      NumericInputField(monthlyText, { monthlyText = it }, "Monthly Contribution")
      NumericInputField(rateText, { rateText = it }, "Annual Interest Rate", "%")
      NumericInputField(yearsText, { yearsText = it }, "Duration", "years", isInteger = true)
    }
  }

  val init = initialText.toDoubleOrNull()
  val mon = monthlyText.toDoubleOrNull()
  val rate = rateText.toDoubleOrNull()
  val yrs = yearsText.toIntOrNull()
  val res = if (init != null && mon != null && rate != null && yrs != null) {
    FinancialCalculatorEngine.calculateSavings(init, mon, rate, yrs)
  } else null
  if (res != null) {
    val futureStr = fmtMoney(res.futureValue, settings)
    ResultHighlightCard(
      title = "Future Savings Value",
      primaryValue = futureStr,
      rows = listOf(
        "Total Contributions" to fmtMoney(res.totalContributions, settings),
        "Interest Earned" to fmtMoney(res.totalInterestEarned, settings),
      ),
      onSaveToHistory = { onSaveHistory("Savings (${yrs}y @ $rate%)", futureStr, "Finance") },
    )
  }
}
