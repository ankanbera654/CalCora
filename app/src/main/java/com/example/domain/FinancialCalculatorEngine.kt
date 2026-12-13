package com.example.domain

import kotlin.math.ceil
import kotlin.math.ln
import kotlin.math.pow

enum class CompoundingFrequency(val label: String, val periodsPerYear: Int) {
  ANNUALLY("Annually (1/yr)", 1),
  SEMI_ANNUALLY("Semi-annually (2/yr)", 2),
  QUARTERLY("Quarterly (4/yr)", 4),
  MONTHLY("Monthly (12/yr)", 12),
  DAILY("Daily (365/yr)", 365),
}

data class InterestResult(
  val principal: Double,
  val interest: Double,
  val totalAmount: Double,
)

data class EmiResult(
  val monthlyEmi: Double,
  val totalInterest: Double,
  val totalPayment: Double,
)

data class LoanRepaymentResult(
  val monthsToPayOff: Int,
  val yearsPart: Int,
  val remMonthsPart: Int,
  val totalPaid: Double,
  val totalInterest: Double,
)

data class GstResult(
  val netAmount: Double,
  val gstAmount: Double,
  val cgstAmount: Double,
  val sgstAmount: Double,
  val totalAmount: Double,
)

data class DiscountResult(
  val savings: Double,
  val priceAfterDiscount: Double,
  val taxAmount: Double,
  val finalPrice: Double,
)

data class ProfitLossResult(
  val isProfit: Boolean,
  val amount: Double,
  val percentage: Double,
  val marginPercent: Double,
)

data class TipSplitResult(
  val tipAmount: Double,
  val totalBill: Double,
  val perPerson: Double,
  val tipPerPerson: Double,
)

data class SavingsResult(
  val futureValue: Double,
  val totalContributions: Double,
  val totalInterestEarned: Double,
)

object FinancialCalculatorEngine {

  fun simpleInterest(principal: Double, annualRatePercent: Double, years: Double): InterestResult? {
    if (principal < 0 || annualRatePercent < 0 || years < 0) return null
    val interest = principal * (annualRatePercent / 100.0) * years
    return InterestResult(principal, interest, principal + interest)
  }

  fun compoundInterest(
    principal: Double,
    annualRatePercent: Double,
    years: Double,
    frequency: CompoundingFrequency,
  ): InterestResult? {
    if (principal < 0 || annualRatePercent < 0 || years < 0) return null
    val r = annualRatePercent / 100.0
    val n = frequency.periodsPerYear.toDouble()
    val total = principal * (1.0 + r / n).pow(n * years)
    return InterestResult(principal, total - principal, total)
  }

  fun calculateEmi(principal: Double, annualRatePercent: Double, tenureMonths: Int): EmiResult? {
    if (principal <= 0 || annualRatePercent < 0 || tenureMonths <= 0) return null
    if (annualRatePercent == 0.0) {
      val emi = principal / tenureMonths
      return EmiResult(emi, 0.0, principal)
    }
    val monthlyRate = annualRatePercent / 12.0 / 100.0
    val factor = (1.0 + monthlyRate).pow(tenureMonths)
    val emi = principal * monthlyRate * factor / (factor - 1.0)
    val totalPayment = emi * tenureMonths
    return EmiResult(emi, totalPayment - principal, totalPayment)
  }

  fun calculateLoanRepayment(
    loanAmount: Double,
    annualRatePercent: Double,
    monthlyPayment: Double,
  ): LoanRepaymentResult? {
    if (loanAmount <= 0 || annualRatePercent < 0 || monthlyPayment <= 0) return null
    val r = annualRatePercent / 12.0 / 100.0
    if (r == 0.0) {
      val months = ceil(loanAmount / monthlyPayment).toInt()
      return LoanRepaymentResult(months, months / 12, months % 12, loanAmount, 0.0)
    }
    val minPaymentNeeded = loanAmount * r
    if (monthlyPayment <= minPaymentNeeded) return null // Never pays off
    val monthsDouble = -ln(1.0 - (loanAmount * r / monthlyPayment)) / ln(1.0 + r)
    val months = ceil(monthsDouble).toInt()
    // Simulate exact final month balance for accurate total paid
    var balance = loanAmount
    var totalPaid = 0.0
    for (m in 1..months) {
      val interestForMonth = balance * r
      val due = balance + interestForMonth
      val payment = minOf(monthlyPayment, due)
      totalPaid += payment
      balance = due - payment
      if (balance <= 1e-6) break
    }
    return LoanRepaymentResult(
      monthsToPayOff = months,
      yearsPart = months / 12,
      remMonthsPart = months % 12,
      totalPaid = totalPaid,
      totalInterest = (totalPaid - loanAmount).coerceAtLeast(0.0),
    )
  }

  fun calculateGst(amount: Double, gstPercent: Double, isInclusive: Boolean): GstResult? {
    if (amount < 0 || gstPercent < 0) return null
    val net: Double
    val gst: Double
    val total: Double
    if (isInclusive) {
      net = amount / (1.0 + gstPercent / 100.0)
      gst = amount - net
      total = amount
    } else {
      net = amount
      gst = amount * (gstPercent / 100.0)
      total = net + gst
    }
    return GstResult(net, gst, gst / 2.0, gst / 2.0, total)
  }

  fun calculateDiscount(
    originalPrice: Double,
    discountPercent: Double,
    extraTaxPercent: Double = 0.0,
  ): DiscountResult? {
    if (originalPrice < 0 || discountPercent < 0 || discountPercent > 100 || extraTaxPercent < 0) return null
    val savings = originalPrice * (discountPercent / 100.0)
    val afterDiscount = originalPrice - savings
    val tax = afterDiscount * (extraTaxPercent / 100.0)
    return DiscountResult(savings, afterDiscount, tax, afterDiscount + tax)
  }

  fun calculateProfitLoss(costPrice: Double, sellingPrice: Double): ProfitLossResult? {
    if (costPrice <= 0 || sellingPrice < 0) return null
    val diff = sellingPrice - costPrice
    val isProfit = diff >= 0
    val absDiff = kotlin.math.abs(diff)
    val pct = (absDiff / costPrice) * 100.0
    val margin = if (sellingPrice > 0) (diff / sellingPrice) * 100.0 else 0.0
    return ProfitLossResult(isProfit, absDiff, pct, margin)
  }

  fun calculatePercentChange(initialValue: Double, finalValue: Double): Pair<Double, Double>? {
    if (initialValue == 0.0) return null
    val diff = finalValue - initialValue
    val pct = (diff / kotlin.math.abs(initialValue)) * 100.0
    return diff to pct
  }

  fun calculateTipAndSplit(
    billAmount: Double,
    tipPercent: Double,
    peopleCount: Int,
  ): TipSplitResult? {
    if (billAmount < 0 || tipPercent < 0 || peopleCount <= 0) return null
    val tip = billAmount * (tipPercent / 100.0)
    val total = billAmount + tip
    return TipSplitResult(
      tipAmount = tip,
      totalBill = total,
      perPerson = total / peopleCount,
      tipPerPerson = tip / peopleCount,
    )
  }

  fun calculateSavings(
    initialDeposit: Double,
    monthlyContribution: Double,
    annualRatePercent: Double,
    years: Int,
  ): SavingsResult? {
    if (initialDeposit < 0 || monthlyContribution < 0 || annualRatePercent < 0 || years <= 0) return null
    val months = years * 12
    val monthlyRate = annualRatePercent / 100.0 / 12.0
    var balance = initialDeposit
    for (m in 1..months) {
      balance = (balance + monthlyContribution) * (1.0 + monthlyRate)
    }
    val totalContributions = initialDeposit + monthlyContribution * months
    return SavingsResult(
      futureValue = balance,
      totalContributions = totalContributions,
      totalInterestEarned = (balance - totalContributions).coerceAtLeast(0.0),
    )
  }
}
