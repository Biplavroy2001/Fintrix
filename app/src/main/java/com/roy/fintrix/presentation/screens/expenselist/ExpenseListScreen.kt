package com.roy.fintrix.presentation.screens.expenselist

/**
 * created by ROY on 09/08/25
 */
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.roy.fintrix.presentation.components.ExpenseItem
import com.roy.fintrix.presentation.viewmodel.ExpenseViewModel
import java.text.SimpleDateFormat
import java.util.*
/**
 * Composable screen that displays a list of expenses with filtering capabilities.
 *
 * @param viewModel The ViewModel that manages expense data and operations
 * @param onNavigateToReport Callback for navigating to the report screen
 * @param onNavigateBack Callback for navigating back to the previous screen
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ExpenseListScreen(
    viewModel: ExpenseViewModel,
    onNavigateToReport: () -> Unit,
    onNavigateBack: () -> Unit
) {
    // Collect expense data from ViewModel
    val expenses by viewModel.expenses.collectAsState()
    val context = LocalContext.current
    val deletingExpenseId by viewModel.deletingExpenseId.collectAsState()

    // State variables for filter controls
    var filterOption by remember { mutableStateOf("Today") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedDate by remember { mutableStateOf<Date?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    // Date picker state with current date as default
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )

    // Filter and sort expenses based on current filter selections
    val filteredExpenses = remember(expenses, filterOption, selectedCategory, selectedDate) {
        val baseFiltered = when (filterOption) {
            "Today" -> expenses.filter {
                SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(it.date) ==
                        SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
            }
            "This Week" -> {
                val calendar = Calendar.getInstance()
                val currentWeek = calendar.get(Calendar.WEEK_OF_YEAR)
                expenses.filter {
                    calendar.time = it.date
                    calendar.get(Calendar.WEEK_OF_YEAR) == currentWeek
                }
            }
            "This Month" -> {
                val calendar = Calendar.getInstance()
                val currentMonth = calendar.get(Calendar.MONTH)
                expenses.filter {
                    calendar.time = it.date
                    calendar.get(Calendar.MONTH) == currentMonth
                }
            }
            "Custom Date" -> {
                selectedDate?.let { date ->
                    expenses.filter {
                        SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(it.date) ==
                                SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(date)
                    }
                } ?: emptyList()
            }
            else -> expenses
        }.filter {
            selectedCategory == "All" || it.category == selectedCategory
        }

        baseFiltered.sortedByDescending { it.date }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Expense List") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = onNavigateToReport) {
                        Text("Report")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            // Enhanced Filter Options
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Filter Options",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Time Filter with Custom Date option
                    Text(
                        text = "Time Filter",
                        style = MaterialTheme.typography.labelLarge
                    )
                    // Horizontal scrollable filter chips
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(listOf("All", "Today", "This Week", "This Month", "Custom Date")) { filter ->
                            FilterChip(
                                selected = filterOption == filter,
                                onClick = {
                                    filterOption = filter
                                    if (filter == "Custom Date") {
                                        showDatePicker = true
                                    }
                                },
                                label = { Text(filter) }
                            )
                        }
                    }

                    // Show selected custom date if applicable
                    if (filterOption == "Custom Date" && selectedDate != null) {
                        Text(
                            text = "Selected: ${SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(selectedDate!!)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Category Filter
                    Text(
                        text = "Category Filter",
                        style = MaterialTheme.typography.labelLarge
                    )

                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(listOf("All", "Food", "Travel", "Staff", "Utility")) { category ->
                            FilterChip(
                                selected = selectedCategory == category,
                                onClick = { selectedCategory = category },
                                label = { Text(category) }
                            )
                        }
                    }
                }
            }
            // Show empty state if no expenses match filters
            if (filteredExpenses.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Receipt,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "No expenses found",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Try adjusting your filters",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                val totalAmount = filteredExpenses.sumOf { it.amount }

                // Summary Card with Animation
                AnimatedVisibility(
                    visible = filteredExpenses.isNotEmpty(),
                    enter = slideInVertically() + fadeIn(),
                    exit = slideOutVertically() + fadeOut()
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "Total Expenses",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Text(
                                    text = "${filteredExpenses.size}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = "Total Amount",
                                    style = MaterialTheme.typography.labelMedium
                                )
                                Text(
                                    text = "₹${"%.2f".format(totalAmount)}",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
                // List of filtered expenses with animations
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = filteredExpenses,
                        key = { it.id }
                    ) { expense ->
                        // Animate item deletion
                        AnimatedVisibility(
                            visible = deletingExpenseId != expense.id,
                            exit = slideOutHorizontally(
                                targetOffsetX = { -it },
                                animationSpec = tween(300)
                            ) + fadeOut(animationSpec = tween(300))
                        ) {
                            ExpenseItem(
                                expense = expense,
                                onDelete = {
                                    viewModel.deleteExpense(expense)
                                    Toast.makeText(context, "Expense deleted", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.animateItemPlacement()
                            )
                        }
                    }
                }
            }
        }

        // Date Picker Dialog
        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                selectedDate = Date(millis)
                            }
                            showDatePicker = false
                        }
                    ) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text("Cancel")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }
}