package `in`.wizhy.calculator.domain.converter

import `in`.wizhy.calculator.domain.math.NumberFormatter
import java.math.BigDecimal
import java.math.MathContext
import kotlin.math.abs

sealed interface ConversionResult {
  data class Success(
    val value: BigDecimal,
    val formatted: String,
    val summary: String,
  ) : ConversionResult

  data class Error(val message: String) : ConversionResult
}

/**
 * Pure-Kotlin reusable conversion engine covering all 13 approved categories:
 * linear factor conversions, affine Temperature formulas, SI vs IEC Data Storage,
 * and reciprocal Fuel Economy formulas.
 */
object UnitConverterEngine {
  private val MC = MathContext(12)
  private const val US_MPG_TO_KM_PER_L = 0.425143707430272

  private val unitsByCategory: Map<UnitCategory, List<UnitDef>> =
    mapOf(
      UnitCategory.LENGTH to
        listOf(
          UnitDef("mm", "Millimetre", "mm", UnitCategory.LENGTH, 0.001),
          UnitDef("cm", "Centimetre", "cm", UnitCategory.LENGTH, 0.01),
          UnitDef("m", "Metre", "m", UnitCategory.LENGTH, 1.0),
          UnitDef("km", "Kilometre", "km", UnitCategory.LENGTH, 1000.0),
          UnitDef("in", "Inch", "in", UnitCategory.LENGTH, 0.0254),
          UnitDef("ft", "Foot", "ft", UnitCategory.LENGTH, 0.3048),
          UnitDef("mi", "Mile", "mi", UnitCategory.LENGTH, 1609.344),
        ),
      UnitCategory.WEIGHT to
        listOf(
          UnitDef("mg", "Milligram", "mg", UnitCategory.WEIGHT, 1e-6),
          UnitDef("g", "Gram", "g", UnitCategory.WEIGHT, 0.001),
          UnitDef("kg", "Kilogram", "kg", UnitCategory.WEIGHT, 1.0),
          UnitDef("t", "Tonne", "t", UnitCategory.WEIGHT, 1000.0),
          UnitDef("oz", "Ounce", "oz", UnitCategory.WEIGHT, 0.028349523125),
          UnitDef("lb", "Pound", "lb", UnitCategory.WEIGHT, 0.45359237),
        ),
      UnitCategory.TEMPERATURE to
        listOf(
          UnitDef("c", "Celsius", "°C", UnitCategory.TEMPERATURE),
          UnitDef("f", "Fahrenheit", "°F", UnitCategory.TEMPERATURE),
          UnitDef("k", "Kelvin", "K", UnitCategory.TEMPERATURE),
        ),
      UnitCategory.AREA to
        listOf(
          UnitDef("sqm", "Square metre", "m²", UnitCategory.AREA, 1.0),
          UnitDef("sqkm", "Square kilometre", "km²", UnitCategory.AREA, 1_000_000.0),
          UnitDef("sqft", "Square foot", "ft²", UnitCategory.AREA, 0.09290304),
          UnitDef("acre", "Acre", "ac", UnitCategory.AREA, 4046.8564224),
          UnitDef("ha", "Hectare", "ha", UnitCategory.AREA, 10_000.0),
        ),
      UnitCategory.VOLUME to
        listOf(
          UnitDef("ml", "Millilitre", "mL", UnitCategory.VOLUME, 0.001),
          UnitDef("l", "Litre", "L", UnitCategory.VOLUME, 1.0),
          UnitDef("m3", "Cubic metre", "m³", UnitCategory.VOLUME, 1000.0),
          UnitDef("gal", "US gallon", "gal", UnitCategory.VOLUME, 3.785411784),
        ),
      UnitCategory.SPEED to
        listOf(
          UnitDef("mps", "Metres per second", "m/s", UnitCategory.SPEED, 1.0),
          UnitDef("kmh", "Kilometres per hour", "km/h", UnitCategory.SPEED, 1.0 / 3.6),
          UnitDef("mph", "Miles per hour", "mph", UnitCategory.SPEED, 0.44704),
          UnitDef("kn", "Knots", "kn", UnitCategory.SPEED, 1852.0 / 3600.0),
        ),
      UnitCategory.TIME to
        listOf(
          UnitDef("s", "Second", "s", UnitCategory.TIME, 1.0),
          UnitDef("min", "Minute", "min", UnitCategory.TIME, 60.0),
          UnitDef("h", "Hour", "h", UnitCategory.TIME, 3600.0),
          UnitDef("d", "Day", "d", UnitCategory.TIME, 86400.0),
          UnitDef("wk", "Week", "wk", UnitCategory.TIME, 604800.0),
        ),
      UnitCategory.DATA_STORAGE to
        listOf(
          UnitDef("bit", "Bit", "b", UnitCategory.DATA_STORAGE, 0.125),
          UnitDef("byte", "Byte", "B", UnitCategory.DATA_STORAGE, 1.0),
          UnitDef("kb", "Kilobyte (Decimal SI)", "KB", UnitCategory.DATA_STORAGE, 1000.0),
          UnitDef("kib", "Kibibyte (Binary IEC)", "KiB", UnitCategory.DATA_STORAGE, 1024.0),
          UnitDef("mb", "Megabyte (Decimal SI)", "MB", UnitCategory.DATA_STORAGE, 1_000_000.0),
          UnitDef("mib", "Mebibyte (Binary IEC)", "MiB", UnitCategory.DATA_STORAGE, 1_048_576.0),
          UnitDef("gb", "Gigabyte (Decimal SI)", "GB", UnitCategory.DATA_STORAGE, 1_000_000_000.0),
          UnitDef("gib", "Gibibyte (Binary IEC)", "GiB", UnitCategory.DATA_STORAGE, 1_073_741_824.0),
          UnitDef("tb", "Terabyte (Decimal SI)", "TB", UnitCategory.DATA_STORAGE, 1e12),
          UnitDef("tib", "Tebibyte (Binary IEC)", "TiB", UnitCategory.DATA_STORAGE, 1099511627776.0),
        ),
      UnitCategory.ENERGY to
        listOf(
          UnitDef("j", "Joule", "J", UnitCategory.ENERGY, 1.0),
          UnitDef("kj", "Kilojoule", "kJ", UnitCategory.ENERGY, 1000.0),
          // Thermochemical calorie = 4.184 J
          UnitDef("cal", "Calorie (thermochemical)", "cal", UnitCategory.ENERGY, 4.184),
          UnitDef("kwh", "Kilowatt-hour", "kWh", UnitCategory.ENERGY, 3_600_000.0),
        ),
      UnitCategory.PRESSURE to
        listOf(
          UnitDef("pa", "Pascal", "Pa", UnitCategory.PRESSURE, 1.0),
          UnitDef("kpa", "Kilopascal", "kPa", UnitCategory.PRESSURE, 1000.0),
          UnitDef("bar", "Bar", "bar", UnitCategory.PRESSURE, 100_000.0),
          UnitDef("psi", "PSI", "psi", UnitCategory.PRESSURE, 6894.757293168361),
          UnitDef("atm", "Atmosphere", "atm", UnitCategory.PRESSURE, 101_325.0),
        ),
      UnitCategory.POWER to
        listOf(
          UnitDef("w", "Watt", "W", UnitCategory.POWER, 1.0),
          UnitDef("kw", "Kilowatt", "kW", UnitCategory.POWER, 1000.0),
          // Mechanical horsepower = 745.6998715822702 W
          UnitDef("hp", "Horsepower (mechanical)", "hp", UnitCategory.POWER, 745.6998715822702),
        ),
      UnitCategory.ANGLE to
        listOf(
          UnitDef("deg", "Degree", "°", UnitCategory.ANGLE, 1.0),
          UnitDef("rad", "Radian", "rad", UnitCategory.ANGLE, 180.0 / Math.PI),
          UnitDef("grad", "Gradian", "grad", UnitCategory.ANGLE, 0.9),
        ),
      UnitCategory.FUEL_ECONOMY to
        listOf(
          UnitDef("kmpl", "Kilometres per litre", "km/L", UnitCategory.FUEL_ECONOMY),
          UnitDef("lp100km", "Litres per 100 km", "L/100km", UnitCategory.FUEL_ECONOMY),
          UnitDef("mpg", "US Miles per gallon", "MPG", UnitCategory.FUEL_ECONOMY),
        ),
    )

  fun unitsFor(category: UnitCategory): List<UnitDef> = unitsByCategory[category].orEmpty()

  fun convert(
    value: BigDecimal,
    from: UnitDef,
    to: UnitDef,
    precision: Int? = null,
    useGrouping: Boolean = false,
  ): ConversionResult {
    if (from.category != to.category) {
      return ConversionResult.Error("Cannot convert between different categories")
    }
    if (from.id == to.id) {
      val formatted = NumberFormatter.format(value, precision = precision, useGrouping = useGrouping)
      return ConversionResult.Success(
        value = value,
        formatted = formatted,
        summary = "${NumberFormatter.format(value)} ${from.symbol} = $formatted ${to.symbol}",
      )
    }

    val inputDouble = value.toDouble()
    val rawResult: Double =
      when (from.category) {
        UnitCategory.TEMPERATURE -> convertTemperature(inputDouble, from.id, to.id)
        UnitCategory.FUEL_ECONOMY -> {
          if (inputDouble <= 0.0) {
            return ConversionResult.Error("Fuel economy value must be greater than zero")
          }
          convertFuelEconomy(inputDouble, from.id, to.id)
        }
        else -> {
          val baseValue = inputDouble * from.toBaseFactor
          baseValue / to.toBaseFactor
        }
      }

    if (rawResult.isNaN() || rawResult.isInfinite()) {
      return ConversionResult.Error("Result out of range")
    }

    val resultBd = BigDecimal.valueOf(rawResult).round(MC).stripTrailingZeros()
    val formatted = NumberFormatter.format(resultBd, precision = precision, useGrouping = useGrouping)
    return ConversionResult.Success(
      value = resultBd,
      formatted = formatted,
      summary = "${NumberFormatter.format(value)} ${from.symbol} = $formatted ${to.symbol}",
    )
  }

  private fun convertTemperature(value: Double, fromId: String, toId: String): Double {
    val celsius =
      when (fromId) {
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

  private fun convertFuelEconomy(value: Double, fromId: String, toId: String): Double {
    val kmPerL =
      when (fromId) {
        "kmpl" -> value
        "lp100km" -> 100.0 / value
        "mpg" -> value * US_MPG_TO_KM_PER_L
        else -> value
      }
    return when (toId) {
      "kmpl" -> kmPerL
      "lp100km" -> 100.0 / kmPerL
      "mpg" -> kmPerL / US_MPG_TO_KM_PER_L
      else -> kmPerL
    }
  }
}
