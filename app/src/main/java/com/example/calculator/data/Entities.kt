package com.example.calculator.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculation_history")
data class CalculationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val expression: String,
    val result: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isPinned: Boolean = false,
    val category: String = "STANDARD" // STANDARD, SCIENTIFIC, FINANCIAL, FORMULA
)

@Entity(tableName = "saved_formulas")
data class SavedFormulaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val formulaText: String,
    val description: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
