package com.example.a211301_nelson_lab4

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

//////////////////////////////////////////////////////////////
// DATA CLASSES
//////////////////////////////////////////////////////////////

data class WorkoutData(
    val title: String,
    val image: Int,
    val description: String
)

data class ExerciseSet(
    val setNumber: Int,
    val previous: String = "-",
    val weight: String = "0",
    val reps: String = "0",
    val completed: Boolean = false
)

//////////////////////////////////////////////////////////////
// VIEWMODEL
//////////////////////////////////////////////////////////////

class WorkoutViewModel : ViewModel() {

    val workouts = listOf(
        WorkoutData("Strength Test", R.drawable.strength, "Full body strength training."),
        WorkoutData("Big Muscle Target", R.drawable.bigmuscle, "Focus on chest & back."),
        WorkoutData("Arm Day", R.drawable.arm, "Biceps and triceps workout."),
        WorkoutData("Leg Day", R.drawable.leg, "Lower body power training."),
        WorkoutData("Core Blast", R.drawable.bigmuscle, "Hypertrophy session.")
    )

    // Saved workout data - persists across screens and rotation
    var savedWorkoutData by mutableStateOf<Map<Int, List<ExerciseSet>>>(emptyMap())
        private set

    // Track last finished workout for Summary screen
    var lastFinishedIndex by mutableIntStateOf(-1)
        private set

    var lastFinishedSets by mutableStateOf<List<ExerciseSet>>(emptyList())
        private set

    fun saveWorkout(index: Int, sets: List<ExerciseSet>) {
        savedWorkoutData = savedWorkoutData + (index to sets)
        lastFinishedIndex = index
        lastFinishedSets = sets
    }

    fun getSetsForWorkout(index: Int): List<ExerciseSet>? {
        return savedWorkoutData[index]
    }
}
