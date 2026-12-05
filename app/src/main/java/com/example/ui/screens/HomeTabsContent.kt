package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.game.BengaliFormat
import com.example.game.KingCatalog
import com.example.game.StoreItem
import com.example.game.StoreItemCategory
import com.example.model.LudoUiState
import com.example.ui.components.CountryFlagBadge
import com.example.ui.components.SeatAvatar
import com.example.ui.theme.KingBlueCard
import com.example.ui.theme.KingBlueTop
import com.example.ui.theme.KingEmerald
import com.example.ui.theme.KingGemCyan
import com.example.ui.theme.KingGoldBright
import com.example.ui.theme.KingGoldMid
import com.example.ui.theme.KingPurple

@Composable
fun EventTabContent(
    uiState: LudoUiState,
    onClaimEvent: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "চলমান ইভেন্ট • EVENTS",
            style = MaterialTheme.typography.headlineSmall,
            color = KingGoldBright
        )

        KingCatalog.EVENTS.forEach { event ->
            val claimed = event.id in uiState.wallet.claimedEventIds
            val unlocked = uiState.wallet.totalWins >= event.requiredWins
            val progress = if (event.requiredWins == 0) 1f else (uiState.wallet.totalWins.toFloat() / event.requiredWins).coerceIn(0f, 1f)

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = KingBlueCard),
                border = BorderStroke(1.5.dp, if (unlocked && !claimed) KingGoldBright else Color.White.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(event.titleBn, style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Surface(shape = RoundedCornerShape(50), color = KingBlueTop) {
                            Text(
                                text = "+${BengaliFormat.toBengaliDigits(event.rewardCoins)} কয়েন • +${BengaliFormat.toBengaliDigits(event.rewardGems)} রত্ন",
                                style = MaterialTheme.typography.labelMedium,
                                color = KingGoldBright,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(event.descBn, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = KingGoldBright,
                        trackColor = KingBlueTop
                    )

                    Button(
                        onClick = { onClaimEvent(event.id) },
                        enabled = !claimed && unlocked,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("claim_event_${event.id}"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (claimed) Color.Gray else KingEmerald,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            when {
                                claimed -> "সংগৃহীত"
                                unlocked -> "পুরস্কার সংগ্রহ করুন"
                                else -> "জয়: ${BengaliFormat.toBengaliDigits(uiState.wallet.totalWins)}/${BengaliFormat.toBengaliDigits(event.requiredWins)}"
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FriendsTabContent(
    uiState: LudoUiState,
    onClaimInviteBonus: () -> Unit,
    onOpenFriendsPlay: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "বন্ধু তালিকা • FRIENDS",
            style = MaterialTheme.typography.headlineSmall,
            color = KingGoldBright
        )

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = KingPurple),
            border = BorderStroke(1.5.dp, KingGoldBright)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("বন্ধুকে আমন্ত্রণ জানান", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text("রুম কোড শেয়ার করে +৫০০ কয়েন ও +৫ রত্ন পান", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
                }
                Button(
                    onClick = onClaimInviteBonus,
                    enabled = !uiState.wallet.inviteBonusClaimed,
                    colors = ButtonDefaults.buttonColors(containerColor = KingGoldMid, contentColor = Color(0xFF2B1B00)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.GroupAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (uiState.wallet.inviteBonusClaimed) "সংগৃহীত" else "পান")
                }
            }
        }

        KingCatalog.FRIENDS_LIST.forEachIndexed { idx, friend ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = KingBlueCard),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box {
                            SeatAvatar(seed = idx + 1, isHuman = false, size = 44.dp)
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(if (friend.isOnline) KingEmerald else Color.Gray)
                            )
                        }
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(friend.name, style = MaterialTheme.typography.titleSmall, color = Color.White)
                                CountryFlagBadge(friend.country)
                            }
                            Text(
                                text = "Lv. ${BengaliFormat.toBengaliDigits(friend.level)} • ${if (friend.isOnline) "অনলাইন" else "অফলাইন"}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (friend.isOnline) Color(0xFFA7F3D0) else Color.White.copy(alpha = 0.6f)
                            )
                        }
                    }

                    Button(
                        onClick = onOpenFriendsPlay,
                        colors = ButtonDefaults.buttonColors(containerColor = KingEmerald),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("খেলুন")
                    }
                }
            }
        }
    }
}

@Composable
fun InventoryTabContent(
    uiState: LudoUiState,
    onEquipItem: (StoreItem) -> Unit,
    onGoToStore: () -> Unit
) {
    val ownedItems = KingCatalog.STORE_ITEMS.filter { it.id in uiState.wallet.unlockedItemIds }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "আমার সংগ্রহ • INVENTORY",
            style = MaterialTheme.typography.headlineSmall,
            color = KingGoldBright
        )

        ownedItems.forEach { item ->
            val isEquipped = item.id == uiState.wallet.equippedBoardId || item.id == uiState.wallet.equippedDiceId
            StoreItemCard(
                item = item,
                isOwned = true,
                isEquipped = isEquipped,
                onClick = { onEquipItem(item) }
            )
        }

        Button(
            onClick = onGoToStore,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = KingGoldMid, contentColor = Color(0xFF2B1B00)),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("আরও থিম কিনতে স্টোরে যান")
        }
    }
}

@Composable
fun StoreTabContent(
    uiState: LudoUiState,
    onBuyOrEquip: (StoreItem) -> Unit,
    onExchangeGems: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "লুডো স্টোর • STORE",
            style = MaterialTheme.typography.headlineSmall,
            color = KingGoldBright
        )

        // Gem-to-Coin Exchange Card (no real money)
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0E4D92)),
            border = BorderStroke(1.5.dp, KingGemCyan)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("রত্ন থেকে কয়েন বিনিময়", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text("১০টি রত্ন দিয়ে +১,০০০ কয়েন নিন (অফলাইন ওয়ালেট)", style = MaterialTheme.typography.bodySmall, color = KingGemCyan)
                }
                Button(
                    onClick = onExchangeGems,
                    colors = ButtonDefaults.buttonColors(containerColor = KingGoldMid, contentColor = Color(0xFF2B1B00)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("store_exchange_button")
                ) {
                    Icon(Icons.Rounded.Diamond, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("১০ → ১,০০০")
                }
            }
        }

        KingCatalog.STORE_ITEMS.forEach { item ->
            val isOwned = item.id in uiState.wallet.unlockedItemIds
            val isEquipped = item.id == uiState.wallet.equippedBoardId || item.id == uiState.wallet.equippedDiceId
            StoreItemCard(
                item = item,
                isOwned = isOwned,
                isEquipped = isEquipped,
                onClick = { onBuyOrEquip(item) }
            )
        }
    }
}

@Composable
private fun StoreItemCard(
    item: StoreItem,
    isOwned: Boolean,
    isEquipped: Boolean,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = KingBlueCard),
        border = BorderStroke(1.5.dp, if (isEquipped) KingGoldBright else Color.White.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = KingBlueTop,
                    modifier = Modifier.size(44.dp)
                ) {
                    Icon(
                        imageVector = if (item.category == StoreItemCategory.BOARD_THEME) Icons.Rounded.GridView else Icons.Rounded.Casino,
                        contentDescription = null,
                        tint = KingGoldBright,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                Column {
                    Text(item.titleBn, style = MaterialTheme.typography.titleSmall, color = Color.White)
                    Text(item.subtitleBn, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.78f))
                }
            }

            Button(
                onClick = onClick,
                enabled = !isEquipped,
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        isEquipped -> KingEmerald
                        isOwned -> KingGoldMid
                        else -> KingGoldBright
                    },
                    contentColor = if (isEquipped) Color.White else Color(0xFF2B1B00)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("store_item_${item.id}")
            ) {
                if (isEquipped) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("সক্রিয়")
                } else if (isOwned) {
                    Text("ব্যবহার করুন")
                } else if (item.priceGems > 0) {
                    Text("${BengaliFormat.toBengaliDigits(item.priceGems)} রত্ন")
                } else {
                    Text("${BengaliFormat.toBengaliDigits(item.priceCoins)} কয়েন")
                }
            }
        }
    }
}
