package `in`.wizhy.calculator.ui.converter

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Compress
import androidx.compose.material.icons.outlined.CropSquare
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.DataUsage
import androidx.compose.material.icons.outlined.ElectricBolt
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Percent
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.Thermostat
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material.icons.outlined.Architecture
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import `in`.wizhy.calculator.ads.AdBannerSlot
import `in`.wizhy.calculator.ads.AdPlacement
import `in`.wizhy.calculator.domain.converter.UnitCategory
import `in`.wizhy.calculator.ui.theme.WizhyTheme
import `in`.wizhy.calculator.ui.tools.ToolTab

private data class ConverterGridTile(
  val id: String,
  val label: String,
  val icon: ImageVector,
  val onClick: () -> Unit,
)

/**
 * Reference-matched 3-column matte dark tile grid for Unit Converter, Currency,
 * Number System, and Wizhy's extra Financial & Percentage tools.
 */
@Composable
fun UnitConverterGridScreen(
  onBack: () -> Unit,
  onOpenCurrency: () -> Unit,
  onOpenNumberSystem: () -> Unit,
  onOpenUnitCategory: (UnitCategory) -> Unit,
  onOpenTool: (ToolTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  val tiles =
    listOf(
      // Core 10 matching reference video order
      ConverterGridTile("currency", "Currency", Icons.Outlined.CurrencyExchange, onOpenCurrency),
      ConverterGridTile("length", "Length", Icons.Outlined.Straighten) { onOpenUnitCategory(UnitCategory.LENGTH) },
      ConverterGridTile("area", "Area", Icons.Outlined.CropSquare) { onOpenUnitCategory(UnitCategory.AREA) },
      ConverterGridTile("volume", "Volume", Icons.Outlined.ViewInAr) { onOpenUnitCategory(UnitCategory.VOLUME) },
      ConverterGridTile("weight", "Weight", Icons.Outlined.Scale) { onOpenUnitCategory(UnitCategory.WEIGHT) },
      ConverterGridTile("temperature", "Temperature", Icons.Outlined.Thermostat) { onOpenUnitCategory(UnitCategory.TEMPERATURE) },
      ConverterGridTile("speed", "Speed", Icons.Outlined.Speed) { onOpenUnitCategory(UnitCategory.SPEED) },
      ConverterGridTile("pressure", "Pressure", Icons.Outlined.Compress) { onOpenUnitCategory(UnitCategory.PRESSURE) },
      ConverterGridTile("power", "Power", Icons.Outlined.Bolt) { onOpenUnitCategory(UnitCategory.POWER) },
      ConverterGridTile("numsys", "Number\nsystem", Icons.Outlined.Code, onOpenNumberSystem),
      // Extra Wizhy categories & financial/percentage tools (same animations)
      ConverterGridTile("time", "Time", Icons.Outlined.Schedule) { onOpenUnitCategory(UnitCategory.TIME) },
      ConverterGridTile("data", "Data", Icons.Outlined.DataUsage) { onOpenUnitCategory(UnitCategory.DATA_STORAGE) },
      ConverterGridTile("energy", "Energy", Icons.Outlined.ElectricBolt) { onOpenUnitCategory(UnitCategory.ENERGY) },
      ConverterGridTile("angle", "Angle", Icons.Outlined.Architecture) { onOpenUnitCategory(UnitCategory.ANGLE) },
      ConverterGridTile("fuel", "Fuel", Icons.Outlined.LocalGasStation) { onOpenUnitCategory(UnitCategory.FUEL_ECONOMY) },
      ConverterGridTile("pct", "Percentage", Icons.Outlined.Percent) { onOpenTool(ToolTab.PERCENTAGE) },
      ConverterGridTile("disc", "Discount", Icons.Outlined.LocalOffer) { onOpenTool(ToolTab.DISCOUNT) },
      ConverterGridTile("tip", "Tip", Icons.Outlined.ReceiptLong) { onOpenTool(ToolTab.TIP) },
      ConverterGridTile("pl", "Profit & Loss", Icons.Outlined.TrendingUp) { onOpenTool(ToolTab.PROFIT_LOSS) },
      ConverterGridTile("si", "Interest", Icons.Outlined.Savings) { onOpenTool(ToolTab.SIMPLE_INTEREST) },
      ConverterGridTile("emi", "EMI", Icons.Outlined.AccountBalance) { onOpenTool(ToolTab.EMI) },
    )

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
  ) { innerPadding ->
    Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
      Row(
        modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        IconButton(onClick = onBack) {
          Icon(
            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
            contentDescription = "Back",
            tint = MaterialTheme.colorScheme.onBackground,
          )
        }
        Text(
          text = "Unit converter",
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onBackground,
          modifier = Modifier.padding(start = 4.dp),
        )
      }

      LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        modifier = Modifier.weight(1f).fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        items(tiles, key = { it.id }) { tile ->
          Column(
            modifier =
              Modifier.fillMaxWidth()
                .aspectRatio(0.96f)
                .clip(RoundedCornerShape(16.dp))
                .background(WizhyTheme.colors.cardSurface)
                .clickable(onClick = tile.onClick)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
          ) {
            Icon(
              imageVector = tile.icon,
              contentDescription = tile.label,
              tint = MaterialTheme.colorScheme.onSurface,
              modifier = Modifier.size(30.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = tile.label,
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              textAlign = TextAlign.Center,
              maxLines = 2,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }

      AdBannerSlot(placement = AdPlacement.UNIT_GRID_BOTTOM)
    }
  }
}
