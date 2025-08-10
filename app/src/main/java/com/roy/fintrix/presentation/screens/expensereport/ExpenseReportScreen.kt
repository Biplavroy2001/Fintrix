package com.roy.fintrix.presentation.screens.expensereport
/**
 * created by ROY on 10/08/25
 */

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.roy.fintrix.presentation.components.ExpenseChart
import com.roy.fintrix.presentation.viewmodel.ExpenseViewModel
import com.roy.fintrix.utils.PdfUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*
/**
 * Composable function that displays an expense report screen with:
 * - 7-day spending summary
 * - Daily expense chart
 * - Category-wise breakdown
 * - Options to export/share or download as PDF
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseReportScreen(
    viewModel: ExpenseViewModel,
    onNavigateBack: () -> Unit
) {
    // Get current context for showing toasts and sharing intents
    val context = LocalContext.current

    // Fetch expense data from ViewModel
    val dailyTotals = viewModel.getDailyTotalsForLast7Days()
    val categoryTotals = viewModel.getCategoryTotals()

    // Prepare category data for display, defaulting to 0 if no data exists
    val categoryTotalsList = listOf("Food", "Travel", "Staff", "Utility").map { category ->
        category to (categoryTotals[category] ?: 0.0)
    }

    // Track PDF generation state to show loading indicator
    var isGeneratingPdf by remember { mutableStateOf(false) }

    // Check if there's any expense data
    val hasExpenseData = dailyTotals.any { it.second > 0 } || categoryTotalsList.any { it.second > 0 }

    // Screen layout with top app bar
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Expense Report") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        // Main content column with scrollable content
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Summary card showing total expenses and active categories
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Summary",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.Default.Assessment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    // Summary metrics row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            // Total expenses for last 7 days
                            Text(
                                text = "Total (Last 7 Days)",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "₹${"%.2f".format(dailyTotals.sumOf { it.second })}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.End
                        ) {
                            // Active categories count
                            Text(
                                text = "Active Categories",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "${categoryTotalsList.count { it.second > 0 }}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
            // Daily spending section
            Text(
                text = "Last 7 Days Spending",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            if (dailyTotals.any { it.second > 0 }) {
                ExpenseChart(
                    data = dailyTotals,
                    label = "Daily Expenses"
                )
            } else {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.TrendingDown,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No expense data for the last 7 days",         // Show placeholder if no data available
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Category-wise spending section
            Text(
                text = "Category-wise Spending",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            if (categoryTotalsList.any { it.second > 0 }) {
                // Show chart if we have category data
                ExpenseChart(
                    data = categoryTotalsList,
                    label = "Category Expenses"
                )
            } else {
                // Show placeholder if no category data
                Card(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Category,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No category-wise expense data",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Export Report Button - disabled when no expense data
                Button(
                    onClick = {
                        val reportText = buildString {
                            appendLine("📊Fintrix - EXPENSE REPORT")
                            appendLine("=".repeat(30))
                            appendLine()
                            appendLine("📅 Last 7 Days Breakdown:")
                            appendLine("-".repeat(25))
                            dailyTotals.forEach { (date, amount) ->
                                appendLine("${date}: ₹${"%.2f".format(amount)}")
                            }
                            appendLine()
                            appendLine("🏷️ Category Totals:")
                            appendLine("-".repeat(18))
                            categoryTotalsList.forEach { (category, amount) ->
                                if (amount > 0) {
                                    appendLine("${category}: ₹${"%.2f".format(amount)}")
                                }
                            }
                            appendLine()
                            appendLine("💰 Grand Total: ₹${"%.2f".format(categoryTotalsList.sumOf { it.second })}")
                            appendLine("Generated on: ${SimpleDateFormat("dd MMM yyyy 'at' hh:mm a", Locale.getDefault()).format(Date())}")
                        }

                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, reportText)
                            putExtra(Intent.EXTRA_SUBJECT, "Fintrix - Smart Expense Tracker - Report")
                        }

                        try {
                            context.startActivity(Intent.createChooser(shareIntent, "Share Report"))
                        } catch (e: Exception) {
                            Toast.makeText(context, "Error sharing report", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = hasExpenseData,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (hasExpenseData) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                        contentColor = if (hasExpenseData) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                    )
                ) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Export Report")
                }

                // Download PDF Button - using proper PDF generation
                Button(
                    onClick = {
                        isGeneratingPdf = true

                        CoroutineScope(Dispatchers.IO).launch {
                            try {
                                // Generate unique filename with timestamp
                                val fileName = "expense_report_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.pdf"

                                // Use the PdfUtils to generate actual PDF
                                val pdfFile = PdfUtils.generateExpensePdf(
                                    context = context,
                                    dailyTotals = dailyTotals,
                                    categoryTotals = categoryTotalsList,
                                    fileName = fileName
                                )

                                withContext(Dispatchers.Main) {
                                    if (pdfFile != null && pdfFile.exists()) {
                                        // Get URI using FileProvider for the Downloads folder
                                        val uri = FileProvider.getUriForFile(
                                            context,
                                            "${context.packageName}.fileprovider",
                                            pdfFile
                                        )

                                        // Create intent to open PDF
                                        val pdfViewIntent = Intent(Intent.ACTION_VIEW).apply {
                                            setDataAndType(uri, "application/pdf")
                                            flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
                                        }

                                        try {
                                            // Try to open with PDF viewer first
                                            context.startActivity(pdfViewIntent)
                                            Toast.makeText(
                                                context,
                                                "PDF saved to Downloads/ExpenseReports",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        } catch (e: Exception) {
                                            // If no PDF viewer found, try with chooser for any app that can handle it
                                            try {
                                                val chooserIntent = Intent.createChooser(pdfViewIntent, "Open PDF Report")
                                                chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                context.startActivity(chooserIntent)
                                                Toast.makeText(
                                                    context,
                                                    "PDF saved to Downloads/ExpenseReports! Choose an app to open it.",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            } catch (e2: Exception) {
                                                // Last resort - show share dialog
                                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                    type = "application/pdf"
                                                    putExtra(Intent.EXTRA_STREAM, uri)
                                                    putExtra(Intent.EXTRA_SUBJECT, "Expense Report - $fileName")
                                                    flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
                                                }
                                                try {
                                                    context.startActivity(Intent.createChooser(shareIntent, "Share or Open PDF Report"))
                                                    Toast.makeText(
                                                        context,
                                                        "PDF generated successfully! File saved to Downloads/ExpenseReports/",
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                } catch (e3: Exception) {
                                                    Toast.makeText(
                                                        context,
                                                        "PDF generated and saved to Downloads/ExpenseReports",
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                }
                                            }
                                        }
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "Failed to generate PDF. Please check storage permissions.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }

                            } catch (e: Exception) {
                                withContext(Dispatchers.Main) {
                                    Toast.makeText(
                                        context,
                                        "Error generating PDF: ${e.localizedMessage}",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                                e.printStackTrace()
                            } finally {
                                withContext(Dispatchers.Main) {
                                    isGeneratingPdf = false
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isGeneratingPdf && hasExpenseData,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (hasExpenseData && !isGeneratingPdf) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                        contentColor = if (hasExpenseData && !isGeneratingPdf) MaterialTheme.colorScheme.onSecondary
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                    )
                ) {
                    if (isGeneratingPdf) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onSecondary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generating PDF...")
                    } else {
                        Icon(Icons.Default.FileDownload, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Download PDF")
                    }
                }
            }
        }
    }
}