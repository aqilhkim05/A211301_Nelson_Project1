package com.example.a211301_nelson_project1.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a211301_nelson_project1.WorkoutViewModel
import com.example.a211301_nelson_project1.ui.theme.A211301_Nelson_Project1Theme

// Custom Premium Color Palette
private val CalorieGreen = Color(0xFF2ED573)
private val ProteinPurple = Color(0xFF747D8C) // Cool Gray-Blue for Protein
private val CarbsBlue = Color(0xFF1E90FF)
private val FatOrange = Color(0xFFFFA502)
private val AccentGradient = Brush.verticalGradient(
    colors = listOf(Color(0xFF2ED573), Color(0xFF7BED9F))
)

@Composable
fun NutritionScreen(viewModel: WorkoutViewModel) {
    var isScanning by remember { mutableStateOf(false) }
    var showCalorieGoalDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(50.dp))

        // 1. DASHBOARD HEADER
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "NUTRITION DASHBOARD",
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )
            IconButton(onClick = { showCalorieGoalDialog = true }) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = "Edit Calorie Goal",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        // 2. CIRCULAR GAUGE
        NutritionDashboard(viewModel)

        Spacer(modifier = Modifier.height(32.dp))

        // 3. SCANNER SECTION
        Text(
            "SMART LOGGING",
            modifier = Modifier.padding(horizontal = 24.dp),
            fontSize = 16.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 2.sp
        )
        
        Spacer(modifier = Modifier.height(16.dp))

        Box(modifier = Modifier.padding(horizontal = 20.dp)) {
            if (isScanning) {
                ScannerViewport(
                    onFoodDetected = { name ->
                        viewModel.addScannedFood(name)
                        isScanning = false
                    },
                    onCancel = { isScanning = false }
                )
            } else {
                ScannerActionCard(onStartScan = { isScanning = true })
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // 4. LOG HISTORY
        RecentLogsSection(viewModel)
        
        Spacer(modifier = Modifier.height(100.dp))

        if (showCalorieGoalDialog) {
            CalorieGoalDialog(
                viewModel = viewModel,
                onDismiss = { showCalorieGoalDialog = false }
            )
        }
    }
}

@Composable
fun CalorieGoalDialog(viewModel: WorkoutViewModel, onDismiss: () -> Unit) {
    var calorieGoal by remember { mutableStateOf(viewModel.calorieGoal.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Calorie Goal") },
        text = {
            Column {
                OutlinedTextField(
                    value = calorieGoal,
                    onValueChange = { calorieGoal = it },
                    label = { Text("Daily Calorie Goal (kcal)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                calorieGoal.toIntOrNull()?.let { viewModel.updateCalorieGoal(it) }
                onDismiss()
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun NutritionDashboard(viewModel: WorkoutViewModel) {
    val progress = (viewModel.totalCalories.toFloat() / viewModel.calorieGoal.toFloat()).coerceIn(0f, 1f)
    val remaining = (viewModel.calorieGoal - viewModel.totalCalories).coerceAtLeast(0)
    val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(240.dp)) {
            // Background Circle
            Canvas(modifier = Modifier.size(200.dp)) {
                drawCircle(
                    color = trackColor,
                    style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            // Progress Arc
            Canvas(modifier = Modifier.size(200.dp)) {
                drawArc(
                    brush = AccentGradient,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$remaining",
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "KCAL REMAINING",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Detailed Macro Stats
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MacroDashboardItem("PROTEIN", "${viewModel.totalProtein}g", ProteinPurple)
            MacroDashboardItem("CARBS", "${viewModel.totalCarbs}g", CarbsBlue)
            MacroDashboardItem("FAT", "${viewModel.totalFat}g", FatOrange)
        }
    }
}

@Composable
fun MacroDashboardItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 21.sp, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.onBackground)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(6.dp).background(color, CircleShape))
            Spacer(modifier = Modifier.width(4.dp))
            Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun ScannerActionCard(onStartScan: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp)
            .clickable { onStartScan() }
            .shadow(20.dp, RoundedCornerShape(28.dp), spotColor = CalorieGreen),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Scanner visual elements
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .background(AccentGradient, RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            modifier = Modifier.size(36.dp),
                            tint = Color.White
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(20.dp))
                    
                    Column {
                        Text(
                            "Visual Scanner",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Scan your meal to log macros",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
            
            // Decorative Corner
            Icon(
                Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .size(24.dp),
                tint = CalorieGreen
            )
        }
    }
}

@Composable
fun ScannerViewport(onFoodDetected: (String) -> Unit, onCancel: () -> Unit) {
    val mockOptions = listOf("Apple", "Chicken Breast", "Rice", "Banana", "Salad")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Black)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val infiniteTransition = rememberInfiniteTransition(label = "scan")
            val scanOffset by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(2500, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ), label = "line"
            )

            // Scanning Line
            Canvas(modifier = Modifier.fillMaxSize().padding(32.dp)) {
                val y = size.height * scanOffset
                drawLine(
                    brush = AccentGradient,
                    start = androidx.compose.ui.geometry.Offset(0f, y),
                    end = androidx.compose.ui.geometry.Offset(size.width, y),
                    strokeWidth = 4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "AI IDENTIFYING CONTENT...",
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(20.dp))
                
                Row(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                    mockOptions.forEach { food ->
                        Surface(
                            onClick = { onFoodDetected(food) },
                            modifier = Modifier.padding(horizontal = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.15f)
                        ) {
                            Text(
                                food,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = onCancel) {
                    Text("CANCEL", color = Color.White.copy(alpha = 0.4f), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun RecentLogsSection(viewModel: WorkoutViewModel) {
    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "MEAL HISTORY",
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )
            if (viewModel.scannedFoods.isNotEmpty()) {
                IconButton(onClick = { viewModel.clearNutrition() }) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (viewModel.scannedFoods.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.2f))
            ) {
                Box(modifier = Modifier.padding(32.dp), contentAlignment = Alignment.Center) {
                    Text("No meals logged today", color = Color.Gray, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
            }
        } else {
            viewModel.scannedFoods.forEach { food ->
                LogItem(
                    food = food,
                    onDelete = { viewModel.removeFoodItem(food) }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun LogItem(food: WorkoutViewModel.FoodItem, onDelete: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(AccentGradient, RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Restaurant, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
            }

            Column(modifier = Modifier.padding(start = 16.dp).weight(1f)) {
                Text(food.name, fontWeight = FontWeight.Black, fontSize = 17.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    "${food.calories} kcal • P:${food.protein}g C:${food.carbs}g F:${food.fat}g",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete Item",
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.6f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun NutritionScreenPreview() {
    val viewModel = WorkoutViewModel()
    A211301_Nelson_Project1Theme(darkTheme = false, dynamicColor = false) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            NutritionScreen(viewModel = viewModel)
        }
    }
}
