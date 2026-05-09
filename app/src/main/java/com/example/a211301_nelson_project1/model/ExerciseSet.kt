package com.example.a211301_nelson_project1.model

data class ExerciseSet(
    val setNumber: Int,
    val previous: String = "-",
    val weight: String = "0",
    val reps: String = "0",
    val completed: Boolean = false
)
