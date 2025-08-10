package com.roy.fintrix.presentation.components

/**
 * created by ROY on 09/08/25
 */
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
/**
 * A dropdown menu for selecting expense categories.
 *
 * @param selectedCategory Currently selected category to display
 * @param onCategorySelected Callback when user selects a new category
 * @param modifier Optional Modifier for styling/layout
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDropdown(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = listOf("Food", "Travel", "Staff", "Utility")     // Supported expense categories

    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(     // Container for dropdown menu and text field
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(           // Text field that shows selected category and triggers menu
            value = selectedCategory,
            onValueChange = {},
            readOnly = true,
            label = { Text("Category") },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor()
        )

        // Actual dropdown menu with category options
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            categories.forEach { category ->
                DropdownMenuItem(
                    text = { Text(category) },
                    onClick = {
                        onCategorySelected(category)
                        expanded = false // Close menu after selection
                    }
                )
            }
        }
    }
}