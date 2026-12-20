package `in`.wizhy.calculator.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Test

class WizhyDestinationTest {
  @Test
  fun navigationDestinationsMatchApprovedOrderAndLabels() {
    val entries = WizhyDestination.entries
    assertEquals(5, entries.size)
    assertEquals(
      listOf("Calculate", "Convert", "Tools", "History", "Settings"),
      entries.map { it.label },
    )
    assertEquals(5, entries.map { it.route }.distinct().size)
  }
}
