package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.InMemoryWalletStore
import com.example.data.WalletStore
import com.example.game.BengaliFormat
import com.example.game.KingCatalog
import com.example.game.LudoEngine
import com.example.game.SnakesAndLaddersEngine
import com.example.game.SoundEffects
import com.example.game.StoreItem
import com.example.game.StoreItemCategory
import com.example.model.AppScreen
import com.example.model.GameMode
import com.example.model.GameStats
import com.example.model.HomeTab
import com.example.model.LudoUiState
import com.example.model.PlayerColor
import com.example.model.SnakesUiState
import com.example.model.StatusBannerType
import com.example.model.TokenState
import com.example.model.TournamentState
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
    private val walletStore: WalletStore = InMemoryWalletStore(),
    private val diceRoller: () -> Int = { Random.nextInt(1, 7) },
    private val enableDelays: Boolean = true,
    private val currentEpochDayProvider: () -> Long = { System.currentTimeMillis() / 86_400_000L }
) : ViewModel() {

    private val _uiState = MutableStateFlow(LudoUiState())
    val uiState: StateFlow<LudoUiState> = _uiState.asStateFlow()

    private val soundEffects = SoundEffects()
    private var turnJob: Job? = null
    private var voiceTickerJob: Job? = null
    private var snakesJob: Job? = null

    init {
        viewModelScope.launch {
            walletStore.walletFlow.collect { wallet ->
                val today = currentEpochDayProvider()
                val refreshedSpins = if (wallet.lastSpinEpochDay != today && wallet.lastSpinEpochDay != -1L && wallet.freeSpinsAvailable == 0) {
                    1
                } else {
                    wallet.freeSpinsAvailable
                }
                _uiState.update {
                    it.copy(
                        wallet = wallet.copy(freeSpinsAvailable = refreshedSpins),
                        onlineSeats = it.onlineSeats.map { seat ->
                            if (seat.isHuman) seat.copy(name = wallet.playerName, level = wallet.level, coins = wallet.coins)
                            else seat
                        }
                    )
                }
            }
        }
    }

    // --- Home & Navigation Actions ---

    fun selectHomeTab(tab: HomeTab) {
        _uiState.update { it.copy(activeHomeTab = tab) }
    }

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

    fun setOnlineLobbyVisible(visible: Boolean) {
        _uiState.update { it.copy(showOnlineLobbySheet = visible, isMatchmaking = false) }
    }

    fun selectOnlineEntryFee(fee: Int) {
        val prize = if (fee == 1000) 3600 else 1800
        _uiState.update { it.copy(onlineEntryFee = fee, onlinePrizeCoins = prize) }
    }

    fun setFriendsPlaySheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showFriendsPlaySheet = visible) }
    }

    fun setComputerPlaySheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showComputerPlaySheet = visible) }
    }

    fun setPassPlaySheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showPassPlaySheet = visible) }
    }

    fun setDailyClaimDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showDailyClaimDialog = visible) }
    }

    fun setSpinWheelDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showSpinWheelDialog = visible, lastSpinRewardText = null) }
    }

    fun setSettingsDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showSettingsDialog = visible) }
    }

    fun setMailDialogVisible(visible: Boolean) {
        _uiState.update {
            it.copy(
                showMailDialog = visible,
                hasUnreadMail = if (visible) false else it.hasUnreadMail
            )
        }
    }

    fun setProfileDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showProfileDialog = visible) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun updatePlayerName(newName: String) {
        val trimmed = newName.trim().take(16)
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            walletStore.updateWallet { it.copy(playerName = trimmed) }
            _uiState.update { it.copy(showProfileDialog = false, toastMessage = "প্রোফাইল আপডেট হয়েছে!") }
        }
    }

    fun regenerateRoomCode() {
        val num = Random.nextInt(1000, 9999)
        _uiState.update { it.copy(roomCode = "LB-$num") }
    }

    // --- Wallet, Rewards, Spin Wheel, Store & Inventory ---

    fun canClaimDailyToday(): Boolean {
        val today = currentEpochDayProvider()
        return _uiState.value.wallet.lastDailyClaimEpochDay != today
    }

    fun claimDailyReward() {
        val today = currentEpochDayProvider()
        if (_uiState.value.wallet.lastDailyClaimEpochDay == today) {
            _uiState.update { it.copy(toastMessage = "আজকের দৈনিক পুরস্কার ইতিমধ্যে নেওয়া হয়েছে!") }
            return
        }
        viewModelScope.launch {
            walletStore.updateWallet { w ->
                val nextStreak = (w.dailyStreak % 7) + 1
                val bonusCoins = 500 + (nextStreak - 1) * 100
                val bonusGems = 5
                w.copy(
                    coins = w.coins + bonusCoins,
                    gems = w.gems + bonusGems,
                    lastDailyClaimEpochDay = today,
                    dailyStreak = nextStreak,
                    freeSpinsAvailable = maxOf(w.freeSpinsAvailable, 1)
                )
            }
            if (_uiState.value.soundAndHapticsEnabled) soundEffects.playHomeOrBonus()
            _uiState.update {
                it.copy(
                    showDailyClaimDialog = false,
                    toastMessage = "দৈনিক পুরস্কার: কয়েন ও ৫টি রত্ন যোগ হয়েছে!"
                )
            }
        }
    }

    fun spinWheel() {
        val state = _uiState.value
        if (state.isSpinningWheel) return
        if (state.wallet.freeSpinsAvailable <= 0 && state.wallet.gems < 5) {
            _uiState.update { it.copy(toastMessage = "ফ্রি স্পিন শেষ! অতিরিক্ত স্পিনের জন্য ৫টি রত্ন লাগবে।") }
            return
        }

        val useGem = state.wallet.freeSpinsAvailable <= 0
        viewModelScope.launch {
            val sliceIndex = Random.nextInt(KingCatalog.SPIN_SLICES.size)
            val slice = KingCatalog.SPIN_SLICES[sliceIndex]
            val targetAngle = state.spinRotationDegrees + 1080f + (sliceIndex * 45f)

            _uiState.update {
                it.copy(
                    isSpinningWheel = true,
                    spinRotationDegrees = targetAngle,
                    lastSpinRewardText = null
                )
            }
            if (enableDelays) delay(1500L)

            val today = currentEpochDayProvider()
            walletStore.updateWallet { w ->
                w.copy(
                    coins = w.coins + slice.coins,
                    gems = (w.gems - if (useGem) 5 else 0) + slice.gems,
                    freeSpinsAvailable = if (useGem) w.freeSpinsAvailable else (w.freeSpinsAvailable - 1).coerceAtLeast(0),
                    lastSpinEpochDay = today
                )
            }
            if (_uiState.value.soundAndHapticsEnabled) soundEffects.playHomeOrBonus()
            _uiState.update {
                it.copy(
                    isSpinningWheel = false,
                    lastSpinRewardText = "অভিনন্দন! আপনি জিতেছেন: ${slice.labelBn}"
                )
            }
        }
    }

    fun claimInviteBonus() {
        if (_uiState.value.wallet.inviteBonusClaimed) {
            _uiState.update { it.copy(toastMessage = "ইনভাইট বোনাস ইতিমধ্যে সংগৃহীত হয়েছে!") }
            return
        }
        viewModelScope.launch {
            walletStore.updateWallet { w ->
                w.copy(
                    coins = w.coins + 500,
                    gems = w.gems + 5,
                    inviteBonusClaimed = true
                )
            }
            if (_uiState.value.soundAndHapticsEnabled) soundEffects.playHomeOrBonus()
            _uiState.update { it.copy(toastMessage = "বন্ধু আমন্ত্রণ বোনাস: +৫০০ কয়েন ও +৫ রত্ন!") }
        }
    }

    fun claimEventReward(eventId: String) {
        val event = KingCatalog.EVENTS.find { it.id == eventId } ?: return
        val wallet = _uiState.value.wallet
        if (eventId in wallet.claimedEventIds) return
        if (wallet.totalWins < event.requiredWins) {
            _uiState.update {
                it.copy(toastMessage = "এই পুরস্কারের জন্য ${BengaliFormat.toBengaliDigits(event.requiredWins)}টি জয় প্রয়োজন!")
            }
            return
        }
        viewModelScope.launch {
            walletStore.updateWallet { w ->
                w.copy(
                    coins = w.coins + event.rewardCoins,
                    gems = w.gems + event.rewardGems,
                    claimedEventIds = w.claimedEventIds + eventId
                )
            }
            if (_uiState.value.soundAndHapticsEnabled) soundEffects.playHomeOrBonus()
            _uiState.update {
                it.copy(toastMessage = "${event.titleBn} সংগ্রহ হয়েছে: +${BengaliFormat.toBengaliDigits(event.rewardCoins)} কয়েন!")
            }
        }
    }

    fun buyOrEquipItem(item: StoreItem) {
        val wallet = _uiState.value.wallet
        val isOwned = item.id in wallet.unlockedItemIds
        if (isOwned) {
            viewModelScope.launch {
                walletStore.updateWallet { w ->
                    when (item.category) {
                        StoreItemCategory.BOARD_THEME -> w.copy(equippedBoardId = item.id)
                        StoreItemCategory.DICE_SKIN -> w.copy(equippedDiceId = item.id)
                    }
                }
                _uiState.update { it.copy(toastMessage = "${item.titleBn} ব্যবহার করা হচ্ছে!") }
            }
            return
        }

        if (wallet.coins < item.priceCoins || wallet.gems < item.priceGems) {
            _uiState.update { it.copy(toastMessage = "পর্যাপ্ত কয়েন বা রত্ন নেই!") }
            return
        }

        viewModelScope.launch {
            walletStore.updateWallet { w ->
                val updated = w.copy(
                    coins = w.coins - item.priceCoins,
                    gems = w.gems - item.priceGems,
                    unlockedItemIds = w.unlockedItemIds + item.id
                )
                when (item.category) {
                    StoreItemCategory.BOARD_THEME -> updated.copy(equippedBoardId = item.id)
                    StoreItemCategory.DICE_SKIN -> updated.copy(equippedDiceId = item.id)
                }
            }
            if (_uiState.value.soundAndHapticsEnabled) soundEffects.playHomeOrBonus()
            _uiState.update { it.copy(toastMessage = "${item.titleBn} আনলক ও সক্রিয় হয়েছে!") }
        }
    }

    fun exchangeGemsForCoins(gemsToSpend: Int = 10, coinsGain: Int = 1000) {
        if (_uiState.value.wallet.gems < gemsToSpend) {
            _uiState.update { it.copy(toastMessage = "পর্যাপ্ত রত্ন নেই!") }
            return
        }
        viewModelScope.launch {
            walletStore.updateWallet { w ->
                w.copy(gems = w.gems - gemsToSpend, coins = w.coins + coinsGain)
            }
            if (_uiState.value.soundAndHapticsEnabled) soundEffects.playHomeOrBonus()
            _uiState.update {
                it.copy(toastMessage = "+${BengaliFormat.toBengaliDigits(coinsGain)} কয়েন যোগ হয়েছে!")
            }
        }
    }

    // --- Play Online Matchmaking & Voice Chat ---

    fun startOnlineMatch() {
        val state = _uiState.value
        val fee = state.onlineEntryFee
        if (state.wallet.coins < fee) {
            _uiState.update { it.copy(toastMessage = "অনলাইন টেবিলের জন্য পর্যাপ্ত কয়েন নেই!") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isMatchmaking = true) }
            if (enableDelays) delay(900L)

            walletStore.updateWallet { w -> w.copy(coins = (w.coins - fee).coerceAtLeast(0)) }
            val walletNow = _uiState.value.wallet
            val seats = KingCatalog.buildOnlineTableSeats(
                playerName = walletNow.playerName,
                playerLevel = walletNow.level,
                playerCoins = walletNow.coins
            )

            _uiState.update {
                it.copy(
                    selectedMode = GameMode.ONLINE,
                    showOnlineLobbySheet = false,
                    isMatchmaking = false,
                    onlineSeats = seats,
                    muteAllVoice = false,
                    onlinePlayerCount = Random.nextInt(111_400, 118_900)
                )
            }
            startGame(modeOverride = GameMode.ONLINE)
            startVoiceSimulationLoop()
        }
    }

    fun toggleMyMic() {
        _uiState.update { state ->
            state.copy(
                onlineSeats = state.onlineSeats.map { seat ->
                    if (seat.isHuman) {
                        val nextMic = !seat.micEnabled
                        seat.copy(micEnabled = nextMic, isSpeaking = nextMic)
                    } else seat
                }
            )
        }
    }

    fun toggleMuteAllVoice() {
        _uiState.update { state ->
            val nextMuteAll = !state.muteAllVoice
            state.copy(
                muteAllVoice = nextMuteAll,
                onlineSeats = state.onlineSeats.map { seat ->
                    if (!seat.isHuman && nextMuteAll) seat.copy(isSpeaking = false) else seat
                }
            )
        }
    }

    fun sendQuickVoiceReaction(message: String) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    onlineSeats = state.onlineSeats.map { seat ->
                        if (seat.isHuman) seat.copy(chatBubble = message, isSpeaking = seat.micEnabled) else seat
                    }
                )
            }
            if (enableDelays) delay(2000L)
            _uiState.update { state ->
                state.copy(
                    onlineSeats = state.onlineSeats.map { seat ->
                        if (seat.isHuman) seat.copy(chatBubble = null) else seat
                    }
                )
            }
        }
    }

    private fun startVoiceSimulationLoop() {
        voiceTickerJob?.cancel()
        if (!enableDelays) return
        voiceTickerJob = viewModelScope.launch {
            while (_uiState.value.currentScreen == AppScreen.GAME && _uiState.value.selectedMode == GameMode.ONLINE) {
                delay(1800L)
                val muteAll = _uiState.value.muteAllVoice
                val activeColor = _uiState.value.currentPlayer?.color
                _uiState.update { state ->
                    state.copy(
                        onlineSeats = state.onlineSeats.map { seat ->
                            if (seat.isHuman) {
                                seat.copy(isSpeaking = seat.micEnabled && seat.color == activeColor)
                            } else if (muteAll || !seat.micEnabled) {
                                seat.copy(isSpeaking = false, chatBubble = null)
                            } else {
                                val speaksNow = seat.color == activeColor || Random.nextFloat() < 0.35f
                                val bubble = if (speaksNow && Random.nextFloat() < 0.25f) {
                                    KingCatalog.QUICK_VOICE_REACTIONS.random()
                                } else null
                                seat.copy(isSpeaking = speaksNow, chatBubble = bubble)
                            }
                        }
                    )
                }
            }
        }
    }

    // --- Tournament Mode ---

    fun openTournamentScreen() {
        _uiState.update { it.copy(currentScreen = AppScreen.TOURNAMENT) }
    }

    fun startTournamentMatch() {
        val state = _uiState.value
        val tState = state.tournamentState
        if (!tState.entered) {
            if (state.wallet.coins < tState.entryFee) {
                _uiState.update { it.copy(toastMessage = "টুর্নামেন্টের জন্য ৫০০ কয়েন প্রয়োজন!") }
                return
            }
            viewModelScope.launch {
                walletStore.updateWallet { w -> w.copy(coins = w.coins - tState.entryFee) }
                _uiState.update {
                    it.copy(
                        tournamentState = it.tournamentState.copy(
                            entered = true,
                            currentRound = 1,
                            semifinalDone = false,
                            wonChampion = false
                        )
                    )
                }
                startGame(modeOverride = GameMode.TOURNAMENT)
            }
        } else if (tState.currentRound <= 2 && !tState.wonChampion) {
            startGame(modeOverride = GameMode.TOURNAMENT)
        }
    }

    fun resetTournament() {
        _uiState.update {
            it.copy(tournamentState = TournamentState())
        }
    }

    // --- Classic 15x15 Ludo Core (Preserved + Rewards Connected) ---

    fun startGame(modeOverride: GameMode? = null) {
        turnJob?.cancel()
        val state = _uiState.value
        val mode = modeOverride ?: state.selectedMode
        val engineMode = when (mode) {
            GameMode.PASS_AND_PLAY -> GameMode.PASS_AND_PLAY
            else -> GameMode.VS_AI
        }
        val players = LudoEngine.activePlayersFor(engineMode, state.selectedPassPlayCount)
        val tokens = LudoEngine.createInitialTokens(players)

        _uiState.update {
            it.copy(
                selectedMode = mode,
                currentScreen = AppScreen.GAME,
                showExitDialog = false,
                showComputerPlaySheet = false,
                showPassPlaySheet = false,
                showFriendsPlaySheet = false,
                showOnlineLobbySheet = false,
                players = players,
                activePlayerIndex = 0,
                tokens = tokens,
                diceValue = 1,
                diceDisplayValue = 1,
                diceByPlayer = PlayerColor.entries.associateWith { 1 },
                consecutiveSixes = 0,
                turnPhase = TurnPhase.WAITING_FOR_ROLL,
                movableTokenKeys = emptySet(),
                bannerType = StatusBannerType.GAME_STARTED,
                winner = null,
                lastWinCoinsAwarded = 0,
                lastWinGemsAwarded = 0,
                stats = GameStats()
            )
        }
    }

    fun playAgain() {
        when (_uiState.value.selectedMode) {
            GameMode.ONLINE -> startOnlineMatch()
            GameMode.TOURNAMENT -> openTournamentScreen()
            else -> startGame()
        }
    }

    fun returnToHome() {
        turnJob?.cancel()
        voiceTickerJob?.cancel()
        snakesJob?.cancel()
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.HOME,
                activeHomeTab = HomeTab.HOME,
                showExitDialog = false,
                turnPhase = TurnPhase.WAITING_FOR_ROLL,
                movableTokenKeys = emptySet(),
                winner = null
            )
        }
    }

    fun onDiceClicked() {
        val currentColor = _uiState.value.currentPlayer?.color ?: return
        onPlayerDiceClicked(currentColor)
    }

    fun onPlayerDiceClicked(color: PlayerColor) {
        val state = _uiState.value
        if (state.currentScreen != AppScreen.GAME) return
        if (state.turnPhase != TurnPhase.WAITING_FOR_ROLL) return
        val currentPlayer = state.currentPlayer ?: return
        if (currentPlayer.isAi) return
        if (currentPlayer.color != color) return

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
                val rollingColor = _uiState.value.currentPlayer?.color
                val frames = listOf(3, 6, 2, 5, 1, 4, 6, 2)
                for (face in frames) {
                    if (_uiState.value.soundAndHapticsEnabled) {
                        soundEffects.playDiceTick()
                    }
                    _uiState.update {
                        it.copy(
                            diceDisplayValue = face,
                            diceByPlayer = if (rollingColor != null) {
                                it.diceByPlayer + (rollingColor to face)
                            } else it.diceByPlayer
                        )
                    }
                    delay(55L)
                }
            }

            val rolled = diceRoller().coerceIn(1, 6)
            val currentState = _uiState.value
            val currentPlayer = currentState.currentPlayer ?: return@launch
            val updatedDiceMap = currentState.diceByPlayer + (currentPlayer.color to rolled)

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

            if (updatedSixCount >= 3) {
                _uiState.update {
                    it.copy(
                        diceValue = rolled,
                        diceDisplayValue = rolled,
                        diceByPlayer = updatedDiceMap,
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
                        diceByPlayer = updatedDiceMap,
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

            val movableKeys = movable.map { Pair(it.owner, it.id) }.toSet()
            _uiState.update {
                it.copy(
                    diceValue = rolled,
                    diceDisplayValue = rolled,
                    diceByPlayer = updatedDiceMap,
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

            if (token.isInYard) {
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
                    bannerType = nextBanner
                )
            }

            if (outcome.playerWon) {
                if (enableDelays) delay(500L)
                handleLudoMatchWin(token.owner)
                return@launch
            }

            if (outcome.grantsBonusTurn) {
                if (enableDelays) delay(280L)
                _uiState.update { it.copy(turnPhase = TurnPhase.WAITING_FOR_ROLL) }
                triggerAiTurnIfNeeded()
            } else {
                if (enableDelays) delay(220L)
                advanceToNextPlayer()
            }
        }
    }

    private suspend fun handleLudoMatchWin(winnerColor: PlayerColor) {
        val state = _uiState.value
        val winnerIsHuman = state.players.find { it.color == winnerColor }?.isAi == false
        var coinsAwarded = 0
        var gemsAwarded = 0
        var nextTournament = state.tournamentState

        if (winnerIsHuman) {
            when (state.selectedMode) {
                GameMode.ONLINE -> {
                    coinsAwarded = state.onlinePrizeCoins
                    gemsAwarded = 5
                }
                GameMode.TOURNAMENT -> {
                    if (state.tournamentState.currentRound == 1) {
                        coinsAwarded = 400
                        nextTournament = state.tournamentState.copy(
                            currentRound = 2,
                            semifinalDone = true
                        )
                    } else {
                        coinsAwarded = state.tournamentState.prizeCoins
                        gemsAwarded = state.tournamentState.prizeGems
                        nextTournament = state.tournamentState.copy(
                            currentRound = 3,
                            wonChampion = true
                        )
                    }
                }
                GameMode.VS_AI, GameMode.PASS_AND_PLAY -> {
                    coinsAwarded = 250
                    gemsAwarded = 2
                }
            }

            walletStore.updateWallet { w ->
                val newWins = w.totalWins + 1
                w.copy(
                    coins = w.coins + coinsAwarded,
                    gems = w.gems + gemsAwarded,
                    totalWins = newWins,
                    level = 5 + (newWins / 2),
                    tournamentWins = if (nextTournament.wonChampion) w.tournamentWins + 1 else w.tournamentWins
                )
            }
        } else if (state.selectedMode == GameMode.TOURNAMENT) {
            nextTournament = TournamentState()
        }

        voiceTickerJob?.cancel()
        _uiState.update {
            it.copy(
                turnPhase = TurnPhase.GAME_OVER,
                winner = winnerColor,
                lastWinCoinsAwarded = coinsAwarded,
                lastWinGemsAwarded = gemsAwarded,
                tournamentState = nextTournament,
                currentScreen = AppScreen.WIN
            )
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

    // --- Snakes & Ladders Mode (10x10 You vs Computer) ---

    fun startSnakesAndLadders() {
        snakesJob?.cancel()
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.SNAKES_LADDERS,
                snakesState = SnakesUiState()
            )
        }
    }

    fun rollSnakesDice() {
        val s = _uiState.value.snakesState
        if (!s.isHumanTurn || s.isRolling || s.isMoving || s.winnerIsHuman != null) return
        executeSnakesTurn(isHuman = true)
    }

    private fun executeSnakesTurn(isHuman: Boolean) {
        snakesJob?.cancel()
        snakesJob = viewModelScope.launch {
            _uiState.update {
                it.copy(snakesState = it.snakesState.copy(isRolling = true))
            }

            if (enableDelays) {
                val frames = listOf(4, 1, 6, 3, 5, 2)
                for (face in frames) {
                    if (_uiState.value.soundAndHapticsEnabled) soundEffects.playDiceTick()
                    _uiState.update { it.copy(snakesState = it.snakesState.copy(diceDisplayValue = face)) }
                    delay(55L)
                }
            }

            val rolled = diceRoller().coerceIn(1, 6)
            val current = _uiState.value.snakesState
            val startPos = if (isHuman) current.humanPos else current.cpuPos
            val outcome = SnakesAndLaddersEngine.resolveMove(startPos, rolled)

            _uiState.update {
                it.copy(
                    snakesState = it.snakesState.copy(
                        isRolling = false,
                        isMoving = true,
                        diceValue = rolled,
                        diceDisplayValue = rolled
                    )
                )
            }

            if (outcome.overshot) {
                _uiState.update {
                    it.copy(
                        snakesState = it.snakesState.copy(
                            isMoving = false,
                            isHumanTurn = !isHuman,
                            statusMessage = "১০০-তে পৌঁছাতে ঠিক সংখ্যা লাগবে!"
                        )
                    )
                }
                if (!isHuman) return@launch
                if (enableDelays) delay(550L)
                executeSnakesTurn(isHuman = false)
                return@launch
            }

            // Step-by-step square walk up to intermediateSquare
            if (enableDelays) {
                for (sq in (startPos + 1)..outcome.intermediateSquare) {
                    if (_uiState.value.soundAndHapticsEnabled) soundEffects.playHop()
                    _uiState.update {
                        it.copy(
                            snakesState = if (isHuman) it.snakesState.copy(humanPos = sq)
                            else it.snakesState.copy(cpuPos = sq)
                        )
                    }
                    delay(110L)
                }
            }

            // Apply ladder climb or snake slide
            val msg = when {
                outcome.climbedLadderFrom != null -> {
                    if (_uiState.value.soundAndHapticsEnabled) soundEffects.playHomeOrBonus()
                    "দারুণ! ${BengaliFormat.toBengaliDigits(outcome.climbedLadderFrom)} থেকে মই বেয়ে ${BengaliFormat.toBengaliDigits(outcome.finalSquare)}-এ!"
                }
                outcome.bittenBySnakeFrom != null -> {
                    if (_uiState.value.soundAndHapticsEnabled) soundEffects.playCapture()
                    "ওহ! ${BengaliFormat.toBengaliDigits(outcome.bittenBySnakeFrom)}-এ সাপে কেটেছে, ${BengaliFormat.toBengaliDigits(outcome.finalSquare)}-এ নামলেন!"
                }
                outcome.grantsBonusTurn -> {
                    if (_uiState.value.soundAndHapticsEnabled) soundEffects.playHomeOrBonus()
                    "৬ উঠেছে! আরেকবার ছক্কা চালুন"
                }
                else -> {
                    val actor = if (isHuman) "আপনি" else "কম্পিউটার"
                    "$actor ${BengaliFormat.toBengaliDigits(outcome.finalSquare)} নং ঘরে পৌঁছেছে"
                }
            }

            if (enableDelays && (outcome.climbedLadderFrom != null || outcome.bittenBySnakeFrom != null)) {
                delay(240L)
            }

            var reward = 0
            if (outcome.wonGame && isHuman) {
                reward = 300
                walletStore.updateWallet { w ->
                    w.copy(coins = w.coins + reward, gems = w.gems + 3, totalWins = w.totalWins + 1)
                }
                if (_uiState.value.soundAndHapticsEnabled) soundEffects.playWin()
            } else if (outcome.wonGame) {
                if (_uiState.value.soundAndHapticsEnabled) soundEffects.playCapture()
            }

            val nextIsHuman = when {
                outcome.wonGame -> isHuman
                outcome.grantsBonusTurn -> isHuman
                else -> !isHuman
            }

            _uiState.update {
                it.copy(
                    snakesState = it.snakesState.copy(
                        humanPos = if (isHuman) outcome.finalSquare else it.snakesState.humanPos,
                        cpuPos = if (!isHuman) outcome.finalSquare else it.snakesState.cpuPos,
                        isMoving = false,
                        winnerIsHuman = if (outcome.wonGame) isHuman else null,
                        isHumanTurn = nextIsHuman,
                        statusMessage = if (outcome.wonGame) {
                            if (isHuman) "অভিনন্দন! আপনি ১০০ নং ঘরে পৌঁছেছেন!" else "কম্পিউটার জিতেছে! আবার চেষ্টা করুন"
                        } else msg,
                        rewardEarned = reward
                    )
                )
            }

            if (!outcome.wonGame && !nextIsHuman) {
                if (enableDelays) delay(550L)
                executeSnakesTurn(isHuman = false)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        soundEffects.release()
    }

    class Factory(private val walletStore: WalletStore) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LudoViewModel(walletStore = walletStore) as T
        }
    }
}
