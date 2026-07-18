package com.example.mathduel.logic

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mathduel.audio.SoundEffectsPlayer
import com.example.mathduel.data.MathDuelDatabase
import com.example.mathduel.data.MatchRecord
import com.example.mathduel.data.SettingsManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.max

class MathDuelViewModel(application: Application) : AndroidViewModel(application) {

    private val db = MathDuelDatabase.getDatabase(application)
    private val matchDao = db.matchDao()
    val settings = SettingsManager(application)

    // Match history flow
    val matchHistory: StateFlow<List<MatchRecord>> = matchDao.getAllMatches()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Game states
    private val _player1Name = MutableStateFlow("اللاعب 1")
    val player1Name = _player1Name.asStateFlow()

    private val _player2Name = MutableStateFlow("اللاعب 2")
    val player2Name = _player2Name.asStateFlow()

    private val _difficulty = MutableStateFlow(Difficulty.EASY)
    val difficulty = _difficulty.asStateFlow()

    private val _operationType = MutableStateFlow(OperationType.ADD)
    val operationType = _operationType.asStateFlow()

    private val _totalRounds = MutableStateFlow(5)
    val totalRounds = _totalRounds.asStateFlow()

    private val _roundTimeSeconds = MutableStateFlow(10) // 0 = no timer
    val roundTimeSeconds = _roundTimeSeconds.asStateFlow()

    private val _soundEnabled = MutableStateFlow(true)
    val soundEnabled = _soundEnabled.asStateFlow()

    private val _penaltyEnabled = MutableStateFlow(false)
    val penaltyEnabled = _penaltyEnabled.asStateFlow()

    private val _speedBonusEnabled = MutableStateFlow(true)
    val speedBonusEnabled = _speedBonusEnabled.asStateFlow()

    // Active Match State
    private val _isMatchActive = MutableStateFlow(false)
    val isMatchActive = _isMatchActive.asStateFlow()

    private val _currentRound = MutableStateFlow(1)
    val currentRound = _currentRound.asStateFlow()

    private val _currentQuestion = MutableStateFlow<Question?>(null)
    val currentQuestion = _currentQuestion.asStateFlow()

    // Scoring & Stats
    private val _player1Score = MutableStateFlow(0)
    val player1Score = _player1Score.asStateFlow()

    private val _player2Score = MutableStateFlow(0)
    val player2Score = _player2Score.asStateFlow()

    private val _player1CorrectCount = MutableStateFlow(0)
    val player1CorrectCount = _player1CorrectCount.asStateFlow()

    private val _player2CorrectCount = MutableStateFlow(0)
    val player2CorrectCount = _player2CorrectCount.asStateFlow()

    private val _player1WrongCount = MutableStateFlow(0)
    val player1WrongCount = _player1WrongCount.asStateFlow()

    private val _player2WrongCount = MutableStateFlow(0)
    val player2WrongCount = _player2WrongCount.asStateFlow()

    private val player1ResponseTimes = mutableListOf<Long>()
    private val player2ResponseTimes = mutableListOf<Long>()

    // Current Round Interaction States
    private val _player1Answered = MutableStateFlow(false)
    val player1Answered = _player1Answered.asStateFlow()

    private val _player2Answered = MutableStateFlow(false)
    val player2Answered = _player2Answered.asStateFlow()

    private val _player1Choice = MutableStateFlow<String?>(null)
    val player1Choice = _player1Choice.asStateFlow()

    private val _player2Choice = MutableStateFlow<String?>(null)
    val player2Choice = _player2Choice.asStateFlow()

    private val _player1ChoiceIsCorrect = MutableStateFlow<String?>(null) // "CORRECT", "WRONG", null
    val player1ChoiceIsCorrect = _player1ChoiceIsCorrect.asStateFlow()

    private val _player2ChoiceIsCorrect = MutableStateFlow<String?>(null) // "CORRECT", "WRONG", null
    val player2ChoiceIsCorrect = _player2ChoiceIsCorrect.asStateFlow()

    private val _timeLeftMillis = MutableStateFlow(10000L)
    val timeLeftMillis = _timeLeftMillis.asStateFlow()

    private val _isRoundOver = MutableStateFlow(false)
    val isRoundOver = _isRoundOver.asStateFlow()

    private val _isGameOver = MutableStateFlow(false)
    val isGameOver = _isGameOver.asStateFlow()

    private val _winnerName = MutableStateFlow<String?>(null)
    val winnerName = _winnerName.asStateFlow()

    private val _isTieBreaker = MutableStateFlow(false)
    val isTieBreaker = _isTieBreaker.asStateFlow()

    // Navigation UI control state
    enum class AppScreen {
        SPLASH,
        SETTINGS,
        HISTORY,
        SETUP_PLAYERS,
        SETUP_DIFFICULTY,
        SETUP_OPERATIONS,
        SETUP_ROUNDS,
        PLAY,
        RESULTS
    }

    private val _currentScreen = MutableStateFlow(AppScreen.SPLASH)
    val currentScreen = _currentScreen.asStateFlow()

    private var timerJob: Job? = null
    private var isSavingMatch = false

    // Auto Difficulty context
    private var autoDifficultyCurrent = Difficulty.MEDIUM
    private var successiveBothCorrect = 0
    private var successiveBothFailed = 0

    init {
        // Load settings from persistent storage
        _player1Name.value = settings.player1DefaultName.ifEmpty { "اللاعب 1" }
        _player2Name.value = settings.player2DefaultName.ifEmpty { "اللاعب 2" }
        _soundEnabled.value = settings.soundEnabled
        _penaltyEnabled.value = settings.penaltyEnabled
        _speedBonusEnabled.value = settings.speedBonusEnabled
        _totalRounds.value = settings.lastRounds
        _roundTimeSeconds.value = settings.lastTimeSeconds
        _difficulty.value = try { Difficulty.valueOf(settings.lastDifficulty) } catch (e: Exception) { Difficulty.EASY }
        _operationType.value = try { OperationType.valueOf(settings.lastOperations) } catch (e: Exception) { OperationType.ADD }

        SoundEffectsPlayer.enabled = _soundEnabled.value
    }

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    // Setters that persist
    fun updatePlayerNames(p1: String, p2: String) {
        val finalP1 = p1.trim().ifEmpty { "اللاعب 1" }
        val finalP2 = p2.trim().ifEmpty { "اللاعب 2" }
        _player1Name.value = finalP1
        _player2Name.value = finalP2
        settings.player1DefaultName = finalP1
        settings.player2DefaultName = finalP2
    }

    fun updateDifficulty(diff: Difficulty) {
        _difficulty.value = diff
        settings.lastDifficulty = diff.name
    }

    fun updateOperationType(op: OperationType) {
        _operationType.value = op
        settings.lastOperations = op.name
    }

    fun updateRoundsAndTime(rounds: Int, seconds: Int) {
        _totalRounds.value = rounds
        _roundTimeSeconds.value = seconds
        settings.lastRounds = rounds
        settings.lastTimeSeconds = seconds
    }

    fun toggleSound(enabled: Boolean) {
        _soundEnabled.value = enabled
        settings.soundEnabled = enabled
        SoundEffectsPlayer.enabled = enabled
    }

    fun togglePenalty(enabled: Boolean) {
        _penaltyEnabled.value = enabled
        settings.penaltyEnabled = enabled
    }

    fun toggleSpeedBonus(enabled: Boolean) {
        _speedBonusEnabled.value = enabled
        settings.speedBonusEnabled = enabled
    }

    fun clearHistory() {
        viewModelScope.launch {
            matchDao.clearHistory()
        }
    }

    // Match Orchestrator
    fun startNewMatch() {
        _isMatchActive.value = true
        _isGameOver.value = false
        _isTieBreaker.value = false
        _currentRound.value = 1
        _player1Score.value = 0
        _player2Score.value = 0
        _player1CorrectCount.value = 0
        _player2CorrectCount.value = 0
        _player1WrongCount.value = 0
        _player2WrongCount.value = 0
        player1ResponseTimes.clear()
        player2ResponseTimes.clear()
        isSavingMatch = false

        autoDifficultyCurrent = if (_difficulty.value == Difficulty.AUTO) Difficulty.MEDIUM else _difficulty.value
        successiveBothCorrect = 0
        successiveBothFailed = 0

        loadNextRoundQuestion()
        navigateTo(AppScreen.PLAY)
    }

    private fun loadNextRoundQuestion() {
        _player1Answered.value = false
        _player2Answered.value = false
        _player1Choice.value = null
        _player2Choice.value = null
        _player1ChoiceIsCorrect.value = null
        _player2ChoiceIsCorrect.value = null
        _isRoundOver.value = false

        // Determine difficulty to generate
        val diffToUse = if (_difficulty.value == Difficulty.AUTO) autoDifficultyCurrent else _difficulty.value
        val question = QuestionGenerator.generateQuestion(
            id = _currentRound.value,
            difficulty = diffToUse,
            type = _operationType.value
        )
        _currentQuestion.value = question

        // Start timer
        startRoundTimer()
    }

    private fun startRoundTimer() {
        timerJob?.cancel()
        if (_roundTimeSeconds.value > 0) {
            val totalTimeMs = _roundTimeSeconds.value * 1000L
            _timeLeftMillis.value = totalTimeMs

            timerJob = viewModelScope.launch {
                var elapsed = 0L
                val tickInterval = 50L // Fast and fluid
                var lastSecTonePlayed = -1

                while (elapsed < totalTimeMs) {
                    delay(tickInterval)
                    elapsed += tickInterval
                    _timeLeftMillis.value = max(0L, totalTimeMs - elapsed)

                    // Tick sounds on last 3 seconds
                    val remainingSeconds = (_timeLeftMillis.value / 1000L).toInt()
                    if (remainingSeconds in 1..3 && remainingSeconds != lastSecTonePlayed && _timeLeftMillis.value % 1000L < 100L) {
                        SoundEffectsPlayer.playTick()
                        lastSecTonePlayed = remainingSeconds
                    }
                }
                // Time's up!
                onRoundTimeout()
            }
        } else {
            // No limit
            _timeLeftMillis.value = 999999L // Placeholder
        }
    }

    // Submit player answers
    fun submitAnswer(playerNumber: Int, choice: String) {
        if (_isRoundOver.value) return
        val question = _currentQuestion.value ?: return

        val isCorrect = choice == question.correctAnswer
        val nowMs = System.currentTimeMillis()
        val totalTimeMs = _roundTimeSeconds.value * 1000L
        val responseTimeMs = if (_roundTimeSeconds.value > 0) {
            max(100L, totalTimeMs - _timeLeftMillis.value)
        } else {
            500L // Arbitrary small number for infinite timer
        }

        if (playerNumber == 1) {
            if (_player1Answered.value) return // Block double taps
            _player1Answered.value = true
            _player1Choice.value = choice
            player1ResponseTimes.add(responseTimeMs)

            if (isCorrect) {
                _player1ChoiceIsCorrect.value = "CORRECT"
                _player1CorrectCount.value++
                var pointsGained = 1
                // Speed bonus check (under 2 seconds gets extra point)
                if (_speedBonusEnabled.value && responseTimeMs < 2000L && _roundTimeSeconds.value > 0) {
                    pointsGained++
                }
                _player1Score.value += pointsGained
                SoundEffectsPlayer.playCorrect()
                // Round ends immediately since P1 got correct answer first!
                endCurrentRound(winnerNum = 1)
            } else {
                _player1ChoiceIsCorrect.value = "WRONG"
                _player1WrongCount.value++
                if (_penaltyEnabled.value) {
                    _player1Score.value = max(0, _player1Score.value - 1)
                }
                SoundEffectsPlayer.playWrong()

                // If P2 has also already answered or P2 is dead, round ends
                if (_player2Answered.value) {
                    endCurrentRound(winnerNum = 0) // Draw
                }
            }
        } else {
            if (_player2Answered.value) return // Block double taps
            _player2Answered.value = true
            _player2Choice.value = choice
            player2ResponseTimes.add(responseTimeMs)

            if (isCorrect) {
                _player2ChoiceIsCorrect.value = "CORRECT"
                _player2CorrectCount.value++
                var pointsGained = 1
                if (_speedBonusEnabled.value && responseTimeMs < 2000L && _roundTimeSeconds.value > 0) {
                    pointsGained++
                }
                _player2Score.value += pointsGained
                SoundEffectsPlayer.playCorrect()
                // Round ends immediately since P2 got correct answer first!
                endCurrentRound(winnerNum = 2)
            } else {
                _player2ChoiceIsCorrect.value = "WRONG"
                _player2WrongCount.value++
                if (_penaltyEnabled.value) {
                    _player2Score.value = max(0, _player2Score.value - 1)
                }
                SoundEffectsPlayer.playWrong()

                // If P1 has also already answered or P1 is dead, round ends
                if (_player1Answered.value) {
                    endCurrentRound(winnerNum = 0) // Draw
                }
            }
        }
    }

    private fun onRoundTimeout() {
        // Record default long times for anyone who didn't answer
        val totalTimeMs = _roundTimeSeconds.value * 1000L
        if (!_player1Answered.value) {
            player1ResponseTimes.add(totalTimeMs)
            _player1Answered.value = true
            _player1ChoiceIsCorrect.value = "WRONG"
        }
        if (!_player2Answered.value) {
            player2ResponseTimes.add(totalTimeMs)
            _player2Answered.value = true
            _player2ChoiceIsCorrect.value = "WRONG"
        }
        SoundEffectsPlayer.playWrong()
        endCurrentRound(winnerNum = 0) // Draw
    }

    private fun endCurrentRound(winnerNum: Int) {
        timerJob?.cancel()
        _isRoundOver.value = true

        // Adjust Dynamic Difficulty (Auto Mode)
        if (_difficulty.value == Difficulty.AUTO) {
            val p1Correct = _player1ChoiceIsCorrect.value == "CORRECT"
            val p2Correct = _player2ChoiceIsCorrect.value == "CORRECT"
            if (p1Correct && p2Correct) {
                successiveBothCorrect++
                successiveBothFailed = 0
                if (successiveBothCorrect >= 2) {
                    increaseAutoDifficulty()
                    successiveBothCorrect = 0
                }
            } else if (!p1Correct && !p2Correct) {
                successiveBothFailed++
                successiveBothCorrect = 0
                if (successiveBothFailed >= 1) {
                    decreaseAutoDifficulty()
                    successiveBothFailed = 0
                }
            }
        }

        viewModelScope.launch {
            delay(2200) // Visual feedback timeout
            proceedAfterRoundFeedback()
        }
    }

    private fun increaseAutoDifficulty() {
        autoDifficultyCurrent = when (autoDifficultyCurrent) {
            Difficulty.EASY -> Difficulty.MEDIUM
            Difficulty.MEDIUM -> Difficulty.HARD
            Difficulty.HARD -> Difficulty.HARD
            else -> Difficulty.MEDIUM
        }
    }

    private fun decreaseAutoDifficulty() {
        autoDifficultyCurrent = when (autoDifficultyCurrent) {
            Difficulty.HARD -> Difficulty.MEDIUM
            Difficulty.MEDIUM -> Difficulty.EASY
            Difficulty.EASY -> Difficulty.EASY
            else -> Difficulty.MEDIUM
        }
    }

    private fun proceedAfterRoundFeedback() {
        if (_isTieBreaker.value) {
            // We were in a tie breaker. Check if tie is broken
            if (_player1Score.value != _player2Score.value) {
                concludeMatch()
            } else {
                // Still tied! Generate another question
                _currentRound.value++
                loadNextRoundQuestion()
            }
            return
        }

        if (_currentRound.value < _totalRounds.value) {
            _currentRound.value++
            loadNextRoundQuestion()
        } else {
            // Reached total rounds. Check if tied
            if (_player1Score.value == _player2Score.value) {
                // Enter Tiebreaker
                _isTieBreaker.value = true
                _currentRound.value++
                loadNextRoundQuestion()
            } else {
                concludeMatch()
            }
        }
    }

    private fun concludeMatch() {
        _isMatchActive.value = false
        _isGameOver.value = true

        val s1 = _player1Score.value
        val s2 = _player2Score.value
        val winName = when {
            s1 > s2 -> _player1Name.value
            s1 < s2 -> _player2Name.value
            else -> "draw"
        }
        _winnerName.value = winName

        SoundEffectsPlayer.playWin()
        saveMatchToDatabase()
        navigateTo(AppScreen.RESULTS)
    }

    // Tie breaker trigger explicitly from user when they want it, or automatic
    fun triggerManualTieBreaker() {
        _isTieBreaker.value = true
        _isGameOver.value = false
        _player1Answered.value = false
        _player2Answered.value = false
        _player1Choice.value = null
        _player2Choice.value = null
        _player1ChoiceIsCorrect.value = null
        _player2ChoiceIsCorrect.value = null
        _isRoundOver.value = false
        _currentRound.value++

        loadNextRoundQuestion()
        navigateTo(AppScreen.PLAY)
    }

    private fun saveMatchToDatabase() {
        if (isSavingMatch) return
        isSavingMatch = true

        val p1AvgSpeed = if (player1ResponseTimes.isNotEmpty()) {
            player1ResponseTimes.average() / 1000.0
        } else {
            0.0
        }

        val p2AvgSpeed = if (player2ResponseTimes.isNotEmpty()) {
            player2ResponseTimes.average() / 1000.0
        } else {
            0.0
        }

        val record = MatchRecord(
            player1Name = _player1Name.value,
            player2Name = _player2Name.value,
            player1Score = _player1Score.value,
            player2Score = _player2Score.value,
            player1CorrectCount = _player1CorrectCount.value,
            player2CorrectCount = _player2CorrectCount.value,
            player1WrongCount = _player1WrongCount.value,
            player2WrongCount = _player2WrongCount.value,
            player1AvgSpeedSec = p1AvgSpeed,
            player2AvgSpeedSec = p2AvgSpeed,
            winnerName = _winnerName.value ?: "draw"
        )

        viewModelScope.launch {
            try {
                matchDao.insertMatch(record)
            } catch (e: Exception) {
                // Database fallback safe
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        SoundEffectsPlayer.release()
    }
}
