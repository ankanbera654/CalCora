package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.serialization.Serializable

@Serializable data object HomeRoute
@Serializable data class CalculatorRoute(val initialScientific: Boolean = false)
@Serializable data class UnitConverterRoute(val initialCategoryId: String? = null)
@Serializable data class HealthRoute(val initialToolId: String? = null)
@Serializable data class DateRoute(val initialToolId: String? = null)
@Serializable data class FinancialRoute(val initialToolId: String? = null)
@Serializable data class MathToolsRoute(val initialToolId: String? = null)
@Serializable data object HistoryRoute
@Serializable data object SettingsRoute

enum class SectionCategory(val title: String, val icon: ImageVector) {
  CALCULATOR("Calculators", Icons.Rounded.Calculate),
  CONVERTER("Unit Converter", Icons.Rounded.Straighten),
  HEALTH("Health & Fitness", Icons.Rounded.MonitorHeart),
  DATE("Date & Time", Icons.Rounded.CalendarMonth),
  FINANCIAL("Financial", Icons.Rounded.AccountBalance),
  MATH("Mathematics Tools", Icons.Rounded.Functions),
  HISTORY("History", Icons.Rounded.History),
}

data class ToolItem(
  val id: String,
  val title: String,
  val subtitle: String,
  val category: SectionCategory,
  val icon: ImageVector,
  val keywords: List<String> = emptyList(),
)

object ToolCatalog {
  val allTools: List<ToolItem> = listOf(
    // Calculators
    ToolItem("normal_calc", "Normal Calculator", "Arithmetic, %, memory & BODMAS", SectionCategory.CALCULATOR, Icons.Rounded.Calculate, listOf("basic", "standard", "add", "multiply", "memory")),
    ToolItem("scientific_calc", "Scientific Calculator", "Trig, log, powers, roots & factorial", SectionCategory.CALCULATOR, Icons.Rounded.Science, listOf("sin", "cos", "tan", "ln", "log", "deg", "rad", "hyperbolic")),

    // Unit Converter
    ToolItem("unit_converter", "All Unit Converters", "16 measurement categories", SectionCategory.CONVERTER, Icons.Rounded.Straighten, listOf("convert", "units", "measurement")),
    ToolItem("unit_length", "Length Converter", "mm, cm, m, km, in, ft, yd, mi", SectionCategory.CONVERTER, Icons.Rounded.Straighten, listOf("length", "meter", "inch", "foot", "mile")),
    ToolItem("unit_weight", "Weight / Mass", "mg, g, kg, ton, oz, lb", SectionCategory.CONVERTER, Icons.Rounded.Straighten, listOf("weight", "mass", "kilogram", "pound", "ounce")),
    ToolItem("unit_height", "Height Converter", "Feet & inches, cm, meters", SectionCategory.CONVERTER, Icons.Rounded.Straighten, listOf("height", "tall", "feet", "inches", "cm")),
    ToolItem("unit_distance", "Distance Converter", "m, km, mile, nautical mile", SectionCategory.CONVERTER, Icons.Rounded.Straighten, listOf("distance", "nautical", "mile")),
    ToolItem("unit_temperature", "Temperature", "Celsius, Fahrenheit, Kelvin", SectionCategory.CONVERTER, Icons.Rounded.Straighten, listOf("temp", "celsius", "fahrenheit", "kelvin")),
    ToolItem("unit_area", "Area Converter", "m², km², sq ft, acre, hectare", SectionCategory.CONVERTER, Icons.Rounded.Straighten, listOf("area", "acre", "hectare", "sqft")),
    ToolItem("unit_volume", "Volume Converter", "mL, L, m³, gallon, cup", SectionCategory.CONVERTER, Icons.Rounded.Straighten, listOf("volume", "liter", "gallon", "cup")),
    ToolItem("unit_speed", "Speed Converter", "km/h, m/s, mph, knot", SectionCategory.CONVERTER, Icons.Rounded.Straighten, listOf("speed", "velocity", "mph", "knot")),
    ToolItem("unit_time", "Time Converter", "ms, s, min, hr, day, wk, mo, yr", SectionCategory.CONVERTER, Icons.Rounded.Straighten, listOf("time", "seconds", "hours", "years")),
    ToolItem("unit_data_storage", "Data Storage", "Bit, Byte, KB, MB, GB, TB, PB", SectionCategory.CONVERTER, Icons.Rounded.Straighten, listOf("data", "storage", "byte", "megabyte", "gigabyte")),
    ToolItem("unit_pressure", "Pressure Converter", "Pa, kPa, Bar, PSI, atm, mmHg", SectionCategory.CONVERTER, Icons.Rounded.Straighten, listOf("pressure", "psi", "bar", "pascal")),
    ToolItem("unit_energy", "Energy Converter", "J, kJ, cal, kcal, kWh, BTU", SectionCategory.CONVERTER, Icons.Rounded.Straighten, listOf("energy", "joule", "calorie", "kwh")),
    ToolItem("unit_power", "Power Converter", "W, kW, MW, hp, BTU/h", SectionCategory.CONVERTER, Icons.Rounded.Straighten, listOf("power", "watt", "horsepower")),
    ToolItem("unit_frequency", "Frequency", "Hz, kHz, MHz, GHz", SectionCategory.CONVERTER, Icons.Rounded.Straighten, listOf("frequency", "hertz")),
    ToolItem("unit_fuel", "Fuel Consumption", "km/L, L/100km, mpg", SectionCategory.CONVERTER, Icons.Rounded.Straighten, listOf("fuel", "mileage", "mpg")),
    ToolItem("unit_angle", "Angle Converter", "Degree, Radian, Gradian, Turn", SectionCategory.CONVERTER, Icons.Rounded.Straighten, listOf("angle", "degree", "radian")),

    // Health
    ToolItem("bmi", "BMI Calculator", "Body Mass Index & healthy range", SectionCategory.HEALTH, Icons.Rounded.MonitorHeart, listOf("bmi", "body mass", "weight", "height")),
    ToolItem("bmr_calories", "BMR & Daily Calories", "Basal metabolic rate & TDEE", SectionCategory.HEALTH, Icons.Rounded.FavoriteBorder, listOf("bmr", "calories", "tdee", "metabolism")),
    ToolItem("ideal_weight", "Ideal Weight", "Devine, Robinson, Miller & Hamwi", SectionCategory.HEALTH, Icons.Rounded.MonitorHeart, listOf("ideal weight", "healthy weight")),
    ToolItem("body_fat", "Body Fat Estimator", "US Navy body fat percentage", SectionCategory.HEALTH, Icons.Rounded.MonitorHeart, listOf("body fat", "waist", "neck")),
    ToolItem("water_intake", "Water Intake", "Daily hydration goal in liters", SectionCategory.HEALTH, Icons.Rounded.MonitorHeart, listOf("water", "hydration", "glasses")),
    ToolItem("waist_height", "Waist-to-Height Ratio", "Central fitness risk ratio", SectionCategory.HEALTH, Icons.Rounded.MonitorHeart, listOf("waist", "ratio")),

    // Date & Time
    ToolItem("date_diff", "Date Difference", "Days, Y/M/D & weekdays between dates", SectionCategory.DATE, Icons.Rounded.CalendarMonth, listOf("date", "difference", "days", "weekdays")),
    ToolItem("date_add_sub", "Add / Subtract Dates", "Offset date by days, weeks, months, years", SectionCategory.DATE, Icons.Rounded.CalendarMonth, listOf("add date", "subtract date")),
    ToolItem("age_calc", "Age Calculator", "Exact age, birthday countdown & weekday", SectionCategory.DATE, Icons.Rounded.CalendarMonth, listOf("age", "birthday", "dob")),
    ToolItem("countdown", "Days Until / Countdown", "Days remaining to any target date", SectionCategory.DATE, Icons.Rounded.CalendarMonth, listOf("countdown", "days remaining")),
    ToolItem("time_duration", "Time Duration", "Hours & minutes between two times", SectionCategory.DATE, Icons.Rounded.CalendarMonth, listOf("time", "duration", "hours")),
    ToolItem("working_days", "Working Days", "Business days excluding weekends", SectionCategory.DATE, Icons.Rounded.CalendarMonth, listOf("working days", "business days")),

    // Financial
    ToolItem("simple_interest", "Simple Interest", "Principal, rate & time interest", SectionCategory.FINANCIAL, Icons.Rounded.AccountBalance, listOf("simple interest", "si")),
    ToolItem("compound_interest", "Compound Interest", "Periodic compounding growth", SectionCategory.FINANCIAL, Icons.Rounded.AccountBalance, listOf("compound interest", "ci")),
    ToolItem("emi", "EMI Calculator", "Monthly loan installment & total interest", SectionCategory.FINANCIAL, Icons.Rounded.AccountBalance, listOf("emi", "loan", "mortgage")),
    ToolItem("loan_repayment", "Loan Repayment", "Months to pay off at a monthly payment", SectionCategory.FINANCIAL, Icons.Rounded.AccountBalance, listOf("loan", "repayment", "payoff")),
    ToolItem("gst", "GST Calculator", "Inclusive & exclusive GST + CGST/SGST", SectionCategory.FINANCIAL, Icons.Rounded.AccountBalance, listOf("gst", "tax")),
    ToolItem("discount", "Discount Calculator", "Final price & total savings", SectionCategory.FINANCIAL, Icons.Rounded.AccountBalance, listOf("discount", "sale", "price")),
    ToolItem("profit_loss", "Profit & Loss", "Profit/loss amount, % & margin", SectionCategory.FINANCIAL, Icons.Rounded.AccountBalance, listOf("profit", "loss", "margin")),
    ToolItem("percent_change", "Percentage Change", "Increase or decrease percentage", SectionCategory.FINANCIAL, Icons.Rounded.AccountBalance, listOf("increase", "decrease", "change")),
    ToolItem("tip_split", "Tip & Split Bill", "Tip amount & per-person total", SectionCategory.FINANCIAL, Icons.Rounded.AccountBalance, listOf("tip", "split", "bill", "restaurant")),
    ToolItem("savings", "Savings Calculator", "Future savings with monthly deposits", SectionCategory.FINANCIAL, Icons.Rounded.AccountBalance, listOf("savings", "compound", "deposit")),

    // Math Tools
    ToolItem("math_percentage", "Percentage Calculator", "X% of Y, ratios & percent change", SectionCategory.MATH, Icons.Rounded.Functions, listOf("percent", "percentage")),
    ToolItem("math_average", "Average Calculator", "Mean, median, mode, min, max", SectionCategory.MATH, Icons.Rounded.Functions, listOf("average", "mean", "median", "mode")),
    ToolItem("math_ratio", "Ratio & Proportion", "Simplify ratios & solve proportions", SectionCategory.MATH, Icons.Rounded.Functions, listOf("ratio", "proportion")),
    ToolItem("math_lcm_gcd", "LCM & HCF / GCD", "Multi-number LCM and GCD", SectionCategory.MATH, Icons.Rounded.Functions, listOf("lcm", "hcf", "gcd")),
    ToolItem("math_prime", "Prime & Factorization", "Prime check, factors & divisors", SectionCategory.MATH, Icons.Rounded.Functions, listOf("prime", "factor", "divisor")),
    ToolItem("math_square_cube", "Square & Cube", "Powers & roots of a number", SectionCategory.MATH, Icons.Rounded.Functions, listOf("square", "cube", "root")),
    ToolItem("math_random", "Random Generator", "Generate random numbers in a range", SectionCategory.MATH, Icons.Rounded.Functions, listOf("random", "rng", "dice")),
    ToolItem("math_fraction", "Fraction & Decimal", "Fraction ops & decimal-to-fraction", SectionCategory.MATH, Icons.Rounded.Functions, listOf("fraction", "decimal")),
    ToolItem("math_base", "Number Base Converter", "Binary, Decimal, Octal, Hex", SectionCategory.MATH, Icons.Rounded.Functions, listOf("binary", "hex", "octal", "decimal", "base")),

    // History
    ToolItem("history", "Calculation History", "Search, favorite & copy past results", SectionCategory.HISTORY, Icons.Rounded.History, listOf("history", "saved", "past")),
  )

  fun findById(id: String): ToolItem? = allTools.firstOrNull { it.id == id }

  fun search(query: String): List<ToolItem> {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return allTools
    return allTools.filter { item ->
      item.title.lowercase().contains(q) ||
        item.subtitle.lowercase().contains(q) ||
        item.category.title.lowercase().contains(q) ||
        item.keywords.any { it.contains(q) }
    }
  }
}
