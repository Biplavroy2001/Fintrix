package com.roy.fintrix.presentation.components
/**
 * created by ROY on 10/08/25
 */

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
/**
 * Composable function that displays a bar chart for expense data.
 * @param data List of category-value pairs to display in the chart
 * @param label Title text to show above the chart
 * @param modifier Modifier for custom styling and layout
 */
@Composable
fun ExpenseChart(
    data: List<Pair<String, Double>>,
    label: String,
    modifier: Modifier = Modifier
) {
    if (data.isEmpty()) return      // Skip rendering if no data provided
    // Predefined color palette for chart bars
    val colors = listOf(
        Color(0xFF4CAF50),
        Color(0xFF2196F3),
        Color(0xFFF44336),
        Color(0xFFFFC107),
        Color(0xFF9C27B0),
        Color(0xFF607D8B)
    ).map { it.toArgb() }

    // Container card for the chart
    Card(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Bar chart implementation using AndroidView
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                factory = { context ->
                    BarChart(context).apply {
                        // Basic chart configuration
                        setDrawBarShadow(false)
                        setDrawValueAboveBar(true)
                        description.isEnabled = false
                        setMaxVisibleValueCount(60)
                        setPinchZoom(false)
                        setDrawGridBackground(false)

                        xAxis.apply {
                            position = XAxis.XAxisPosition.BOTTOM
                            setDrawGridLines(false)
                            granularity = 1f
                            valueFormatter = IndexAxisValueFormatter(data.map { it.first })
                        }

                        axisLeft.apply {
                            setDrawGridLines(true)
                            axisMinimum = 0f
                        }
                        axisRight.isEnabled = false
                        legend.isEnabled = false
                    }
                },

                update = { barChart ->
                    // Convert data to chart entries
                    val entries = data.mapIndexed { index, pair ->
                        BarEntry(index.toFloat(), pair.second.toFloat())
                    }

                    val dataSet = BarDataSet(entries, "Expenses").apply {
                        setColors(*colors.toIntArray())
                        valueTextSize = 10f
                    }
                    // Final chart data configuration
                    val barData = BarData(dataSet).apply {
                        barWidth = 0.4f
                    }

                    barChart.data = barData
                    barChart.invalidate()
                }
            )
        }
    }
}