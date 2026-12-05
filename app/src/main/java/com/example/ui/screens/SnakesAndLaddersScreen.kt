package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Replay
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.BengaliFormat
import com.example.game.SnakesAndLaddersEngine
import com.example.model.LudoUiState
import com.example.model.PlayerColor
import com.example.ui.components.AnimatedDiceButton
import com.example.ui.theme.KingBlueMid
import com.example.ui.theme.KingBlueTop
import com.example.ui.theme.KingEmerald
import com.example.ui.theme.KingGoldBright
import com.example.ui.theme.KingGoldDark
import com.example.ui.theme.LudoBlue
import com.example.ui.theme.LudoBlueDark
import com.example.ui.theme.LudoRed
import com.example.ui.theme.LudoRedDark
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun SnakesAndLaddersScreen(
    uiState: LudoUiState,
    onRollDice: () -> Unit,
    onPlayAgain: () -> Unit,
    onBackHome: () -> Unit
) {
    BackHandler {
        onBackHome()
    }

    val s = uiState.snakesState
    val boardCd = stringResource(R.string.cd_snakes_board)

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = KingBlueTop
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(KingBlueTop, KingBlueMid)))
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onBackHome,
                        modifier = Modifier.testTag("snakes_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = Color.White
                        )
                    }
                    Text(
                        text = stringResource(R.string.snakes_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = KingGoldBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(onClick = onPlayAgain) {
                        Icon(Icons.Rounded.Replay, contentDescription = null, tint = Color.White)
                    }
                }

                // Player vs Computer Status Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SnakesPlayerChip(
                        label = stringResource(R.string.snakes_you),
                        pos = s.humanPos,
                        color = LudoRed,
                        isActive = s.isHumanTurn && s.winnerIsHuman == null,
                        modifier = Modifier.weight(1f)
                    )
                    SnakesPlayerChip(
                        label = stringResource(R.string.snakes_cpu),
                        pos = s.cpuPos,
                        color = LudoBlue,
                        isActive = !s.isHumanTurn && s.winnerIsHuman == null,
                        modifier = Modifier.weight(1f)
                    )
                }

                // 10x10 Board
                Box(
                    modifier = Modifier
                        .weight(1f, fill = true)
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .shadow(10.dp, RoundedCornerShape(16.dp))
                            .semantics { contentDescription = boardCd }
                            .testTag("snakes_board"),
                        shape = RoundedCornerShape(16.dp),
                        color = KingGoldDark,
                        border = BorderStroke(3.dp, KingGoldBright)
                    ) {
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(5.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFFF8E7))
                        ) {
                            val boardPx = with(LocalDensity.current) { maxWidth.toPx() }
                            val cellPx = boardPx / SnakesAndLaddersEngine.BOARD_SIZE

                            // Grid cells & numbers
                            Column(modifier = Modifier.fillMaxSize()) {
                                for (row in 0 until SnakesAndLaddersEngine.BOARD_SIZE) {
                                    Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                        for (col in 0 until SnakesAndLaddersEngine.BOARD_SIZE) {
                                            val rowFromBottom = 9 - row
                                            val colInRow = if (rowFromBottom % 2 == 0) col else 9 - col
                                            val squareNum = rowFromBottom * 10 + colInRow + 1

                                            val tileBg = when {
                                                squareNum == 100 -> Color(0xFFFFD54F)
                                                squareNum in SnakesAndLaddersEngine.LADDERS -> Color(0xFFD1FAE5)
                                                squareNum in SnakesAndLaddersEngine.SNAKES -> Color(0xFFFFE4E6)
                                                (row + col) % 2 == 0 -> Color(0xFFFFFDF7)
                                                else -> Color(0xFFE3F2FD)
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxSize()
                                                    .background(tileBg),
                                                contentAlignment = Alignment.TopStart
                                            ) {
                                                Text(
                                                    text = BengaliFormat.toBengaliDigits(squareNum),
                                                    fontSize = 8.5.sp,
                                                    fontWeight = if (squareNum == 100) FontWeight.Bold else FontWeight.Medium,
                                                    color = Color(0xFF1F2937),
                                                    modifier = Modifier.padding(start = 2.dp, top = 1.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Snakes & Ladders Overlay Canvas
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val cell = size.width / SnakesAndLaddersEngine.BOARD_SIZE

                                // Grid lines
                                for (i in 1 until SnakesAndLaddersEngine.BOARD_SIZE) {
                                    val pos = i * cell
                                    drawLine(Color(0xFFD6C7A9), Offset(pos, 0f), Offset(pos, size.height), strokeWidth = 1f)
                                    drawLine(Color(0xFFD6C7A9), Offset(0f, pos), Offset(size.width, pos), strokeWidth = 1f)
                                }

                                // Draw Ladders
                                SnakesAndLaddersEngine.LADDERS.forEach { (fromSq, toSq) ->
                                    val (fx, fy) = SnakesAndLaddersEngine.centerForSquare(fromSq)
                                    val (tx, ty) = SnakesAndLaddersEngine.centerForSquare(toSq)
                                    drawLadder(
                                        start = Offset(fx * cell, fy * cell),
                                        end = Offset(tx * cell, ty * cell),
                                        cell = cell
                                    )
                                }

                                // Draw Snakes
                                val snakeColors = listOf(
                                    Color(0xFFD32F2F),
                                    Color(0xFF2E7D32),
                                    Color(0xFF7B1FA2),
                                    Color(0xFFEF6C00)
                                )
                                SnakesAndLaddersEngine.SNAKES.entries.forEachIndexed { idx, (headSq, tailSq) ->
                                    val (hx, hy) = SnakesAndLaddersEngine.centerForSquare(headSq)
                                    val (tx, ty) = SnakesAndLaddersEngine.centerForSquare(tailSq)
                                    drawSnake(
                                        head = Offset(hx * cell, hy * cell),
                                        tail = Offset(tx * cell, ty * cell),
                                        bodyColor = snakeColors[idx % snakeColors.size],
                                        cell = cell
                                    )
                                }
                            }

                            // Animated Human & CPU Tokens
                            val sameCell = s.humanPos == s.cpuPos && s.humanPos > 0
                            SnakesTokenMarker(
                                square = s.humanPos,
                                offsetX = if (sameCell) -0.18f else 0f,
                                cellPx = cellPx,
                                fillColor = LudoRed,
                                rimColor = LudoRedDark,
                                tag = "snakes_human_token"
                            )
                            SnakesTokenMarker(
                                square = s.cpuPos,
                                offsetX = if (sameCell) 0.18f else 0f,
                                cellPx = cellPx,
                                fillColor = LudoBlue,
                                rimColor = LudoBlueDark,
                                tag = "snakes_cpu_token"
                            )
                        }
                    }
                }

                // Bottom Control Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(2.dp, KingGoldBright)
                ) {
                    if (s.winnerIsHuman != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = s.statusMessage,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (s.winnerIsHuman) KingEmerald else LudoRed,
                                modifier = Modifier.testTag("snakes_win_text")
                            )
                            if (s.rewardEarned > 0) {
                                Text(
                                    text = stringResource(R.string.snakes_reward_format, BengaliFormat.toBengaliDigits(s.rewardEarned)) + " (+৩ রত্ন)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = KingGoldDark
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onPlayAgain,
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = KingEmerald)
                                ) {
                                    Text(stringResource(R.string.btn_play_again))
                                }
                                Button(
                                    onClick = onBackHome,
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = KingBlueMid)
                                ) {
                                    Text(stringResource(R.string.btn_main_menu))
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = s.statusMessage,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color(0xFF1E192B),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("snakes_status_text")
                                )
                                Text(
                                    text = if (s.isHumanTurn) "আপনার চাল — ছক্কায় ট্যাপ করুন" else "কম্পিউটার চালছে…",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (s.isHumanTurn) LudoRedDark else LudoBlueDark
                                )
                            }

                            AnimatedDiceButton(
                                diceValue = s.diceDisplayValue,
                                isRolling = s.isRolling,
                                canRoll = s.isHumanTurn && !s.isRolling && !s.isMoving,
                                activeColor = if (s.isHumanTurn) PlayerColor.RED else PlayerColor.BLUE,
                                consecutiveSixes = 0,
                                hapticsEnabled = uiState.soundAndHapticsEnabled,
                                onRollClick = onRollDice
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SnakesPlayerChip(
    label: String,
    pos: Int,
    color: Color,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (isActive) Color.White else Color(0xFF103B8E),
        border = BorderStroke(if (isActive) 2.dp else 1.dp, if (isActive) KingGoldBright else color)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(color))
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isActive) Color(0xFF1E192B) else Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = stringResource(R.string.snakes_pos_format, BengaliFormat.toBengaliDigits(pos)),
                style = MaterialTheme.typography.labelMedium,
                color = if (isActive) color else KingGoldBright
            )
        }
    }
}

@Composable
private fun SnakesTokenMarker(
    square: Int,
    offsetX: Float,
    cellPx: Float,
    fillColor: Color,
    rimColor: Color,
    tag: String
) {
    val target = SnakesAndLaddersEngine.centerForSquare(square)
    val animX by animateFloatAsState(
        targetValue = (target.first + offsetX).coerceIn(0.3f, 9.7f),
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "snakes_x_$tag"
    )
    val animY by animateFloatAsState(
        targetValue = target.second.coerceIn(0.3f, 9.7f),
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "snakes_y_$tag"
    )
    val diameterPx = cellPx * 0.62f
    val dpSize = with(LocalDensity.current) { diameterPx.toDp() }

    Canvas(
        modifier = Modifier
            .offset {
                IntOffset(
                    x = (animX * cellPx - diameterPx / 2f).roundToInt(),
                    y = (animY * cellPx - diameterPx / 2f).roundToInt()
                )
            }
            .size(dpSize)
            .testTag(tag)
    ) {
        val r = size.minDimension / 2f
        val c = Offset(size.width / 2f, size.height / 2f)
        drawCircle(Color.Black.copy(alpha = 0.25f), radius = r, center = c + Offset(0f, r * 0.15f))
        drawCircle(Color.White, radius = r, center = c)
        drawCircle(fillColor, radius = r * 0.80f, center = c)
        drawCircle(rimColor, radius = r * 0.80f, center = c, style = Stroke(width = 2f))
    }
}

private fun DrawScope.drawLadder(start: Offset, end: Offset, cell: Float) {
    val dx = end.x - start.x
    val dy = end.y - start.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val nx = -dy / len
    val ny = dx / len
    val halfWidth = cell * 0.16f

    val sLeft = Offset(start.x + nx * halfWidth, start.y + ny * halfWidth)
    val sRight = Offset(start.x - nx * halfWidth, start.y - ny * halfWidth)
    val eLeft = Offset(end.x + nx * halfWidth, end.y + ny * halfWidth)
    val eRight = Offset(end.x - nx * halfWidth, end.y - ny * halfWidth)

    val railColor = Color(0xFF8D4E1E)
    val railHighlight = Color(0xFFD9822B)

    drawLine(railColor, sLeft, eLeft, strokeWidth = 5f, cap = StrokeCap.Round)
    drawLine(railColor, sRight, eRight, strokeWidth = 5f, cap = StrokeCap.Round)

    val steps = (len / (cell * 0.42f)).toInt().coerceIn(3, 12)
    for (i in 1 until steps) {
        val t = i.toFloat() / steps
        val rStart = Offset(sLeft.x + (eLeft.x - sLeft.x) * t, sLeft.y + (eLeft.y - sLeft.y) * t)
        val rEnd = Offset(sRight.x + (eRight.x - sRight.x) * t, sRight.y + (eRight.y - sRight.y) * t)
        drawLine(railHighlight, rStart, rEnd, strokeWidth = 3.5f, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawSnake(head: Offset, tail: Offset, bodyColor: Color, cell: Float) {
    val dx = tail.x - head.x
    val dy = tail.y - head.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val nx = -dy / len
    val ny = dx / len
    val wave = cell * 0.52f

    val c1 = Offset(head.x + dx * 0.33f + nx * wave, head.y + dy * 0.33f + ny * wave)
    val c2 = Offset(head.x + dx * 0.67f - nx * wave, head.y + dy * 0.67f - ny * wave)

    val path = Path().apply {
        moveTo(head.x, head.y)
        cubicTo(c1.x, c1.y, c2.x, c2.y, tail.x, tail.y)
    }

    drawPath(
        path = path,
        color = bodyColor.copy(alpha = 0.88f),
        style = Stroke(width = cell * 0.22f, cap = StrokeCap.Round)
    )
    drawPath(
        path = path,
        color = Color.White.copy(alpha = 0.35f),
        style = Stroke(width = cell * 0.08f, cap = StrokeCap.Round)
    )

    // Snake head + eyes
    drawCircle(bodyColor, radius = cell * 0.22f, center = head)
    drawCircle(Color.White, radius = cell * 0.065f, center = head + Offset(-cell * 0.08f, -cell * 0.05f))
    drawCircle(Color.White, radius = cell * 0.065f, center = head + Offset(cell * 0.08f, -cell * 0.05f))
    drawCircle(Color.Black, radius = cell * 0.03f, center = head + Offset(-cell * 0.08f, -cell * 0.05f))
    drawCircle(Color.Black, radius = cell * 0.03f, center = head + Offset(cell * 0.08f, -cell * 0.05f))
}
