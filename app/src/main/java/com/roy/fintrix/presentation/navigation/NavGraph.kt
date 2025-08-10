package com.roy.fintrix.presentation.navigation

/**
 * created by ROY on 09/08/25
 */
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.roy.fintrix.presentation.screens.expenseentry.ExpenseEntryScreen
import com.roy.fintrix.presentation.screens.expenselist.ExpenseListScreen
import com.roy.fintrix.presentation.screens.expensereport.ExpenseReportScreen
import com.roy.fintrix.presentation.viewmodel.ExpenseViewModel
/**
 * Main navigation graph for the expense tracking app.
 * Handles screen transitions between expense entry, list, and report screens.
 */
@Composable
fun NavGraph(expenseViewModel: ExpenseViewModel) {
    // Controller for managing app navigation
    val navController = rememberNavController()

    // Define all possible screens and their transitions
    NavHost(
        navController = navController,
        startDestination = "expense_entry"         // Screen for adding new expenses
    ) {
        composable("expense_entry") {
            ExpenseEntryScreen(
                viewModel = expenseViewModel,
                onNavigateToList = { navController.navigate("expense_list") }
            )
        }
        composable("expense_list") {   // Screen showing all saved expenses
            ExpenseListScreen(
                viewModel = expenseViewModel,
                onNavigateToReport = { navController.navigate("expense_report") },
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable("expense_report") {         // Screen displaying expense analytics and reports
            ExpenseReportScreen(
                viewModel = expenseViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}