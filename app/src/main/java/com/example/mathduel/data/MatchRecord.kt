package com.example.mathduel.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "match_records")
data class MatchRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val player1Name: String,
    val player2Name: String,
    val player1Score: Int,
    val player2Score: Int,
    val player1CorrectCount: Int,
    val player2CorrectCount: Int,
    val player1WrongCount: Int,
    val player2WrongCount: Int,
    val player1AvgSpeedSec: Double,
    val player2AvgSpeedSec: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val winnerName: String // Draw if "draw", or the name of the winning player
)
