package com.example.domain

import kotlin.math.log10
import kotlin.math.pow

enum class BiologicalSex(val label: String) {
  MALE("Male"),
  FEMALE("Female"),
}

enum class ActivityLevel(val label: String, val multiplier: Double) {
  SEDENTARY("Sedentary (little/no exercise)", 1.2),
  LIGHT("Lightly active (1-3 days/wk)", 1.375),
  MODERATE("Moderately active (3-5 days/wk)", 1.55),
  ACTIVE("Very active (6-7 days/wk)", 1.725),
  EXTRA("Extra active (physical job/2x)", 1.9),
}

data class BmiResult(
  val bmi: Double,
  val category: String,
  val healthyBmiRange: String = "18.5 – 24.9",
  val healthyWeightMinKg: Double,
  val healthyWeightMaxKg: Double,
)

data class IdealWeightResult(
  val devineKg: Double,
  val robinsonKg: Double,
  val millerKg: Double,
  val hamwiKg: Double,
  val averageKg: Double,
)

data class WaistToHeightResult(
  val ratio: Double,
  val category: String,
)

object HealthCalculatorEngine {

  const val MEDICAL_DISCLAIMER =
    "Disclaimer: These health calculations are general estimates for informational purposes only and do not constitute medical advice or diagnosis."

  fun calculateBmi(weightKg: Double, heightCm: Double): BmiResult? {
    if (weightKg <= 0.0 || heightCm <= 0.0) return null
    val heightM = heightCm / 100.0
    val bmi = weightKg / (heightM * heightM)
    val category = when {
      bmi < 18.5 -> "Underweight"
      bmi < 25.0 -> "Normal weight"
      bmi < 30.0 -> "Overweight"
      else -> "Obese"
    }
    val minHealthyKg = 18.5 * heightM * heightM
    val maxHealthyKg = 24.9 * heightM * heightM
    return BmiResult(
      bmi = bmi,
      category = category,
      healthyWeightMinKg = minHealthyKg,
      healthyWeightMaxKg = maxHealthyKg,
    )
  }

  /** Mifflin-St Jeor equation */
  fun calculateBmr(
    sex: BiologicalSex,
    ageYears: Int,
    heightCm: Double,
    weightKg: Double,
  ): Double? {
    if (ageYears <= 0 || heightCm <= 0.0 || weightKg <= 0.0) return null
    val base = 10.0 * weightKg + 6.25 * heightCm - 5.0 * ageYears
    return if (sex == BiologicalSex.MALE) base + 5.0 else base - 161.0
  }

  fun calculateDailyCalories(bmr: Double, activity: ActivityLevel): Double =
    bmr * activity.multiplier

  fun calculateIdealWeight(sex: BiologicalSex, heightCm: Double): IdealWeightResult? {
    if (heightCm <= 0.0) return null
    val totalInches = heightCm / 2.54
    val inchesOverFiveFeet = (totalInches - 60.0).coerceAtLeast(0.0)
    val devine = if (sex == BiologicalSex.MALE) 50.0 + 2.3 * inchesOverFiveFeet else 45.5 + 2.3 * inchesOverFiveFeet
    val robinson = if (sex == BiologicalSex.MALE) 52.0 + 1.9 * inchesOverFiveFeet else 49.0 + 1.7 * inchesOverFiveFeet
    val miller = if (sex == BiologicalSex.MALE) 56.2 + 1.41 * inchesOverFiveFeet else 53.1 + 1.36 * inchesOverFiveFeet
    val hamwi = if (sex == BiologicalSex.MALE) 48.0 + 2.7 * inchesOverFiveFeet else 45.5 + 2.2 * inchesOverFiveFeet
    val avg = (devine + robinson + miller + hamwi) / 4.0
    return IdealWeightResult(devine, robinson, miller, hamwi, avg)
  }

  /** US Navy Body Fat Percentage Estimator */
  fun calculateBodyFatPercent(
    sex: BiologicalSex,
    heightCm: Double,
    waistCm: Double,
    neckCm: Double,
    hipCm: Double = 0.0,
  ): Double? {
    if (heightCm <= 0.0 || waistCm <= neckCm || neckCm <= 0.0) return null
    return if (sex == BiologicalSex.MALE) {
      val diff = waistCm - neckCm
      if (diff <= 0.0) return null
      val denom = 1.0324 - 0.19077 * log10(diff) + 0.15456 * log10(heightCm)
      (495.0 / denom - 450.0).coerceIn(2.0, 65.0)
    } else {
      if (hipCm <= 0.0) return null
      val sum = waistCm + hipCm - neckCm
      if (sum <= 0.0) return null
      val denom = 1.29579 - 0.35004 * log10(sum) + 0.22100 * log10(heightCm)
      (495.0 / denom - 450.0).coerceIn(5.0, 65.0)
    }
  }

  /** Water intake in liters per day based on body weight and daily exercise minutes */
  fun calculateWaterIntakeLiters(weightKg: Double, exerciseMinutes: Int): Double? {
    if (weightKg <= 0.0 || exerciseMinutes < 0) return null
    val baseLiters = weightKg * 0.033
    val exerciseLiters = (exerciseMinutes / 30.0) * 0.35
    return baseLiters + exerciseLiters
  }

  fun calculateWaistToHeight(waistCm: Double, heightCm: Double): WaistToHeightResult? {
    if (waistCm <= 0.0 || heightCm <= 0.0) return null
    val ratio = waistCm / heightCm
    val category = when {
      ratio < 0.40 -> "Underweight / Very Slim"
      ratio < 0.50 -> "Healthy"
      ratio < 0.60 -> "Increased Risk (Overweight)"
      else -> "High Risk (Central Obesity)"
    }
    return WaistToHeightResult(ratio, category)
  }
}
