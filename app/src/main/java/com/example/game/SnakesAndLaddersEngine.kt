package com.example.game

data class SnakesMoveResult(
    val intermediateSquare: Int,
    val finalSquare: Int,
    val climbedLadderFrom: Int? = null,
    val bittenBySnakeFrom: Int? = null,
    val overshot: Boolean = false,
    val wonGame: Boolean = false,
    val grantsBonusTurn: Boolean = false
)

object SnakesAndLaddersEngine {

    const val BOARD_SIZE = 10
    const val WIN_SQUARE = 100

    /**
     * Classic non-overlapping Ladders: bottom -> top
     */
    val LADDERS: Map<Int, Int> = mapOf(
        4 to 25,
        13 to 46,
        33 to 49,
        42 to 63,
        50 to 69,
        62 to 81,
        74 to 92
    )

    /**
     * Classic non-overlapping Snakes: head -> tail
     */
    val SNAKES: Map<Int, Int> = mapOf(
        27 to 5,
        40 to 3,
        43 to 18,
        54 to 31,
        66 to 45,
        76 to 58,
        89 to 53,
        99 to 41
    )

    /**
     * Returns (row, col) in 0..9 for square 1..100 in classic boustrophedon order.
     */
    fun cellForSquare(square: Int): Pair<Int, Int> {
        val clamped = square.coerceIn(1, WIN_SQUARE)
        val zeroBased = clamped - 1
        val rowFromBottom = zeroBased / BOARD_SIZE
        val row = (BOARD_SIZE - 1) - rowFromBottom
        val colInRow = zeroBased % BOARD_SIZE
        val col = if (rowFromBottom % 2 == 0) colInRow else (BOARD_SIZE - 1) - colInRow
        return Pair(row, col)
    }

    /**
     * Returns (centerX, centerY) in [0f..10f] grid units for square 1..100.
     * Square 0 (off-board start) sits just below square 1.
     */
    fun centerForSquare(square: Int): Pair<Float, Float> {
        if (square <= 0) return Pair(0.5f, 9.65f)
        val (row, col) = cellForSquare(square)
        return Pair(col + 0.5f, row + 0.5f)
    }

    fun resolveMove(currentSquare: Int, diceValue: Int): SnakesMoveResult {
        val candidate = currentSquare + diceValue
        if (candidate > WIN_SQUARE) {
            return SnakesMoveResult(
                intermediateSquare = currentSquare,
                finalSquare = currentSquare,
                overshot = true,
                wonGame = false,
                grantsBonusTurn = false
            )
        }

        val ladderTop = LADDERS[candidate]
        if (ladderTop != null) {
            return SnakesMoveResult(
                intermediateSquare = candidate,
                finalSquare = ladderTop,
                climbedLadderFrom = candidate,
                wonGame = ladderTop == WIN_SQUARE,
                grantsBonusTurn = diceValue == 6 && ladderTop != WIN_SQUARE
            )
        }

        val snakeTail = SNAKES[candidate]
        if (snakeTail != null) {
            return SnakesMoveResult(
                intermediateSquare = candidate,
                finalSquare = snakeTail,
                bittenBySnakeFrom = candidate,
                wonGame = false,
                grantsBonusTurn = diceValue == 6
            )
        }

        val won = candidate == WIN_SQUARE
        return SnakesMoveResult(
            intermediateSquare = candidate,
            finalSquare = candidate,
            wonGame = won,
            grantsBonusTurn = diceValue == 6 && !won
        )
    }
}
