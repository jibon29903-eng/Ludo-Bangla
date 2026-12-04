package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.AppScreen
import com.example.ui.components.RulesBottomSheet
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.WinScreen
import com.example.ui.theme.LudoBanglaTheme
import com.example.viewmodel.LudoViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LudoBanglaTheme {
                LudoApp()
            }
        }
    }
}

@Composable
fun LudoApp(
    viewModel: LudoViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Crossfade(
        targetState = uiState.currentScreen,
        label = "screen_transition"
    ) { screen ->
        when (screen) {
            AppScreen.HOME -> HomeScreen(
                uiState = uiState,
                onSelectMode = viewModel::selectMode,
                onSelectPassPlayCount = viewModel::selectPassPlayCount,
                onToggleSound = viewModel::toggleSoundAndHaptics,
                onOpenRules = { viewModel.setRulesSheetVisible(true) },
                onStartGame = viewModel::startGame
            )
            AppScreen.GAME -> GameScreen(
                uiState = uiState,
                onRollDice = viewModel::onDiceClicked,
                onTokenClick = viewModel::onTokenClicked,
                onToggleSound = viewModel::toggleSoundAndHaptics,
                onOpenRules = { viewModel.setRulesSheetVisible(true) },
                onRequestExit = { viewModel.setExitDialogVisible(true) },
                onConfirmExit = viewModel::returnToHome,
                onCancelExit = { viewModel.setExitDialogVisible(false) }
            )
            AppScreen.WIN -> WinScreen(
                uiState = uiState,
                onPlayAgain = viewModel::playAgain,
                onMainMenu = viewModel::returnToHome
            )
        }
    }

    if (uiState.showRulesSheet) {
        RulesBottomSheet(onDismiss = { viewModel.setRulesSheetVisible(false) })
    }
}
