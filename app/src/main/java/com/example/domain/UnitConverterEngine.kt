package com.example.domain

import kotlin.math.PI
import kotlin.math.floor

enum class UnitCategory(val id: String, val title: String) {
  LENGTH("length", "Length"),
  WEIGHT("weight", "Weight / Mass"),
  HEIGHT("height", "Height"),
  DISTANCE("distance", "Distance"),
  TEMPERATURE("temperature", "Temperature"),
  AREA("area", "Area"),
  VOLUME("volume", "Volume"),
  SPEED("speed", "Speed"),
  TIME("time", "Time"),
  DATA_STORAGE("data_storage", "Data Storage"),
  PRESSURE("pressure", "Pressure"),
  ENERGY("energy", "Energy"),
  POWER("power", "Power"),
  FREQUENCY("frequency", "Frequency"),
  FUEL("fuel", "Fuel Consumption"),
  ANGLE("angle", "Angle"),
}

data class MeasureUnit(
  val id: String,
  val name: String,
  val symbol: String,
  val toBaseFactor: Double = 1.0,
)

object UnitConverterEngine {

  fun unitsFor(category: UnitCategory): List<MeasureUnit> = when (category) {
    UnitCategory.LENGTH -> listOf(
      MeasureUnit("mm", "Millimeter", "mm", 0.001),
      MeasureUnit("cm", "Centimeter", "cm", 0.01),
      MeasureUnit("m", "Meter", "m", 1.0),
      MeasureUnit("km", "Kilometer", "km", 1000.0),
      MeasureUnit("in", "Inch", "in", 0.0254),
      MeasureUnit("ft", "Foot", "ft", 0.3048),
      MeasureUnit("yd", "Yard", "yd", 0.9144),
      MeasureUnit("mi", "Mile", "mi", 1609.344),
    )
    UnitCategory.WEIGHT -> listOf(
      MeasureUnit("mg", "Milligram", "mg", 0.000001),
      MeasureUnit("g", "Gram", "g", 0.001),
      MeasureUnit("kg", "Kilogram", "kg", 1.0),
      MeasureUnit("t", "Metric Ton", "t", 1000.0),
      MeasureUnit("oz", "Ounce", "oz", 0.028349523125),
      MeasureUnit("lb", "Pound", "lb", 0.45359237),
    )
    UnitCategory.HEIGHT -> listOf(
      MeasureUnit("cm", "Centimeter", "cm", 0.01),
      MeasureUnit("m", "Meter", "m", 1.0),
      MeasureUnit("ft", "Foot", "ft", 0.3048),
      MeasureUnit("in", "Inch", "in", 0.0254),
    )
    UnitCategory.DISTANCE -> listOf(
      MeasureUnit("m", "Meter", "m", 1.0),
      MeasureUnit("km", "Kilometer", "km", 1000.0),
      MeasureUnit("mi", "Mile", "mi", 1609.344),
      MeasureUnit("nmi", "Nautical Mile", "nmi", 1852.0),
    )
    UnitCategory.TEMPERATURE -> listOf(
      MeasureUnit("c", "Celsius", "°C"),
      MeasureUnit("f", "Fahrenheit", "°F"),
      MeasureUnit("k", "Kelvin", "K"),
    )
    UnitCategory.AREA -> listOf(
      MeasureUnit("sqm", "Square Meter", "m²", 1.0),
      MeasureUnit("sqkm", "Square Kilometer", "km²", 1_000_000.0),
      MeasureUnit("sqft", "Square Foot", "ft²", 0.09290304),
      MeasureUnit("sqyd", "Square Yard", "yd²", 0.83612736),
      MeasureUnit("acre", "Acre", "ac", 4046.8564224),
      MeasureUnit("ha", "Hectare", "ha", 10_000.0),
    )
    UnitCategory.VOLUME -> listOf(
      MeasureUnit("ml", "Milliliter", "mL", 0.001),
      MeasureUnit("l", "Liter", "L", 1.0),
      MeasureUnit("m3", "Cubic Meter", "m³", 1000.0),
      MeasureUnit("gal_us", "Gallon (US)", "gal", 3.785411784),
      MeasureUnit("gal_uk", "Gallon (UK)", "gal UK", 4.54609),
      MeasureUnit("cup", "Cup (US)", "cup", 0.2365882365),
      MeasureUnit("floz", "Fluid Ounce (US)", "fl oz", 0.0295735295625),
    )
    UnitCategory.SPEED -> listOf(
      MeasureUnit("kmh", "Kilometers / hour", "km/h", 1.0 / 3.6),
      MeasureUnit("ms", "Meters / second", "m/s", 1.0),
      MeasureUnit("mph", "Miles / hour", "mph", 0.44704),
      MeasureUnit("kn", "Knot", "kn", 0.5144444444),
    )
    UnitCategory.TIME -> listOf(
      MeasureUnit("ms", "Millisecond", "ms", 0.001),
      MeasureUnit("s", "Second", "s", 1.0),
      MeasureUnit("min", "Minute", "min", 60.0),
      MeasureUnit("hr", "Hour", "hr", 3600.0),
      MeasureUnit("day", "Day", "d", 86400.0),
      MeasureUnit("wk", "Week", "wk", 604800.0),
      MeasureUnit("mo", "Month (avg)", "mo", 2629746.0),
      MeasureUnit("yr", "Year (avg)", "yr", 31556952.0),
    )
    UnitCategory.DATA_STORAGE -> listOf(
      MeasureUnit("bit", "Bit", "b", 0.125),
      MeasureUnit("byte", "Byte", "B", 1.0),
      MeasureUnit("kb", "Kilobyte (1024 B)", "KB", 1024.0),
      MeasureUnit("mb", "Megabyte", "MB", 1024.0 * 1024.0),
      MeasureUnit("gb", "Gigabyte", "GB", 1024.0 * 1024.0 * 1024.0),
      MeasureUnit("tb", "Terabyte", "TB", 1024.0 * 1024.0 * 1024.0 * 1024.0),
      MeasureUnit("pb", "Petabyte", "PB", 1024.0 * 1024.0 * 1024.0 * 1024.0 * 1024.0),
    )
    UnitCategory.PRESSURE -> listOf(
      MeasureUnit("pa", "Pascal", "Pa", 1.0),
      MeasureUnit("kpa", "Kilopascal", "kPa", 1000.0),
      MeasureUnit("bar", "Bar", "bar", 100_000.0),
      MeasureUnit("psi", "PSI", "psi", 6894.757293168),
      MeasureUnit("atm", "Atmosphere", "atm", 101_325.0),
      MeasureUnit("mmhg", "mmHg (Torr)", "mmHg", 133.3223684),
    )
    UnitCategory.ENERGY -> listOf(
      MeasureUnit("j", "Joule", "J", 1.0),
      MeasureUnit("kj", "Kilojoule", "kJ", 1000.0),
      MeasureUnit("cal", "Calorie", "cal", 4.184),
      MeasureUnit("kcal", "Kilocalorie", "kcal", 4184.0),
      MeasureUnit("wh", "Watt-hour", "Wh", 3600.0),
      MeasureUnit("kwh", "Kilowatt-hour", "kWh", 3_600_000.0),
      MeasureUnit("btu", "BTU", "BTU", 1055.05585262),
    )
    UnitCategory.POWER -> listOf(
      MeasureUnit("w", "Watt", "W", 1.0),
      MeasureUnit("kw", "Kilowatt", "kW", 1000.0),
      MeasureUnit("mw", "Megawatt", "MW", 1_000_000.0),
      MeasureUnit("hp", "Horsepower", "hp", 745.699871582),
      MeasureUnit("btuh", "BTU / hour", "BTU/h", 0.29307107017),
    )
    UnitCategory.FREQUENCY -> listOf(
      MeasureUnit("hz", "Hertz", "Hz", 1.0),
      MeasureUnit("khz", "Kilohertz", "kHz", 1_000.0),
      MeasureUnit("mhz", "Megahertz", "MHz", 1_000_000.0),
      MeasureUnit("ghz", "Gigahertz", "GHz", 1_000_000_000.0),
    )
    UnitCategory.FUEL -> listOf(
      MeasureUnit("kml", "Kilometers / Liter", "km/L"),
      MeasureUnit("l100", "Liters / 100 km", "L/100km"),
      MeasureUnit("mpg_us", "Miles / Gallon (US)", "mpg (US)"),
      MeasureUnit("mpg_uk", "Miles / Gallon (UK)", "mpg (UK)"),
    )
    UnitCategory.ANGLE -> listOf(
      MeasureUnit("deg", "Degree", "°", 1.0),
      MeasureUnit("rad", "Radian", "rad", 180.0 / PI),
      MeasureUnit("grad", "Gradian", "gon", 0.9),
      MeasureUnit("turn", "Revolution / Turn", "rev", 360.0),
      MeasureUnit("arcmin", "Arcminute", "′", 1.0 / 60.0),
      MeasureUnit("arcsec", "Arcsecond", "″", 1.0 / 3600.0),
    )
  }

  fun convert(
    category: UnitCategory,
    value: Double,
    from: MeasureUnit,
    to: MeasureUnit,
  ): Double {
    if (from.id == to.id) return value
    return when (category) {
      UnitCategory.TEMPERATURE -> convertTemperature(value, from.id, to.id)
      UnitCategory.FUEL -> convertFuel(value, from.id, to.id)
      else -> value * from.toBaseFactor / to.toBaseFactor
    }
  }

  private fun convertTemperature(value: Double, fromId: String, toId: String): Double {
    val celsius = when (fromId) {
      "c" -> value
      "f" -> (value - 32.0) * 5.0 / 9.0
      "k" -> value - 273.15
      else -> value
    }
    return when (toId) {
      "c" -> celsius
      "f" -> celsius * 9.0 / 5.0 + 32.0
      "k" -> celsius + 273.15
      else -> celsius
    }
  }

  private fun convertFuel(value: Double, fromId: String, toId: String): Double {
    if (value <= 0.0) return 0.0
    // Base unit = km/L
    val kmPerLiter = when (fromId) {
      "kml" -> value
      "l100" -> 100.0 / value
      "mpg_us" -> value * 0.425143707
      "mpg_uk" -> value * 0.35400619
      else -> value
    }
    return when (toId) {
      "kml" -> kmPerLiter
      "l100" -> 100.0 / kmPerLiter
      "mpg_us" -> kmPerLiter / 0.425143707
      "mpg_uk" -> kmPerLiter / 0.35400619
      else -> kmPerLiter
    }
  }

  data class HeightBreakdown(
    val centimeters: Double,
    val meters: Double,
    val totalInches: Double,
    val feetPart: Int,
    val inchesPart: Double,
  )

  fun heightFromFeetInches(feet: Double, inches: Double): HeightBreakdown {
    val totalInches = feet * 12.0 + inches
    val cm = totalInches * 2.54
    val cleanFeet = floor(totalInches / 12.0).toInt()
    val remInches = totalInches - cleanFeet * 12.0
    return HeightBreakdown(
      centimeters = cm,
      meters = cm / 100.0,
      totalInches = totalInches,
      feetPart = cleanFeet,
      inchesPart = remInches,
    )
  }

  fun heightFromCm(cm: Double): HeightBreakdown {
    val totalInches = cm / 2.54
    val feet = floor(totalInches / 12.0).toInt()
    val remInches = totalInches - feet * 12.0
    return HeightBreakdown(
      centimeters = cm,
      meters = cm / 100.0,
      totalInches = totalInches,
      feetPart = feet,
      inchesPart = remInches,
    )
  }
}
