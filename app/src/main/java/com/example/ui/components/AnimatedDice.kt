package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.BengaliFormat
import com.example.model.PlayerColor
import com.example.model.PlayerConfig
import com.example.ui.theme.DeepIndigo
import com.example.ui.theme.GoldBright
import com.example.ui.theme.KingGoldBright

@Composable
fun FourPlayerDiceBar(
    players: List<PlayerConfig>,
    activeColor: PlayerColor,
    diceByPlayer: Map<PlayerColor, Int>,
    isRolling: Boolean,
    canHumanRoll: Boolean,
    hapticsEnabled: Boolean,
    onRollPlayerDice: (PlayerColor) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val diceOrder = listOf(PlayerColor.RED, PlayerColor.GREEN, PlayerColor.BLUE, PlayerColor.YELLOW)

    val infiniteTransition = rememberInfiniteTransition(label = "four_dice_pulse")
    val activePulse by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(
            animation = tween(620, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "active_dice_pulse"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("four_dice_bar"),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        diceOrder.forEach { color ->
            val isParticipating = players.any { it.color == color }
            val isActiveTurn = isParticipating && color == activeColor
            val isRollingThis = isActiveTurn && isRolling
            val canRollThis = isActiveTurn && canHumanRoll
            val value = diceByPlayer[color] ?: 1

            val rollRotation by animateFloatAsState(
                targetValue = if (isRollingThis) 360f else 0f,
                animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
                label = "dice_rot_${color.name}"
            )
            val scale by animateFloatAsState(
                targetValue = when {
                    isRollingThis -> 1.14f
                    canRollThis -> activePulse
                    isActiveTurn -> 1.04f
                    else -> 0.88f
                },
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "dice_scale_${color.name}"
            )

            val alpha = when {
                isActiveTurn -> 1f
                isParticipating -> 0.38f
                else -> 0.22f
            }

            val diceDesc = "${color.bengaliName()} ${stringResource(R.string.cd_dice)}"

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier.alpha(alpha)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(60.dp)
                ) {
                    if (isActiveTurn) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .scale(if (canRollThis) activePulse else 1.02f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (canRollThis) KingGoldBright.copy(alpha = 0.55f)
                                    else color.primaryColor().copy(alpha = 0.30f)
                                )
                        )
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(50.dp)
                            .scale(scale)
                            .rotate(rollRotation)
                            .shadow(if (isActiveTurn) 8.dp else 2.dp, RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp))
                            .background(color.primaryColor())
                            .border(
                                width = if (isActiveTurn) 2.5.dp else 1.2.dp,
                                color = if (isActiveTurn) KingGoldBright else Color.White.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable(enabled = canRollThis) {
                                if (hapticsEnabled) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                                onRollPlayerDice(color)
                            }
                            .semantics { contentDescription = diceDesc }
                            .testTag("dice_${color.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        DicePipsCanvas(
                            value = value,
                            pipColor = color.onPrimaryColor(),
                            modifier = Modifier
                                .size(38.dp)
                                .padding(3.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isActiveTurn) color.lightTintColor() else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(
                        width = if (isActiveTurn) 1.2.dp else 0.6.dp,
                        color = if (isActiveTurn) color.primaryColor() else MaterialTheme.colorScheme.outline
                    )
                ) {
                    Text(
                        text = "${color.bengaliName()} • ${BengaliFormat.toBengaliDigits(value)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isActiveTurn) color.darkAccentColor() else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AnimatedDiceButton(
    diceValue: Int,
    isRolling: Boolean,
    canRoll: Boolean,
    activeColor: PlayerColor,
    consecutiveSixes: Int,
    hapticsEnabled: Boolean,
    onRollClick: () -> Unit,
    modifier: Modifier = Modifier,
    diceSurfaceColor: Color = Color(0xFFFFFDF7)
) {
    val haptic = LocalHapticFeedback.current
    val diceCd = stringResource(R.string.cd_dice)

    val infiniteTransition = rememberInfiniteTransition(label = "dice_idle")
    val idlePulse by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dice_pulse"
    )

    val rollRotation by animateFloatAsState(
        targetValue = if (isRolling) 360f else 0f,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "dice_rotation"
    )

    val scale by animateFloatAsState(
        targetValue = when {
            isRolling -> 1.12f
            canRoll -> idlePulse
            else -> 0.96f
        },
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "dice_scale"
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(68.dp)
                .scale(scale)
                .rotate(rollRotation)
                .shadow(if (canRoll) 10.dp else 4.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(diceSurfaceColor)
                .border(
                    width = if (canRoll) 3.dp else 2.dp,
                    color = if (canRoll) activeColor.primaryColor() else activeColor.primaryColor().copy(alpha = 0.45f),
                    shape = RoundedCornerShape(16.dp)
                )
                .clickable(enabled = canRoll) {
                    if (hapticsEnabled) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    onRollClick()
                }
                .semantics { contentDescription = diceCd }
                .testTag("dice_button"),
            contentAlignment = Alignment.Center
        ) {
            DicePipsCanvas(
                value = diceValue,
                pipColor = if (diceValue == 6) activeColor.primaryColor() else DeepIndigo,
                modifier = Modifier
                    .size(50.dp)
                    .padding(4.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = activeColor.lightTintColor(),
                border = BorderStroke(1.dp, activeColor.primaryColor().copy(alpha = 0.4f))
            ) {
                Text(
                    text = BengaliFormat.toBengaliDigits(diceValue),
                    style = MaterialTheme.typography.titleLarge,
                    color = activeColor.darkAccentColor(),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            if (consecutiveSixes > 0) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(3) { idx ->
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (idx < consecutiveSixes) GoldBright
                                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DicePipsCanvas(
    value: Int,
    pipColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val r = size.minDimension * 0.115f

        val left = w * 0.22f
        val midX = w * 0.50f
        val right = w * 0.78f
        val top = h * 0.22f
        val midY = h * 0.50f
        val bottom = h * 0.78f

        val pips = when (value) {
            1 -> listOf(Offset(midX, midY))
            2 -> listOf(Offset(left, top), Offset(right, bottom))
            3 -> listOf(Offset(left, top), Offset(midX, midY), Offset(right, bottom))
            4 -> listOf(Offset(left, top), Offset(right, top), Offset(left, bottom), Offset(right, bottom))
            5 -> listOf(Offset(left, top), Offset(right, top), Offset(midX, midY), Offset(left, bottom), Offset(right, bottom))
            else -> listOf(
                Offset(left, top), Offset(right, top),
                Offset(left, midY), Offset(right, midY),
                Offset(left, bottom), Offset(right, bottom)
            )
        }

        pips.forEach { pos ->
            drawCircle(color = pipColor, radius = r, center = pos)
        }
    }
}
