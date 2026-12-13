package com.massfrancais.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.massfrancais.app.game.AppViewModel
import com.massfrancais.app.game.Screen
import com.massfrancais.app.ui.LevelListScreen
import com.massfrancais.app.ui.MassFrancaisTheme
import com.massfrancais.app.ui.PlayScreen
import com.massfrancais.app.ui.ResultScreen
import com.massfrancais.app.ui.SoundPlayer
import com.massfrancais.app.ui.StepListScreen
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SoundPlayer.init(applicationContext)
        setContent {
            MassFrancaisTheme {
                val vm: AppViewModel = viewModel()
                SoundPlayer.setEnabled(vm.soundEnabled)
                val screen by vm.screen.collectAsState()
                when (val current = screen) {
                    is Screen.Levels -> LevelListScreen(vm)
                    is Screen.Steps -> StepListScreen(vm, current.levelIndex)
                    is Screen.Play -> PlayScreen(vm)
                    is Screen.Result -> ResultScreen(vm, current.levelIndex, current.stepIndex, current.score)
                }
            }
        }
    }
}
