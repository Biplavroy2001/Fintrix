package com.roy.fintrix.data.mapper

/**
 * created by ROY on 09/08/25
 */
import com.roy.fintrix.data.model.ExpenseEntity
import com.roy.fintrix.domain.model.Expense
/**
 * Converts ExpenseEntity (database model) to Expense (domain model).
 * Handles the ID conversion from Long to String.
 */
fun ExpenseEntity.toExpense(): Expense {
    return Expense(
        id = id.toString(), // String ID preferred in domain layer
        title = title,
        amount = amount,
        category = category,
        notes = notes,
        receiptPath = receiptPath,
        date = date
    )
}
/**
 * Converts Expense (domain model) back to ExpenseEntity (database model).
 * Safely handles ID conversion with fallback to 0L if invalid.
 */
fun Expense.toExpenseEntity(): ExpenseEntity {
    return ExpenseEntity(
        id = id.toLongOrNull() ?: 0L, // Convert string ID back to Long
        title = title,
        amount = amount,
        category = category,
        notes = notes,
        receiptPath = receiptPath,
        date = date
    )
}