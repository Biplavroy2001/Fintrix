package com.roy.fintrix.domain.model

/**
* created by ROY on 09/08/25
*/

import java.util.Date
import java.util.*
/**
 * Represents an individual expense entry in the application.
 *
 * @property id Unique identifier, auto-generated if not provided
 * @property title Brief description of the expense
 * @property amount Monetary value of the expense
 * @property category Classification of the expense (e.g., Food, Travel)
 * @property notes Optional additional details about the expense
 * @property receiptPath Optional location of attached receipt image
 * @property date When the expense occurred, defaults to current time
 */
data class Expense(
    val id: String = UUID.randomUUID().toString(),  // Make id optional with default value
    val title: String,
    val amount: Double,
    val category: String,
    val notes: String? = null,
    val receiptPath: String? = null,
    val date: Date = Date()
)