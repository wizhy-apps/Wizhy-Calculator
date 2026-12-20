package `in`.wizhy.calculator.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculation_history")
data class HistoryEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val type: String,
  val expression: String,
  val result: String,
  val timestampMillis: Long = System.currentTimeMillis(),
  val metadata: String = "",
)
