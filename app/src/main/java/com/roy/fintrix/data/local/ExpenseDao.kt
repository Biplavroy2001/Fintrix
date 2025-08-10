package com.roy.fintrix.data.local

/**
 * created by ROY on 09/08/25
 */
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.roy.fintrix.data.model.ExpenseEntity
import kotlinx.coroutines.flow.Flow
import androidx.room.*

/**
 * Data Access Object (DAO) for managing expense-related database operations.
 * All database operations are executed asynchronously using Kotlin coroutines.
 */
@Dao
interface ExpenseDao {
    @Insert
    suspend fun insertExpense(expense: ExpenseEntity)

    @Query("SELECT * FROM expenses ORDER BY date DESC")
    fun getAllExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE DATE(date/1000, 'unixepoch') = DATE(:selectedDate/1000, 'unixepoch') ORDER BY date DESC")
    fun getExpensesByDate(selectedDate: Long): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE date >= :startDate AND date <= :endDate ORDER BY date DESC")
    fun getExpensesByDateRange(startDate: Long, endDate: Long): Flow<List<ExpenseEntity>>

    @Delete
    suspend fun deleteExpense(expense: ExpenseEntity)

    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM expenses WHERE DATE(date/1000, 'unixepoch') = DATE(:selectedDate/1000, 'unixepoch')")
    fun getDailyTotal(selectedDate: Long): Flow<Double>

    @Query("SELECT * FROM expenses WHERE date >= :startDate ORDER BY date DESC")
    fun getExpensesFromDate(startDate: Long): Flow<List<ExpenseEntity>>
}