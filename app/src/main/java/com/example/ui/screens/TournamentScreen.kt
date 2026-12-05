package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.BengaliFormat
import com.example.game.KingCatalog
import com.example.model.CountryCode
import com.example.model.LudoUiState
import com.example.ui.components.CountryFlagBadge
import com.example.ui.theme.KingBlueCard
import com.example.ui.theme.KingBlueMid
import com.example.ui.theme.KingBlueTop
import com.example.ui.theme.KingEmerald
import com.example.ui.theme.KingGoldBright
import com.example.ui.theme.KingGoldMid

@Composable
fun TournamentScreen(
    uiState: LudoUiState,
    onStartRound: () -> Unit,
    onResetTournament: () -> Unit,
    onBackHome: () -> Unit
) {
    BackHandler {
        onBackHome()
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    val t = uiState.tournamentState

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
                    .widthIn(max = 580.dp)
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onBackHome,
                        modifier = Modifier.testTag("tournament_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = Color.White
                        )
                    }
                    Text(
                        text = stringResource(R.string.tournament_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = KingGoldBright
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF072058),
                        border = BorderStroke(1.dp, KingGoldBright)
                    ) {
                        Text(
                            text = "${BengaliFormat.toBengaliDigits(uiState.wallet.coins)} কয়েন",
                            style = MaterialTheme.typography.labelMedium,
                            color = KingGoldBright,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                // Trophy Banner
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = KingBlueCard),
                    border = BorderStroke(2.dp, KingGoldBright)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = KingGoldMid,
                            modifier = Modifier.size(56.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = Color(0xFF2B1B00),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("রয়্যাল বেঙ্গল কাপ", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            Text(
                                text = stringResource(R.string.tournament_entry_format, BengaliFormat.toBengaliDigits(t.entryFee)),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Text(
                                text = stringResource(
                                    R.string.tournament_prize_format,
                                    BengaliFormat.toBengaliDigits(t.prizeCoins),
                                    BengaliFormat.toBengaliDigits(t.prizeGems)
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                color = KingGoldBright
                            )
                        }
                    }
                }

                // Tab selector: Bracket vs Leaderboard
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color(0xFF0A286E),
                    contentColor = KingGoldBright,
                    modifier = Modifier.clip(RoundedCornerShape(14.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text(stringResource(R.string.tournament_bracket_tab)) },
                        modifier = Modifier.testTag("tournament_tab_bracket")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text(stringResource(R.string.tournament_leaderboard_tab)) },
                        modifier = Modifier.testTag("tournament_tab_leaderboard")
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (selectedTab == 0) {
                        // Bracket Round 1
                        BracketRoundCard(
                            title = stringResource(R.string.tournament_round_1),
                            matchups = listOf(
                                "${uiState.wallet.playerName} (আপনি)" to "রাহুল সেন (IN)",
                                "Oliver UK" to "Tariq Ali (SD)"
                            ),
                            isCompleted = t.semifinalDone,
                            isCurrent = t.currentRound == 1 && !t.wonChampion
                        )

                        // Bracket Round 2
                        BracketRoundCard(
                            title = stringResource(R.string.tournament_round_2),
                            matchups = listOf(
                                (if (t.semifinalDone) "${uiState.wallet.playerName} (আপনি)" else "সেমিফাইনাল বিজয়ী ১") to "Elira K. (AL) / Chidi N. (NG)"
                            ),
                            isCompleted = t.wonChampion,
                            isCurrent = t.currentRound == 2 && !t.wonChampion
                        )

                        if (t.wonChampion) {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = KingEmerald),
                                border = BorderStroke(2.dp, KingGoldBright)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("অভিনন্দন! আপনি চ্যাম্পিয়ন!", style = MaterialTheme.typography.titleLarge, color = Color.White)
                                    Text("+২,৫০০ কয়েন ও +২৫ রত্ন জিতেছেন!", style = MaterialTheme.typography.titleSmall, color = KingGoldBright)
                                    OutlinedButton(
                                        onClick = onResetTournament,
                                        border = BorderStroke(1.dp, Color.White)
                                    ) {
                                        Text(stringResource(R.string.tournament_reset_cup), color = Color.White)
                                    }
                                }
                            }
                        }
                    } else {
                        // Leaderboard
                        val entries = KingCatalog.buildLeaderboard(
                            playerName = uiState.wallet.playerName,
                            playerWins = uiState.wallet.totalWins,
                            playerCoins = uiState.wallet.coins
                        )
                        entries.forEach { entry ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (entry.isYou) Color(0xFF1E5CB8) else KingBlueCard
                                ),
                                border = BorderStroke(
                                    1.5.dp,
                                    if (entry.isYou) KingGoldBright else Color.White.copy(alpha = 0.2f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = "#${BengaliFormat.toBengaliDigits(entry.rank)}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = KingGoldBright
                                        )
                                        CountryFlagBadge(entry.country)
                                        Column {
                                            Text(
                                                text = if (entry.isYou) "${entry.name} (আপনি)" else entry.name,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = Color.White
                                            )
                                            Text(
                                                text = "মোট জয়: ${BengaliFormat.toBengaliDigits(entry.wins)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.copy(alpha = 0.8f)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${BengaliFormat.toBengaliDigits(entry.coins)} কয়েন",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = KingGoldBright
                                    )
                                }
                            }
                        }
                    }
                }

                if (selectedTab == 0 && !t.wonChampion) {
                    Button(
                        onClick = onStartRound,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("tournament_play_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = KingGoldMid,
                            contentColor = Color(0xFF2B1B00)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(
                            text = if (!t.entered || t.currentRound == 1) {
                                stringResource(R.string.tournament_play_round_1)
                            } else {
                                stringResource(R.string.tournament_play_final)
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BracketRoundCard(
    title: String,
    matchups: List<Pair<String, String>>,
    isCompleted: Boolean,
    isCurrent: Boolean
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = KingBlueCard),
        border = BorderStroke(
            width = if (isCurrent) 2.dp else 1.dp,
            color = when {
                isCompleted -> KingEmerald
                isCurrent -> KingGoldBright
                else -> Color.White.copy(alpha = 0.25f)
            }
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = KingGoldBright)
                if (isCompleted) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = KingEmerald)
                }
            }
            matchups.forEach { (p1, p2) ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = KingBlueTop
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(p1, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Text("VS", style = MaterialTheme.typography.labelMedium, color = KingGoldBright)
                        Text(p2, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
                    }
                }
            }
        }
    }
}
