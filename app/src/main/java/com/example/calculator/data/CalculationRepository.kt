package com.example.calculator.data

import kotlinx.coroutines.flow.Flow

class CalculationRepository(private val database: AppDatabase) {

    private val calculationDao = database.calculationDao()
    private val savedFormulaDao = database.savedFormulaDao()

    val allHistory: Flow<List<CalculationEntity>> = calculationDao.getAllHistory()
    val allSavedFormulas: Flow<List<SavedFormulaEntity>> = savedFormulaDao.getAllSavedFormulas()

    fun searchHistory(query: String): Flow<List<CalculationEntity>> {
        return calculationDao.searchHistory(query)
    }

    suspend fun saveCalculation(expression: String, result: String, category: String = "STANDARD") {
        if (expression.isBlank() || result.isBlank()) return
        calculationDao.insertCalculation(
            CalculationEntity(
                expression = expression,
                result = result,
                timestamp = System.currentTimeMillis(),
                category = category
            )
        )
    }

    suspend fun togglePin(item: CalculationEntity) {
        calculationDao.updateCalculation(item.copy(isPinned = !item.isPinned))
    }

    suspend fun deleteHistory(item: CalculationEntity) {
        calculationDao.deleteCalculation(item)
    }

    suspend fun clearHistory(preservePinned: Boolean = true) {
        if (preservePinned) {
            calculationDao.clearUnpinnedHistory()
        } else {
            calculationDao.clearAllHistory()
        }
    }

    suspend fun saveFormula(name: String, formula: String, description: String = "") {
        savedFormulaDao.insertFormula(
            SavedFormulaEntity(
                name = name,
                formulaText = formula,
                description = description,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    suspend fun deleteSavedFormula(item: SavedFormulaEntity) {
        savedFormulaDao.deleteFormula(item)
    }
}
