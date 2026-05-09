package com.example.a211301_nelson_project1.navigation

sealed class Screen(val route: String) {
    object WorkoutList : Screen("workout_list")
    object WorkoutDetail : Screen("workout_detail/{workoutIndex}") {
        fun createRoute(index: Int) = "workout_detail/$index"
    }
    object Summary : Screen("summary")
}
