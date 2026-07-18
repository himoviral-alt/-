package com.example.mathduel.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MatchDao {
    @Query("SELECT * FROM match_records ORDER BY timestamp DESC")
    fun getAllMatches(): Flow<List<MatchRecord>>

    @Insert
    suspend fun insertMatch(match: MatchRecord)

    @Query("DELETE FROM match_records")
    suspend fun clearHistory()
}
