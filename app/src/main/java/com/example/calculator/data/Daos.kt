package com.example.calculator.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface CalculationDao {
    @Query("SELECT * FROM calculation_history ORDER BY isPinned DESC, timestamp DESC")
    fun getAllHistory(): Flow<List<CalculationEntity>>

    @Query("SELECT * FROM calculation_history WHERE category = :category ORDER BY isPinned DESC, timestamp DESC")
    fun getHistoryByCategory(category: String): Flow<List<CalculationEntity>>

    @Query("SELECT * FROM calculation_history WHERE expression LIKE '%' || :query || '%' OR result LIKE '%' || :query || '%' ORDER BY isPinned DESC, timestamp DESC")
    fun searchHistory(query: String): Flow<List<CalculationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalculation(item: CalculationEntity): Long

    @Update
    suspend fun updateCalculation(item: CalculationEntity)

    @Delete
    suspend fun deleteCalculation(item: CalculationEntity)

    @Query("DELETE FROM calculation_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM calculation_history WHERE isPinned = 0")
    suspend fun clearUnpinnedHistory()

    @Query("DELETE FROM calculation_history")
    suspend fun clearAllHistory()
}

@Dao
interface SavedFormulaDao {
    @Query("SELECT * FROM saved_formulas ORDER BY timestamp DESC")
    fun getAllSavedFormulas(): Flow<List<SavedFormulaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFormula(item: SavedFormulaEntity): Long

    @Delete
    suspend fun deleteFormula(item: SavedFormulaEntity)
}
