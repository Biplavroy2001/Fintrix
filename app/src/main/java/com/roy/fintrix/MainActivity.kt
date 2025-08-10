package com.roy.fintrix

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.roy.fintrix.data.repository.ExpenseRepositoryImpl
import com.roy.fintrix.presentation.navigation.NavGraph
import com.roy.fintrix.presentation.viewmodel.ExpenseViewModel
import com.roy.fintrix.ui.theme.FintrixTheme
import androidx.core.view.WindowCompat
import com.roy.fintrix.data.local.ExpenseDatabase

/**
 * Main entry point of the application.
 * Handles initial setup and acts as the root container for all UI components.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Allow drawing behind system windows (for edge-to-edge display)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        // Initialize database and business logic components
        val database = ExpenseDatabase.getDatabase(this)
        val repository = ExpenseRepositoryImpl(database.expenseDao())
        val viewModel = ExpenseViewModel(repository)

        // Set up the Compose UI hierarchy
        setContent {
            val isDarkTheme by viewModel.isDarkTheme.collectAsState()

            FintrixTheme(darkTheme = isDarkTheme) {
                NavGraph(expenseViewModel = viewModel)
            }
        }
    }
}

