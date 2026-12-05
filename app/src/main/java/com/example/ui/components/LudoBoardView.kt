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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.LudoBoardGeometry
import com.example.model.PlayerColor
import com.example.model.TokenState
import com.example.ui.theme.BoardCellLight
import com.example.ui.theme.BoardCellStroke
import com.example.ui.theme.BoardFrameWood
import com.example.ui.theme.GoldBright
import com.example.ui.theme.SafeStarIcon
import com.example.ui.theme.SafeStarTint
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun LudoBoardView(
    tokens: List<TokenState>,
    activePlayer: PlayerColor?,
    movableTokenKeys: Set<Pair<PlayerColor, Int>>,
    onTokenClick: (TokenState) -> Unit,
    modifier: Modifier = Modifier,
    frameColor: Color = BoardFrameWood
) {
    val boardDescription = stringResource(R.string.cd_board)
    val infiniteTransition = rememberInfiniteTransition(label = "board_pulse")
    val pulseProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_progress"
    )

    // Group tokens sharing a cell so stacked tokens render cleanly side-by-side
    val groupedOffsets = remember(tokens) { computeClusteredTokenPositions(tokens) }

    Surface(
        modifier = modifier
            .aspectRatio(1f)
            .shadow(10.dp, RoundedCornerShape(18.dp))
            .semantics { contentDescription = boardDescription }
            .testTag("ludo_board"),
        shape = RoundedCornerShape(18.dp),
        color = frameColor
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(6.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(BoardCellLight)
        ) {
            val boardWidthPx = with(LocalDensity.current) { maxWidth.toPx() }
            val cellSizePx = boardWidthPx / LudoBoardGeometry.GRID_SIZE

            Canvas(modifier = Modifier.fillMaxSize()) {
                val cell = size.width / LudoBoardGeometry.GRID_SIZE

                // 1. Base white cells across 15x15
                drawRect(color = BoardCellLight, size = size)

                // 2. Draw safe star track squares & start squares
                LudoBoardGeometry.STAR_TRACK_INDICES.forEach { idx ->
                    val c = LudoBoardGeometry.MAIN_TRACK[idx]
                    drawRect(
                        color = SafeStarTint,
                        topLeft = Offset(c.col * cell, c.row * cell),
                        size = Size(cell, cell)
                    )
                    drawStar(
                        center = Offset((c.col + 0.5f) * cell, (c.row + 0.5f) * cell),
                        outerRadius = cell * 0.34f,
                        innerRadius = cell * 0.15f,
                        color = SafeStarIcon
                    )
                }

                // 3. Start squares (colored + directional arrow)
                LudoBoardGeometry.START_TRACK_INDICES.forEach { (player, idx) ->
                    val c = LudoBoardGeometry.MAIN_TRACK[idx]
                    drawRect(
                        color = player.primaryColor(),
                        topLeft = Offset(c.col * cell, c.row * cell),
                        size = Size(cell, cell)
                    )
                    drawStar(
                        center = Offset((c.col + 0.5f) * cell, (c.row + 0.5f) * cell),
                        outerRadius = cell * 0.30f,
                        innerRadius = cell * 0.14f,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }

                // 4. Home Stretch Colored Paths
                LudoBoardGeometry.HOME_STRETCH_CELLS.forEach { (player, cells) ->
                    cells.forEach { c ->
                        drawRect(
                            color = player.primaryColor(),
                            topLeft = Offset(c.col * cell, c.row * cell),
                            size = Size(cell, cell)
                        )
                    }
                }

                // 5. Grid strokes for track & stretch cells
                for (r in 0 until LudoBoardGeometry.GRID_SIZE) {
                    for (col in 0 until LudoBoardGeometry.GRID_SIZE) {
                        val inCorner = (r < 6 && col < 6) ||
                            (r < 6 && col > 8) ||
                            (r > 8 && col < 6) ||
                            (r > 8 && col > 8)
                        val inCenter = (r in 6..8 && col in 6..8)
                        if (!inCorner && !inCenter) {
                            drawRect(
                                color = BoardCellStroke,
                                topLeft = Offset(col * cell, r * cell),
                                size = Size(cell, cell),
                                style = Stroke(width = 1.2f)
                            )
                        }
                    }
                }

                // 6. Four 6x6 Home Yards
                drawHomeYard(
                    player = PlayerColor.RED,
                    topLeft = Offset(0f, 0f),
                    cell = cell,
                    isActive = activePlayer == PlayerColor.RED,
                    pulse = pulseProgress
                )
                drawHomeYard(
                    player = PlayerColor.GREEN,
                    topLeft = Offset(9 * cell, 0f),
                    cell = cell,
                    isActive = activePlayer == PlayerColor.GREEN,
                    pulse = pulseProgress
                )
                drawHomeYard(
                    player = PlayerColor.YELLOW,
                    topLeft = Offset(9 * cell, 9 * cell),
                    cell = cell,
                    isActive = activePlayer == PlayerColor.YELLOW,
                    pulse = pulseProgress
                )
                drawHomeYard(
                    player = PlayerColor.BLUE,
                    topLeft = Offset(0f, 9 * cell),
                    cell = cell,
                    isActive = activePlayer == PlayerColor.BLUE,
                    pulse = pulseProgress
                )

                // 7. Center 3x3 Home Goal (4 colored triangles)
                drawCenterHomeTriangles(cell)
            }

            // 8. Animated Tokens Overlay
            tokens.forEach { token ->
                val targetPos = groupedOffsets[Pair(token.owner, token.id)]
                    ?: TokenRenderSlot(
                        x = LudoBoardGeometry.baseCenterForToken(token).first,
                        y = LudoBoardGeometry.baseCenterForToken(token).second,
                        scale = 1f
                    )

                val animX by animateFloatAsState(
                    targetValue = targetPos.x,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "token_x_${token.owner}_${token.id}"
                )
                val animY by animateFloatAsState(
                    targetValue = targetPos.y,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "token_y_${token.owner}_${token.id}"
                )
                val animScale by animateFloatAsState(
                    targetValue = targetPos.scale,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                    label = "token_scale_${token.owner}_${token.id}"
                )

                val isMovable = Pair(token.owner, token.id) in movableTokenKeys
                val touchBoxSizePx = (cellSizePx * 1.45f).coerceAtLeast(with(LocalDensity.current) { 42.dp.toPx() })
                val tokenDiameterPx = cellSizePx * 0.78f * animScale

                val centerPxX = animX * cellSizePx
                val centerPxY = animY * cellSizePx

                val tokenDesc = "${token.owner.bengaliName()} #${token.id + 1}"

                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = (centerPxX - touchBoxSizePx / 2f).roundToInt(),
                                y = (centerPxY - touchBoxSizePx / 2f).roundToInt()
                            )
                        }
                        .size(with(LocalDensity.current) { touchBoxSizePx.toDp() })
                        .then(
                            if (isMovable) {
                                Modifier.clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { onTokenClick(token) }
                            } else Modifier
                        )
                        .semantics { contentDescription = tokenDesc }
                        .testTag("token_${token.owner.name.lowercase()}_${token.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    val tokenDp = with(LocalDensity.current) { tokenDiameterPx.toDp() }

                    // Pulsing ring when movable
                    if (isMovable) {
                        val ringScale = 1.22f + pulseProgress * 0.25f
                        Box(
                            modifier = Modifier
                                .size(tokenDp * ringScale)
                                .clip(CircleShape)
                                .background(GoldBright.copy(alpha = 0.55f - pulseProgress * 0.25f))
                        )
                    }

                    // Glossy Ludo Pawn Disc
                    Canvas(
                        modifier = Modifier.size(
                            if (isMovable) tokenDp * (1.06f + pulseProgress * 0.08f) else tokenDp
                        )
                    ) {
                        val r = size.minDimension / 2f
                        val center = Offset(size.width / 2f, size.height / 2f)

                        // Drop shadow
                        drawCircle(
                            color = Color.Black.copy(alpha = 0.28f),
                            radius = r,
                            center = center + Offset(0f, r * 0.14f)
                        )

                        // White outer rim
                        drawCircle(
                            color = if (isMovable) GoldBright else Color.White,
                            radius = r,
                            center = center
                        )

                        // Colored body gradient
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    token.owner.primaryColor().copy(alpha = 0.92f),
                                    token.owner.darkAccentColor()
                                ),
                                center = center - Offset(r * 0.25f, r * 0.25f),
                                radius = r * 1.15f
                            ),
                            radius = r * 0.84f,
                            center = center
                        )

                        // Inner glossy cap
                        drawCircle(
                            color = Color.White.copy(alpha = 0.30f),
                            radius = r * 0.42f,
                            center = center - Offset(r * 0.12f, r * 0.12f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.85f),
                            radius = r * 0.44f,
                            center = center,
                            style = Stroke(width = r * 0.12f)
                        )
                    }
                }
            }
        }
    }
}

private data class TokenRenderSlot(
    val x: Float,
    val y: Float,
    val scale: Float
)

private fun computeClusteredTokenPositions(tokens: List<TokenState>): Map<Pair<PlayerColor, Int>, TokenRenderSlot> {
    val result = mutableMapOf<Pair<PlayerColor, Int>, TokenRenderSlot>()

    // Yard and finished tokens already have dedicated non-overlapping coordinates
    val onTrackOrStretch = mutableListOf<TokenState>()
    tokens.forEach { token ->
        if (token.isInYard || token.isFinished) {
            val (x, y) = LudoBoardGeometry.baseCenterForToken(token)
            val scale = if (token.isFinished) 0.62f else 1.08f
            result[Pair(token.owner, token.id)] = TokenRenderSlot(x, y, scale)
        } else {
            onTrackOrStretch.add(token)
        }
    }

    // Group active track/stretch tokens by their board cell
    val grouped = onTrackOrStretch.groupBy { LudoBoardGeometry.cellForToken(it) }
    grouped.forEach { (cell, group) ->
        if (cell == null) return@forEach
        val cx = cell.col + 0.5f
        val cy = cell.row + 0.5f

        when (group.size) {
            1 -> {
                val t = group[0]
                result[Pair(t.owner, t.id)] = TokenRenderSlot(cx, cy, 1.0f)
            }
            2 -> {
                val offsets = listOf(Pair(-0.18f, -0.08f), Pair(0.18f, 0.08f))
                group.forEachIndexed { i, t ->
                    result[Pair(t.owner, t.id)] = TokenRenderSlot(
                        x = cx + offsets[i].first,
                        y = cy + offsets[i].second,
                        scale = 0.74f
                    )
                }
            }
            3 -> {
                val offsets = listOf(Pair(0f, -0.20f), Pair(-0.20f, 0.16f), Pair(0.20f, 0.16f))
                group.forEachIndexed { i, t ->
                    result[Pair(t.owner, t.id)] = TokenRenderSlot(
                        x = cx + offsets[i].first,
                        y = cy + offsets[i].second,
                        scale = 0.66f
                    )
                }
            }
            else -> {
                val offsets = listOf(
                    Pair(-0.19f, -0.19f),
                    Pair(0.19f, -0.19f),
                    Pair(-0.19f, 0.19f),
                    Pair(0.19f, 0.19f)
                )
                group.forEachIndexed { i, t ->
                    val off = offsets[i % offsets.size]
                    result[Pair(t.owner, t.id)] = TokenRenderSlot(
                        x = cx + off.first,
                        y = cy + off.second,
                        scale = 0.60f
                    )
                }
            }
        }
    }

    return result
}

private fun DrawScope.drawHomeYard(
    player: PlayerColor,
    topLeft: Offset,
    cell: Float,
    isActive: Boolean,
    pulse: Float
) {
    val yardSize = cell * 6f
    // Outer colored 6x6 block
    drawRect(
        color = player.primaryColor(),
        topLeft = topLeft,
        size = Size(yardSize, yardSize)
    )

    if (isActive) {
        drawRect(
            color = Color.White.copy(alpha = 0.22f + pulse * 0.25f),
            topLeft = topLeft,
            size = Size(yardSize, yardSize)
        )
    }

    drawRect(
        color = player.darkAccentColor(),
        topLeft = topLeft,
        size = Size(yardSize, yardSize),
        style = Stroke(width = 2.5f)
    )

    // Inner white rounded square (4x4 centered inside 6x6)
    val innerOffset = Offset(topLeft.x + cell, topLeft.y + cell)
    val innerSize = Size(cell * 4f, cell * 4f)
    drawRoundRect(
        color = Color.White,
        topLeft = innerOffset,
        size = innerSize,
        cornerRadius = CornerRadius(cell * 0.45f, cell * 0.45f)
    )

    // 4 recessed circular bases
    val slotCenters = LudoBoardGeometry.YARD_SLOT_CENTERS.getValue(player)
    slotCenters.forEach { (gx, gy) ->
        val center = Offset(gx * cell, gy * cell)
        drawCircle(
            color = player.lightTintColor(),
            radius = cell * 0.56f,
            center = center
        )
        drawCircle(
            color = player.primaryColor().copy(alpha = 0.65f),
            radius = cell * 0.56f,
            center = center,
            style = Stroke(width = 2.2f)
        )
    }
}

private fun DrawScope.drawCenterHomeTriangles(cell: Float) {
    val left = 6f * cell
    val top = 6f * cell
    val right = 9f * cell
    val bottom = 9f * cell
    val cx = 7.5f * cell
    val cy = 7.5f * cell

    // Red (Left)
    drawPath(
        path = Path().apply {
            moveTo(left, top)
            lineTo(cx, cy)
            lineTo(left, bottom)
            close()
        },
        color = PlayerColor.RED.primaryColor()
    )
    // Green (Top)
    drawPath(
        path = Path().apply {
            moveTo(left, top)
            lineTo(right, top)
            lineTo(cx, cy)
            close()
        },
        color = PlayerColor.GREEN.primaryColor()
    )
    // Yellow (Right)
    drawPath(
        path = Path().apply {
            moveTo(right, top)
            lineTo(right, bottom)
            lineTo(cx, cy)
            close()
        },
        color = PlayerColor.YELLOW.primaryColor()
    )
    // Blue (Bottom)
    drawPath(
        path = Path().apply {
            moveTo(left, bottom)
            lineTo(cx, cy)
            lineTo(right, bottom)
            close()
        },
        color = PlayerColor.BLUE.primaryColor()
    )

    // Borders for crisp separation
    drawLine(Color.White, Offset(left, top), Offset(right, bottom), strokeWidth = 2.5f)
    drawLine(Color.White, Offset(right, top), Offset(left, bottom), strokeWidth = 2.5f)
    drawRect(
        color = BoardCellStroke,
        topLeft = Offset(left, top),
        size = Size(cell * 3f, cell * 3f),
        style = Stroke(width = 2.2f)
    )

    // Small golden crown star in center
    drawCircle(color = Color.White, radius = cell * 0.34f, center = Offset(cx, cy))
    drawStar(
        center = Offset(cx, cy),
        outerRadius = cell * 0.24f,
        innerRadius = cell * 0.11f,
        color = GoldBright
    )
}

private fun DrawScope.drawStar(
    center: Offset,
    outerRadius: Float,
    innerRadius: Float,
    color: Color
) {
    val path = Path()
    val points = 5
    val angleStep = PI / points
    var angle = -PI / 2.0

    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + (cos(angle) * r).toFloat()
        val y = center.y + (sin(angle) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        angle += angleStep
    }
    path.close()
    drawPath(path = path, color = color)
}
