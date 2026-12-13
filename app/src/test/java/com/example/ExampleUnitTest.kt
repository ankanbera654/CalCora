package com.example

import com.example.data.AngleMode
import com.example.domain.BiologicalSex
import com.example.domain.CompoundingFrequency
import com.example.domain.DateAddUnit
import com.example.domain.DateCalculatorEngine
import com.example.domain.EvalResult
import com.example.domain.ExpressionEvaluator
import com.example.domain.FinancialCalculatorEngine
import com.example.domain.Fraction
import com.example.domain.FractionOp
import com.example.domain.HealthCalculatorEngine
import com.example.domain.MathToolsEngine
import com.example.domain.SimpleDate
import com.example.domain.UnitCategory
import com.example.domain.UnitConverterEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

  @Test
  fun `expression evaluator handles BODMAS brackets and implicit multiplication`() {
    val res = ExpressionEvaluator.evaluate("2+3×(4+6)÷5")
    assertTrue(res is EvalResult.Success)
    assertEquals(8.0, (res as EvalResult.Success).value, 1e-9)

    val implicit = ExpressionEvaluator.evaluate("2(3+4)")
    assertEquals(14.0, (implicit as EvalResult.Success).value, 1e-9)
  }

  @Test
  fun `expression evaluator handles scientific functions and deg vs rad`() {
    val sinDeg = ExpressionEvaluator.evaluate("sin(30)", AngleMode.DEG)
    assertEquals(0.5, (sinDeg as EvalResult.Success).value, 1e-9)

    val cosRad = ExpressionEvaluator.evaluate("cos(π)", AngleMode.RAD)
    assertEquals(-1.0, (cosRad as EvalResult.Success).value, 1e-9)

    val fact = ExpressionEvaluator.evaluate("5!+log(100)")
    assertEquals(122.0, (fact as EvalResult.Success).value, 1e-9)
  }

  @Test
  fun `expression evaluator handles percentage and division by zero safely`() {
    val pctAdd = ExpressionEvaluator.evaluate("200+10%")
    assertEquals(220.0, (pctAdd as EvalResult.Success).value, 1e-9)

    val divZero = ExpressionEvaluator.evaluate("10÷0")
    assertTrue(divZero is EvalResult.Error)
  }

  @Test
  fun `unit converter converts length temperature and fuel accurately`() {
    val km = UnitConverterEngine.unitsFor(UnitCategory.LENGTH).first { it.id == "km" }
    val m = UnitConverterEngine.unitsFor(UnitCategory.LENGTH).first { it.id == "m" }
    assertEquals(1500.0, UnitConverterEngine.convert(UnitCategory.LENGTH, 1.5, km, m), 1e-6)

    val c = UnitConverterEngine.unitsFor(UnitCategory.TEMPERATURE).first { it.id == "c" }
    val f = UnitConverterEngine.unitsFor(UnitCategory.TEMPERATURE).first { it.id == "f" }
    assertEquals(212.0, UnitConverterEngine.convert(UnitCategory.TEMPERATURE, 100.0, c, f), 1e-6)

    val kml = UnitConverterEngine.unitsFor(UnitCategory.FUEL).first { it.id == "kml" }
    val l100 = UnitConverterEngine.unitsFor(UnitCategory.FUEL).first { it.id == "l100" }
    assertEquals(10.0, UnitConverterEngine.convert(UnitCategory.FUEL, 10.0, kml, l100), 1e-6)
  }

  @Test
  fun `health calculator computes BMI and BMR`() {
    val bmi = HealthCalculatorEngine.calculateBmi(70.0, 175.0)
    assertNotNull(bmi)
    assertEquals(22.86, bmi!!.bmi, 0.05)
    assertEquals("Normal weight", bmi.category)

    val bmr = HealthCalculatorEngine.calculateBmr(BiologicalSex.MALE, 30, 175.0, 70.0)
    assertNotNull(bmr)
    assertEquals(1648.75, bmr!!, 0.1)
  }

  @Test
  fun `date calculator computes difference age and add subtract`() {
    val diff = DateCalculatorEngine.calculateDateDifference(SimpleDate(2025, 1, 1), SimpleDate(2025, 1, 15))
    assertEquals(14L, diff.totalDays)
    assertEquals(10L, diff.weekdays)

    val plusMonth = DateCalculatorEngine.addOrSubtract(SimpleDate(2025, 1, 31), 1, DateAddUnit.MONTHS, true)
    assertEquals(SimpleDate(2025, 2, 28), plusMonth)

    val age = DateCalculatorEngine.calculateAge(SimpleDate(2000, 5, 10), SimpleDate(2025, 5, 10))
    assertNotNull(age)
    assertEquals(25, age!!.years)
    assertEquals(0L, age.nextBirthdayDays)
  }

  @Test
  fun `financial calculator computes EMI compound interest and GST`() {
    val emi = FinancialCalculatorEngine.calculateEmi(100000.0, 12.0, 12)
    assertNotNull(emi)
    assertEquals(8884.88, emi!!.monthlyEmi, 0.1)

    val ci = FinancialCalculatorEngine.compoundInterest(1000.0, 10.0, 2.0, CompoundingFrequency.ANNUALLY)
    assertNotNull(ci)
    assertEquals(1210.0, ci!!.totalAmount, 0.01)

    val gst = FinancialCalculatorEngine.calculateGst(118.0, 18.0, isInclusive = true)
    assertNotNull(gst)
    assertEquals(100.0, gst!!.netAmount, 0.01)
    assertEquals(18.0, gst.gstAmount, 0.01)

    assertNull(FinancialCalculatorEngine.calculateLoanRepayment(10000.0, 12.0, 50.0))
  }

  @Test
  fun `math tools compute primes fractions and number bases`() {
    val prime = MathToolsEngine.analyzePrime(29)
    assertNotNull(prime)
    assertTrue(prime!!.isPrime)

    val comp = MathToolsEngine.analyzePrime(12)
    assertFalse(comp!!.isPrime)
    assertEquals(2, comp.primeFactors[2L])
    assertEquals(1, comp.primeFactors[3L])

    val sumFrac = MathToolsEngine.calculateFraction(Fraction(1, 2), Fraction(1, 3), FractionOp.ADD)
    assertEquals(Fraction(5, 6), sumFrac)

    val decFrac = MathToolsEngine.decimalToFraction(0.625)
    assertEquals(Fraction(5, 8), decFrac)

    val bases = MathToolsEngine.convertBase("FF", 16)
    assertEquals("255", bases?.decimal)
    assertEquals("11111111", bases?.binary)
  }

  @Test
  fun `calculator state holder keeps evaluated expression and supports chaining`() {
    val holder = com.example.ui.calculator.CalculatorStateHolder()
    val settings = com.example.data.UserSettings()
    holder.appendDigitOrDot("2", settings)
    holder.appendOperator("×", settings)
    holder.appendDigitOrDot("2", settings)
    holder.evaluateAndCommit(settings) { _, _, _ -> }

    val afterEquals = holder.uiState.value
    assertTrue(afterEquals.justEvaluated)
    assertEquals("2×2", afterEquals.evaluatedExpression)
    assertEquals("4", afterEquals.livePreview)
    assertEquals(1, afterEquals.evaluationTrigger)

    // Chaining an operator continues from 4
    holder.appendOperator("+", settings)
    holder.appendDigitOrDot("3", settings)
    assertFalse(holder.uiState.value.justEvaluated)
    assertEquals("4+3", holder.uiState.value.expression)
    assertEquals("7", holder.uiState.value.livePreview)

    // AC clears top history strip up to the latest history ID
    holder.clearAll(latestHistoryId = 42L)
    assertEquals("", holder.uiState.value.expression)
    assertEquals(42L, holder.uiState.value.clearedUpToHistoryId)
  }
}
