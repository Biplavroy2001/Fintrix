package com.roy.fintrix.utils

/**
 * created by ROY on 10/08/25
 */

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.os.Environment
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*

object PdfUtils {

    private const val PAGE_WIDTH = 595 // A4 width in points
    private const val PAGE_HEIGHT = 842 // A4 height in points
    private const val MARGIN = 50
    private const val CONTENT_WIDTH = PAGE_WIDTH - (2 * MARGIN)

    fun generateExpensePdf(
        context: Context,
        dailyTotals: List<Pair<String, Double>>,
        categoryTotals: List<Pair<String, Double>>,
        fileName: String
    ): File? {
        return try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            // Set up paints
            val titlePaint = Paint().apply {
                textSize = 24f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                color = Color.parseColor("#1976D2") // Primary blue color
                textAlign = Paint.Align.CENTER
            }

            val headerPaint = Paint().apply {
                textSize = 18f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                color = Color.parseColor("#424242")
            }

            val bodyPaint = Paint().apply {
                textSize = 12f
                color = Color.parseColor("#616161")
            }

            val boldBodyPaint = Paint().apply {
                textSize = 12f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                color = Color.parseColor("#424242")
            }

            val accentPaint = Paint().apply {
                textSize = 14f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                color = Color.parseColor("#FF5722") // Accent color
            }

            val linePaint = Paint().apply {
                color = Color.parseColor("#E0E0E0")
                strokeWidth = 2f
            }

            var yPosition = MARGIN + 30f

            // Header Section
            canvas.drawText(
                "FINTRIX - A SMART EXPENSE TRACKER",
                PAGE_WIDTH / 2f,
                yPosition,
                titlePaint
            )
            yPosition += 40f

            canvas.drawText(
                "Expense Report - ${SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date())}",
                PAGE_WIDTH / 2f,
                yPosition,
                Paint().apply {
                    textSize = 16f
                    color = Color.parseColor("#757575")
                    textAlign = Paint.Align.CENTER
                }
            )
            yPosition += 50f

            // Summary Card
            val cardTop = yPosition
            val cardBottom = yPosition + 120f
            val cardPaint = Paint().apply {
                color = Color.parseColor("#F5F5F5")
            }
            val cardRect = RectF(MARGIN.toFloat(), cardTop, (PAGE_WIDTH - MARGIN).toFloat(), cardBottom)
            canvas.drawRoundRect(cardRect, 10f, 10f, cardPaint)

            // Card border
            val borderPaint = Paint().apply {
                color = Color.parseColor("#1976D2")
                strokeWidth = 3f
                style = Paint.Style.STROKE
            }
            canvas.drawRoundRect(cardRect, 10f, 10f, borderPaint)

            yPosition += 30f
            canvas.drawText("SUMMARY", MARGIN + 20f, yPosition, headerPaint)
            yPosition += 30f

            val totalAmount = categoryTotals.sumOf { it.second }
            val activeCategories = categoryTotals.count { it.second > 0 }

            canvas.drawText("Total Expenses (7 Days):", MARGIN + 30f, yPosition, boldBodyPaint)
            canvas.drawText("₹${"%.2f".format(totalAmount)}", MARGIN + 250f, yPosition, accentPaint)
            yPosition += 25f

            canvas.drawText("Active Categories:", MARGIN + 30f, yPosition, boldBodyPaint)
            canvas.drawText("$activeCategories", MARGIN + 250f, yPosition, boldBodyPaint)
            yPosition += 28f

            canvas.drawText("Report Generated:", MARGIN + 30f, yPosition, boldBodyPaint)
            canvas.drawText(
                SimpleDateFormat("dd MMM yyyy 'at' HH:mm", Locale.getDefault()).format(Date()),
                MARGIN + 250f,
                yPosition,
                bodyPaint
            )
            yPosition += 50f
            // Daily Breakdown Section
            canvas.drawText("DAILY BREAKDOWN", MARGIN.toFloat(), yPosition, headerPaint)
            yPosition += 10f
            canvas.drawLine(MARGIN.toFloat(), yPosition, (PAGE_WIDTH - MARGIN).toFloat(), yPosition, linePaint)
            yPosition += 30f

            // Table headers
            canvas.drawText("Date", MARGIN + 20f, yPosition, boldBodyPaint)
            canvas.drawText("Amount", MARGIN + 200f, yPosition, boldBodyPaint)
            canvas.drawText("Percentage", MARGIN + 350f, yPosition, boldBodyPaint)
            yPosition += 20f

            // Draw separator line
            canvas.drawLine(MARGIN.toFloat(), yPosition, (PAGE_WIDTH - MARGIN).toFloat(), yPosition, linePaint)
            yPosition += 15f

            // Daily data
            dailyTotals.forEach { (date, amount) ->
                val percentage = if (totalAmount > 0) (amount / totalAmount * 100) else 0.0

                canvas.drawText(date, MARGIN + 20f, yPosition, bodyPaint)
                canvas.drawText("₹${"%.2f".format(amount)}", MARGIN + 200f, yPosition,
                    if (amount > 0) boldBodyPaint else bodyPaint)
                canvas.drawText("${"%.1f".format(percentage)}%", MARGIN + 350f, yPosition, bodyPaint)

                yPosition += 20f
            }

            yPosition += 30f

            // Category Breakdown Section
            canvas.drawText("CATEGORY BREAKDOWN", MARGIN.toFloat(), yPosition, headerPaint)
            yPosition += 10f
            canvas.drawLine(MARGIN.toFloat(), yPosition, (PAGE_WIDTH - MARGIN).toFloat(), yPosition, linePaint)
            yPosition += 30f

            // Category table headers
            canvas.drawText("Category", MARGIN + 20f, yPosition, boldBodyPaint)
            canvas.drawText("Amount", MARGIN + 200f, yPosition, boldBodyPaint)
            canvas.drawText("Percentage", MARGIN + 350f, yPosition, boldBodyPaint)
            yPosition += 20f

            // Draw separator line
            canvas.drawLine(MARGIN.toFloat(), yPosition, (PAGE_WIDTH - MARGIN).toFloat(), yPosition, linePaint)
            yPosition += 15f

            // Category data with colors
            val categoryColors = mapOf(
                "Food" to Color.parseColor("#FF9800"),
                "Travel" to Color.parseColor("#2196F3"),
                "Staff" to Color.parseColor("#4CAF50"),
                "Utility" to Color.parseColor("#9C27B0")
            )

            categoryTotals.forEach { (category, amount) ->
                if (amount > 0) {
                    val percentage = if (totalAmount > 0) (amount / totalAmount * 100) else 0.0

                    // Draw category color indicator
                    val colorPaint = Paint().apply {
                        color = categoryColors[category] ?: Color.GRAY
                    }
                    canvas.drawCircle(MARGIN + 10f, yPosition - 5f, 6f, colorPaint)

                    canvas.drawText(category, MARGIN + 25f, yPosition, boldBodyPaint)
                    canvas.drawText("₹${"%.2f".format(amount)}", MARGIN + 200f, yPosition, accentPaint)
                    canvas.drawText("${"%.1f".format(percentage)}%", MARGIN + 350f, yPosition, bodyPaint)

                    yPosition += 25f
                }
            }

            yPosition += 10f

            // Insights Section
            canvas.drawText("INSIGHTS", MARGIN.toFloat(), yPosition, headerPaint)
            yPosition += 10f
            yPosition += 10f

            val topCategory = categoryTotals.filter { it.second > 0 }.maxByOrNull { it.second }
            if (topCategory != null) {
                canvas.drawText("• Highest spending category: ${topCategory.first}", MARGIN + 20f, yPosition, bodyPaint)
                yPosition += 20f

                val avgDaily = totalAmount / 7
                canvas.drawText("• Average daily spending: ₹${"%.2f".format(avgDaily)}", MARGIN + 20f, yPosition, bodyPaint)
                yPosition += 20f

                if (avgDaily > 0) {
                    val projectedMonthly = avgDaily * 30
                    canvas.drawText("• Projected monthly spending: ₹${"%.2f".format(projectedMonthly)}", MARGIN + 20f, yPosition, bodyPaint)
                    yPosition += 20f
                }
            }

            // Footer
            yPosition = PAGE_HEIGHT - 80f
            yPosition += 73f

            canvas.drawText(
                "Generated by Fintrix - A Smart Expense Tracker",
                PAGE_WIDTH / 2f,
                yPosition,
                Paint().apply {
                    textSize = 9f
                    color = Color.parseColor("#9E9E9E")
                    textAlign = Paint.Align.CENTER
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                }
            )

            pdfDocument.finishPage(page)

            // Save the PDF
            val downloadsDir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "ExpenseReports")
            if (!downloadsDir.exists()) {
                downloadsDir.mkdirs()
            }

            val file = File(downloadsDir, fileName)
            val outputStream = FileOutputStream(file)
            pdfDocument.writeTo(outputStream)

            outputStream.close()
            pdfDocument.close()

            file
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }
}