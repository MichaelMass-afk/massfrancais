package com.massfrancais.app.data

import android.content.Context
import org.json.JSONObject

class ProgressStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("massfrancais_progress", Context.MODE_PRIVATE)

    fun bestScore(levelId: String, stepIndex: Int): Int {
        return prefs.getInt(key(levelId, stepIndex), 0)
    }

    fun recordScore(levelId: String, stepIndex: Int, score: Int) {
        val current = bestScore(levelId, stepIndex)
        if (score > current) {
            prefs.edit().putInt(key(levelId, stepIndex), score).apply()
        }
    }

    fun isStepUnlocked(levelId: String, stepIndex: Int): Boolean {
        if (stepIndex == 0) return true
        return bestScore(levelId, stepIndex - 1) >= PASS_SCORE
    }

    fun completedSteps(levelId: String, stepCount: Int): Int {
        var count = 0
        for (i in 0 until stepCount) {
            if (bestScore(levelId, i) >= PASS_SCORE) count++
        }
        return count
    }

    fun isTimedMode(): Boolean = prefs.getBoolean(KEY_TIMED, false)

    fun setTimedMode(value: Boolean) {
        prefs.edit().putBoolean(KEY_TIMED, value).apply()
    }

    fun isSoundEnabled(): Boolean = prefs.getBoolean(KEY_SOUND, true)

    fun setSoundEnabled(value: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND, value).apply()
    }

    private fun key(levelId: String, stepIndex: Int): String = "$levelId#$stepIndex"

    private companion object {
        const val KEY_TIMED = "timed_mode"
        const val KEY_SOUND = "sound_enabled"
    }
}
