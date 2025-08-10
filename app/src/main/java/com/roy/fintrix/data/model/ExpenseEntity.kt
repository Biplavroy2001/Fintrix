package com.roy.fintrix.data.model

/**
 * created by ROY on 09/08/25
 */
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date
// Represents an expense entry in the database
@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val category: String,
    val notes: String? = null,
    val receiptPath: String? = null,
    val date: Date = Date()
)