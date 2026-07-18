package com.example.mathduel.logic

data class Question(
    val id: Int,
    val questionText: String,
    val options: List<String>,
    val correctAnswer: String,
    val operationType: String,
    val difficultyUsed: String
)
