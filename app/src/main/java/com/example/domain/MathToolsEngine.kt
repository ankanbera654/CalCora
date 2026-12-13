package com.example.domain

import java.math.BigInteger
import kotlin.math.abs
import kotlin.math.cbrt
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.roundToLong
import kotlin.math.sqrt
import kotlin.random.Random

data class AverageResult(
  val count: Int,
  val sum: Double,
  val mean: Double,
  val median: Double,
  val modes: List<Double>,
  val min: Double,
  val max: Double,
  val range: Double,
)

data class PrimeInfo(
  val number: Long,
  val isPrime: Boolean,
  val primeFactors: Map<Long, Int>,
  val divisors: List<Long>,
)

data class Fraction(val numerator: Long, val denominator: Long) {
  fun simplified(): Fraction {
    if (denominator == 0L) return this
    val sign = if (denominator < 0) -1L else 1L
    val num = numerator * sign
    val den = abs(denominator)
    val g = MathToolsEngine.gcd(abs(num), den)
    return if (g == 0L) Fraction(0, 1) else Fraction(num / g, den / g)
  }

  fun toMixedString(): String {
    val s = simplified()
    if (s.denominator == 1L) return "${s.numerator}"
    val whole = s.numerator / s.denominator
    val rem = abs(s.numerator % s.denominator)
    return if (whole != 0L) "$whole $rem/${s.denominator}" else "${s.numerator}/${s.denominator}"
  }

  fun toDecimal(): Double = numerator.toDouble() / denominator.toDouble()
}

enum class FractionOp(val symbol: String) {
  ADD("+"),
  SUB("−"),
  MUL("×"),
  DIV("÷"),
}

data class BaseValues(
  val decimal: String,
  val binary: String,
  val octal: String,
  val hex: String,
)

object MathToolsEngine {

  fun gcd(a: Long, b: Long): Long {
    var x = abs(a)
    var y = abs(b)
    while (y != 0L) {
      val t = x % y
      x = y
      y = t
    }
    return x
  }

  fun lcm(a: Long, b: Long): Long {
    if (a == 0L || b == 0L) return 0L
    return abs(a / gcd(a, b) * b)
  }

  fun gcdList(numbers: List<Long>): Long? {
    if (numbers.isEmpty()) return null
    return numbers.reduce { acc, v -> gcd(acc, v) }
  }

  fun lcmList(numbers: List<Long>): Long? {
    if (numbers.isEmpty()) return null
    return numbers.reduce { acc, v -> lcm(acc, v) }
  }

  fun calculateAverage(numbers: List<Double>): AverageResult? {
    if (numbers.isEmpty()) return null
    val sorted = numbers.sorted()
    val sum = numbers.sum()
    val mean = sum / numbers.size
    val median = if (sorted.size % 2 == 1) {
      sorted[sorted.size / 2]
    } else {
      (sorted[sorted.size / 2 - 1] + sorted[sorted.size / 2]) / 2.0
    }
    val freq = numbers.groupingBy { it }.eachCount()
    val maxFreq = freq.values.maxOrNull() ?: 1
    val modes = if (maxFreq > 1) freq.filterValues { it == maxFreq }.keys.sorted() else emptyList()
    return AverageResult(
      count = numbers.size,
      sum = sum,
      mean = mean,
      median = median,
      modes = modes,
      min = sorted.first(),
      max = sorted.last(),
      range = sorted.last() - sorted.first(),
    )
  }

  fun solveProportion(a: Double, b: Double, c: Double): Double? {
    // A : B = C : X => X = (B * C) / A
    if (a == 0.0) return null
    return (b * c) / a
  }

  fun simplifyRatio(a: Long, b: Long): Pair<Long, Long>? {
    if (a == 0L && b == 0L) return null
    val g = gcd(a, b)
    return (a / g) to (b / g)
  }

  fun analyzePrime(n: Long): PrimeInfo? {
    if (n < 2L || n > 10_000_000_000L) return null
    val factors = linkedMapOf<Long, Int>()
    var rem = n
    var d = 2L
    while (d * d <= rem) {
      while (rem % d == 0L) {
        factors[d] = (factors[d] ?: 0) + 1
        rem /= d
      }
      d = if (d == 2L) 3L else d + 2L
    }
    if (rem > 1L) {
      factors[rem] = (factors[rem] ?: 0) + 1
    }
    val isPrime = factors.size == 1 && factors.values.first() == 1

    val divisors = mutableListOf<Long>()
    val limit = sqrt(n.toDouble()).toLong()
    for (i in 1L..limit) {
      if (n % i == 0L) {
        divisors.add(i)
        if (i != n / i) divisors.add(n / i)
      }
      if (divisors.size >= 200) break
    }
    divisors.sort()

    return PrimeInfo(
      number = n,
      isPrime = isPrime,
      primeFactors = factors,
      divisors = divisors,
    )
  }

  fun squareAndCube(n: Double): Triple<Double, Double, Pair<Double?, Double>> {
    val sq = n * n
    val cu = n * n * n
    val root = if (n >= 0) sqrt(n) else null
    val cRoot = cbrt(n)
    return Triple(sq, cu, root to cRoot)
  }

  fun generateRandomNumbers(
    min: Long,
    max: Long,
    count: Int,
    allowDuplicates: Boolean,
  ): List<Long>? {
    if (min > max || count <= 0 || count > 100) return null
    val rangeSize = max - min + 1
    if (!allowDuplicates && rangeSize < count) return null
    return if (allowDuplicates) {
      List(count) { Random.nextLong(min, max + 1) }
    } else if (rangeSize <= 10000L) {
      (min..max).shuffled().take(count)
    } else {
      val set = linkedSetOf<Long>()
      while (set.size < count) {
        set.add(Random.nextLong(min, max + 1))
      }
      set.toList()
    }
  }

  fun calculateFraction(a: Fraction, b: Fraction, op: FractionOp): Fraction? {
    if (a.denominator == 0L || b.denominator == 0L) return null
    val raw = when (op) {
      FractionOp.ADD -> Fraction(a.numerator * b.denominator + b.numerator * a.denominator, a.denominator * b.denominator)
      FractionOp.SUB -> Fraction(a.numerator * b.denominator - b.numerator * a.denominator, a.denominator * b.denominator)
      FractionOp.MUL -> Fraction(a.numerator * b.numerator, a.denominator * b.denominator)
      FractionOp.DIV -> {
        if (b.numerator == 0L) return null
        Fraction(a.numerator * b.denominator, a.denominator * b.numerator)
      }
    }
    return raw.simplified()
  }

  fun decimalToFraction(value: Double): Fraction {
    if (floor(value) == value) return Fraction(value.toLong(), 1L)
    val sign = if (value < 0) -1L else 1L
    val absVal = abs(value)
    // Continued fraction approximation for clean exact decimals
    val tolerance = 1.0E-9
    var h1 = 1L
    var h2 = 0L
    var k1 = 0L
    var k2 = 1L
    var b = absVal
    var iter = 0
    while (iter++ < 30) {
      val a = floor(b).toLong()
      val auxH = h1
      h1 = a * h1 + h2
      h2 = auxH
      val auxK = k1
      k1 = a * k1 + k2
      k2 = auxK
      val approx = h1.toDouble() / k1.toDouble()
      if (abs(absVal - approx) <= absVal * tolerance || k1 > 1_000_000L) break
      val rem = b - a
      if (rem == 0.0) break
      b = 1.0 / rem
    }
    return Fraction(sign * h1, k1).simplified()
  }

  fun convertBase(input: String, radix: Int): BaseValues? {
    val clean = input.trim().uppercase()
    if (clean.isEmpty()) return null
    return try {
      val big = BigInteger(clean, radix)
      BaseValues(
        decimal = big.toString(10),
        binary = big.toString(2),
        octal = big.toString(8),
        hex = big.toString(16).uppercase(),
      )
    } catch (_: NumberFormatException) {
      null
    }
  }
}
