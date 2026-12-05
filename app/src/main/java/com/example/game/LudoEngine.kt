package com.example.game

import com.example.model.GameMode
import com.example.model.PlayerColor
import com.example.model.PlayerConfig
import com.example.model.TokenState

data class MoveOutcome(
    val updatedTokens: List<TokenState>,
    val movedToken: TokenState,
    val capturedTokens: List<TokenState>,
    val reachedHome: Boolean,
    val playerWon: Boolean,
    val grantsBonusTurn: Boolean
)

object LudoEngine {

    fun activePlayersFor(mode: GameMode, passAndPlayCount: Int): List<PlayerConfig> {
        return when (mode) {
            GameMode.VS_AI, GameMode.ONLINE, GameMode.TOURNAMENT -> listOf(
                PlayerConfig(PlayerColor.RED, isAi = false),
                PlayerConfig(PlayerColor.GREEN, isAi = true),
                PlayerConfig(PlayerColor.YELLOW, isAi = true),
                PlayerConfig(PlayerColor.BLUE, isAi = true)
            )
            GameMode.PASS_AND_PLAY -> when (passAndPlayCount.coerceIn(2, 4)) {
                2 -> listOf(
                    PlayerConfig(PlayerColor.RED, isAi = false),
                    PlayerConfig(PlayerColor.YELLOW, isAi = false)
                )
                3 -> listOf(
                    PlayerConfig(PlayerColor.RED, isAi = false),
                    PlayerConfig(PlayerColor.GREEN, isAi = false),
                    PlayerConfig(PlayerColor.YELLOW, isAi = false)
                )
                else -> listOf(
                    PlayerConfig(PlayerColor.RED, isAi = false),
                    PlayerConfig(PlayerColor.GREEN, isAi = false),
                    PlayerConfig(PlayerColor.YELLOW, isAi = false),
                    PlayerConfig(PlayerColor.BLUE, isAi = false)
                )
            }
        }
    }

    fun createInitialTokens(players: List<PlayerConfig>): List<TokenState> {
        return players.flatMap { player ->
            (0..3).map { tokenId ->
                TokenState(id = tokenId, owner = player.color, progress = -1)
            }
        }
    }

    fun isTokenMovable(token: TokenState, diceValue: Int): Boolean {
        if (diceValue !in 1..6) return false
        return when (token.progress) {
            -1 -> diceValue == 6
            in 0 until LudoBoardGeometry.HOME_FINISH_PROGRESS -> {
                token.progress + diceValue <= LudoBoardGeometry.HOME_FINISH_PROGRESS
            }
            else -> false
        }
    }

    fun movableTokensFor(
        tokens: List<TokenState>,
        player: PlayerColor,
        diceValue: Int
    ): List<TokenState> {
        return tokens.filter { it.owner == player && isTokenMovable(it, diceValue) }
    }

    fun targetProgress(currentProgress: Int, diceValue: Int): Int {
        return if (currentProgress == -1) 0 else currentProgress + diceValue
    }

    fun trackIndexFor(owner: PlayerColor, progress: Int): Int? {
        if (progress !in 0..50) return null
        return (owner.startTrackIndex + progress) % LudoBoardGeometry.MAIN_TRACK_LENGTH
    }

    fun isSafeTrackIndex(trackIndex: Int): Boolean {
        return trackIndex in LudoBoardGeometry.SAFE_TRACK_INDICES
    }

    fun resolveMove(
        tokens: List<TokenState>,
        movingToken: TokenState,
        diceValue: Int
    ): MoveOutcome {
        require(isTokenMovable(movingToken, diceValue)) {
            "Token ${movingToken.owner}#${movingToken.id} at progress ${movingToken.progress} cannot move by $diceValue"
        }

        val newProgress = targetProgress(movingToken.progress, diceValue)
        val landedTrackIndex = trackIndexFor(movingToken.owner, newProgress)
        val canCaptureHere = landedTrackIndex != null && !isSafeTrackIndex(landedTrackIndex)

        val captured = mutableListOf<TokenState>()
        val updated = tokens.map { token ->
            when {
                token.owner == movingToken.owner && token.id == movingToken.id -> {
                    token.copy(progress = newProgress)
                }
                canCaptureHere &&
                    token.owner != movingToken.owner &&
                    trackIndexFor(token.owner, token.progress) == landedTrackIndex -> {
                    captured.add(token)
                    token.copy(progress = -1)
                }
                else -> token
            }
        }

        val moved = updated.first { it.owner == movingToken.owner && it.id == movingToken.id }
        val reachedHome = newProgress == LudoBoardGeometry.HOME_FINISH_PROGRESS
        val playerWon = updated
            .filter { it.owner == movingToken.owner }
            .all { it.progress == LudoBoardGeometry.HOME_FINISH_PROGRESS }

        val grantsBonusTurn = !playerWon && (
            diceValue == 6 || captured.isNotEmpty() || reachedHome
            )

        return MoveOutcome(
            updatedTokens = updated,
            movedToken = moved,
            capturedTokens = captured,
            reachedHome = reachedHome,
            playerWon = playerWon,
            grantsBonusTurn = grantsBonusTurn
        )
    }

    /**
     * Tactical AI heuristic for choosing the best move among legal tokens.
     */
    fun chooseAiToken(
        tokens: List<TokenState>,
        aiPlayer: PlayerColor,
        diceValue: Int
    ): TokenState? {
        val movable = movableTokensFor(tokens, aiPlayer, diceValue)
        if (movable.isEmpty()) return null
        if (movable.size == 1) return movable.first()

        val activeOnBoardCount = tokens.count {
            it.owner == aiPlayer && it.progress in 0 until LudoBoardGeometry.HOME_FINISH_PROGRESS
        }

        return movable.maxByOrNull { token ->
            scoreMove(
                allTokens = tokens,
                token = token,
                diceValue = diceValue,
                activeOnBoardCount = activeOnBoardCount
            )
        }
    }

    private fun scoreMove(
        allTokens: List<TokenState>,
        token: TokenState,
        diceValue: Int,
        activeOnBoardCount: Int
    ): Int {
        var score = 0
        val nextProg = targetProgress(token.progress, diceValue)
        val currentTrackIdx = trackIndexFor(token.owner, token.progress)
        val nextTrackIdx = trackIndexFor(token.owner, nextProg)

        // 1. Exact home run finish
        if (nextProg == LudoBoardGeometry.HOME_FINISH_PROGRESS) {
            score += 1200
        }

        // 2. Capture opponent on a non-safe square
        if (nextTrackIdx != null && !isSafeTrackIndex(nextTrackIdx)) {
            val victims = allTokens.filter {
                it.owner != token.owner && trackIndexFor(it.owner, it.progress) == nextTrackIdx
            }
            if (victims.isNotEmpty()) {
                score += 850 + victims.maxOf { it.progress } * 4
            }
        }

        // 3. Bring a new token out of base on a 6
        if (token.isInYard && diceValue == 6) {
            score += if (activeOnBoardCount == 0) 600 else 340
        }

        // 4. Enter own safe home stretch
        if (token.progress <= 50 && nextProg in 51..55) {
            score += 280
        }

        // 5. Land on a safe square
        if (nextTrackIdx != null && isSafeTrackIndex(nextTrackIdx)) {
            score += 240
        }

        // 6. Escape threat if currently exposed
        if (currentTrackIdx != null && !isSafeTrackIndex(currentTrackIdx)) {
            val isThreatened = isSquareThreatened(allTokens, token.owner, currentTrackIdx)
            if (isThreatened) {
                score += 380
            }
        } else if (currentTrackIdx != null && isSafeTrackIndex(currentTrackIdx)) {
            // Slight penalty for leaving a safe square unless capturing or entering home stretch
            score -= 60
        }

        // 7. Prefer advancing further tokens slightly
        score += nextProg * 2
        return score
    }

    private fun isSquareThreatened(
        allTokens: List<TokenState>,
        owner: PlayerColor,
        targetTrackIdx: Int
    ): Boolean {
        return allTokens.any { other ->
            if (other.owner == owner) return@any false
            val otherIdx = trackIndexFor(other.owner, other.progress) ?: return@any false
            val distance = (targetTrackIdx - otherIdx + LudoBoardGeometry.MAIN_TRACK_LENGTH) %
                LudoBoardGeometry.MAIN_TRACK_LENGTH
            distance in 1..6
        }
    }
}
