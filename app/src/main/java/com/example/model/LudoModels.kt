package com.example.model

import com.example.data.WalletSnapshot

enum class PlayerColor(val startTrackIndex: Int) {
    RED(0),
    GREEN(13),
    YELLOW(26),
    BLUE(39)
}

enum class GameMode {
    VS_AI,
    PASS_AND_PLAY,
    ONLINE,
    TOURNAMENT
}

enum class TurnPhase {
    WAITING_FOR_ROLL,
    ROLLING_DICE,
    SELECTING_TOKEN,
    MOVING_TOKEN,
    GAME_OVER
}

enum class AppScreen {
    HOME,
    GAME,
    WIN,
    SNAKES_LADDERS,
    TOURNAMENT
}

enum class HomeTab {
    EVENT,
    FRIENDS,
    HOME,
    INVENTORY,
    STORE
}

enum class CountryCode(val displayLabel: String) {
    BD("Bangladesh"),
    IN("India"),
    UK("United Kingdom"),
    SD("Sudan"),
    AL("Albania"),
    NG("Nigeria")
}

enum class StatusBannerType {
    GAME_STARTED,
    ROLLED_SIX,
    THREE_SIXES_FORFEIT,
    CAPTURED_OPPONENT,
    TOKEN_HOME_RUN,
    NO_VALID_MOVES,
    CHOOSE_TOKEN,
    AI_THINKING
}

data class TokenState(
    val id: Int,
    val owner: PlayerColor,
    val progress: Int = -1
) {
    val isInYard: Boolean get() = progress == -1
    val isFinished: Boolean get() = progress == 56
}

data class PlayerConfig(
    val color: PlayerColor,
    val isAi: Boolean
)

data class OnlineSeatProfile(
    val color: PlayerColor,
    val name: String,
    val country: CountryCode,
    val level: Int,
    val coins: Int,
    val isHuman: Boolean,
    val avatarSeed: Int,
    val micEnabled: Boolean = true,
    val isSpeaking: Boolean = false,
    val chatBubble: String? = null
)

data class GameStats(
    val totalTurns: Int = 0,
    val capturesByPlayer: Map<PlayerColor, Int> = emptyMap(),
    val sixesByPlayer: Map<PlayerColor, Int> = emptyMap()
)

data class SnakesUiState(
    val humanPos: Int = 0,
    val cpuPos: Int = 0,
    val isHumanTurn: Boolean = true,
    val diceValue: Int = 1,
    val diceDisplayValue: Int = 1,
    val isRolling: Boolean = false,
    val isMoving: Boolean = false,
    val winnerIsHuman: Boolean? = null,
    val statusMessage: String = "১০০ নং ঘরে প্রথম পৌঁছান!",
    val rewardEarned: Int = 0
)

data class TournamentState(
    val entered: Boolean = false,
    val currentRound: Int = 1, // 1 = Semifinal, 2 = Final, 3 = Champion
    val entryFee: Int = 500,
    val prizeCoins: Int = 2500,
    val prizeGems: Int = 25,
    val semifinalDone: Boolean = false,
    val wonChampion: Boolean = false
)

data class LudoUiState(
    val currentScreen: AppScreen = AppScreen.HOME,
    val activeHomeTab: HomeTab = HomeTab.HOME,
    val wallet: WalletSnapshot = WalletSnapshot(),
    val onlinePlayerCount: Int = 112879,
    val selectedMode: GameMode = GameMode.VS_AI,
    val selectedPassPlayCount: Int = 4,
    val onlineEntryFee: Int = 500,
    val onlinePrizeCoins: Int = 1800,
    val onlineSeats: List<OnlineSeatProfile> = emptyList(),
    val muteAllVoice: Boolean = false,
    val showOnlineLobbySheet: Boolean = false,
    val isMatchmaking: Boolean = false,
    val showFriendsPlaySheet: Boolean = false,
    val showComputerPlaySheet: Boolean = false,
    val showPassPlaySheet: Boolean = false,
    val showDailyClaimDialog: Boolean = false,
    val showSpinWheelDialog: Boolean = false,
    val isSpinningWheel: Boolean = false,
    val lastSpinRewardText: String? = null,
    val spinRotationDegrees: Float = 0f,
    val showSettingsDialog: Boolean = false,
    val showMailDialog: Boolean = false,
    val hasUnreadMail: Boolean = true,
    val showProfileDialog: Boolean = false,
    val showRulesSheet: Boolean = false,
    val showExitDialog: Boolean = false,
    val toastMessage: String? = null,
    val soundAndHapticsEnabled: Boolean = true,
    val players: List<PlayerConfig> = emptyList(),
    val activePlayerIndex: Int = 0,
    val tokens: List<TokenState> = emptyList(),
    val diceValue: Int = 1,
    val diceDisplayValue: Int = 1,
    val diceByPlayer: Map<PlayerColor, Int> = PlayerColor.entries.associateWith { 1 },
    val consecutiveSixes: Int = 0,
    val turnPhase: TurnPhase = TurnPhase.WAITING_FOR_ROLL,
    val movableTokenKeys: Set<Pair<PlayerColor, Int>> = emptySet(),
    val bannerType: StatusBannerType = StatusBannerType.GAME_STARTED,
    val winner: PlayerColor? = null,
    val lastWinCoinsAwarded: Int = 0,
    val lastWinGemsAwarded: Int = 0,
    val stats: GameStats = GameStats(),
    val snakesState: SnakesUiState = SnakesUiState(),
    val tournamentState: TournamentState = TournamentState(),
    val roomCode: String = "LB-4829"
) {
    val currentPlayer: PlayerConfig?
        get() = players.getOrNull(activePlayerIndex)
}
