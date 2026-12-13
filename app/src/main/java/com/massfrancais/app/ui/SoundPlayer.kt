package com.massfrancais.app.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.massfrancais.app.R

object SoundPlayer {

    private const val CORRECT = 1
    private const val WRONG = 2
    private const val WIN = 3

    private var soundPool: SoundPool? = null
    private val soundIds = mutableMapOf<Int, Int>()
    private var loaded = false

    @Volatile
    var enabled: Boolean = true
        private set

    fun init(context: Context) {
        if (soundPool != null) return
        val attributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val pool = SoundPool.Builder()
            .setMaxStreams(3)
            .setAudioAttributes(attributes)
            .build()
        pool.setOnLoadCompleteListener { _, _, status ->
            if (status == 0) loaded = true
        }
        soundIds[CORRECT] = pool.load(context, R.raw.correct, 1)
        soundIds[WRONG] = pool.load(context, R.raw.wrong, 1)
        soundIds[WIN] = pool.load(context, R.raw.win, 1)
        soundPool = pool
    }

    fun setEnabled(value: Boolean) {
        enabled = value
    }

    fun playCorrect() = play(CORRECT)

    fun playWrong() = play(WRONG)

    fun playWin() = play(WIN)

    private fun play(id: Int) {
        if (!enabled || !loaded) return
        val soundId = soundIds[id] ?: return
        soundPool?.play(soundId, 0.9f, 0.9f, 1, 0, 1f)
    }
}
