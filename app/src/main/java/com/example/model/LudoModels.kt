package com.example.model

enum class PlayerColor(val startTrackIndex: Int) {
    RED(0),
    GREEN(13),
    YELLOW(26),
    BLUE(39)
}

enum class GameMode {
    VS_AI,
    PASS_AND_PLAY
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
    WIN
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
    /**
     * -1 = In home yard
     * 0..50 = On main 52-square track (relative to owner's startTrackIndex)
     * 51..55 = On owner's colored home stretch
     * 56 = Reached center home finish
     */
    val progress: Int = -1
) {
    val isInYard: Boolean get() = progress == -1
    val isFinished: Boolean get() = progress == 56
}

data class PlayerConfig(
    val color: PlayerColor,
    val isAi: Boolean
)

data class GameStats(
    val totalTurns: Int = 0,
    val capturesByPlayer: Map<PlayerColor, Int> = emptyMap(),
    val sixesByPlayer: Map<PlayerColor, Int> = emptyMap()
)

data class LudoUiState(
    val currentScreen: AppScreen = AppScreen.HOME,
    val selectedMode: GameMode = GameMode.VS_AI,
    val selectedPassPlayCount: Int = 4,
    val soundAndHapticsEnabled: Boolean = true,
    val showRulesSheet: Boolean = false,
    val showExitDialog: Boolean = false,
    val players: List<PlayerConfig> = emptyList(),
    val activePlayerIndex: Int = 0,
    val tokens: List<TokenState> = emptyList(),
    val diceValue: Int = 1,
    val diceDisplayValue: Int = 1,
    val consecutiveSixes: Int = 0,
    val turnPhase: TurnPhase = TurnPhase.WAITING_FOR_ROLL,
    val movableTokenKeys: Set<Pair<PlayerColor, Int>> = emptySet(),
    val bannerType: StatusBannerType = StatusBannerType.GAME_STARTED,
    val winner: PlayerColor? = null,
    val stats: GameStats = GameStats(),
    val lastCapturedAtMillis: Long = 0L
) {
    val currentPlayer: PlayerConfig?
        get() = players.getOrNull(activePlayerIndex)
}
