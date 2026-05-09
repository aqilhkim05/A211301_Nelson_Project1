package com.example.a211301_nelson_project1.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a211301_nelson_project1.WorkoutViewModel
import com.example.a211301_nelson_project1.ui.theme.A211301_Nelson_Project1Theme
import java.util.Locale

@Composable
fun DailyScreen(viewModel: WorkoutViewModel) {
    var showGoalDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "DAILY TRACKER",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            IconButton(onClick = { showGoalDialog = true }) {
                Icon(Icons.Default.Settings, contentDescription = "Edit Goals", tint = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Water Card
        StatTrackerCard(
            title = "Water Intake",
            value = "${viewModel.waterGlasses}",
            unit = "Glasses",
            goal = "${viewModel.waterGoal}",
            icon = Icons.Default.LocalDrink,
            iconColor = Color(0xFF2196F3),
            onIncrement = { viewModel.updateWater(1) },
            onDecrement = { viewModel.updateWater(-1) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Sleep Card
        StatTrackerCard(
            title = "Sleep",
            value = String.format(Locale.getDefault(), "%.1f", viewModel.sleepHours),
            unit = "Hours",
            goal = String.format(Locale.getDefault(), "%.1f", viewModel.sleepGoal),
            icon = Icons.Default.Bedtime,
            iconColor = Color(0xFF9C27B0),
            onIncrement = { viewModel.updateSleep(viewModel.sleepHours + 0.5f) },
            onDecrement = { viewModel.updateSleep(viewModel.sleepHours - 0.5f) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Steps Card
        StatTrackerCard(
            title = "Steps",
            value = "${viewModel.steps}",
            unit = "Steps",
            goal = "${viewModel.stepsGoal}",
            icon = Icons.AutoMirrored.Filled.DirectionsWalk,
            iconColor = Color(0xFF4CAF50),
            onIncrement = { viewModel.updateSteps(viewModel.steps + 500) },
            onDecrement = { viewModel.updateSteps(viewModel.steps - 500) }
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { viewModel.resetDailyStats() },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.error
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("RESET DAILY PROGRESS", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(40.dp))

        if (showGoalDialog) {
            GoalSettingsDialog(
                viewModel = viewModel,
                onDismiss = { showGoalDialog = false }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DailyScreenPreview() {
    val viewModel = WorkoutViewModel()
    A211301_Nelson_Project1Theme(darkTheme = false, dynamicColor = false) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            DailyScreen(viewModel = viewModel)
        }
    }
}

@Composable
fun StatTrackerCard(
    title: String,
    value: String,
    unit: String,
    goal: String,
    icon: ImageVector,
    iconColor: Color,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "$value / $goal",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(unit, fontSize = 14.sp, color = Color.Gray)
                }

                Row {
                    FilledIconButton(
                        onClick = onDecrement,
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Decrease")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    FilledIconButton(
                        onClick = onIncrement,
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Increase")
                    }
                }
            }
        }
    }
}

@Composable
fun GoalSettingsDialog(viewModel: WorkoutViewModel, onDismiss: () -> Unit) {
    var waterGoal by remember { mutableStateOf(viewModel.waterGoal.toString()) }
    var sleepGoal by remember { mutableStateOf(viewModel.sleepGoal.toString()) }
    var stepsGoal by remember { mutableStateOf(viewModel.stepsGoal.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Daily Goals") },
        text = {
            Column {
                OutlinedTextField(
                    value = waterGoal,
                    onValueChange = { waterGoal = it },
                    label = { Text("Water Goal (Glasses)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = sleepGoal,
                    onValueChange = { sleepGoal = it },
                    label = { Text("Sleep Goal (Hours)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = stepsGoal,
                    onValueChange = { stepsGoal = it },
                    label = { Text("Steps Goal") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                waterGoal.toIntOrNull()?.let { viewModel.updateWaterGoal(it) }
                sleepGoal.toFloatOrNull()?.let { viewModel.updateSleepGoal(it) }
                stepsGoal.toIntOrNull()?.let { viewModel.updateStepsGoal(it) }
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
