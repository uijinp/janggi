package com.janggi.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.janggi.game.ui.GameScreen
import com.janggi.game.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {

    private var gameViewModel: GameViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: GameViewModel = viewModel()
            gameViewModel = viewModel
            GameScreen(viewModel = viewModel)
        }
    }

    override fun onPause() {
        super.onPause()
        gameViewModel?.soundManager?.pauseBgm()
    }

    override fun onResume() {
        super.onResume()
        gameViewModel?.let { vm ->
            if (vm.bgmEnabled.value && !vm.state.value.isOver) {
                vm.soundManager.resumeBgm()
            }
        }
    }
}
