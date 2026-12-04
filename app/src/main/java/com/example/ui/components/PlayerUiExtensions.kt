package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.model.PlayerColor
import com.example.model.PlayerConfig
import com.example.model.StatusBannerType
import com.example.ui.theme.LudoBlue
import com.example.ui.theme.LudoBlueDark
import com.example.ui.theme.LudoBlueLight
import com.example.ui.theme.LudoGreen
import com.example.ui.theme.LudoGreenDark
import com.example.ui.theme.LudoGreenLight
import com.example.ui.theme.LudoRed
import com.example.ui.theme.LudoRedDark
import com.example.ui.theme.LudoRedLight
import com.example.ui.theme.LudoYellow
import com.example.ui.theme.LudoYellowDark
import com.example.ui.theme.LudoYellowLight
import com.example.ui.theme.LudoYellowText

fun PlayerColor.primaryColor(): Color = when (this) {
    PlayerColor.RED -> LudoRed
    PlayerColor.GREEN -> LudoGreen
    PlayerColor.YELLOW -> LudoYellow
    PlayerColor.BLUE -> LudoBlue
}

fun PlayerColor.darkAccentColor(): Color = when (this) {
    PlayerColor.RED -> LudoRedDark
    PlayerColor.GREEN -> LudoGreenDark
    PlayerColor.YELLOW -> LudoYellowDark
    PlayerColor.BLUE -> LudoBlueDark
}

fun PlayerColor.lightTintColor(): Color = when (this) {
    PlayerColor.RED -> LudoRedLight
    PlayerColor.GREEN -> LudoGreenLight
    PlayerColor.YELLOW -> LudoYellowLight
    PlayerColor.BLUE -> LudoBlueLight
}

fun PlayerColor.onPrimaryColor(): Color = when (this) {
    PlayerColor.YELLOW -> LudoYellowText
    else -> Color.White
}

@Composable
fun PlayerColor.bengaliName(): String = when (this) {
    PlayerColor.RED -> stringResource(R.string.player_red)
    PlayerColor.GREEN -> stringResource(R.string.player_green)
    PlayerColor.YELLOW -> stringResource(R.string.player_yellow)
    PlayerColor.BLUE -> stringResource(R.string.player_blue)
}

@Composable
fun PlayerConfig.displayName(isVsAiMode: Boolean): String {
    val base = color.bengaliName()
    return when {
        !isVsAiMode -> base
        isAi -> "$base ${stringResource(R.string.player_ai_suffix)}"
        else -> "$base ${stringResource(R.string.player_you_suffix)}"
    }
}

@Composable
fun StatusBannerType.toBengaliMessage(): String = when (this) {
    StatusBannerType.GAME_STARTED -> stringResource(R.string.msg_game_started)
    StatusBannerType.ROLLED_SIX -> stringResource(R.string.msg_rolled_six)
    StatusBannerType.THREE_SIXES_FORFEIT -> stringResource(R.string.msg_three_sixes)
    StatusBannerType.CAPTURED_OPPONENT -> stringResource(R.string.msg_captured)
    StatusBannerType.TOKEN_HOME_RUN -> stringResource(R.string.msg_home_run)
    StatusBannerType.NO_VALID_MOVES -> stringResource(R.string.msg_no_moves)
    StatusBannerType.CHOOSE_TOKEN -> stringResource(R.string.choose_token)
    StatusBannerType.AI_THINKING -> stringResource(R.string.ai_thinking)
}
