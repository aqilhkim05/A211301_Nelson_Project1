package com.example.a211301_nelson_project1

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.a211301_nelson_project1.model.ExerciseSet
import com.example.a211301_nelson_project1.model.WorkoutData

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
        //getSetsForWorkout//saveWorkout
        private set

    // Track last finished workout for Summary screen
    var lastFinishedIndex by mutableIntStateOf(-1)//saveWorkout
        private set

    var lastFinishedSets by mutableStateOf<List<ExerciseSet>>(emptyList())//saveWorkout
        private set

    fun saveWorkout(index: Int, sets: List<ExerciseSet>) {//main screen
        savedWorkoutData = savedWorkoutData + (index to sets)
        lastFinishedIndex = index
        lastFinishedSets = sets
    }

    fun getSetsForWorkout(index: Int): List<ExerciseSet>? {
        return savedWorkoutData[index]
    }

    // Daily Screen
    var waterGlasses by mutableIntStateOf(0)//StatTrackerCard
    var waterGoal by mutableIntStateOf(8)

    var sleepHours by mutableStateOf(0f)
    var sleepGoal by mutableStateOf(8f)

    var steps by mutableIntStateOf(0)
    var stepsGoal by mutableIntStateOf(10000)

    fun updateWater(delta: Int) {
        waterGlasses = (waterGlasses + delta).coerceAtLeast(0)
    }

    fun updateSleep(hours: Float) {
        sleepHours = hours.coerceAtLeast(0f)
    }

    fun updateSteps(count: Int) {
        steps = count.coerceAtLeast(0)
    }

    fun updateWaterGoal(goal: Int) {
        waterGoal = goal.coerceAtLeast(1)
    }

    fun updateSleepGoal(goal: Float) {
        sleepGoal = goal.coerceAtLeast(1f)
    }

    fun updateStepsGoal(goal: Int) {
        stepsGoal = goal.coerceAtLeast(1)
    }

    fun resetDailyStats() {
        waterGlasses = 0
        sleepHours = 0f
        steps = 0
    }

    // Theme state
    var isDarkMode by mutableStateOf(false)//Profile Screen ThemeSettingsRow

    fun toggleTheme() {
        isDarkMode = !isDarkMode
    }

    // Profile Screen
    var userName by mutableStateOf("Guest")
    var userBio by mutableStateOf("Personal Fitness Profile")
    var profileIconIndex by mutableIntStateOf(0)

    fun updateProfile(name: String, bio: String) {
        userName = name
        userBio = bio
    }

    fun updateProfileIcon(index: Int) {
        profileIconIndex = index
    }

    // Progress Stats
    val totalWorkoutsCompleted get() = savedWorkoutData.size
    val totalRepsDone get() = savedWorkoutData.values.flatten().filter { it.completed }.sumOf { it.reps.toIntOrNull() ?: 0 }

    // Nutrition Screen
    data class FoodItem(
        val id: Long = System.nanoTime(),
        val name: String,
        val calories: Int,
        val protein: Int,
        val carbs: Int,
        val fat: Int
    )

    var scannedFoods by mutableStateOf<List<FoodItem>>(emptyList())
        private set

    var calorieGoal by mutableIntStateOf(2500)
    
    val totalCalories get() = scannedFoods.sumOf { it.calories }
    val totalProtein get() = scannedFoods.sumOf { it.protein }
    val totalCarbs get() = scannedFoods.sumOf { it.carbs }
    val totalFat get() = scannedFoods.sumOf { it.fat }

    fun addScannedFood(name: String) {
        // Mocking a scan result based on name
        val mockFoods = mapOf(
            "Apple" to (0 to listOf(95, 1, 25, 0)),
            "Chicken Breast" to (0 to listOf(165, 31, 0, 4)),
            "Rice" to (0 to listOf(130, 3, 28, 0)),
            "Banana" to (0 to listOf(105, 1, 27, 0)),
            "Salad" to (0 to listOf(50, 2, 10, 1))
        )
        
        val stats = mockFoods[name]?.second ?: listOf(100, 5, 15, 2)
        val food = FoodItem(
            name = name,
            calories = stats[0],
            protein = stats[1],
            carbs = stats[2],
            fat = stats[3]
        )
        scannedFoods = listOf(food) + scannedFoods
    }

    fun updateCalorieGoal(goal: Int) {
        calorieGoal = goal.coerceAtLeast(100)
    }

    fun removeFoodItem(food: FoodItem) {
        scannedFoods = scannedFoods.filter { it.id != food.id }
    }

    fun clearNutrition() {
        scannedFoods = emptyList()
    }
}
