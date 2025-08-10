package com.roy.fintrix.presentation.viewmodel

/**
 * created by ROY on 09/08/25
 */
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roy.fintrix.domain.model.Expense
import com.roy.fintrix.domain.repository.ExpenseRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.Date
import java.util.*
import kotlinx.coroutines.flow.*


/**
 * ViewModel for managing expense-related data and operations.
 * Handles business logic for expenses, theme preferences, and UI states.
 */
class ExpenseViewModel(
    private val repository: ExpenseRepository
) : ViewModel() {
    // Expense data streams
    private val _expenses = MutableStateFlow<List<Expense>>(emptyList())
    val expenses: StateFlow<List<Expense>> = _expenses.asStateFlow()

    // Today's total spending
    private val _totalSpentToday = MutableStateFlow(0.0)
    val totalSpentToday: StateFlow<Double> = _totalSpentToday.asStateFlow()

    private val _last7DaysExpenses = MutableStateFlow<List<Expense>>(emptyList())
    val last7DaysExpenses: StateFlow<List<Expense>> = _last7DaysExpenses.asStateFlow()

    // Theme management
    private val _isDarkTheme = MutableStateFlow(false)
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    // Animation states
    private val _isAddingExpense = MutableStateFlow(false)
    val isAddingExpense: StateFlow<Boolean> = _isAddingExpense.asStateFlow()

    private val _deletingExpenseId = MutableStateFlow<String?>(null)
    val deletingExpenseId: StateFlow<String?> = _deletingExpenseId.asStateFlow()

    // Loading states
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadAllExpenses()
        loadTotalSpentToday()
        loadLast7DaysExpenses()
    }
    /**
     * Fetches all expenses from the repository and updates the state.
     * Shows loading state during the operation.
     */
    private fun loadAllExpenses() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                repository.getAllExpenses().collectLatest { expenses ->
                    _expenses.value = expenses
                    _isLoading.value = false
                }
            } catch (e: Exception) {
                _isLoading.value = false
                _expenses.value = emptyList()
            }
        }
    }
    /**
     * Loads today's total spending amount.
     * Resets to 0.0 if there's an error.
     */
    private fun loadTotalSpentToday() {
        viewModelScope.launch {
            repository.getTotalSpentToday()
                .catch { e ->
                    _totalSpentToday.value = 0.0
                }
                .collectLatest { total ->
                    _totalSpentToday.value = total
                }
        }
    }
    /**
     * Loads expenses from the last 7 days for weekly reports.
     */
    private fun loadLast7DaysExpenses() {
        viewModelScope.launch {
            repository.getExpensesForLast7Days().collectLatest { expenses ->
                _last7DaysExpenses.value = expenses
            }
        }
    }
    /**
     * Adds a new expense to the repository.
     * Shows adding animation during the operation.
     * @param expense The expense to be added
     */
    fun addExpense(expense: Expense) {
        viewModelScope.launch {
            _isAddingExpense.value = true
            try {
                repository.addExpense(expense)
                // Add small delay for animation
                delay(300)
                loadTotalSpentToday()
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isAddingExpense.value = false
            }
        }
    }
    /**
     * Deletes an expense from the repository.
     * Shows deletion animation during the operation.
     * @param expense The expense to be deleted
     */
    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            _deletingExpenseId.value = expense.id
            try {
                // Add animation delay
                delay(300)
                repository.deleteExpense(expense)
                loadTotalSpentToday()
            } catch (e: Exception) {
                // Handle error
            } finally {
                _deletingExpenseId.value = null
            }
        }
    }
    /**
     * Toggles between light and dark theme.
     */
    fun toggleTheme() {
        _isDarkTheme.value = !_isDarkTheme.value
    }
    /**
     * Filters expenses within a specific date range.
     * @param startDate The start date of the range
     * @param endDate The end date of the range
     * @return List of expenses within the specified range
     */
    fun getExpensesByDateRange(startDate: Date, endDate: Date): List<Expense> {
        return _expenses.value.filter { expense ->
            expense.date.time in startDate.time..endDate.time
        }
    }


    /**
     * Gets expenses from the last 7 days.
     * @return List of recent expenses
     */
    fun getExpensesForLast7Days(): List<Expense> {
        return _last7DaysExpenses.value
    }

    /**
     * Calculates total spending per category.
     * @return Map of categories with their corresponding totals
     */
    fun getCategoryTotals(): Map<String, Double> {
        return _expenses.value.groupBy { it.category }
            .mapValues { (_, expenses) -> expenses.sumOf { it.amount } }
    }

    /**
     * Calculates daily totals for the last 7 days.
     * @return List of pairs containing date strings and daily totals
     */
    fun getDailyTotalsForLast7Days(): List<Pair<String, Double>> {
        val calendar = Calendar.getInstance()
        val dateFormat = java.text.SimpleDateFormat("dd MMM", Locale.getDefault())

        return (0..6).map { daysAgo ->
            calendar.time = Date()
            calendar.add(Calendar.DAY_OF_YEAR, -daysAgo)
            val date = calendar.time

            val dayTotal = _last7DaysExpenses.value.filter {
                isSameDay(it.date, date)
            }.sumOf { it.amount }

            dateFormat.format(date) to dayTotal
        }.reversed()
    }

    /**
     * Checks if there's any expense data available.
     * @return true if there's any expenses in the last 7 days or any categories with spending
     */

    fun hasAnyExpenseData(): Boolean {
        val dailyTotals = getDailyTotalsForLast7Days()
        val categoryTotals = getCategoryTotals()

        return dailyTotals.any { it.second > 0 } ||
                categoryTotals.values.any { it > 0 }
    }
    /**
     * Helper function to check if two dates are the same day.
     */
    private fun isSameDay(date1: Date, date2: Date): Boolean {
        val cal1 = Calendar.getInstance().apply { time = date1 }
        val cal2 = Calendar.getInstance().apply { time = date2 }

        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }
}