package com.roy.fintrix.data.repository

/**
 * created by ROY on 09/08/25
 */
import com.roy.fintrix.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Date
import com.roy.fintrix.data.local.ExpenseDao
import com.roy.fintrix.domain.model.Expense
import java.util.*
import com.roy.fintrix.data.mapper.toExpense
import com.roy.fintrix.data.mapper.toExpenseEntity
/**
 * Implementation of [ExpenseRepository] that manages expense data using Room database.
 * @param expenseDao Data Access Object for expense operations
 */
class ExpenseRepositoryImpl(
    private val expenseDao: ExpenseDao
) : ExpenseRepository {

    // Get all expenses as a Flow, mapping entities to domain models
    override fun getAllExpenses(): Flow<List<Expense>> {
        return expenseDao.getAllExpenses().map { expenses ->
            expenses.map { it.toExpense() }
        }
    }

    // Get expenses for specific date, converting Date to timestamp for query
    override fun getExpensesByDate(date: Date): Flow<List<Expense>> {
        return expenseDao.getExpensesByDate(date.time).map { expenses ->
            expenses.map { it.toExpense() }
        }
    }
    // Filter expenses by category from all available expenses
    override fun getExpensesByCategory(category: String): Flow<List<Expense>> {
        return expenseDao.getAllExpenses().map { expenses ->
            expenses.filter { it.category == category }.map { it.toExpense() }
        }
    }

    // Add new expense to database by converting to entity first
    override suspend fun addExpense(expense: Expense) {
        expenseDao.insertExpense(expense.toExpenseEntity())
    }

    override suspend fun deleteExpense(expense: Expense) {     // Remove existing expense from database

        expenseDao.deleteExpense(expense.toExpenseEntity())
    }

    override fun getTotalSpentToday(): Flow<Double> {     // Calculate total amount spent today

        return expenseDao.getDailyTotal(Date().time)
    }

    override fun getExpensesForLast7Days(): Flow<List<Expense>> {     // Get expenses from last 7 days (today + 6 previous days)

        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, -6)
        val startDate = calendar.time

        return expenseDao.getExpensesFromDate(startDate.time).map { expenses ->
            expenses.map { it.toExpense() }
        }
    }
}