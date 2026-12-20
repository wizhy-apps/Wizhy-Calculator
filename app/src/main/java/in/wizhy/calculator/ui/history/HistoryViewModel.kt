package `in`.wizhy.calculator.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.wizhy.calculator.data.local.CalculationType
import `in`.wizhy.calculator.data.local.HistoryEntity
import `in`.wizhy.calculator.data.repository.HistoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HistoryUiState(
  val items: List<HistoryEntity> = emptyList(),
  val selectedFilter: CalculationType? = null,
)

class HistoryViewModel(private val historyRepository: HistoryRepository) : ViewModel() {
  private val selectedFilter = MutableStateFlow<CalculationType?>(null)

  val uiState: StateFlow<HistoryUiState> =
    combine(historyRepository.historyItems, selectedFilter) { items, filter ->
        val filtered =
          if (filter == null) items else items.filter { it.type == filter.name }
        HistoryUiState(items = filtered, selectedFilter = filter)
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HistoryUiState(),
      )

  fun setFilter(type: CalculationType?) {
    selectedFilter.value = type
  }

  fun deleteItem(id: Long) {
    viewModelScope.launch { historyRepository.deleteItem(id) }
  }

  fun clearAll() {
    viewModelScope.launch { historyRepository.clearAll() }
  }

  companion object {
    fun provideFactory(historyRepository: HistoryRepository): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return HistoryViewModel(historyRepository) as T
        }
      }
  }
}
