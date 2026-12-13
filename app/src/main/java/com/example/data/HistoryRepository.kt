package com.example.data

import kotlinx.coroutines.flow.Flow

class HistoryRepository(private val dao: HistoryDao) {
  val allHistory: Flow<List<HistoryEntity>> = dao.getAllHistory()

  suspend fun saveCalculation(expression: String, result: String, category: String = "Calculator") {
    if (expression.isBlank() || result.isBlank()) return
    dao.insert(
      HistoryEntity(
        expression = expression,
        result = result,
        category = category,
      )
    )
  }

  suspend fun toggleFavorite(id: Long, currentlyFavorite: Boolean) {
    dao.updateFavorite(id, !currentlyFavorite)
  }

  suspend fun deleteById(id: Long) {
    dao.deleteById(id)
  }

  suspend fun clearAll() {
    dao.clearAll()
  }
}
