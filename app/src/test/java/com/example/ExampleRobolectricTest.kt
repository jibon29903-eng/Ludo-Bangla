package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.InMemoryWalletStore
import com.example.data.WalletSnapshot
import com.example.game.KingCatalog
import com.example.model.AppScreen
import com.example.model.GameMode
import com.example.model.PlayerColor
import com.example.model.TurnPhase
import com.example.ui.theme.LudoBanglaTheme
import com.example.viewmodel.LudoViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `app name in strings is Bengali Ludo Bangla`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("লুডো বাংলা", appName)
    }

    @Test
    fun `three consecutive sixes forfeits turn and advances to next player`() {
        val testDispatcher = StandardTestDispatcher()
        Dispatchers.setMain(testDispatcher)
        try {
            runTest(testDispatcher) {
                val viewModel = LudoViewModel(
                    walletStore = InMemoryWalletStore(),
                    diceRoller = { 6 },
                    enableDelays = false
                )
                viewModel.selectMode(GameMode.PASS_AND_PLAY)
                viewModel.selectPassPlayCount(2)
                viewModel.startGame()

                viewModel.onDiceClicked()
                advanceUntilIdle()
                val red0 = viewModel.uiState.value.tokens.first { it.owner == PlayerColor.RED && it.id == 0 }
                viewModel.onTokenClicked(red0)
                advanceUntilIdle()
                assertEquals(1, viewModel.uiState.value.consecutiveSixes)
                assertEquals(PlayerColor.RED, viewModel.uiState.value.currentPlayer?.color)

                viewModel.onDiceClicked()
                advanceUntilIdle()
                val red0Moved = viewModel.uiState.value.tokens.first { it.owner == PlayerColor.RED && it.id == 0 }
                viewModel.onTokenClicked(red0Moved)
                advanceUntilIdle()
                assertEquals(2, viewModel.uiState.value.consecutiveSixes)
                assertEquals(PlayerColor.RED, viewModel.uiState.value.currentPlayer?.color)

                viewModel.onDiceClicked()
                advanceUntilIdle()
                assertEquals(PlayerColor.YELLOW, viewModel.uiState.value.currentPlayer?.color)
                assertEquals(0, viewModel.uiState.value.consecutiveSixes)
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `wallet daily claim, spin wheel, and store purchase update coins and gems`() {
        val testDispatcher = StandardTestDispatcher()
        Dispatchers.setMain(testDispatcher)
        try {
            runTest(testDispatcher) {
                val walletStore = InMemoryWalletStore(WalletSnapshot(coins = 10050, gems = 50, freeSpinsAvailable = 1))
                val viewModel = LudoViewModel(
                    walletStore = walletStore,
                    diceRoller = { 6 },
                    enableDelays = false,
                    currentEpochDayProvider = { 20000L }
                )
                advanceUntilIdle()

                assertTrue(viewModel.canClaimDailyToday())
                viewModel.claimDailyReward()
                advanceUntilIdle()
                assertFalse(viewModel.canClaimDailyToday())
                assertEquals(10550, viewModel.uiState.value.wallet.coins)
                assertEquals(55, viewModel.uiState.value.wallet.gems)

                val royalBoard = KingCatalog.STORE_ITEMS.first { it.id == "board_royal" }
                viewModel.buyOrEquipItem(royalBoard)
                advanceUntilIdle()
                assertEquals(10550 - 1200, viewModel.uiState.value.wallet.coins)
                assertEquals("board_royal", viewModel.uiState.value.wallet.equippedBoardId)
            }
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun `ludo king home screen opens pass n play and launches 15x15 board`() {
        val viewModel = LudoViewModel(walletStore = InMemoryWalletStore(), diceRoller = { 6 }, enableDelays = false)

        composeTestRule.setContent {
            LudoBanglaTheme {
                LudoApp(viewModel = viewModel)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("btn_pass_play").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("player_count_3").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("start_game_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals(AppScreen.GAME, viewModel.uiState.value.currentScreen)
        assertEquals(3, viewModel.uiState.value.players.size)
        composeTestRule.onNodeWithTag("ludo_board").assertIsDisplayed()
        composeTestRule.onNodeWithTag("game_status_message").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dock_turn_label").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dice_red").assertIsDisplayed().assertIsEnabled()
        composeTestRule.onNodeWithTag("dice_green").assertIsDisplayed().assertIsNotEnabled()
        composeTestRule.onNodeWithTag("dice_blue").assertIsDisplayed().assertIsNotEnabled()
        composeTestRule.onNodeWithTag("dice_yellow").assertIsDisplayed().assertIsNotEnabled()
    }

    @Test
    fun `four corner dice only enable active player dice and ignore inactive taps`() {
        val viewModel = LudoViewModel(walletStore = InMemoryWalletStore(), diceRoller = { 3 }, enableDelays = false)

        composeTestRule.setContent {
            LudoBanglaTheme {
                LudoApp(viewModel = viewModel)
            }
        }
        composeTestRule.waitForIdle()

        // Start 2-player Pass & Play (Red vs Yellow)
        composeTestRule.onNodeWithTag("btn_pass_play").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("player_count_2").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("start_game_button").performClick()
        composeTestRule.waitForIdle()

        // Tapping dimmed Green dice does nothing
        viewModel.onPlayerDiceClicked(PlayerColor.GREEN)
        composeTestRule.waitForIdle()
        assertEquals(PlayerColor.RED, viewModel.uiState.value.currentPlayer?.color)
        assertEquals(TurnPhase.WAITING_FOR_ROLL, viewModel.uiState.value.turnPhase)

        // Tapping active Red dice rolls a 3 (no tokens out -> auto advances to Yellow)
        composeTestRule.onNodeWithTag("dice_red").performClick()
        composeTestRule.waitForIdle()

        assertEquals(PlayerColor.YELLOW, viewModel.uiState.value.currentPlayer?.color)
        composeTestRule.onNodeWithTag("dice_red").assertIsNotEnabled()
        composeTestRule.onNodeWithTag("dice_yellow").assertIsEnabled()
    }

    @Test
    fun `ludo king home opens play online table with voice chat mic toggle`() {
        val viewModel = LudoViewModel(walletStore = InMemoryWalletStore(), diceRoller = { 4 }, enableDelays = false)

        composeTestRule.setContent {
            LudoBanglaTheme {
                LudoApp(viewModel = viewModel)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("btn_play_online").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("online_join_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals(AppScreen.GAME, viewModel.uiState.value.currentScreen)
        assertEquals(GameMode.ONLINE, viewModel.uiState.value.selectedMode)
        composeTestRule.onNodeWithTag("online_table_badge").assertIsDisplayed()
        composeTestRule.onNodeWithTag("voice_my_mic_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertFalse(viewModel.uiState.value.onlineSeats.first { it.isHuman }.micEnabled)
    }

    @Test
    fun `ludo king home opens snakes and ladders 10x10 board and tournament screen`() {
        val viewModel = LudoViewModel(walletStore = InMemoryWalletStore(), diceRoller = { 4 }, enableDelays = false)

        composeTestRule.setContent {
            LudoBanglaTheme {
                LudoApp(viewModel = viewModel)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("btn_snakes_ladders").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(AppScreen.SNAKES_LADDERS, viewModel.uiState.value.currentScreen)
        composeTestRule.onNodeWithTag("snakes_board").assertIsDisplayed()

        composeTestRule.onNodeWithTag("snakes_back_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(AppScreen.HOME, viewModel.uiState.value.currentScreen)

        composeTestRule.onNodeWithTag("btn_tournament").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertEquals(AppScreen.TOURNAMENT, viewModel.uiState.value.currentScreen)
        composeTestRule.onNodeWithTag("tournament_play_button").assertIsDisplayed()
    }
}
