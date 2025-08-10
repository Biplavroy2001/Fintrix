package com.roy.fintrix.presentation.screens.expenseentry

/**
 * created by ROY on 09/08/25
 */
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.with
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.roy.fintrix.domain.model.Expense
import com.roy.fintrix.presentation.components.CategoryDropdown
import com.roy.fintrix.presentation.viewmodel.ExpenseViewModel
import androidx.compose.material.icons.filled.List
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import java.io.File
import com.google.accompanist.permissions.rememberPermissionState
import com.google.accompanist.permissions.PermissionStatus
import com.google.accompanist.permissions.isGranted
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
/**
 * Composable screen for adding new expenses.
 *
 * @param viewModel ViewModel that handles expense data and business logic
 * @param onNavigateToList Callback to navigate to the expense list screen
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class,
    ExperimentalPermissionsApi::class
)
@Composable
fun ExpenseEntryScreen(
    viewModel: ExpenseViewModel,
    onNavigateToList: () -> Unit
) {
    // Get current context for system services
    val context = LocalContext.current
    // Form state variables
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Food") }
    var notes by remember { mutableStateOf("") }
    var receiptImageUri by remember { mutableStateOf<Uri?>(null) }

    // Collect ViewModel state
    val totalSpentToday by viewModel.totalSpentToday.collectAsState()
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
    val isAddingExpense by viewModel.isAddingExpense.collectAsState()
    val cameraPermissionState = rememberPermissionState(android.Manifest.permission.CAMERA)

    // Success animation states
    var showSuccessAnimation by remember { mutableStateOf(false) }
    val successScale = remember { Animatable(0f) }
    val successAlpha = remember { Animatable(0f) }
    val checkmarkScale = remember { Animatable(0f) }
    val rippleScale = remember { Animatable(0f) }

    // Image picker launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        receiptImageUri = uri
    }

    // Camera launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (!success) {
            receiptImageUri = null
        }
    }

    // Create a temporary file for camera capture
    val tempImageUri = remember {
        val file = File(context.cacheDir, "temp_receipt_${System.currentTimeMillis()}.jpg")
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    var showImageOptions by remember { mutableStateOf(false) }

    // Animation for adding expense
    val addButtonScale by animateFloatAsState(
        targetValue = if (isAddingExpense) 0.9f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        )
    )

    // Success animation function using LaunchedEffect
    fun triggerSuccessAnimation() {
        showSuccessAnimation = true
    }

    // Handle success animation with LaunchedEffect
    LaunchedEffect(showSuccessAnimation) {
        if (showSuccessAnimation) {
            // Start all animations concurrently using async
            val scaleJob = launch {
                successScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
            }

            val alphaJob = launch {
                successAlpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(300)
                )
            }

            val checkmarkJob = launch {
                delay(200) // Slight delay for checkmark
                checkmarkScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessHigh
                    )
                )
            }

            val rippleJob = launch {
                rippleScale.animateTo(
                    targetValue = 2f,
                    animationSpec = tween(600)
                )
            }

            // Wait for all animations to start
            delay(100)

            // Hold the animation for a moment
            delay(1500)

            // Fade out
            successAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(300)
            )

            delay(300)
            showSuccessAnimation = false

            // Reset animation values
            successScale.snapTo(0f)
            checkmarkScale.snapTo(0f)
            rippleScale.snapTo(0f)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Add New Expense") },
                    actions = {
                        // Theme toggle button
                        IconButton(
                            onClick = {
                                viewModel.toggleTheme()
                            }
                        ) {
                            AnimatedContent(
                                targetState = isDarkTheme,
                                transitionSpec = {
                                    slideInVertically { -it } with slideOutVertically { it }
                                }
                            ) { darkTheme ->
                                Icon(
                                    imageVector = if (darkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = if (darkTheme) "Switch to Light Mode" else "Switch to Dark Mode"
                                )
                            }
                        }
                        IconButton(onClick = onNavigateToList) {
                            Icon(Icons.Default.List, contentDescription = "View List")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Animated total spent card
                AnimatedVisibility(
                    visible = true,
                    enter = slideInVertically() + fadeIn(),
                    exit = slideOutVertically() + fadeOut()
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = "Total Spent Today",
                                style = MaterialTheme.typography.titleSmall
                            )
                            AnimatedContent(
                                targetState = totalSpentToday,
                                transitionSpec = {
                                    slideInVertically { it } with slideOutVertically { -it }
                                }
                            ) { total ->
                                Text(
                                    text = "₹${"%.2f".format(total)}",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    isError = title.isBlank(),
                    supportingText = if (title.isBlank()) {
                        { Text("Title is required", color = MaterialTheme.colorScheme.error) }
                    } else null
                )

                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount (₹)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    isError = amount.isBlank() || amount.toDoubleOrNull()?.let { it <= 0 } ?: false,
                    supportingText = if (amount.isBlank() || amount.toDoubleOrNull()?.let { it <= 0 } ?: false) {
                        { Text("Enter valid amount", color = MaterialTheme.colorScheme.error) }
                    } else null
                )

                CategoryDropdown(
                    selectedCategory = category,
                    onCategorySelected = { category = it }
                )

                OutlinedTextField(
                    value = notes,
                    onValueChange = { if (it.length <= 100) notes = it },
                    label = { Text("Notes (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                    supportingText = { Text("${notes.length}/100") }
                )

                // Receipt image section
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Receipt Image (Optional)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            TextButton(
                                onClick = { showImageOptions = true }
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Add Image")
                            }
                        }

                        receiptImageUri?.let { uri ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AsyncImage(
                                    model = uri,
                                    contentDescription = "Receipt Image",
                                    modifier = Modifier
                                        .size(60.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "Receipt attached",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = "Image selected",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { receiptImageUri = null }
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove image")
                                }
                            }
                        }
                    }
                }

                // Add expense button with animation
                Button(
                    onClick = {
                        if (title.isBlank()) {
                            Toast.makeText(context, "Title is required", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        val amountValue = amount.toDoubleOrNull()
                        if (amountValue == null || amountValue <= 0) {
                            Toast.makeText(context, "Please enter a valid amount", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        viewModel.addExpense(
                            Expense(
                                title = title,
                                amount = amountValue,
                                category = category,
                                notes = notes.takeIf { it.isNotBlank() },
                                receiptPath = receiptImageUri?.toString()
                            )
                        )

                        // Trigger success animation
                        triggerSuccessAnimation()

                        // Clear form
                        title = ""
                        amount = ""
                        notes = ""
                        receiptImageUri = null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(addButtonScale),
                    enabled = !isAddingExpense
                ) {
                    if (isAddingExpense) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Adding...")
                    } else {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Add Expense")
                    }
                }
            }

            // Image selection dialog
            if (showImageOptions) {
                AlertDialog(
                    onDismissRequest = { showImageOptions = false },
                    title = { Text("Add Receipt Image") },
                    text = { Text("Choose how you want to add the receipt image") },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showImageOptions = false
                                imagePickerLauncher.launch("image/*")
                            }
                        ) {
                            Text("Gallery")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = {
                                showImageOptions = false
                                if (cameraPermissionState.status.isGranted) {
                                    receiptImageUri = tempImageUri
                                    cameraLauncher.launch(tempImageUri)
                                } else {
                                    cameraPermissionState.launchPermissionRequest()
                                }
                            }
                        ) {
                            Text("Camera")
                        }

                        LaunchedEffect(cameraPermissionState.status) {
                            if (cameraPermissionState.status is PermissionStatus.Denied &&
                                !(cameraPermissionState.status as PermissionStatus.Denied).shouldShowRationale) {
                                // Permission permanently denied - show explanation
                                Toast.makeText(
                                    context,
                                    "Camera permission is required to capture receipts. Please enable it in app settings.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                )
            }
        }

        // Success Animation Overlay
        AnimatedVisibility(
            visible = showSuccessAnimation,
            enter = fadeIn(animationSpec = tween(300)) + scaleIn(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            ),
            exit = fadeOut(animationSpec = tween(300)) + scaleOut(animationSpec = tween(300)),
            modifier = Modifier
                .fillMaxSize()
                .zIndex(1000f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                // Ripple effect
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .scale(rippleScale.value)
                        .alpha(0.3f * (1f - rippleScale.value / 2f))
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                            CircleShape
                        )
                )

                // Success card
                Card(
                    modifier = Modifier
                        .scale(successScale.value)
                        .alpha(successAlpha.value),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Animated checkmark icon
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .scale(checkmarkScale.value)
                                .background(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Success",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(40.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Expense Added!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = "Successfully saved to your records",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}