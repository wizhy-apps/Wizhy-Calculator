package `in`.wizhy.calculator.domain.converter

/**
 * All 13 approved V1 unit conversion categories.
 */
enum class UnitCategory(val displayName: String) {
  LENGTH("Length"),
  WEIGHT("Weight / Mass"),
  TEMPERATURE("Temperature"),
  AREA("Area"),
  VOLUME("Volume"),
  SPEED("Speed"),
  TIME("Time"),
  DATA_STORAGE("Data Storage"),
  ENERGY("Energy"),
  PRESSURE("Pressure"),
  POWER("Power"),
  ANGLE("Angle"),
  FUEL_ECONOMY("Fuel Economy"),
}

data class UnitDef(
  val id: String,
  val name: String,
  val symbol: String,
  val category: UnitCategory,
  val toBaseFactor: Double = 1.0,
)
