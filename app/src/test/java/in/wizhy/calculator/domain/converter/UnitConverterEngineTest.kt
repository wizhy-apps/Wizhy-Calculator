package `in`.wizhy.calculator.domain.converter

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal

class UnitConverterEngineTest {
  private fun unit(category: UnitCategory, id: String): UnitDef =
    UnitConverterEngine.unitsFor(category).first { it.id == id }

  private fun assertConvert(
    expected: Double,
    value: String,
    category: UnitCategory,
    fromId: String,
    toId: String,
    tolerance: Double = 1e-6,
  ) {
    val res =
      UnitConverterEngine.convert(
        value = BigDecimal(value),
        from = unit(category, fromId),
        to = unit(category, toId),
      )
    assertTrue("Expected Success for $category $fromId->$toId but got $res", res is ConversionResult.Success)
    val actual = (res as ConversionResult.Success).value.toDouble()
    assertEquals(expected, actual, tolerance)
  }

  @Test
  fun all13CategoriesArePresent() {
    assertEquals(13, UnitCategory.entries.size)
    UnitCategory.entries.forEach { cat ->
      assertTrue(UnitConverterEngine.unitsFor(cat).size >= 3)
    }
  }

  @Test
  fun mandatoryQaConversionsAndReverseConversions() {
    // 1. Length
    assertConvert(1000.0, "1", UnitCategory.LENGTH, "km", "m")
    assertConvert(100.0, "1", UnitCategory.LENGTH, "m", "cm")
    assertConvert(1.0, "1000", UnitCategory.LENGTH, "m", "km")

    // 2. Weight / Mass
    assertConvert(1000.0, "1", UnitCategory.WEIGHT, "kg", "g")
    assertConvert(1.0, "1000", UnitCategory.WEIGHT, "g", "kg")

    // 3. Temperature
    assertConvert(32.0, "0", UnitCategory.TEMPERATURE, "c", "f")
    assertConvert(373.15, "100", UnitCategory.TEMPERATURE, "c", "k")
    assertConvert(0.0, "32", UnitCategory.TEMPERATURE, "f", "c")

    // 4. Area
    assertConvert(10000.0, "1", UnitCategory.AREA, "ha", "sqm")
    assertConvert(1.0, "1000000", UnitCategory.AREA, "sqm", "sqkm")

    // 5. Volume
    assertConvert(1000.0, "1", UnitCategory.VOLUME, "l", "ml")
    assertConvert(1.0, "1000", UnitCategory.VOLUME, "l", "m3")

    // 6. Speed
    assertConvert(1.0 / 3.6, "1", UnitCategory.SPEED, "kmh", "mps")
    assertConvert(3.6, "1", UnitCategory.SPEED, "mps", "kmh")

    // 7. Time
    assertConvert(3600.0, "1", UnitCategory.TIME, "h", "s")
    assertConvert(1.0, "7", UnitCategory.TIME, "d", "wk")

    // 8. Data Storage (SI vs IEC distinction)
    assertConvert(1000.0, "1", UnitCategory.DATA_STORAGE, "kb", "byte")
    assertConvert(1024.0, "1", UnitCategory.DATA_STORAGE, "kib", "byte")

    // 9. Energy
    assertConvert(3_600_000.0, "1", UnitCategory.ENERGY, "kwh", "j")
    assertConvert(4.184, "1", UnitCategory.ENERGY, "cal", "j")

    // 10. Pressure
    assertConvert(100.0, "1", UnitCategory.PRESSURE, "bar", "kpa")
    assertConvert(101325.0, "1", UnitCategory.PRESSURE, "atm", "pa")

    // 11. Power
    assertConvert(1000.0, "1", UnitCategory.POWER, "kw", "w")
    assertConvert(745.699871582, "1", UnitCategory.POWER, "hp", "w", tolerance = 1e-4)

    // 12. Angle
    assertConvert(Math.PI, "180", UnitCategory.ANGLE, "deg", "rad", tolerance = 1e-9)
    assertConvert(200.0, "180", UnitCategory.ANGLE, "deg", "grad")

    // 13. Fuel Economy (reciprocal)
    assertConvert(10.0, "10", UnitCategory.FUEL_ECONOMY, "kmpl", "lp100km")
    assertConvert(10.0, "10", UnitCategory.FUEL_ECONOMY, "lp100km", "kmpl")
    assertConvert(23.521458, "10", UnitCategory.FUEL_ECONOMY, "kmpl", "mpg", tolerance = 1e-4)
  }

  @Test
  fun zeroFuelEconomyReturnsControlledError() {
    val res =
      UnitConverterEngine.convert(
        BigDecimal.ZERO,
        unit(UnitCategory.FUEL_ECONOMY, "kmpl"),
        unit(UnitCategory.FUEL_ECONOMY, "lp100km"),
      )
    assertTrue(res is ConversionResult.Error)
  }

  @Test
  fun smallDataStorageConversionsPreservePrecision() {
    // Regression: 1 bit -> TB = 1.25E-13 (must not snap to 0)
    assertConvert(1.25e-13, "1", UnitCategory.DATA_STORAGE, "bit", "tb", tolerance = 1e-16)
  }
}
