package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.BengaliFormat
import com.example.model.GameMode
import com.example.model.LudoUiState
import com.example.model.PlayerColor
import com.example.ui.components.bengaliName
import com.example.ui.components.darkAccentColor
import com.example.ui.components.lightTintColor
import com.example.ui.components.primaryColor
import com.example.ui.theme.GoldBright
import com.example.ui.theme.LudoBlue
import com.example.ui.theme.LudoGreen
import com.example.ui.theme.LudoRed
import com.example.ui.theme.LudoYellow
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun WinScreen(
    uiState: LudoUiState,
    onPlayAgain: () -> Unit,
    onMainMenu: () -> Unit
) {
    BackHandler {
        onMainMenu()
    }

    val winnerColor = uiState.winner ?: PlayerColor.RED
    val winnerPlayer = uiState.players.find { it.color == winnerColor }
    val isVsAi = uiState.selectedMode == GameMode.VS_AI

    val subtitleRes = when {
        isVsAi && winnerPlayer?.isAi == false -> R.string.win_subtitle_human
        isVsAi && winnerPlayer?.isAi == true -> R.string.win_subtitle_ai
        else -> R.string.win_subtitle_pass
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ConfettiOverlay(modifier = Modifier.fillMaxSize())

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = winnerColor.lightTintColor(),
                        border = BorderStroke(1.5.dp, winnerColor.primaryColor())
                    ) {
                        Text(
                            text = stringResource(R.string.win_congrats),
                            style = MaterialTheme.typography.titleMedium,
                            color = winnerColor.darkAccentColor(),
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                        )
                    }

                    Card(
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_win_trophy),
                            contentDescription = stringResource(R.string.cd_trophy),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(24.dp))
                        )
                    }

                    Text(
                        text = stringResource(R.string.win_title_format, winnerColor.bengaliName()),
                        style = MaterialTheme.typography.headlineMedium,
                        color = winnerColor.darkAccentColor(),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("win_title_text")
                    )

                    Text(
                        text = stringResource(subtitleRes),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    if (uiState.lastWinCoinsAwarded > 0 || uiState.lastWinGemsAwarded > 0) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFFFF3CD),
                            border = BorderStroke(1.5.dp, GoldBright)
                        ) {
                            Text(
                                text = "পুরস্কার অর্জিত: +${BengaliFormat.toBengaliDigits(uiState.lastWinCoinsAwarded)} কয়েন • +${BengaliFormat.toBengaliDigits(uiState.lastWinGemsAwarded)} রত্ন",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF4A3200),
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }

                    // Match stats row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatCard(
                            label = stringResource(R.string.stat_turns),
                            value = BengaliFormat.toBengaliDigits(uiState.stats.totalTurns),
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            label = stringResource(R.string.stat_captures),
                            value = BengaliFormat.toBengaliDigits(
                                uiState.stats.capturesByPlayer[winnerColor] ?: 0
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        StatCard(
                            label = stringResource(R.string.stat_sixes),
                            value = BengaliFormat.toBengaliDigits(
                                uiState.stats.sixesByPlayer[winnerColor] ?: 0
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Button(
                        onClick = onPlayAgain,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("play_again_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = winnerColor.primaryColor(),
                            contentColor = if (winnerColor == PlayerColor.YELLOW) Color(0xFF2D1E00) else Color.White
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Replay,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.btn_play_again),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    OutlinedButton(
                        onClick = onMainMenu,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("main_menu_button"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.btn_main_menu),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

private data class ConfettiParticle(
    val xFraction: Float,
    val initialYFraction: Float,
    val speed: Float,
    val radius: Float,
    val color: Color,
    val phase: Float
)

@Composable
private fun ConfettiOverlay(modifier: Modifier = Modifier) {
    val colors = listOf(LudoRed, LudoGreen, LudoYellow, LudoBlue, GoldBright)
    val particles = remember {
        val rng = Random(42)
        List(32) {
            ConfettiParticle(
                xFraction = rng.nextFloat(),
                initialYFraction = rng.nextFloat(),
                speed = 0.5f + rng.nextFloat() * 0.7f,
                radius = 5f + rng.nextFloat() * 7f,
                color = colors[it % colors.size],
                phase = rng.nextFloat() * 6.28f
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "confetti")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti_fall"
    )

    Canvas(modifier = modifier) {
        particles.forEach { p ->
            val yFrac = (p.initialYFraction + progress * p.speed) % 1f
            val sway = sin(progress * 6.28f + p.phase) * 18f
            drawCircle(
                color = p.color.copy(alpha = 0.55f),
                radius = p.radius,
                center = Offset(
                    x = p.xFraction * size.width + sway,
                    y = yFrac * size.height
                )
            )
        }
    }
}
