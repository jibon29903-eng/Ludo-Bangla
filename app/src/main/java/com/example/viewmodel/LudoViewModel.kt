package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.LudoEngine
import com.example.game.SoundEffects
import com.example.model.AppScreen
import com.example.model.GameMode
import com.example.model.GameStats
import com.example.model.LudoUiState
import com.example.model.PlayerColor
import com.example.model.StatusBannerType
import com.example.model.TokenState
import com.example.model.TurnPhase
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

class LudoViewModel(
    private val diceRoller: () -> Int = { Random.nextInt(1, 7) },
    private val enableDelays: Boolean = true
) : ViewModel() {

    private val _uiState = MutableStateFlow(LudoUiState())
    val uiState: StateFlow<LudoUiState> = _uiState.asStateFlow()

    private val soundEffects = SoundEffects()
    private var turnJob: Job? = null

    fun selectMode(mode: GameMode) {
        _uiState.update { it.copy(selectedMode = mode) }
    }

    fun selectPassPlayCount(count: Int) {
        _uiState.update { it.copy(selectedPassPlayCount = count.coerceIn(2, 4)) }
    }

    fun toggleSoundAndHaptics() {
        _uiState.update { it.copy(soundAndHapticsEnabled = !it.soundAndHapticsEnabled) }
    }

    fun setRulesSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showRulesSheet = visible) }
    }

    fun setExitDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showExitDialog = visible) }
    }

    fun startGame() {
        turnJob?.cancel()
        val state = _uiState.value
        val players = LudoEngine.activePlayersFor(state.selectedMode, state.selectedPassPlayCount)
        val tokens = LudoEngine.createInitialTokens(players)

        _uiState.update {
            it.copy(
                currentScreen = AppScreen.GAME,
                showExitDialog = false,
                players = players,
                activePlayerIndex = 0,
                tokens = tokens,
                diceValue = 1,
                diceDisplayValue = 1,
                consecutiveSixes = 0,
                turnPhase = TurnPhase.WAITING_FOR_ROLL,
                movableTokenKeys = emptySet(),
                bannerType = StatusBannerType.GAME_STARTED,
                winner = null,
                stats = GameStats()
            )
        }
    }

    fun playAgain() {
        startGame()
    }

    fun returnToHome() {
        turnJob?.cancel()
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.HOME,
                showExitDialog = false,
                turnPhase = TurnPhase.WAITING_FOR_ROLL,
                movableTokenKeys = emptySet(),
                winner = null
            )
        }
    }

    fun onDiceClicked() {
        val state = _uiState.value
        if (state.currentScreen != AppScreen.GAME) return
        if (state.turnPhase != TurnPhase.WAITING_FOR_ROLL) return
        val currentPlayer = state.currentPlayer ?: return
        if (currentPlayer.isAi) return

        performDiceRoll()
    }

    fun onTokenClicked(token: TokenState) {
        val state = _uiState.value
        if (state.currentScreen != AppScreen.GAME) return
        if (state.turnPhase != TurnPhase.SELECTING_TOKEN) return
        val currentPlayer = state.currentPlayer ?: return
        if (currentPlayer.isAi) return
        if (Pair(token.owner, token.id) !in state.movableTokenKeys) return

        executeTokenMove(token)
    }

    private fun performDiceRoll() {
        turnJob?.cancel()
        turnJob = viewModelScope.launch {
            _uiState.update { it.copy(turnPhase = TurnPhase.ROLLING_DICE, movableTokenKeys = emptySet()) }

            if (enableDelays) {
                val frames = listOf(3, 6, 2, 5, 1, 4, 6, 2)
                for (face in frames) {
                    if (_uiState.value.soundAndHapticsEnabled) {
                        soundEffects.playDiceTick()
                    }
                    _uiState.update { it.copy(diceDisplayValue = face) }
                    delay(55L)
                }
            }

            val rolled = diceRoller().coerceIn(1, 6)
            val currentState = _uiState.value
            val currentPlayer = currentState.currentPlayer ?: return@launch

            val updatedSixCount = if (rolled == 6) currentState.consecutiveSixes + 1 else 0
            val updatedStats = currentState.stats.copy(
                totalTurns = currentState.stats.totalTurns + 1,
                sixesByPlayer = if (rolled == 6) {
                    val prev = currentState.stats.sixesByPlayer[currentPlayer.color] ?: 0
                    currentState.stats.sixesByPlayer + (currentPlayer.color to prev + 1)
                } else {
                    currentState.stats.sixesByPlayer
                }
            )

            // Rule: Three consecutive 6s forfeits the turn!
            if (updatedSixCount >= 3) {
                _uiState.update {
                    it.copy(
                        diceValue = rolled,
                        diceDisplayValue = rolled,
                        consecutiveSixes = 0,
                        stats = updatedStats,
                        bannerType = StatusBannerType.THREE_SIXES_FORFEIT,
                        turnPhase = TurnPhase.MOVING_TOKEN
                    )
                }
                if (enableDelays) delay(900L)
                advanceToNextPlayer()
                return@launch
            }

            val movable = LudoEngine.movableTokensFor(currentState.tokens, currentPlayer.color, rolled)

            if (movable.isEmpty()) {
                _uiState.update {
                    it.copy(
                        diceValue = rolled,
                        diceDisplayValue = rolled,
                        consecutiveSixes = updatedSixCount,
                        stats = updatedStats,
                        bannerType = StatusBannerType.NO_VALID_MOVES,
                        turnPhase = TurnPhase.MOVING_TOKEN
                    )
                }
                if (enableDelays) delay(750L)
                advanceToNextPlayer()
                return@launch
            }

            // Human or AI has valid moves
            val movableKeys = movable.map { Pair(it.owner, it.id) }.toSet()
            _uiState.update {
                it.copy(
                    diceValue = rolled,
                    diceDisplayValue = rolled,
                    consecutiveSixes = updatedSixCount,
                    stats = updatedStats,
                    movableTokenKeys = movableKeys,
                    turnPhase = TurnPhase.SELECTING_TOKEN,
                    bannerType = when {
                        currentPlayer.isAi -> StatusBannerType.AI_THINKING
                        rolled == 6 -> StatusBannerType.ROLLED_SIX
                        else -> StatusBannerType.CHOOSE_TOKEN
                    }
                )
            }

            if (currentPlayer.isAi) {
                if (enableDelays) delay(420L)
                val chosen = LudoEngine.chooseAiToken(_uiState.value.tokens, currentPlayer.color, rolled)
                if (chosen != null) {
                    executeTokenMove(chosen)
                } else {
                    advanceToNextPlayer()
                }
            }
        }
    }

    private fun executeTokenMove(token: TokenState) {
        turnJob?.cancel()
        turnJob = viewModelScope.launch {
            val state = _uiState.value
            val dice = state.diceValue
            if (!LudoEngine.isTokenMovable(token, dice)) return@launch

            _uiState.update {
                it.copy(
                    turnPhase = TurnPhase.MOVING_TOKEN,
                    movableTokenKeys = emptySet()
                )
            }

            // Animate step-by-step hopping across squares
            if (token.isInYard) {
                // Single hop out of yard to start square (progress 0)
                if (enableDelays) {
                    if (_uiState.value.soundAndHapticsEnabled) soundEffects.playHop()
                    delay(160L)
                }
            } else {
                val steps = dice
                for (step in 1 until steps) {
                    val intermediateProgress = token.progress + step
                    _uiState.update { s ->
                        s.copy(
                            tokens = s.tokens.map { t ->
                                if (t.owner == token.owner && t.id == token.id) {
                                    t.copy(progress = intermediateProgress)
                                } else t
                            }
                        )
                    }
                    if (enableDelays) {
                        if (_uiState.value.soundAndHapticsEnabled) soundEffects.playHop()
                        delay(105L)
                    }
                }
            }

            // Resolve final step (captures, home run, win check)
            val outcome = LudoEngine.resolveMove(_uiState.value.tokens, token, dice)

            val updatedCaptures = if (outcome.capturedTokens.isNotEmpty()) {
                val prev = _uiState.value.stats.capturesByPlayer[token.owner] ?: 0
                _uiState.value.stats.capturesByPlayer + (token.owner to prev + outcome.capturedTokens.size)
            } else {
                _uiState.value.stats.capturesByPlayer
            }

            val nextBanner = when {
                outcome.capturedTokens.isNotEmpty() -> StatusBannerType.CAPTURED_OPPONENT
                outcome.reachedHome -> StatusBannerType.TOKEN_HOME_RUN
                dice == 6 -> StatusBannerType.ROLLED_SIX
                else -> _uiState.value.bannerType
            }

            if (_uiState.value.soundAndHapticsEnabled) {
                when {
                    outcome.playerWon -> soundEffects.playWin()
                    outcome.capturedTokens.isNotEmpty() -> soundEffects.playCapture()
                    outcome.reachedHome || dice == 6 -> soundEffects.playHomeOrBonus()
                    else -> soundEffects.playHop()
                }
            }

            _uiState.update {
                it.copy(
                    tokens = outcome.updatedTokens,
                    stats = it.stats.copy(capturesByPlayer = updatedCaptures),
                    bannerType = nextBanner,
                    lastCapturedAtMillis = if (outcome.capturedTokens.isNotEmpty()) System.currentTimeMillis() else it.lastCapturedAtMillis
                )
            }

            if (outcome.playerWon) {
                if (enableDelays) delay(550L)
                _uiState.update {
                    it.copy(
                        turnPhase = TurnPhase.GAME_OVER,
                        winner = token.owner,
                        currentScreen = AppScreen.WIN
                    )
                }
                return@launch
            }

            if (outcome.grantsBonusTurn) {
                if (enableDelays) delay(300L)
                _uiState.update {
                    it.copy(turnPhase = TurnPhase.WAITING_FOR_ROLL)
                }
                triggerAiTurnIfNeeded()
            } else {
                if (enableDelays) delay(240L)
                advanceToNextPlayer()
            }
        }
    }

    private fun advanceToNextPlayer() {
        val state = _uiState.value
        if (state.players.isEmpty()) return
        val nextIndex = (state.activePlayerIndex + 1) % state.players.size
        val nextPlayer = state.players[nextIndex]
        _uiState.update {
            it.copy(
                activePlayerIndex = nextIndex,
                consecutiveSixes = 0,
                turnPhase = TurnPhase.WAITING_FOR_ROLL,
                movableTokenKeys = emptySet(),
                bannerType = if (nextPlayer.isAi) StatusBannerType.AI_THINKING else StatusBannerType.GAME_STARTED
            )
        }
        triggerAiTurnIfNeeded()
    }

    private fun triggerAiTurnIfNeeded() {
        val state = _uiState.value
        if (state.currentScreen != AppScreen.GAME) return
        val current = state.currentPlayer ?: return
        if (!current.isAi) return
        if (state.turnPhase != TurnPhase.WAITING_FOR_ROLL) return

        turnJob?.cancel()
        turnJob = viewModelScope.launch {
            if (enableDelays) delay(450L)
            performDiceRoll()
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEffects.release()
    }
}
