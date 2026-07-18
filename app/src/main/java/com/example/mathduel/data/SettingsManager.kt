package com.example.mathduel.data

import android.content.Context

class SettingsManager(context: Context) {
    private val prefs = context.getSharedPreferences("math_duel_prefs", Context.MODE_PRIVATE)

    var player1DefaultName: String
        get() = prefs.getString("player1_name", "") ?: ""
        set(value) = prefs.edit().putString("player1_name", value).apply()

    var player2DefaultName: String
        get() = prefs.getString("player2_name", "") ?: ""
        set(value) = prefs.edit().putString("player2_name", value).apply()

    var soundEnabled: Boolean
        get() = prefs.getBoolean("sound_enabled", true)
        set(value) = prefs.edit().putBoolean("sound_enabled", value).apply()

    var speedBonusEnabled: Boolean
        get() = prefs.getBoolean("speed_bonus_enabled", true)
        set(value) = prefs.edit().putBoolean("speed_bonus_enabled", value).apply()

    var penaltyEnabled: Boolean
        get() = prefs.getBoolean("penalty_enabled", false)
        set(value) = prefs.edit().putBoolean("penalty_enabled", value).apply()

    var lastRounds: Int
        get() = prefs.getInt("last_rounds", 5)
        set(value) = prefs.edit().putInt("last_rounds", value).apply()

    var lastTimeSeconds: Int
        get() = prefs.getInt("last_time_seconds", 10)
        set(value) = prefs.edit().putInt("last_time_seconds", value).apply()

    var lastDifficulty: String
        get() = prefs.getString("last_difficulty", "EASY") ?: "EASY"
        set(value) = prefs.edit().putString("last_difficulty", value).apply()

    var lastOperations: String
        get() = prefs.getString("last_operations", "ADD") ?: "ADD"
        set(value) = prefs.edit().putString("last_operations", value).apply()
}
