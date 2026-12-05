package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.DataStoreWalletStore
import com.example.model.AppScreen
import com.example.model.GameMode
import com.example.ui.components.KingModalsAndDialogs
import com.example.ui.components.RulesBottomSheet
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.SnakesAndLaddersScreen
import com.example.ui.screens.TournamentScreen
import com.example.ui.screens.WinScreen
import com.example.ui.theme.LudoBanglaTheme
import com.example.viewmodel.LudoViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LudoBanglaTheme {
                val context = LocalContext.current.applicationContext
                val vm: LudoViewModel = viewModel(
                    factory = LudoViewModel.Factory(DataStoreWalletStore(context))
                )
                LudoApp(viewModel = vm)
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
                canClaimDaily = viewModel.canClaimDailyToday(),
                onSelectTab = viewModel::selectHomeTab,
                onOpenProfile = { viewModel.setProfileDialogVisible(true) },
                onOpenMail = { viewModel.setMailDialogVisible(true) },
                onOpenSettings = { viewModel.setSettingsDialogVisible(true) },
                onOpenOnlineLobby = { viewModel.setOnlineLobbyVisible(true) },
                onOpenFriendsSheet = { viewModel.setFriendsPlaySheetVisible(true) },
                onOpenComputerSheet = { viewModel.setComputerPlaySheetVisible(true) },
                onOpenPassPlaySheet = { viewModel.setPassPlaySheetVisible(true) },
                onOpenSnakesAndLadders = viewModel::startSnakesAndLadders,
                onOpenTournament = viewModel::openTournamentScreen,
                onOpenDailyClaim = { viewModel.setDailyClaimDialogVisible(true) },
                onOpenSpinWheel = { viewModel.setSpinWheelDialogVisible(true) },
                onClaimEvent = viewModel::claimEventReward,
                onClaimInviteBonus = viewModel::claimInviteBonus,
                onBuyOrEquipItem = viewModel::buyOrEquipItem,
                onExchangeGems = { viewModel.exchangeGemsForCoins() },
                onToastShown = viewModel::clearToast
            )
            AppScreen.GAME -> GameScreen(
                uiState = uiState,
                onRollPlayerDice = viewModel::onPlayerDiceClicked,
                onTokenClick = viewModel::onTokenClicked,
                onToggleSound = viewModel::toggleSoundAndHaptics,
                onOpenRules = { viewModel.setRulesSheetVisible(true) },
                onToggleMyMic = viewModel::toggleMyMic,
                onToggleMuteAllVoice = viewModel::toggleMuteAllVoice,
                onSendVoiceReaction = viewModel::sendQuickVoiceReaction,
                onRequestExit = { viewModel.setExitDialogVisible(true) },
                onConfirmExit = viewModel::returnToHome,
                onCancelExit = { viewModel.setExitDialogVisible(false) }
            )
            AppScreen.WIN -> WinScreen(
                uiState = uiState,
                onPlayAgain = viewModel::playAgain,
                onMainMenu = viewModel::returnToHome
            )
            AppScreen.SNAKES_LADDERS -> SnakesAndLaddersScreen(
                uiState = uiState,
                onRollDice = viewModel::rollSnakesDice,
                onPlayAgain = viewModel::startSnakesAndLadders,
                onBackHome = viewModel::returnToHome
            )
            AppScreen.TOURNAMENT -> TournamentScreen(
                uiState = uiState,
                onStartRound = viewModel::startTournamentMatch,
                onResetTournament = viewModel::resetTournament,
                onBackHome = viewModel::returnToHome
            )
        }
    }

    KingModalsAndDialogs(
        uiState = uiState,
        canClaimDaily = viewModel.canClaimDailyToday(),
        onDismissOnlineLobby = { viewModel.setOnlineLobbyVisible(false) },
        onSelectOnlineFee = viewModel::selectOnlineEntryFee,
        onStartOnlineMatch = viewModel::startOnlineMatch,
        onDismissFriendsSheet = { viewModel.setFriendsPlaySheetVisible(false) },
        onRegenerateRoomCode = viewModel::regenerateRoomCode,
        onClaimInviteBonus = viewModel::claimInviteBonus,
        onStartFriendsPassPlay = { count ->
            viewModel.selectPassPlayCount(count)
            viewModel.startGame(GameMode.PASS_AND_PLAY)
        },
        onDismissComputerSheet = { viewModel.setComputerPlaySheetVisible(false) },
        onStartComputerMatch = { viewModel.startGame(GameMode.VS_AI) },
        onDismissPassPlaySheet = { viewModel.setPassPlaySheetVisible(false) },
        onSelectPassPlayCount = viewModel::selectPassPlayCount,
        onStartPassPlayMatch = { viewModel.startGame(GameMode.PASS_AND_PLAY) },
        onDismissDailyDialog = { viewModel.setDailyClaimDialogVisible(false) },
        onClaimDaily = viewModel::claimDailyReward,
        onDismissSpinDialog = { viewModel.setSpinWheelDialogVisible(false) },
        onSpinWheel = viewModel::spinWheel,
        onDismissSettings = { viewModel.setSettingsDialogVisible(false) },
        onToggleSound = viewModel::toggleSoundAndHaptics,
        onOpenRules = { viewModel.setRulesSheetVisible(true) },
        onDismissMail = { viewModel.setMailDialogVisible(false) },
        onDismissProfile = { viewModel.setProfileDialogVisible(false) },
        onSaveProfileName = viewModel::updatePlayerName
    )

    if (uiState.showRulesSheet) {
        RulesBottomSheet(onDismiss = { viewModel.setRulesSheetVisible(false) })
    }
}
