package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.BengaliFormat
import com.example.model.GameMode
import com.example.model.LudoUiState
import com.example.model.PlayerColor
import com.example.model.PlayerConfig
import com.example.model.StatusBannerType
import com.example.model.TokenState
import com.example.model.TurnPhase
import com.example.ui.components.AnimatedDiceButton
import com.example.ui.components.LudoBoardView
import com.example.ui.components.bengaliName
import com.example.ui.components.darkAccentColor
import com.example.ui.components.displayName
import com.example.ui.components.lightTintColor
import com.example.ui.components.primaryColor
import com.example.ui.components.toBengaliMessage
import com.example.ui.theme.LudoRed

@Composable
fun GameScreen(
    uiState: LudoUiState,
    onRollDice: () -> Unit,
    onTokenClick: (TokenState) -> Unit,
    onToggleSound: () -> Unit,
    onOpenRules: () -> Unit,
    onRequestExit: () -> Unit,
    onConfirmExit: () -> Unit,
    onCancelExit: () -> Unit
) {
    BackHandler {
        onRequestExit()
    }

    val isVsAi = uiState.selectedMode == GameMode.VS_AI
    val currentPlayer = uiState.currentPlayer
    val activeColor = currentPlayer?.color ?: PlayerColor.RED
    val canHumanRoll = uiState.turnPhase == TurnPhase.WAITING_FOR_ROLL && currentPlayer?.isAi == false

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            val isWide = maxWidth > 680.dp

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
                        LudoBoardView(
                            tokens = uiState.tokens,
                            activePlayer = activeColor,
                            movableTokenKeys = uiState.movableTokenKeys,
                            onTokenClick = onTokenClick,
                            modifier = Modifier.padding(4.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .widthIn(min = 280.dp, max = 360.dp)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        TopGameHeader(
                            activePlayer = currentPlayer,
                            isVsAi = isVsAi,
                            soundEnabled = uiState.soundAndHapticsEnabled,
                            onBack = onRequestExit,
                            onToggleSound = onToggleSound,
                            onOpenRules = onOpenRules
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            PlayerPairRow(
                                leftColor = PlayerColor.RED,
                                rightColor = PlayerColor.GREEN,
                                uiState = uiState,
                                isVsAi = isVsAi
                            )
                            PlayerPairRow(
                                leftColor = PlayerColor.BLUE,
                                rightColor = PlayerColor.YELLOW,
                                uiState = uiState,
                                isVsAi = isVsAi
                            )
                        }

                        DiceControlDock(
                            uiState = uiState,
                            activeColor = activeColor,
                            canHumanRoll = canHumanRoll,
                            onRollDice = onRollDice
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    TopGameHeader(
                        activePlayer = currentPlayer,
                        isVsAi = isVsAi,
                        soundEnabled = uiState.soundAndHapticsEnabled,
                        onBack = onRequestExit,
                        onToggleSound = onToggleSound,
                        onOpenRules = onOpenRules
                    )

                    // Top row: Red (top-left) & Green (top-right)
                    PlayerPairRow(
                        leftColor = PlayerColor.RED,
                        rightColor = PlayerColor.GREEN,
                        uiState = uiState,
                        isVsAi = isVsAi,
                        modifier = Modifier.widthIn(max = 520.dp)
                    )

                    // Center 15x15 Board
                    Box(
                        modifier = Modifier
                            .weight(1f, fill = true)
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        LudoBoardView(
                            tokens = uiState.tokens,
                            activePlayer = activeColor,
                            movableTokenKeys = uiState.movableTokenKeys,
                            onTokenClick = onTokenClick
                        )
                    }

                    // Bottom row: Blue (bottom-left) & Yellow (bottom-right)
                    PlayerPairRow(
                        leftColor = PlayerColor.BLUE,
                        rightColor = PlayerColor.YELLOW,
                        uiState = uiState,
                        isVsAi = isVsAi,
                        modifier = Modifier.widthIn(max = 520.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Bottom Control Dock with Status Banner + Animated Dice
                    DiceControlDock(
                        uiState = uiState,
                        activeColor = activeColor,
                        canHumanRoll = canHumanRoll,
                        onRollDice = onRollDice,
                        modifier = Modifier.widthIn(max = 520.dp)
                    )
                }
            }
        }
    }

    if (uiState.showExitDialog) {
        AlertDialog(
            onDismissRequest = onCancelExit,
            title = {
                Text(
                    text = stringResource(R.string.exit_dialog_title),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.exit_dialog_message),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = onConfirmExit,
                    colors = ButtonDefaults.buttonColors(containerColor = LudoRed),
                    modifier = Modifier.testTag("confirm_exit_button")
                ) {
                    Text(stringResource(R.string.exit_confirm))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = onCancelExit,
                    modifier = Modifier.testTag("cancel_exit_button")
                ) {
                    Text(stringResource(R.string.exit_cancel))
                }
            }
        )
    }
}

@Composable
private fun TopGameHeader(
    activePlayer: PlayerConfig?,
    isVsAi: Boolean,
    soundEnabled: Boolean,
    onBack: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenRules: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("game_back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.cd_back)
            )
        }

        if (activePlayer != null) {
            Surface(
                shape = RoundedCornerShape(50),
                color = activePlayer.color.lightTintColor(),
                border = BorderStroke(1.5.dp, activePlayer.color.primaryColor())
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(activePlayer.color.primaryColor())
                    )
                    Text(
                        text = "${stringResource(R.string.turn_label)} ${activePlayer.displayName(isVsAi)}",
                        style = MaterialTheme.typography.titleSmall,
                        color = activePlayer.color.darkAccentColor(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("turn_indicator_text")
                    )
                }
            }
        }

        Row {
            IconButton(
                onClick = onToggleSound,
                modifier = Modifier.testTag("game_sound_toggle")
            ) {
                Icon(
                    imageVector = if (soundEnabled) {
                        Icons.AutoMirrored.Rounded.VolumeUp
                    } else {
                        Icons.AutoMirrored.Rounded.VolumeOff
                    },
                    contentDescription = stringResource(
                        if (soundEnabled) R.string.cd_sound_on else R.string.cd_sound_off
                    )
                )
            }
            IconButton(
                onClick = onOpenRules,
                modifier = Modifier.testTag("game_rules_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                    contentDescription = stringResource(R.string.cd_rules)
                )
            }
        }
    }
}

@Composable
private fun PlayerPairRow(
    leftColor: PlayerColor,
    rightColor: PlayerColor,
    uiState: LudoUiState,
    isVsAi: Boolean,
    modifier: Modifier = Modifier
) {
    val leftPlayer = uiState.players.find { it.color == leftColor }
    val rightPlayer = uiState.players.find { it.color == rightColor }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PlayerBadgeCard(
            color = leftColor,
            player = leftPlayer,
            isActive = uiState.currentPlayer?.color == leftColor,
            finishedCount = uiState.tokens.count { it.owner == leftColor && it.isFinished },
            isVsAi = isVsAi,
            modifier = Modifier.weight(1f)
        )
        PlayerBadgeCard(
            color = rightColor,
            player = rightPlayer,
            isActive = uiState.currentPlayer?.color == rightColor,
            finishedCount = uiState.tokens.count { it.owner == rightColor && it.isFinished },
            isVsAi = isVsAi,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PlayerBadgeCard(
    color: PlayerColor,
    player: PlayerConfig?,
    isActive: Boolean,
    finishedCount: Int,
    isVsAi: Boolean,
    modifier: Modifier = Modifier
) {
    val isParticipating = player != null
    val bgColor by animateColorAsState(
        targetValue = when {
            !isParticipating -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
            isActive -> color.lightTintColor()
            else -> MaterialTheme.colorScheme.surface
        },
        label = "player_card_bg"
    )

    Card(
        modifier = modifier.alpha(if (isParticipating) 1f else 0.35f),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(
            width = if (isActive) 2.dp else 1.dp,
            color = if (isActive) color.primaryColor() else MaterialTheme.colorScheme.outline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(color.primaryColor())
                )
                Text(
                    text = player?.displayName(isVsAi) ?: color.bengaliName(),
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isActive) color.darkAccentColor() else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isParticipating) {
                Text(
                    text = stringResource(
                        R.string.home_count_format,
                        BengaliFormat.toBengaliDigits(finishedCount)
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isActive) color.darkAccentColor() else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DiceControlDock(
    uiState: LudoUiState,
    activeColor: PlayerColor,
    canHumanRoll: Boolean,
    onRollDice: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusPrompt = when {
        uiState.turnPhase == TurnPhase.ROLLING_DICE -> stringResource(R.string.rolling_dice)
        uiState.turnPhase == TurnPhase.WAITING_FOR_ROLL && uiState.currentPlayer?.isAi == false ->
            stringResource(R.string.tap_to_roll)
        else -> uiState.bannerType.toBengaliMessage()
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, activeColor.primaryColor().copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AnimatedContent(
                    targetState = statusPrompt,
                    label = "status_banner_text"
                ) { message ->
                    Text(
                        text = message,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (uiState.bannerType == StatusBannerType.THREE_SIXES_FORFEIT) {
                            LudoRed
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.testTag("game_status_message")
                    )
                }

                if (canHumanRoll) {
                    Text(
                        text = "${uiState.currentPlayer?.color?.bengaliName().orEmpty()} • ${stringResource(R.string.tap_to_roll)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = activeColor.darkAccentColor()
                    )
                }
            }

            AnimatedDiceButton(
                diceValue = uiState.diceDisplayValue,
                isRolling = uiState.turnPhase == TurnPhase.ROLLING_DICE,
                canRoll = canHumanRoll,
                activeColor = activeColor,
                consecutiveSixes = uiState.consecutiveSixes,
                hapticsEnabled = uiState.soundAndHapticsEnabled,
                onRollClick = onRollDice
            )
        }
    }
}
