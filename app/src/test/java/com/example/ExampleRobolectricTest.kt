package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.model.AppScreen
import com.example.model.GameMode
import com.example.model.PlayerColor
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
                val viewModel = LudoViewModel(diceRoller = { 6 }, enableDelays = false)
                viewModel.selectMode(GameMode.PASS_AND_PLAY)
                viewModel.selectPassPlayCount(2)
                viewModel.startGame()

                // First 6 -> Red selects yard token 0
                viewModel.onDiceClicked()
                advanceUntilIdle()
                val red0 = viewModel.uiState.value.tokens.first { it.owner == PlayerColor.RED && it.id == 0 }
                viewModel.onTokenClicked(red0)
                advanceUntilIdle()
                assertEquals(1, viewModel.uiState.value.consecutiveSixes)
                assertEquals(PlayerColor.RED, viewModel.uiState.value.currentPlayer?.color)

                // Second 6 -> Red moves token 0 forward 6
                viewModel.onDiceClicked()
                advanceUntilIdle()
                val red0Moved = viewModel.uiState.value.tokens.first { it.owner == PlayerColor.RED && it.id == 0 }
                viewModel.onTokenClicked(red0Moved)
                advanceUntilIdle()
                assertEquals(2, viewModel.uiState.value.consecutiveSixes)
                assertEquals(PlayerColor.RED, viewModel.uiState.value.currentPlayer?.color)

                // Third 6 -> Turn forfeited! Advances to Yellow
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
    fun `home screen mode selection and start game flow renders board`() {
        val viewModel = LudoViewModel(diceRoller = { 6 }, enableDelays = false)

        composeTestRule.setContent {
            LudoBanglaTheme {
                LudoApp(viewModel = viewModel)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("mode_pass_play_card").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("player_count_3").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("start_game_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertEquals(AppScreen.GAME, viewModel.uiState.value.currentScreen)
        assertEquals(3, viewModel.uiState.value.players.size)
        composeTestRule.onNodeWithTag("ludo_board").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dice_button").assertIsDisplayed()
    }
}
