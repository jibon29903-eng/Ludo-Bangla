package com.example.game

import com.example.model.PlayerColor
import com.example.model.TokenState

data class BoardCell(val row: Int, val col: Int)

object LudoBoardGeometry {

    const val GRID_SIZE = 15
    const val HOME_FINISH_PROGRESS = 56
    const val MAIN_TRACK_LENGTH = 52

    /**
     * Exact 52-square clockwise outer track starting from Red's start square (6, 1).
     */
    val MAIN_TRACK: List<BoardCell> = listOf(
        // 0..4: Red straight right
        BoardCell(6, 1), // 0: RED START (safe)
        BoardCell(6, 2), // 1
        BoardCell(6, 3), // 2
        BoardCell(6, 4), // 3
        BoardCell(6, 5), // 4
        // 5..10: Up left side of top arm
        BoardCell(5, 6), // 5
        BoardCell(4, 6), // 6
        BoardCell(3, 6), // 7
        BoardCell(2, 6), // 8: STAR SAFE
        BoardCell(1, 6), // 9
        BoardCell(0, 6), // 10
        // 11..12: Top turn
        BoardCell(0, 7), // 11
        BoardCell(0, 8), // 12
        // 13..17: Down right side of top arm
        BoardCell(1, 8), // 13: GREEN START (safe)
        BoardCell(2, 8), // 14
        BoardCell(3, 8), // 15
        BoardCell(4, 8), // 16
        BoardCell(5, 8), // 17
        // 18..23: Right top side of right arm
        BoardCell(6, 9), // 18
        BoardCell(6, 10), // 19
        BoardCell(6, 11), // 20
        BoardCell(6, 12), // 21: STAR SAFE
        BoardCell(6, 13), // 22
        BoardCell(6, 14), // 23
        // 24..25: Right turn
        BoardCell(7, 14), // 24
        BoardCell(8, 14), // 25
        // 26..30: Left bottom side of right arm
        BoardCell(8, 13), // 26: YELLOW START (safe)
        BoardCell(8, 12), // 27
        BoardCell(8, 11), // 28
        BoardCell(8, 10), // 29
        BoardCell(8, 9), // 30
        // 31..36: Down right side of bottom arm
        BoardCell(9, 8), // 31
        BoardCell(10, 8), // 32
        BoardCell(11, 8), // 33
        BoardCell(12, 8), // 34: STAR SAFE
        BoardCell(13, 8), // 35
        BoardCell(14, 8), // 36
        // 37..38: Bottom turn
        BoardCell(14, 7), // 37
        BoardCell(14, 6), // 38
        // 39..43: Up left side of bottom arm
        BoardCell(13, 6), // 39: BLUE START (safe)
        BoardCell(12, 6), // 40
        BoardCell(11, 6), // 41
        BoardCell(10, 6), // 42
        BoardCell(9, 6), // 43
        // 44..49: Left bottom side of left arm
        BoardCell(8, 5), // 44
        BoardCell(8, 4), // 45
        BoardCell(8, 3), // 46
        BoardCell(8, 2), // 47: STAR SAFE
        BoardCell(8, 1), // 48
        BoardCell(8, 0), // 49
        // 50..51: Left turn
        BoardCell(7, 0), // 50
        BoardCell(6, 0) // 51
    )

    val STAR_TRACK_INDICES: Set<Int> = setOf(8, 21, 34, 47)

    val START_TRACK_INDICES: Map<PlayerColor, Int> = mapOf(
        PlayerColor.RED to 0,
        PlayerColor.GREEN to 13,
        PlayerColor.YELLOW to 26,
        PlayerColor.BLUE to 39
    )

    val SAFE_TRACK_INDICES: Set<Int> = STAR_TRACK_INDICES + START_TRACK_INDICES.values

    val HOME_STRETCH_CELLS: Map<PlayerColor, List<BoardCell>> = mapOf(
        PlayerColor.RED to listOf(
            BoardCell(7, 1), BoardCell(7, 2), BoardCell(7, 3), BoardCell(7, 4), BoardCell(7, 5)
        ),
        PlayerColor.GREEN to listOf(
            BoardCell(1, 7), BoardCell(2, 7), BoardCell(3, 7), BoardCell(4, 7), BoardCell(5, 7)
        ),
        PlayerColor.YELLOW to listOf(
            BoardCell(7, 13), BoardCell(7, 12), BoardCell(7, 11), BoardCell(7, 10), BoardCell(7, 9)
        ),
        PlayerColor.BLUE to listOf(
            BoardCell(13, 7), BoardCell(12, 7), BoardCell(11, 7), BoardCell(10, 7), BoardCell(9, 7)
        )
    )

    /**
     * Exact center positions in grid coordinates (0f..15f) for the 4 token slots inside each 6x6 home yard.
     */
    val YARD_SLOT_CENTERS: Map<PlayerColor, List<Pair<Float, Float>>> = mapOf(
        PlayerColor.RED to listOf(
            Pair(2.0f, 2.0f), Pair(4.0f, 2.0f), Pair(2.0f, 4.0f), Pair(4.0f, 4.0f)
        ),
        PlayerColor.GREEN to listOf(
            Pair(11.0f, 2.0f), Pair(13.0f, 2.0f), Pair(11.0f, 4.0f), Pair(13.0f, 4.0f)
        ),
        PlayerColor.YELLOW to listOf(
            Pair(11.0f, 11.0f), Pair(13.0f, 11.0f), Pair(11.0f, 13.0f), Pair(13.0f, 13.0f)
        ),
        PlayerColor.BLUE to listOf(
            Pair(2.0f, 11.0f), Pair(4.0f, 11.0f), Pair(2.0f, 13.0f), Pair(4.0f, 13.0f)
        )
    )

    /**
     * Positions inside each player's triangular home goal inside the 3x3 center box (cols 6..9, rows 6..9).
     */
    val HOME_FINISH_CENTERS: Map<PlayerColor, List<Pair<Float, Float>>> = mapOf(
        PlayerColor.RED to listOf(
            Pair(6.48f, 7.18f), Pair(6.48f, 7.82f), Pair(6.85f, 7.50f), Pair(6.32f, 7.50f)
        ),
        PlayerColor.GREEN to listOf(
            Pair(7.18f, 6.48f), Pair(7.82f, 6.48f), Pair(7.50f, 6.85f), Pair(7.50f, 6.32f)
        ),
        PlayerColor.YELLOW to listOf(
            Pair(8.52f, 7.18f), Pair(8.52f, 7.82f), Pair(8.15f, 7.50f), Pair(8.68f, 7.50f)
        ),
        PlayerColor.BLUE to listOf(
            Pair(7.18f, 8.52f), Pair(7.82f, 8.52f), Pair(7.50f, 8.15f), Pair(7.50f, 8.68f)
        )
    )

    fun cellForToken(token: TokenState): BoardCell? {
        return when (token.progress) {
            in 0..50 -> {
                val trackIndex = (token.owner.startTrackIndex + token.progress) % MAIN_TRACK_LENGTH
                MAIN_TRACK[trackIndex]
            }
            in 51..55 -> {
                HOME_STRETCH_CELLS[token.owner]?.getOrNull(token.progress - 51)
            }
            else -> null
        }
    }

    /**
     * Returns (xCol, yRow) in [0f..15f] grid units for rendering any token.
     */
    fun baseCenterForToken(token: TokenState): Pair<Float, Float> {
        return when (token.progress) {
            -1 -> YARD_SLOT_CENTERS.getValue(token.owner)[token.id]
            HOME_FINISH_PROGRESS -> HOME_FINISH_CENTERS.getValue(token.owner)[token.id]
            else -> {
                val cell = cellForToken(token) ?: BoardCell(7, 7)
                Pair(cell.col + 0.5f, cell.row + 0.5f)
            }
        }
    }
}
