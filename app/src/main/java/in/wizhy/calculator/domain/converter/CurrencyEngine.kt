package `in`.wizhy.calculator.domain.converter

import `in`.wizhy.calculator.domain.math.NumberFormatter
import java.math.BigDecimal
import java.math.MathContext

data class CurrencyItem(
  val code: String,
  val name: String,
  val symbol: String,
  val ratePerUsd: Double,
) {
  val displayLabel: String
    get() = "$name $code"
}

/**
 * Offline bundled reference currency converter (base: USD).
 * Zero Internet permission required in V1; replace rates source when live FX is enabled later.
 */
object CurrencyEngine {
  const val OFFLINE_RATE_LABEL: String = "Offline reference rates (Dec 2026)"
  private val MC = MathContext(12)

  // Alphabetically sorted by display name for the A–Z quick-jump index rail
  val currencies: List<CurrencyItem> =
    listOf(
      CurrencyItem("DZD", "Algerian Dinar", "DA", 134.5),
      CurrencyItem("ARS", "Argentine Peso", "$", 1020.0),
      CurrencyItem("AUD", "Australian Dollar", "A$", 1.59),
      CurrencyItem("BHD", "Bahraini Dinar", ".د.ب", 0.376),
      CurrencyItem("BDT", "Bangladeshi Taka", "৳", 119.5),
      CurrencyItem("BRL", "Brazilian Real", "R$", 6.08),
      CurrencyItem("GBP", "British Pound", "£", 0.795),
      CurrencyItem("BND", "Brunei Dollar", "B$", 1.35),
      CurrencyItem("CAD", "Canadian Dollar", "C$", 1.438),
      CurrencyItem("CLP", "Chilean Peso", "$", 985.0),
      CurrencyItem("CNY", "Chinese Yuan", "¥", 7.29),
      CurrencyItem("COP", "Colombian Peso", "$", 4350.0),
      CurrencyItem("CZK", "Czech Koruna", "Kč", 23.9),
      CurrencyItem("DKK", "Danish Krone", "kr", 7.12),
      CurrencyItem("EGP", "Egyptian Pound", "£", 50.8),
      CurrencyItem("EUR", "Euro", "€", 0.955),
      CurrencyItem("HKD", "Hong Kong Dollar", "HK$", 7.77),
      CurrencyItem("HUF", "Hungarian Forint", "Ft", 392.0),
      CurrencyItem("INR", "Indian Rupee", "₹", 85.0),
      CurrencyItem("IDR", "Indonesian Rupiah", "Rp", 16050.0),
      CurrencyItem("ILS", "Israeli Shekel", "₪", 3.62),
      CurrencyItem("JPY", "Japanese Yen", "¥", 156.5),
      CurrencyItem("KWD", "Kuwaiti Dinar", "KD", 0.308),
      CurrencyItem("MYR", "Malaysian Ringgit", "RM", 4.48),
      CurrencyItem("MXN", "Mexican Peso", "$", 20.15),
      CurrencyItem("NPR", "Nepalese Rupee", "रू", 136.0),
      CurrencyItem("NZD", "New Zealand Dollar", "NZ$", 1.77),
      CurrencyItem("NOK", "Norwegian Krone", "kr", 11.3),
      CurrencyItem("OMR", "Omani Rial", "RO", 0.385),
      CurrencyItem("PKR", "Pakistani Rupee", "Rs", 278.0),
      CurrencyItem("PHP", "Philippine Peso", "₱", 58.6),
      CurrencyItem("PLN", "Polish Zloty", "zł", 4.08),
      CurrencyItem("QAR", "Qatari Riyal", "QR", 3.64),
      CurrencyItem("RUB", "Russian Ruble", "₽", 101.0),
      CurrencyItem("SAR", "Saudi Riyal", "SR", 3.75),
      CurrencyItem("SGD", "Singapore Dollar", "S$", 1.355),
      CurrencyItem("ZAR", "South African Rand", "R", 18.2),
      CurrencyItem("KRW", "South Korean Won", "₩", 1450.0),
      CurrencyItem("LKR", "Sri Lankan Rupee", "Rs", 292.0),
      CurrencyItem("SEK", "Swedish Krona", "kr", 10.95),
      CurrencyItem("CHF", "Swiss Franc", "Fr", 0.895),
      CurrencyItem("THB", "Thai Baht", "฿", 34.4),
      CurrencyItem("TRY", "Turkish Lira", "₺", 35.1),
      CurrencyItem("AED", "UAE Dirham", "AED", 3.6725),
      CurrencyItem("USD", "US Dollar", "$", 1.0),
      CurrencyItem("VND", "Vietnamese Dong", "₫", 25400.0),
    ).sortedBy { it.name }

  fun findByCode(code: String): CurrencyItem =
    currencies.firstOrNull { it.code.equals(code, ignoreCase = true) }
      ?: currencies.first { it.code == "USD" }

  fun convert(
    amount: BigDecimal,
    from: CurrencyItem,
    to: CurrencyItem,
    precision: Int? = 4,
    useGrouping: Boolean = false,
  ): String {
    if (from.code == to.code) {
      return NumberFormatter.format(amount, precision = precision, useGrouping = useGrouping)
    }
    val usdValue = amount.toDouble() / from.ratePerUsd
    val targetValue = usdValue * to.ratePerUsd
    val bd = BigDecimal.valueOf(targetValue).round(MC).stripTrailingZeros()
    val effectivePrecision =
      if (precision == null) null else precision
    return NumberFormatter.format(bd, precision = effectivePrecision, useGrouping = useGrouping)
  }
}
