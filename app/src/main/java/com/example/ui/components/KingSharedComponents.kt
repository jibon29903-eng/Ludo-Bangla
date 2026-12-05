package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.WalletSnapshot
import com.example.game.BengaliFormat
import com.example.game.KingCatalog
import com.example.model.CountryCode
import com.example.model.LudoUiState
import com.example.ui.theme.KingBlueCard
import com.example.ui.theme.KingBlueMid
import com.example.ui.theme.KingBlueTop
import com.example.ui.theme.KingCyan
import com.example.ui.theme.KingEmerald
import com.example.ui.theme.KingGemCyan
import com.example.ui.theme.KingGoldBright
import com.example.ui.theme.KingGoldDark
import com.example.ui.theme.KingGoldMid
import com.example.ui.theme.KingOrange
import com.example.ui.theme.KingPurple
import com.example.ui.theme.LudoBlue
import com.example.ui.theme.LudoGreen
import com.example.ui.theme.LudoRed
import com.example.ui.theme.LudoYellow

@Composable
fun CountryFlagBadge(
    country: CountryCode,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .size(width = 22.dp, height = 15.dp)
            .clip(RoundedCornerShape(3.dp))
            .border(0.6.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(3.dp))
    ) {
        val w = size.width
        val h = size.height
        when (country) {
            CountryCode.BD -> {
                drawRect(Color(0xFF006A4E))
                drawCircle(Color(0xFFF42A41), radius = h * 0.30f, center = Offset(w * 0.45f, h * 0.5f))
            }
            CountryCode.IN -> {
                drawRect(Color(0xFFFF9933), size = Size(w, h / 3f))
                drawRect(Color.White, topLeft = Offset(0f, h / 3f), size = Size(w, h / 3f))
                drawRect(Color(0xFF138808), topLeft = Offset(0f, 2f * h / 3f), size = Size(w, h / 3f))
                drawCircle(Color(0xFF000080), radius = h * 0.13f, center = Offset(w / 2f, h / 2f), style = Stroke(width = 1.4f))
            }
            CountryCode.UK -> {
                drawRect(Color(0xFF012169))
                drawLine(Color.White, Offset(0f, 0f), Offset(w, h), strokeWidth = h * 0.22f)
                drawLine(Color.White, Offset(w, 0f), Offset(0f, h), strokeWidth = h * 0.22f)
                drawRect(Color.White, topLeft = Offset(w * 0.4f, 0f), size = Size(w * 0.2f, h))
                drawRect(Color.White, topLeft = Offset(0f, h * 0.38f), size = Size(w, h * 0.24f))
                drawRect(Color(0xFFC8102E), topLeft = Offset(w * 0.44f, 0f), size = Size(w * 0.12f, h))
                drawRect(Color(0xFFC8102E), topLeft = Offset(0f, h * 0.43f), size = Size(w, h * 0.14f))
            }
            CountryCode.SD -> {
                drawRect(Color(0xFFD21034), size = Size(w, h / 3f))
                drawRect(Color.White, topLeft = Offset(0f, h / 3f), size = Size(w, h / 3f))
                drawRect(Color.Black, topLeft = Offset(0f, 2f * h / 3f), size = Size(w, h / 3f))
                drawPath(
                    Path().apply {
                        moveTo(0f, 0f)
                        lineTo(w * 0.36f, h / 2f)
                        lineTo(0f, h)
                        close()
                    },
                    color = Color(0xFF007229)
                )
            }
            CountryCode.AL -> {
                drawRect(Color(0xFFE41E20))
                drawCircle(Color.Black, radius = h * 0.24f, center = Offset(w / 2f, h / 2f))
            }
            CountryCode.NG -> {
                drawRect(Color(0xFF008751), size = Size(w / 3f, h))
                drawRect(Color.White, topLeft = Offset(w / 3f, 0f), size = Size(w / 3f, h))
                drawRect(Color(0xFF008751), topLeft = Offset(2f * w / 3f, 0f), size = Size(w / 3f, h))
            }
        }
    }
}

@Composable
fun SeatAvatar(
    seed: Int,
    isHuman: Boolean,
    size: Dp = 42.dp,
    borderColor: Color = KingGoldBright
) {
    if (isHuman) {
        Image(
            painter = painterResource(id = R.drawable.img_avatar_player),
            contentDescription = stringResource(R.string.cd_profile),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .border(2.dp, borderColor, CircleShape)
        )
    } else if (seed % 2 == 1) {
        Image(
            painter = painterResource(id = R.drawable.img_avatar_challenger),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .border(2.dp, borderColor, CircleShape)
        )
    } else {
        val bgColors = listOf(KingPurple, KingCyan, KingOrange, KingEmerald)
        val shirtColors = listOf(Color(0xFF283593), Color(0xFF00695C), Color(0xFFC62828), Color(0xFF4A148C))
        val bg = bgColors[seed % bgColors.size]
        val shirt = shirtColors[seed % shirtColors.size]
        Canvas(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .border(2.dp, borderColor, CircleShape)
        ) {
            val w = this.size.width
            val h = this.size.height
            drawRect(bg)
            // Shoulders
            drawCircle(shirt, radius = w * 0.42f, center = Offset(w * 0.5f, h * 0.96f))
            // Face
            drawCircle(Color(0xFFF3C6A5), radius = w * 0.25f, center = Offset(w * 0.5f, h * 0.44f))
            // Hair cap
            drawArc(
                color = Color(0xFF23192D),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(w * 0.24f, h * 0.14f),
                size = Size(w * 0.52f, h * 0.36f)
            )
            // Eyes
            drawCircle(Color(0xFF1F1A24), radius = w * 0.032f, center = Offset(w * 0.42f, h * 0.43f))
            drawCircle(Color(0xFF1F1A24), radius = w * 0.032f, center = Offset(w * 0.58f, h * 0.43f))
        }
    }
}

@Composable
fun VoiceWaveformIndicator(
    isSpeaking: Boolean,
    micEnabled: Boolean,
    barColor: Color = KingGoldBright,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "voice_wave")
    val wave by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(320, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave_anim"
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(
            imageVector = if (micEnabled) Icons.Rounded.Mic else Icons.Rounded.MicOff,
            contentDescription = stringResource(R.string.cd_mic),
            tint = if (micEnabled) (if (isSpeaking) barColor else Color.White) else Color.White.copy(alpha = 0.5f),
            modifier = Modifier.size(14.dp)
        )
        if (micEnabled && isSpeaking) {
            val heights = listOf(wave, 1.15f - wave * 0.6f, wave * 0.9f)
            heights.forEach { frac ->
                Box(
                    modifier = Modifier
                        .width(2.5.dp)
                        .height((4 + frac * 9).dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(barColor)
                )
            }
        }
    }
}

@Composable
fun KingTopBar(
    wallet: WalletSnapshot,
    hasUnreadMail: Boolean,
    onProfileClick: () -> Unit,
    onCoinsClick: () -> Unit,
    onGemsClick: () -> Unit,
    onMailClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Player Avatar + Name + Level
        Surface(
            onClick = onProfileClick,
            shape = RoundedCornerShape(50),
            color = KingBlueCard.copy(alpha = 0.9f),
            border = BorderStroke(1.5.dp, KingGoldBright),
            modifier = Modifier.testTag("top_profile_button")
        ) {
            Row(
                modifier = Modifier.padding(start = 4.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SeatAvatar(seed = 0, isHuman = true, size = 34.dp, borderColor = KingGoldBright)
                Column {
                    Text(
                        text = wallet.playerName,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.level_format, BengaliFormat.toBengaliDigits(wallet.level)),
                        style = MaterialTheme.typography.labelMedium,
                        color = KingGoldBright
                    )
                }
            }
        }

        // Coins & Gems + Mail & Settings
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CurrencyPill(
                icon = Icons.Rounded.MonetizationOn,
                iconTint = KingGoldBright,
                amountText = BengaliFormat.toBengaliDigits(wallet.coins),
                onClick = onCoinsClick,
                modifier = Modifier.testTag("top_coins_pill")
            )

            CurrencyPill(
                icon = Icons.Rounded.Diamond,
                iconTint = KingGemCyan,
                amountText = BengaliFormat.toBengaliDigits(wallet.gems),
                onClick = onGemsClick,
                modifier = Modifier.testTag("top_gems_pill")
            )

            Box {
                IconButton(
                    onClick = onMailClick,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("top_mail_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Email,
                        contentDescription = stringResource(R.string.cd_mail),
                        tint = Color.White
                    )
                }
                if (hasUnreadMail) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(LudoRed)
                    )
                }
            }

            IconButton(
                onClick = onSettingsClick,
                modifier = Modifier
                    .size(38.dp)
                    .testTag("top_settings_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
private fun CurrencyPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    amountText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = Color(0xFF071F56),
        border = BorderStroke(1.2.dp, KingGoldMid.copy(alpha = 0.85f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = amountText,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                maxLines = 1
            )
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = KingGoldBright,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
fun KingModalsAndDialogs(
    uiState: LudoUiState,
    canClaimDaily: Boolean,
    onDismissOnlineLobby: () -> Unit,
    onSelectOnlineFee: (Int) -> Unit,
    onStartOnlineMatch: () -> Unit,
    onDismissFriendsSheet: () -> Unit,
    onRegenerateRoomCode: () -> Unit,
    onClaimInviteBonus: () -> Unit,
    onStartFriendsPassPlay: (Int) -> Unit,
    onDismissComputerSheet: () -> Unit,
    onStartComputerMatch: () -> Unit,
    onDismissPassPlaySheet: () -> Unit,
    onSelectPassPlayCount: (Int) -> Unit,
    onStartPassPlayMatch: () -> Unit,
    onDismissDailyDialog: () -> Unit,
    onClaimDaily: () -> Unit,
    onDismissSpinDialog: () -> Unit,
    onSpinWheel: () -> Unit,
    onDismissSettings: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenRules: () -> Unit,
    onDismissMail: () -> Unit,
    onDismissProfile: () -> Unit,
    onSaveProfileName: (String) -> Unit
) {
    // 1. Play Online Lobby Dialog
    if (uiState.showOnlineLobbySheet) {
        Dialog(onDismissRequest = onDismissOnlineLobby) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = KingBlueMid),
                border = BorderStroke(2.dp, KingGoldBright)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = stringResource(R.string.online_lobby_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = KingGoldBright,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(
                            R.string.online_players_badge,
                            BengaliFormat.toBengaliDigits(uiState.onlinePlayerCount)
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFA7F3D0)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(500 to 1800, 1000 to 3600).forEach { (fee, prize) ->
                            val selected = uiState.onlineEntryFee == fee
                            Card(
                                onClick = { onSelectOnlineFee(fee) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("online_fee_$fee"),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (selected) KingGoldMid else KingBlueTop
                                ),
                                border = BorderStroke(
                                    1.5.dp,
                                    if (selected) Color.White else KingGoldBright.copy(alpha = 0.4f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "${BengaliFormat.toBengaliDigits(fee)} কয়েন",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = if (selected) Color(0xFF2B1B00) else Color.White
                                    )
                                    Text(
                                        text = "পুরস্কার: ${BengaliFormat.toBengaliDigits(prize)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (selected) Color(0xFF3E2700) else KingGoldBright
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.isMatchmaking) {
                        CircularProgressIndicator(color = KingGoldBright)
                        Text(
                            text = stringResource(R.string.online_searching),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    } else {
                        Button(
                            onClick = onStartOnlineMatch,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("online_join_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = KingEmerald,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(stringResource(R.string.online_start_match), style = MaterialTheme.typography.titleMedium)
                        }
                        TextButton(onClick = onDismissOnlineLobby) {
                            Text("বাতিল", color = Color.White.copy(alpha = 0.8f))
                        }
                    }
                }
            }
        }
    }

    // 2. Play With Friends Dialog
    if (uiState.showFriendsPlaySheet) {
        Dialog(onDismissRequest = onDismissFriendsSheet) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = KingBlueMid),
                border = BorderStroke(2.dp, KingEmerald)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${stringResource(R.string.mode_play_friends_en)} • ${stringResource(R.string.mode_play_friends_bn)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = KingGoldBright,
                        textAlign = TextAlign.Center
                    )

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = KingBlueTop,
                        border = BorderStroke(1.dp, KingGoldBright.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("রুম কোড", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.75f))
                                Text(uiState.roomCode, style = MaterialTheme.typography.titleLarge, color = KingGoldBright)
                            }
                            IconButton(onClick = onRegenerateRoomCode) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color.White)
                            }
                        }
                    }

                    Button(
                        onClick = onClaimInviteBonus,
                        enabled = !uiState.wallet.inviteBonusClaimed,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("invite_bonus_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KingGoldMid,
                            contentColor = Color(0xFF2B1B00)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            if (uiState.wallet.inviteBonusClaimed) "ইনভাইট বোনাস সংগৃহীত"
                            else "বন্ধু আমন্ত্রণ বোনাস (+৫০০ কয়েন)"
                        )
                    }

                    Text("লোকাল রুম শুরু করুন:", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(2, 3, 4).forEach { count ->
                            Button(
                                onClick = { onStartFriendsPassPlay(count) },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = KingEmerald),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("${BengaliFormat.toBengaliDigits(count)} জন")
                            }
                        }
                    }
                    TextButton(onClick = onDismissFriendsSheet) {
                        Text("বন্ধ করুন", color = Color.White.copy(alpha = 0.8f))
                    }
                }
            }
        }
    }

    // 3. Computer (Vs AI) Quick Confirm Dialog
    if (uiState.showComputerPlaySheet) {
        AlertDialog(
            onDismissRequest = onDismissComputerSheet,
            title = { Text(stringResource(R.string.mode_vs_ai_title)) },
            text = { Text(stringResource(R.string.mode_vs_ai_desc) + " — জিতলে +২৫০ কয়েন ও +২ রত্ন!") },
            confirmButton = {
                Button(
                    onClick = onStartComputerMatch,
                    modifier = Modifier.testTag("confirm_computer_start")
                ) {
                    Text(stringResource(R.string.btn_start_game))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissComputerSheet) { Text("বাতিল") }
            }
        )
    }

    // 4. Pass N Play 2/3/4 Dialog
    if (uiState.showPassPlaySheet) {
        Dialog(onDismissRequest = onDismissPassPlaySheet) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = KingBlueMid),
                border = BorderStroke(2.dp, KingPurple)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${stringResource(R.string.mode_pass_play_en)} • ${stringResource(R.string.mode_pass_play_bn)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = KingGoldBright
                    )
                    Text(stringResource(R.string.player_count_label), color = Color.White)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            2 to R.string.player_count_2,
                            3 to R.string.player_count_3,
                            4 to R.string.player_count_4
                        ).forEach { (count, labelRes) ->
                            val selected = uiState.selectedPassPlayCount == count
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectPassPlayCount(count) },
                                label = { Text(stringResource(labelRes)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = KingGoldMid,
                                    selectedLabelColor = Color(0xFF2B1B00),
                                    labelColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("player_count_$count")
                            )
                        }
                    }
                    Button(
                        onClick = onStartPassPlayMatch,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("start_game_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = KingEmerald),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(stringResource(R.string.btn_start_game), style = MaterialTheme.typography.titleMedium)
                    }
                    TextButton(onClick = onDismissPassPlaySheet) {
                        Text("বাতিল", color = Color.White.copy(alpha = 0.8f))
                    }
                }
            }
        }
    }

    // 5. Daily Claim Dialog
    if (uiState.showDailyClaimDialog) {
        val nextDay = (uiState.wallet.dailyStreak % 7) + 1
        val rewardCoins = 500 + (nextDay - 1) * 100
        Dialog(onDismissRequest = onDismissDailyDialog) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = KingBlueMid),
                border = BorderStroke(2.dp, KingGoldBright)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = KingGoldBright, modifier = Modifier.size(48.dp))
                    Text("দৈনিক পুরস্কার • দিন ${BengaliFormat.toBengaliDigits(nextDay)}", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(
                        text = "+${BengaliFormat.toBengaliDigits(rewardCoins)} কয়েন ও +৫টি রত্ন",
                        style = MaterialTheme.typography.headlineSmall,
                        color = KingGoldBright
                    )
                    Button(
                        onClick = onClaimDaily,
                        enabled = canClaimDaily,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("confirm_daily_claim_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KingGoldMid,
                            contentColor = Color(0xFF2B1B00)
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            if (canClaimDaily) "CLAIM • সংগ্রহ করুন" else "আজকের পুরস্কার নেওয়া হয়েছে",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    TextButton(onClick = onDismissDailyDialog) {
                        Text("বন্ধ করুন", color = Color.White.copy(alpha = 0.8f))
                    }
                }
            }
        }
    }

    // 6. Spin Wheel Dialog
    if (uiState.showSpinWheelDialog) {
        val animatedRotation by animateFloatAsState(
            targetValue = uiState.spinRotationDegrees,
            animationSpec = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
            label = "spin_wheel_angle"
        )
        Dialog(onDismissRequest = { if (!uiState.isSpinningWheel) onDismissSpinDialog() }) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = KingBlueMid),
                border = BorderStroke(2.dp, KingGoldBright)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "ভাগ্যচক্র • FREE SPIN",
                        style = MaterialTheme.typography.titleLarge,
                        color = KingGoldBright
                    )

                    // Pointer + Wheel
                    Box(contentAlignment = Alignment.TopCenter) {
                        Box(
                            modifier = Modifier
                                .padding(top = 12.dp)
                                .size(200.dp)
                                .rotate(animatedRotation)
                        ) {
                            SpinWheelCanvas(modifier = Modifier.fillMaxSize())
                        }
                        // Top pointer triangle
                        Canvas(modifier = Modifier.size(26.dp)) {
                            val path = Path().apply {
                                moveTo(size.width / 2f, size.height)
                                lineTo(0f, 0f)
                                lineTo(size.width, 0f)
                                close()
                            }
                            drawPath(path, color = KingGoldBright)
                        }
                    }

                    uiState.lastSpinRewardText?.let { reward ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = KingEmerald.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, KingEmerald)
                        ) {
                            Text(
                                text = reward,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Button(
                        onClick = onSpinWheel,
                        enabled = !uiState.isSpinningWheel,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("spin_now_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KingGoldMid,
                            contentColor = Color(0xFF2B1B00)
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Rounded.Casino, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        val spinLabel = if (uiState.wallet.freeSpinsAvailable > 0) {
                            "ফ্রি স্পিন করুন (${BengaliFormat.toBengaliDigits(uiState.wallet.freeSpinsAvailable)})"
                        } else {
                            "স্পিন করুন (৫ রত্ন)"
                        }
                        Text(spinLabel, style = MaterialTheme.typography.titleMedium)
                    }

                    TextButton(
                        onClick = onDismissSpinDialog,
                        enabled = !uiState.isSpinningWheel
                    ) {
                        Text("বন্ধ করুন", color = Color.White.copy(alpha = 0.8f))
                    }
                }
            }
        }
    }

    // 7. Settings Dialog
    if (uiState.showSettingsDialog) {
        AlertDialog(
            onDismissRequest = onDismissSettings,
            title = { Text("সেটিংস • Settings") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringResource(R.string.sound_toggle_label))
                        Switch(
                            checked = uiState.soundAndHapticsEnabled,
                            onCheckedChange = { onToggleSound() }
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            onDismissSettings()
                            onOpenRules()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.btn_rules))
                    }
                }
            },
            confirmButton = {
                Button(onClick = onDismissSettings) { Text(stringResource(R.string.btn_close)) }
            }
        )
    }

    // 8. Mail / Inbox Dialog
    if (uiState.showMailDialog) {
        AlertDialog(
            onDismissRequest = onDismissMail,
            title = { Text("মেইল বক্স • ইনবক্স") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    KingCatalog.MAIL_NOTICES.forEach { notice ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(notice.tagBn, style = MaterialTheme.typography.labelMedium, color = KingGoldDark)
                                Text(notice.titleBn, style = MaterialTheme.typography.titleSmall)
                                Text(notice.bodyBn, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = onDismissMail) { Text(stringResource(R.string.btn_close)) }
            }
        )
    }

    // 9. Profile Dialog
    if (uiState.showProfileDialog) {
        var nameInput by remember(uiState.wallet.playerName) { mutableStateOf(uiState.wallet.playerName) }
        AlertDialog(
            onDismissRequest = onDismissProfile,
            title = { Text("খেলোয়াড় প্রোফাইল") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SeatAvatar(seed = 0, isHuman = true, size = 54.dp)
                        Column {
                            Text("লেভেল ${BengaliFormat.toBengaliDigits(uiState.wallet.level)}", style = MaterialTheme.typography.titleMedium)
                            Text("মোট জয়: ${BengaliFormat.toBengaliDigits(uiState.wallet.totalWins)}", style = MaterialTheme.typography.bodyMedium)
                            Text("টুর্নামেন্ট কাপ: ${BengaliFormat.toBengaliDigits(uiState.wallet.tournamentWins)}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("আপনার নাম") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = { onSaveProfileName(nameInput) }) { Text("সংরক্ষণ") }
            },
            dismissButton = {
                TextButton(onClick = onDismissProfile) { Text("বাতিল") }
            }
        )
    }
}

@Composable
private fun SpinWheelCanvas(modifier: Modifier = Modifier) {
    val colors = listOf(LudoRed, LudoGreen, LudoYellow, LudoBlue, KingPurple, KingOrange, KingCyan, KingGoldMid)
    Canvas(modifier = modifier) {
        val sweep = 360f / colors.size
        colors.forEachIndexed { i, color ->
            drawArc(
                color = color,
                startAngle = i * sweep - 90f,
                sweepAngle = sweep,
                useCenter = true
            )
        }
        drawCircle(color = KingGoldBright, radius = size.minDimension / 2f, style = Stroke(width = 6f))
        drawCircle(color = Color.White, radius = size.minDimension * 0.14f)
        drawCircle(color = KingGoldDark, radius = size.minDimension * 0.09f)
    }
}
