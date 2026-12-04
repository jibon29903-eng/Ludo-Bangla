package com.example

import com.example.game.BengaliFormat
import com.example.game.LudoBoardGeometry
import com.example.game.LudoEngine
import com.example.model.GameMode
import com.example.model.PlayerColor
import com.example.model.TokenState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class LudoEngineTest {

    @Test
    fun `main track has 52 unique adjacent squares in a closed loop`() {
        val track = LudoBoardGeometry.MAIN_TRACK
        assertEquals(52, track.size)
        assertEquals(52, track.toSet().size)

        var diagonalCorners = 0
        for (i in track.indices) {
            val current = track[i]
            val next = track[(i + 1) % track.size]
            val dr = abs(current.row - next.row)
            val dc = abs(current.col - next.col)
            assertTrue("Step $i -> ${(i + 1) % 52} must be adjacent", maxOf(dr, dc) == 1)
            if (dr == 1 && dc == 1) diagonalCorners++
        }
        assertEquals(4, diagonalCorners)
    }

    @Test
    fun `yard token only moves on rolling a 6`() {
        val token = TokenState(id = 0, owner = PlayerColor.RED, progress = -1)
        for (dice in 1..5) {
            assertFalse(LudoEngine.isTokenMovable(token, dice))
        }
        assertTrue(LudoEngine.isTokenMovable(token, 6))
    }

    @Test
    fun `landing on opponent on non-safe square captures and grants bonus turn`() {
        // Red at progress 4 -> track index 4; Green at progress 4 -> track index 17
        // Put Green at track index 6 (progress = 45? Wait: Green start = 13, (13 + 45) % 52 = 6)
        // Put Red at progress 2 (track index 2) and roll 4 -> lands on track index 6 (not safe!)
        val redToken = TokenState(id = 0, owner = PlayerColor.RED, progress = 2)
        val greenToken = TokenState(id = 0, owner = PlayerColor.GREEN, progress = 45)
        val allTokens = listOf(
            redToken,
            TokenState(1, PlayerColor.RED, -1),
            TokenState(2, PlayerColor.RED, -1),
            TokenState(3, PlayerColor.RED, -1),
            greenToken,
            TokenState(1, PlayerColor.GREEN, -1),
            TokenState(2, PlayerColor.GREEN, -1),
            TokenState(3, PlayerColor.GREEN, -1)
        )

        val outcome = LudoEngine.resolveMove(allTokens, redToken, diceValue = 4)
        assertEquals(1, outcome.capturedTokens.size)
        assertEquals(PlayerColor.GREEN, outcome.capturedTokens.first().owner)
        val updatedGreen = outcome.updatedTokens.first { it.owner == PlayerColor.GREEN && it.id == 0 }
        assertEquals(-1, updatedGreen.progress)
        assertTrue(outcome.grantsBonusTurn)
    }

    @Test
    fun `landing on opponent on safe star square does not capture`() {
        // Track index 8 is a Star safe square.
        // Red progress 8 -> track index 8. Green start = 13, (13 + 47) % 52 = 8.
        val redToken = TokenState(id = 0, owner = PlayerColor.RED, progress = 5)
        val greenToken = TokenState(id = 0, owner = PlayerColor.GREEN, progress = 47)
        val allTokens = listOf(redToken, greenToken)

        val outcome = LudoEngine.resolveMove(allTokens, redToken, diceValue = 3)
        assertTrue(outcome.capturedTokens.isEmpty())
        val updatedGreen = outcome.updatedTokens.first { it.owner == PlayerColor.GREEN }
        assertEquals(47, updatedGreen.progress)
        assertFalse(outcome.grantsBonusTurn)
    }

    @Test
    fun `exact roll required to reach home and win`() {
        val almostHome = TokenState(id = 3, owner = PlayerColor.RED, progress = 54)
        assertFalse(LudoEngine.isTokenMovable(almostHome, 3))
        assertTrue(LudoEngine.isTokenMovable(almostHome, 2))

        val tokens = listOf(
            TokenState(0, PlayerColor.RED, 56),
            TokenState(1, PlayerColor.RED, 56),
            TokenState(2, PlayerColor.RED, 56),
            almostHome
        )
        val outcome = LudoEngine.resolveMove(tokens, almostHome, diceValue = 2)
        assertTrue(outcome.reachedHome)
        assertTrue(outcome.playerWon)
        assertFalse(outcome.grantsBonusTurn)
    }

    @Test
    fun `active players configuration supports AI and 2-3-4 pass and play`() {
        val vsAi = LudoEngine.activePlayersFor(GameMode.VS_AI, 4)
        assertEquals(4, vsAi.size)
        assertFalse(vsAi[0].isAi)
        assertEquals(PlayerColor.RED, vsAi[0].color)
        assertTrue(vsAi.drop(1).all { it.isAi })

        val pass2 = LudoEngine.activePlayersFor(GameMode.PASS_AND_PLAY, 2)
        assertEquals(listOf(PlayerColor.RED, PlayerColor.YELLOW), pass2.map { it.color })

        val pass3 = LudoEngine.activePlayersFor(GameMode.PASS_AND_PLAY, 3)
        assertEquals(listOf(PlayerColor.RED, PlayerColor.GREEN, PlayerColor.YELLOW), pass3.map { it.color })
    }

    @Test
    fun `ai prioritizes winning home move`() {
        val finishable = TokenState(0, PlayerColor.GREEN, progress = 53)
        val other = TokenState(1, PlayerColor.GREEN, progress = 10)
        val choice = LudoEngine.chooseAiToken(listOf(finishable, other), PlayerColor.GREEN, diceValue = 3)
        assertNotNull(choice)
        assertEquals(0, choice?.id)
    }

    @Test
    fun `bengali digits formatter converts integers accurately`() {
        assertEquals("০", BengaliFormat.toBengaliDigits(0))
        assertEquals("৬", BengaliFormat.toBengaliDigits(6))
        assertEquals("৪২", BengaliFormat.toBengaliDigits(42))
    }
}
