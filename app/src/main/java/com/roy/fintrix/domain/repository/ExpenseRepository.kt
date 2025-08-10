package com.roy.fintrix.domain.repository

/**
 * created by ROY on 09/08/25
 */
import com.roy.fintrix.domain.model.Expense
import kotlinx.coroutines.flow.Flow
import java.util.Date
/**
 * Handles all expense-related data operations in the app.
 * Provides real-time updates using Flow for reactive UI updates.
 */
interface ExpenseRepository {
    fun getAllExpenses(): Flow<List<Expense>>
    fun getExpensesByDate(date: Date): Flow<List<Expense>>
    fun getExpensesByCategory(category: String): Flow<List<Expense>>
    suspend fun addExpense(expense: Expense)
    suspend fun deleteExpense(expense: Expense)
    fun getTotalSpentToday(): Flow<Double>
    fun getExpensesForLast7Days(): Flow<List<Expense>>
}