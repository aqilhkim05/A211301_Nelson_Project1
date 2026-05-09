package com.example.a211301_nelson_project1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a211301_nelson_project1.model.ExerciseSet
import com.example.a211301_nelson_project1.model.WorkoutData
import com.example.a211301_nelson_project1.ui.MainScreen
import com.example.a211301_nelson_project1.ui.screens.*
import com.example.a211301_nelson_project1.ui.theme.A211301_Nelson_Project1Theme
import com.example.a211301_nelson_project1.R

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val viewModel: WorkoutViewModel = viewModel()
            A211301_Nelson_Project1Theme(darkTheme = viewModel.isDarkMode, dynamicColor = false) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    MainScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Main App Flow")
@Composable
fun MainAppPreview() {
    A211301_Nelson_Project1Theme(darkTheme = false, dynamicColor = false) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            MainScreen()
        }
    }
}

@Preview(showBackground = true, name = "Workout Detail Screen")
@Composable
fun WorkoutDetailPreview() {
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

@Preview(showBackground = true, name = "Daily Tracker Screen")
@Composable
fun DailyTrackerPreview() {
    A211301_Nelson_Project1Theme(darkTheme = false, dynamicColor = false) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            DailyScreen(viewModel = viewModel())
        }
    }
}

@Preview(showBackground = true, name = "Nutrition Screen")
@Composable
fun NutritionPreview() {
    A211301_Nelson_Project1Theme(darkTheme = false, dynamicColor = false) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            NutritionScreen(viewModel = viewModel())
        }
    }
}

@Preview(showBackground = true, name = "Summary Screen")
@Composable
fun SummaryPreview() {
    val sampleSets = listOf(
        ExerciseSet(1, "Chest Press", "50", "10", true),
        ExerciseSet(2, "Cable Row", "40", "12", true)
    )
    A211301_Nelson_Project1Theme(darkTheme = false, dynamicColor = false) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            SummaryScreen(
                workoutTitle = "Strength Test",
                sets = sampleSets,
                onBackHome = {}
            )
        }
    }
}

@Preview(showBackground = true, name = "Profile Screen")
@Composable
fun ProfilePreview() {
    A211301_Nelson_Project1Theme(darkTheme = false, dynamicColor = false) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            ProfileScreen(viewModel = viewModel())
        }
    }
}

@Preview(showBackground = true, name = "Home Screen")
@Composable
fun HomePreview() {
    A211301_Nelson_Project1Theme(darkTheme = false, dynamicColor = false) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            HomeScreen(viewModel = viewModel())
        }
    }
}
