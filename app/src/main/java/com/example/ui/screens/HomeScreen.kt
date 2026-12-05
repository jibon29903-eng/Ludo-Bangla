package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backpack
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.BengaliFormat
import com.example.game.StoreItem
import com.example.model.HomeTab
import com.example.model.LudoUiState
import com.example.ui.components.KingTopBar
import com.example.ui.theme.KingBlueBright
import com.example.ui.theme.KingBlueCard
import com.example.ui.theme.KingBlueMid
import com.example.ui.theme.KingBlueTop
import com.example.ui.theme.KingCyan
import com.example.ui.theme.KingCyanDark
import com.example.ui.theme.KingEmerald
import com.example.ui.theme.KingEmeraldDark
import com.example.ui.theme.KingGoldBright
import com.example.ui.theme.KingGoldDark
import com.example.ui.theme.KingGoldMid
import com.example.ui.theme.KingOrange
import com.example.ui.theme.KingOrangeDark
import com.example.ui.theme.KingPurple
import com.example.ui.theme.KingPurpleDark
import com.example.ui.theme.LudoRed
import com.example.ui.theme.LudoRedDark

@Composable
fun HomeScreen(
    uiState: LudoUiState,
    canClaimDaily: Boolean,
    onSelectTab: (HomeTab) -> Unit,
    onOpenProfile: () -> Unit,
    onOpenMail: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenOnlineLobby: () -> Unit,
    onOpenFriendsSheet: () -> Unit,
    onOpenComputerSheet: () -> Unit,
    onOpenPassPlaySheet: () -> Unit,
    onOpenSnakesAndLadders: () -> Unit,
    onOpenTournament: () -> Unit,
    onOpenDailyClaim: () -> Unit,
    onOpenSpinWheel: () -> Unit,
    onClaimEvent: (String) -> Unit,
    onClaimInviteBonus: () -> Unit,
    onBuyOrEquipItem: (StoreItem) -> Unit,
    onExchangeGems: () -> Unit,
    onToastShown: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            onToastShown()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            KingBottomNavigationBar(
                activeTab = uiState.activeHomeTab,
                onSelectTab = onSelectTab
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(KingBlueTop, KingBlueMid, Color(0xFF0B2A6F))
                    )
                )
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxSize()
            ) {
                KingTopBar(
                    wallet = uiState.wallet,
                    hasUnreadMail = uiState.hasUnreadMail,
                    onProfileClick = onOpenProfile,
                    onCoinsClick = { onSelectTab(HomeTab.STORE) },
                    onGemsClick = { onSelectTab(HomeTab.STORE) },
                    onMailClick = onOpenMail,
                    onSettingsClick = onOpenSettings
                )

                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    when (uiState.activeHomeTab) {
                        HomeTab.HOME -> MainKingHomeContent(
                            uiState = uiState,
                            canClaimDaily = canClaimDaily,
                            onOpenOnlineLobby = onOpenOnlineLobby,
                            onOpenFriendsSheet = onOpenFriendsSheet,
                            onOpenComputerSheet = onOpenComputerSheet,
                            onOpenPassPlaySheet = onOpenPassPlaySheet,
                            onOpenSnakesAndLadders = onOpenSnakesAndLadders,
                            onOpenTournament = onOpenTournament,
                            onOpenDailyClaim = onOpenDailyClaim,
                            onOpenSpinWheel = onOpenSpinWheel
                        )
                        HomeTab.EVENT -> EventTabContent(
                            uiState = uiState,
                            onClaimEvent = onClaimEvent
                        )
                        HomeTab.FRIENDS -> FriendsTabContent(
                            uiState = uiState,
                            onClaimInviteBonus = onClaimInviteBonus,
                            onOpenFriendsPlay = onOpenFriendsSheet
                        )
                        HomeTab.INVENTORY -> InventoryTabContent(
                            uiState = uiState,
                            onEquipItem = onBuyOrEquipItem,
                            onGoToStore = { onSelectTab(HomeTab.STORE) }
                        )
                        HomeTab.STORE -> StoreTabContent(
                            uiState = uiState,
                            onBuyOrEquip = onBuyOrEquipItem,
                            onExchangeGems = onExchangeGems
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MainKingHomeContent(
    uiState: LudoUiState,
    canClaimDaily: Boolean,
    onOpenOnlineLobby: () -> Unit,
    onOpenFriendsSheet: () -> Unit,
    onOpenComputerSheet: () -> Unit,
    onOpenPassPlaySheet: () -> Unit,
    onOpenSnakesAndLadders: () -> Unit,
    onOpenTournament: () -> Unit,
    onOpenDailyClaim: () -> Unit,
    onOpenSpinWheel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Big LUDO Crown Logo Header
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_crown_emblem),
                contentDescription = stringResource(R.string.king_logo_title),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
            )
            Text(
                text = stringResource(R.string.king_logo_title),
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold,
                color = KingGoldBright,
                letterSpacing = 3.sp
            )
            Text(
                text = stringResource(R.string.king_logo_subtitle),
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )

            Surface(
                shape = RoundedCornerShape(50),
                color = Color(0xFF072058),
                border = BorderStroke(1.dp, KingEmerald.copy(alpha = 0.8f)),
                modifier = Modifier.padding(top = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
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
                        color = Color(0xFFA7F3D0)
                    )
                }
            }
        }

        // 2x3 Glossy Mode Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KingModeTile(
                titleEn = stringResource(R.string.mode_play_online_en),
                titleBn = stringResource(R.string.mode_play_online_bn),
                icon = Icons.Rounded.Public,
                topColor = KingCyan,
                bottomColor = KingCyanDark,
                onClick = onOpenOnlineLobby,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_play_online")
            )
            KingModeTile(
                titleEn = stringResource(R.string.mode_play_friends_en),
                titleBn = stringResource(R.string.mode_play_friends_bn),
                icon = Icons.Rounded.People,
                topColor = KingEmerald,
                bottomColor = KingEmeraldDark,
                onClick = onOpenFriendsSheet,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_play_friends")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KingModeTile(
                titleEn = stringResource(R.string.mode_computer_en),
                titleBn = stringResource(R.string.mode_computer_bn),
                icon = Icons.Rounded.SmartToy,
                topColor = KingOrange,
                bottomColor = KingOrangeDark,
                onClick = onOpenComputerSheet,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_computer")
            )
            KingModeTile(
                titleEn = stringResource(R.string.mode_pass_play_en),
                titleBn = stringResource(R.string.mode_pass_play_bn),
                icon = Icons.Rounded.Groups,
                topColor = KingPurple,
                bottomColor = KingPurpleDark,
                onClick = onOpenPassPlaySheet,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_pass_play")
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            KingModeTile(
                titleEn = stringResource(R.string.mode_snakes_en),
                titleBn = stringResource(R.string.mode_snakes_bn),
                icon = Icons.Rounded.Route,
                topColor = KingGoldMid,
                bottomColor = KingGoldDark,
                onClick = onOpenSnakesAndLadders,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_snakes_ladders")
            )
            KingModeTile(
                titleEn = stringResource(R.string.mode_tournament_en),
                titleBn = stringResource(R.string.mode_tournament_bn),
                icon = Icons.Rounded.EmojiEvents,
                topColor = LudoRed,
                bottomColor = LudoRedDark,
                onClick = onOpenTournament,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_tournament")
            )
        }

        // Bottom Reward Row: CLAIM & FREE SPIN
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RewardActionTile(
                titleEn = stringResource(R.string.btn_claim_en),
                titleBn = if (canClaimDaily) stringResource(R.string.btn_claim_bn) else stringResource(R.string.btn_claimed_bn),
                icon = Icons.Rounded.CardGiftcard,
                highlightBadge = canClaimDaily,
                onClick = onOpenDailyClaim,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_daily_claim")
            )
            RewardActionTile(
                titleEn = stringResource(R.string.btn_free_spin_en),
                titleBn = "${stringResource(R.string.btn_free_spin_bn)} (${BengaliFormat.toBengaliDigits(uiState.wallet.freeSpinsAvailable)})",
                icon = Icons.Rounded.Casino,
                highlightBadge = uiState.wallet.freeSpinsAvailable > 0,
                onClick = onOpenSpinWheel,
                modifier = Modifier
                    .weight(1f)
                    .testTag("btn_free_spin")
            )
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}

@Composable
private fun KingModeTile(
    titleEn: String,
    titleBn: String,
    icon: ImageVector,
    topColor: Color,
    bottomColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(92.dp),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(2.dp, KingGoldBright),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
                .padding(horizontal = 10.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = titleEn,
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = titleBn,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.92f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun RewardActionTile(
    titleEn: String,
    titleBn: String,
    icon: ImageVector,
    highlightBadge: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier.height(62.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = KingBlueCard),
        border = BorderStroke(1.5.dp, if (highlightBadge) KingGoldBright else KingBlueBright)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = KingGoldBright,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = titleEn,
                        style = MaterialTheme.typography.labelLarge,
                        color = KingGoldBright,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = titleBn,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (highlightBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(7.dp)
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(LudoRed)
                )
            }
        }
    }
}

@Composable
private fun KingBottomNavigationBar(
    activeTab: HomeTab,
    onSelectTab: (HomeTab) -> Unit
) {
    Surface(
        color = Color(0xFF08215B),
        border = BorderStroke(1.dp, KingGoldMid.copy(alpha = 0.5f))
    ) {
        NavigationBar(
            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
            containerColor = Color.Transparent,
            tonalElevation = 0.dp
        ) {
            val items = listOf(
                Triple(HomeTab.EVENT, Icons.Rounded.Celebration, R.string.nav_event_bn),
                Triple(HomeTab.FRIENDS, Icons.Rounded.People, R.string.nav_friends_bn),
                Triple(HomeTab.HOME, Icons.Rounded.Home, R.string.nav_home_bn),
                Triple(HomeTab.INVENTORY, Icons.Rounded.Backpack, R.string.nav_inventory_bn),
                Triple(HomeTab.STORE, Icons.Rounded.Storefront, R.string.nav_store_bn)
            )
            items.forEach { (tab, icon, labelRes) ->
                val selected = activeTab == tab
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    icon = {
                        Icon(
                            imageVector = icon,
                            contentDescription = stringResource(labelRes)
                        )
                    },
                    label = {
                        Text(
                            text = stringResource(labelRes),
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF2B1B00),
                        selectedTextColor = KingGoldBright,
                        indicatorColor = KingGoldBright,
                        unselectedIconColor = Color.White.copy(alpha = 0.78f),
                        unselectedTextColor = Color.White.copy(alpha = 0.78f)
                    ),
                    modifier = Modifier.testTag("bottom_nav_${tab.name.lowercase()}")
                )
            }
        }
    }
}
