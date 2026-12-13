package com.massfrancais.app.game

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.massfrancais.app.data.ContentRepository
import com.massfrancais.app.data.Exercise
import com.massfrancais.app.data.LevelContent
import com.massfrancais.app.data.ProgressStore
import com.massfrancais.app.ui.SoundPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

sealed interface Screen {
    data object Levels : Screen
    data class Steps(val levelIndex: Int) : Screen
    data class Play(val levelIndex: Int, val stepIndex: Int) : Screen
    data class Result(val levelIndex: Int, val stepIndex: Int, val score: Int) : Screen
}

class AppViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = ContentRepository(app)
    private val progressStore = ProgressStore(app)

    val levels: List<LevelContent> by lazy { repository.loadLevels() }

    private val _screen = MutableStateFlow<Screen>(Screen.Levels)
    val screen: StateFlow<Screen> = _screen

    var playExercises by mutableStateOf<List<Exercise>>(emptyList())
        private set
    var playIndex by mutableStateOf(0)
        private set
    var playCorrect by mutableStateOf(0)
        private set
    var playLevelIndex by mutableStateOf(0)
        private set
    var playStepIndex by mutableStateOf(0)
        private set
    var playFinished by mutableStateOf(false)
        private set

    var timedMode by mutableStateOf(progressStore.isTimedMode())
        private set
    var soundEnabled by mutableStateOf(progressStore.isSoundEnabled())
        private set

    fun toggleTimedMode() {
        timedMode = !timedMode
        progressStore.setTimedMode(timedMode)
    }

    fun toggleSound() {
        soundEnabled = !soundEnabled
        progressStore.setSoundEnabled(soundEnabled)
        SoundPlayer.setEnabled(soundEnabled)
    }

    fun openSteps(levelIndex: Int) {
        _screen.value = Screen.Steps(levelIndex)
    }

    fun openLevels() {
        _screen.value = Screen.Levels
    }

    fun startStep(levelIndex: Int, stepIndex: Int) {
        val step = levels[levelIndex].steps[stepIndex]
        playLevelIndex = levelIndex
        playStepIndex = stepIndex
        playExercises = step.exercises
        playIndex = 0
        playCorrect = 0
        playFinished = false
        _screen.value = Screen.Play(levelIndex, stepIndex)
    }

    fun registerAnswer(correct: Boolean) {
        if (correct) playCorrect++
    }

    fun nextExercise() {
        if (playIndex < playExercises.lastIndex) {
            playIndex++
        } else {
            finishStep()
        }
    }

    private fun finishStep() {
        val total = playExercises.size
        val score = if (total == 0) 0 else (playCorrect * 100) / total
        val level = levels[playLevelIndex]
        progressStore.recordScore(level.id, playStepIndex, score)
        playFinished = true
        _screen.value = Screen.Result(playLevelIndex, playStepIndex, score)
    }

    fun scoreFor(levelId: String, stepIndex: Int): Int = progressStore.bestScore(levelId, stepIndex)

    fun isStepUnlocked(levelId: String, stepIndex: Int): Boolean =
        progressStore.isStepUnlocked(levelId, stepIndex)

    fun completedSteps(levelId: String, stepCount: Int): Int =
        progressStore.completedSteps(levelId, stepCount)

    fun starsFor(score: Int): Int = when {
        score >= 95 -> 3
        score >= 80 -> 2
        score >= ContentRepository.PASS_SCORE -> 1
        else -> 0
    }

    fun retryStep() {
        startStep(playLevelIndex, playStepIndex)
    }

    fun backToSteps() {
        _screen.value = Screen.Steps(playLevelIndex)
    }
}
