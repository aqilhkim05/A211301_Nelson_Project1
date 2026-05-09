package com.example.a211301_nelson_project1.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a211301_nelson_project1.model.ExerciseSet
import com.example.a211301_nelson_project1.model.WorkoutData
import com.example.a211301_nelson_project1.ui.theme.A211301_Nelson_Project1Theme
import com.example.a211301_nelson_project1.R
import java.util.Locale

@Composable
fun WorkoutDetailScreen(
    workout: WorkoutData,
    previousSets: List<ExerciseSet>?,
    onBack: () -> Unit,
    onDone: (List<ExerciseSet>) -> Unit
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var sets by remember {
        mutableStateOf(
            previousSets ?: List(3) { index ->
                ExerciseSet(setNumber = index + 1)
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
        ) {

            // Image Section
            Box(modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = workout.image),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentScale = ContentScale.Crop
                )

                // Back Button
                Box(
                    modifier = Modifier
                        .padding(start = 16.dp, top = 40.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0x55000000))
                        .clickable { onBack() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(
                    horizontal = 20.dp,
                    vertical = 16.dp
                )
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            workout.title.uppercase(Locale.getDefault()),
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "${sets.size} games | 3 sets",
                            color = MaterialTheme.colorScheme.onBackground,
                            fontSize = 16.sp
                        )
                        Text(
                            "Rest time: 90 seconds",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.FitnessCenter,
                            null,
                            tint = Color.Gray,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Table Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "No.",
                        modifier = Modifier.width(40.dp),
                        color = Color.Gray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "Games",
                        modifier = Modifier.weight(1f),
                        color = Color.Gray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "KG",
                        modifier = Modifier.weight(1f),
                        color = Color.Gray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        "REPS",
                        modifier = Modifier.weight(1f),
                        color = Color.Gray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                    Box(modifier = Modifier.width(40.dp))
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Set Rows
                sets.forEachIndexed { index, set ->
                    SetRow(
                        set = set,
                        onPreviousChange = { newPrevious ->
                            val newSets = sets.toMutableList()
                            newSets[index] = set.copy(previous = newPrevious)
                            sets = newSets
                        },
                        onWeightChange = { newWeight ->
                            val newSets = sets.toMutableList()
                            newSets[index] = set.copy(weight = newWeight)
                            sets = newSets
                        },
                        onRepsChange = { newReps ->
                            val newSets = sets.toMutableList()
                            newSets[index] = set.copy(reps = newReps)
                            sets = newSets
                        },
                        onCompletedChange = { completed ->
                            val newSets = sets.toMutableList()
                            newSets[index] = set.copy(completed = completed)
                            sets = newSets
                        }
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        thickness = 1.dp
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Add Set Button
                Button(
                    onClick = {
                        sets = sets + ExerciseSet(setNumber = sets.size + 1)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        "+ Add Games",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Delete Last Set Button
                Button(
                    onClick = {
                        if (sets.size > 1) {
                            sets = sets.dropLast(1)
                            Toast.makeText(
                                context,
                                "Last set deleted",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            Toast.makeText(
                                context,
                                "Cannot delete the last set!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4A1A1A)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        null,
                        tint = Color(0xFFFF6B6B),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Delete Last Games",
                        color = Color(0xFFFF6B6B),
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(30.dp))
            }
        }

        // FINISH WORKOUT BUTTON
        Button(
            onClick = {
                val completedSets = sets.filter { it.completed }
                if (completedSets.isEmpty()) {
                    Toast.makeText(
                        context,
                        "Please complete at least one set!",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    onDone(sets)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 8.dp)
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(
                Icons.Default.Check,
                null,
                tint = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "FINISH WORKOUT",
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }
    }
}

@Composable
fun SetRow(
    set: ExerciseSet,
    onPreviousChange: (String) -> Unit,
    onWeightChange: (String) -> Unit,
    onRepsChange: (String) -> Unit,
    onCompletedChange: (Boolean) -> Unit
) {
    val backgroundColor =
        if (set.completed) Color(0xFF1A3326) else Color.Transparent

    val previousOptions = listOf(
        "Overhead Press", "Lateral Raises", "Rope Crunches",
        "Leg Raises", "Chest Press", "Cable Flyses", "Pull Down",
        "Cable Row", "Spider Curl", "Hammer Curl", "Leg Press",
        "Leg Curl", "Push Down", "Weighted Dips"
    )

    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            "${set.setNumber}",
            modifier = Modifier.width(40.dp),
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        // PREVIOUS - Dropdown
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .clickable { expanded = true }
                .padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = set.previous,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                previousOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onPreviousChange(option)
                            expanded = false
                        }
                    )
                }
            }
        }

        // Weight
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            EditableValue(
                value = set.weight,
                onValueChange = onWeightChange
            )
        }

        // Reps
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            EditableValue(
                value = set.reps,
                onValueChange = onRepsChange
            )
        }

        // Completed
        IconButton(
            onClick = { onCompletedChange(!set.completed) },
            modifier = Modifier
                .width(40.dp)
                .size(28.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(
                    if (set.completed) Color(0xFF00E676)
                    else MaterialTheme.colorScheme.surfaceContainer
                )
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = if (set.completed) Color.Black else Color.Gray,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun EditableValue(value: String, onValueChange: (String) -> Unit) {
    BasicTextField(
        value = value,
        onValueChange = {
            if (it.all { char -> char.isDigit() } && it.length <= 3) {
                onValueChange(it)
            }
        },
        textStyle = androidx.compose.ui.text.TextStyle(
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 16.sp,
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Medium
        ),
        modifier = Modifier
            .width(50.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(vertical = 4.dp),
        singleLine = true
    )
}

@Preview(showBackground = true)
@Composable
fun WorkoutDetailScreenPreview() {
    val sampleWorkout = WorkoutData("Chest Day", R.drawable.bigmuscle, "Description")
    A211301_Nelson_Project1Theme(darkTheme = false, dynamicColor = false) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            WorkoutDetailScreen(
                workout = sampleWorkout,
                previousSets = null,
                onBack = {},
                onDone = {}
            )
        }
    }
}
