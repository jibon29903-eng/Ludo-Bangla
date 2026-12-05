package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.BengaliFormat
import com.example.game.KingCatalog
import com.example.model.GameMode
import com.example.model.LudoUiState
import com.example.model.OnlineSeatProfile
import com.example.model.PlayerColor
import com.example.model.PlayerConfig
import com.example.model.StatusBannerType
import com.example.model.TokenState
import com.example.model.TurnPhase
import com.example.ui.components.CountryFlagBadge
import com.example.ui.components.LudoBoardView
import com.example.ui.components.SeatAvatar
import com.example.ui.components.SinglePlayerDice
import com.example.ui.components.VoiceWaveformIndicator
import com.example.ui.components.bengaliName
import com.example.ui.components.darkAccentColor
import com.example.ui.components.displayName
import com.example.ui.components.lightTintColor
import com.example.ui.components.primaryColor
import com.example.ui.components.toBengaliMessage
import com.example.ui.theme.BoardFrameWood
import com.example.ui.theme.KingBlueCard
import com.example.ui.theme.KingBlueMid
import com.example.ui.theme.KingBlueTop
import com.example.ui.theme.KingEmerald
import com.example.ui.theme.KingGoldBright
import com.example.ui.theme.LudoRed

@Composable
fun GameScreen(
    uiState: LudoUiState,
    onRollPlayerDice: (PlayerColor) -> Unit,
    onTokenClick: (TokenState) -> Unit,
    onToggleSound: () -> Unit,
    onOpenRules: () -> Unit,
    onToggleMyMic: () -> Unit,
    onToggleMuteAllVoice: () -> Unit,
    onSendVoiceReaction: (String) -> Unit,
    onRequestExit: () -> Unit,
    onConfirmExit: () -> Unit,
    onCancelExit: () -> Unit
) {
    BackHandler {
        onRequestExit()
    }

    val isOnline = uiState.selectedMode == GameMode.ONLINE
    val isVsAi = uiState.selectedMode == GameMode.VS_AI || isOnline || uiState.selectedMode == GameMode.TOURNAMENT
    val currentPlayer = uiState.currentPlayer
    val activeColor = currentPlayer?.color ?: PlayerColor.RED
    val canHumanRoll = uiState.turnPhase == TurnPhase.WAITING_FOR_ROLL && currentPlayer?.isAi == false

    val boardFrameColor = when (uiState.wallet.equippedBoardId) {
        "board_royal" -> Color(0xFF0E3A8A)
        "board_emerald" -> Color(0xFF0E5E3A)
        else -> BoardFrameWood
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = if (isOnline) KingBlueTop else MaterialTheme.colorScheme.background
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isOnline) {
                        Modifier.background(Brush.verticalGradient(listOf(KingBlueTop, KingBlueMid)))
                    } else Modifier
                )
                .padding(innerPadding)
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            val isWide = maxWidth > 680.dp

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CornerDicePairRow(
                            leftColor = PlayerColor.RED,
                            rightColor = PlayerColor.GREEN,
                            uiState = uiState,
                            activeColor = activeColor,
                            canHumanRoll = canHumanRoll,
                            onRollPlayerDice = onRollPlayerDice,
                            modifier = Modifier.widthIn(max = 540.dp)
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f, fill = true)
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            LudoBoardView(
                                tokens = uiState.tokens,
                                activePlayer = activeColor,
                                movableTokenKeys = uiState.movableTokenKeys,
                                onTokenClick = onTokenClick,
                                frameColor = boardFrameColor
                            )
                        }

                        CornerDicePairRow(
                            leftColor = PlayerColor.BLUE,
                            rightColor = PlayerColor.YELLOW,
                            uiState = uiState,
                            activeColor = activeColor,
                            canHumanRoll = canHumanRoll,
                            onRollPlayerDice = onRollPlayerDice,
                            modifier = Modifier.widthIn(max = 540.dp)
                        )
                    }

                    Column(
                        modifier = Modifier
                            .widthIn(min = 290.dp, max = 370.dp)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        TopGameHeader(
                            uiState = uiState,
                            activePlayer = currentPlayer,
                            isVsAi = isVsAi,
                            isOnline = isOnline,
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
                                isVsAi = isVsAi,
                                isOnline = isOnline
                            )
                            PlayerPairRow(
                                leftColor = PlayerColor.BLUE,
                                rightColor = PlayerColor.YELLOW,
                                uiState = uiState,
                                isVsAi = isVsAi,
                                isOnline = isOnline
                            )
                        }

                        if (isOnline) {
                            OnlineVoiceControlBar(
                                uiState = uiState,
                                onToggleMyMic = onToggleMyMic,
                                onToggleMuteAll = onToggleMuteAllVoice,
                                onSendReaction = onSendVoiceReaction
                            )
                        }

                        DiceControlDock(
                            uiState = uiState,
                            activeColor = activeColor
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
                        uiState = uiState,
                        activePlayer = currentPlayer,
                        isVsAi = isVsAi,
                        isOnline = isOnline,
                        soundEnabled = uiState.soundAndHapticsEnabled,
                        onBack = onRequestExit,
                        onToggleSound = onToggleSound,
                        onOpenRules = onOpenRules
                    )

                    PlayerPairRow(
                        leftColor = PlayerColor.RED,
                        rightColor = PlayerColor.GREEN,
                        uiState = uiState,
                        isVsAi = isVsAi,
                        isOnline = isOnline,
                        modifier = Modifier.widthIn(max = 540.dp)
                    )

                    CornerDicePairRow(
                        leftColor = PlayerColor.RED,
                        rightColor = PlayerColor.GREEN,
                        uiState = uiState,
                        activeColor = activeColor,
                        canHumanRoll = canHumanRoll,
                        onRollPlayerDice = onRollPlayerDice,
                        modifier = Modifier.widthIn(max = 540.dp)
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f, fill = true)
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        LudoBoardView(
                            tokens = uiState.tokens,
                            activePlayer = activeColor,
                            movableTokenKeys = uiState.movableTokenKeys,
                            onTokenClick = onTokenClick,
                            frameColor = boardFrameColor
                        )
                    }

                    CornerDicePairRow(
                        leftColor = PlayerColor.BLUE,
                        rightColor = PlayerColor.YELLOW,
                        uiState = uiState,
                        activeColor = activeColor,
                        canHumanRoll = canHumanRoll,
                        onRollPlayerDice = onRollPlayerDice,
                        modifier = Modifier.widthIn(max = 540.dp)
                    )

                    PlayerPairRow(
                        leftColor = PlayerColor.BLUE,
                        rightColor = PlayerColor.YELLOW,
                        uiState = uiState,
                        isVsAi = isVsAi,
                        isOnline = isOnline,
                        modifier = Modifier.widthIn(max = 540.dp)
                    )

                    if (isOnline) {
                        Spacer(modifier = Modifier.height(4.dp))
                        OnlineVoiceControlBar(
                            uiState = uiState,
                            onToggleMyMic = onToggleMyMic,
                            onToggleMuteAll = onToggleMuteAllVoice,
                            onSendReaction = onSendVoiceReaction,
                            modifier = Modifier.widthIn(max = 540.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    DiceControlDock(
                        uiState = uiState,
                        activeColor = activeColor,
                        modifier = Modifier.widthIn(max = 540.dp)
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
    uiState: LudoUiState,
    activePlayer: PlayerConfig?,
    isVsAi: Boolean,
    isOnline: Boolean,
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
                contentDescription = stringResource(R.string.cd_back),
                tint = if (isOnline) Color.White else MaterialTheme.colorScheme.onBackground
            )
        }

        if (isOnline) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFF072058),
                border = BorderStroke(1.dp, KingEmerald)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(KingEmerald)
                    )
                    Text(
                        text = stringResource(
                            R.string.online_players_badge,
                            BengaliFormat.toBengaliDigits(uiState.onlinePlayerCount)
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFA7F3D0),
                        modifier = Modifier.testTag("online_table_badge")
                    )
                }
            }
        } else if (activePlayer != null) {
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
                    imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    contentDescription = stringResource(if (soundEnabled) R.string.cd_sound_on else R.string.cd_sound_off),
                    tint = if (isOnline) Color.White else MaterialTheme.colorScheme.onBackground
                )
            }
            IconButton(
                onClick = onOpenRules,
                modifier = Modifier.testTag("game_rules_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                    contentDescription = stringResource(R.string.cd_rules),
                    tint = if (isOnline) Color.White else MaterialTheme.colorScheme.onBackground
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
    isOnline: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (isOnline) {
            val leftSeat = uiState.onlineSeats.find { it.color == leftColor }
            val rightSeat = uiState.onlineSeats.find { it.color == rightColor }
            OnlineSeatCard(
                seat = leftSeat,
                isActive = uiState.currentPlayer?.color == leftColor,
                finishedCount = uiState.tokens.count { it.owner == leftColor && it.isFinished },
                muteAll = uiState.muteAllVoice,
                modifier = Modifier.weight(1f)
            )
            OnlineSeatCard(
                seat = rightSeat,
                isActive = uiState.currentPlayer?.color == rightColor,
                finishedCount = uiState.tokens.count { it.owner == rightColor && it.isFinished },
                muteAll = uiState.muteAllVoice,
                modifier = Modifier.weight(1f)
            )
        } else {
            val leftPlayer = uiState.players.find { it.color == leftColor }
            val rightPlayer = uiState.players.find { it.color == rightColor }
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
}

@Composable
private fun OnlineSeatCard(
    seat: OnlineSeatProfile?,
    isActive: Boolean,
    finishedCount: Int,
    muteAll: Boolean,
    modifier: Modifier = Modifier
) {
    if (seat == null) return
    val effectiveMic = seat.micEnabled && (seat.isHuman || !muteAll)
    val effectiveSpeaking = seat.isSpeaking && effectiveMic

    Card(
        modifier = modifier.testTag("online_seat_${seat.color.name.lowercase()}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) seat.color.primaryColor().copy(alpha = 0.28f) else KingBlueCard.copy(alpha = 0.92f)
        ),
        border = BorderStroke(
            width = if (isActive) 2.dp else 1.dp,
            color = if (isActive) KingGoldBright else seat.color.primaryColor().copy(alpha = 0.7f)
        )
    ) {
        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SeatAvatar(
                    seed = seat.avatarSeed,
                    isHuman = seat.isHuman,
                    size = 32.dp,
                    borderColor = seat.color.primaryColor()
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = seat.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        CountryFlagBadge(seat.country)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Lv.${BengaliFormat.toBengaliDigits(seat.level)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = KingGoldBright
                        )
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = null,
                            tint = KingGoldBright,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = BengaliFormat.toBengaliDigits(seat.coins),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 1
                        )
                    }
                }
                VoiceWaveformIndicator(
                    isSpeaking = effectiveSpeaking,
                    micEnabled = effectiveMic
                )
            }

            if (seat.chatBubble != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = KingGoldBright,
                    modifier = Modifier.padding(top = 3.dp)
                ) {
                    Text(
                        text = seat.chatBubble,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF2B1B00),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun OnlineVoiceControlBar(
    uiState: LudoUiState,
    onToggleMyMic: () -> Unit,
    onToggleMuteAll: () -> Unit,
    onSendReaction: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val myMicOn = uiState.onlineSeats.find { it.isHuman }?.micEnabled ?: true

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        AssistChip(
            onClick = onToggleMyMic,
            leadingIcon = {
                Icon(
                    imageVector = if (myMicOn) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                    contentDescription = null,
                    tint = if (myMicOn) KingEmerald else LudoRed,
                    modifier = Modifier.size(16.dp)
                )
            },
            label = {
                Text(
                    text = stringResource(if (myMicOn) R.string.voice_chat_on else R.string.voice_chat_muted),
                    color = Color.White
                )
            },
            colors = AssistChipDefaults.assistChipColors(containerColor = KingBlueCard),
            border = BorderStroke(1.dp, if (myMicOn) KingEmerald else LudoRed),
            modifier = Modifier.testTag("voice_my_mic_button")
        )

        AssistChip(
            onClick = onToggleMuteAll,
            leadingIcon = {
                Icon(
                    imageVector = if (uiState.muteAllVoice) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = KingGoldBright,
                    modifier = Modifier.size(16.dp)
                )
            },
            label = {
                Text(
                    text = stringResource(R.string.voice_mute_all),
                    color = Color.White
                )
            },
            colors = AssistChipDefaults.assistChipColors(
                containerColor = if (uiState.muteAllVoice) LudoRed.copy(alpha = 0.55f) else KingBlueCard
            ),
            border = BorderStroke(1.dp, KingGoldBright.copy(alpha = 0.6f)),
            modifier = Modifier.testTag("voice_mute_all_button")
        )

        KingCatalog.QUICK_VOICE_REACTIONS.forEach { phrase ->
            AssistChip(
                onClick = { onSendReaction(phrase) },
                label = { Text(phrase, color = Color.White) },
                colors = AssistChipDefaults.assistChipColors(containerColor = Color(0xFF103B8E)),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
            )
        }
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
private fun CornerDicePairRow(
    leftColor: PlayerColor,
    rightColor: PlayerColor,
    uiState: LudoUiState,
    activeColor: PlayerColor,
    canHumanRoll: Boolean,
    onRollPlayerDice: (PlayerColor) -> Unit,
    modifier: Modifier = Modifier
) {
    val isRolling = uiState.turnPhase == TurnPhase.ROLLING_DICE
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            SinglePlayerDice(
                color = leftColor,
                players = uiState.players,
                activeColor = activeColor,
                diceValue = uiState.diceByPlayer[leftColor] ?: 1,
                isRolling = isRolling,
                canHumanRoll = canHumanRoll,
                hapticsEnabled = uiState.soundAndHapticsEnabled,
                onRollPlayerDice = onRollPlayerDice
            )
        }
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            SinglePlayerDice(
                color = rightColor,
                players = uiState.players,
                activeColor = activeColor,
                diceValue = uiState.diceByPlayer[rightColor] ?: 1,
                isRolling = isRolling,
                canHumanRoll = canHumanRoll,
                hapticsEnabled = uiState.soundAndHapticsEnabled,
                onRollPlayerDice = onRollPlayerDice
            )
        }
    }
}

@Composable
private fun DiceControlDock(
    uiState: LudoUiState,
    activeColor: PlayerColor,
    modifier: Modifier = Modifier
) {
    val isVsAi = uiState.selectedMode == GameMode.VS_AI ||
        uiState.selectedMode == GameMode.ONLINE ||
        uiState.selectedMode == GameMode.TOURNAMENT

    val statusPrompt = when {
        uiState.turnPhase == TurnPhase.ROLLING_DICE -> stringResource(R.string.rolling_dice)
        uiState.turnPhase == TurnPhase.WAITING_FOR_ROLL && uiState.currentPlayer?.isAi == false ->
            stringResource(R.string.tap_to_roll)
        else -> uiState.bannerType.toBengaliMessage()
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, activeColor.primaryColor().copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            AnimatedContent(
                targetState = statusPrompt,
                label = "status_banner_text",
                modifier = Modifier.weight(1f)
            ) { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (uiState.bannerType == StatusBannerType.THREE_SIXES_FORFEIT) {
                        LudoRed
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("game_status_message")
                )
            }

            uiState.currentPlayer?.let { player ->
                Text(
                    text = "${stringResource(R.string.turn_label)} ${player.displayName(isVsAi)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = activeColor.darkAccentColor(),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("dock_turn_label")
                )
            }
        }
    }
}
