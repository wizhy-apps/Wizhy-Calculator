package `in`.wizhy.calculator.data.repository

import `in`.wizhy.calculator.data.local.CalculationType
import `in`.wizhy.calculator.data.local.HistoryDao
import `in`.wizhy.calculator.data.local.HistoryEntity
import kotlinx.coroutines.flow.Flow

class HistoryRepository(private val dao: HistoryDao) {
  val historyItems: Flow<List<HistoryEntity>> = dao.observeAll()

  suspend fun record(
    type: CalculationType,
    expression: String,
    result: String,
    metadata: String = "",
  ) {
    dao.insert(
      HistoryEntity(
        type = type.name,
        expression = expression,
        result = result,
        timestampMillis = System.currentTimeMillis(),
        metadata = metadata,
      ),
    )
  }

  suspend fun deleteItem(id: Long) {
    dao.deleteById(id)
  }

  suspend fun clearAll() {
    dao.clearAll()
  }
}
