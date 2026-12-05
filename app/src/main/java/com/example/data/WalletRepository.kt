package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

private val Context.walletDataStore: DataStore<Preferences> by preferencesDataStore(name = "ludo_bangla_wallet")

data class WalletSnapshot(
    val coins: Int = 10050,
    val gems: Int = 50,
    val playerName: String = "রাজা",
    val level: Int = 5,
    val lastDailyClaimEpochDay: Long = -1L,
    val dailyStreak: Int = 0,
    val freeSpinsAvailable: Int = 1,
    val lastSpinEpochDay: Long = -1L,
    val inviteBonusClaimed: Boolean = false,
    val claimedEventIds: Set<String> = emptySet(),
    val unlockedItemIds: Set<String> = setOf("board_classic", "dice_ivory"),
    val equippedBoardId: String = "board_classic",
    val equippedDiceId: String = "dice_ivory",
    val totalWins: Int = 0,
    val tournamentWins: Int = 0
)

interface WalletStore {
    val walletFlow: Flow<WalletSnapshot>
    suspend fun updateWallet(transform: (WalletSnapshot) -> WalletSnapshot)
}

class DataStoreWalletStore(private val context: Context) : WalletStore {

    private object Keys {
        val COINS = intPreferencesKey("coins")
        val GEMS = intPreferencesKey("gems")
        val PLAYER_NAME = stringPreferencesKey("player_name")
        val LEVEL = intPreferencesKey("level")
        val LAST_DAILY_DAY = longPreferencesKey("last_daily_day")
        val DAILY_STREAK = intPreferencesKey("daily_streak")
        val FREE_SPINS = intPreferencesKey("free_spins")
        val LAST_SPIN_DAY = longPreferencesKey("last_spin_day")
        val INVITE_CLAIMED = booleanPreferencesKey("invite_claimed")
        val CLAIMED_EVENTS = stringSetPreferencesKey("claimed_events")
        val UNLOCKED_ITEMS = stringSetPreferencesKey("unlocked_items")
        val EQUIPPED_BOARD = stringPreferencesKey("equipped_board")
        val EQUIPPED_DICE = stringPreferencesKey("equipped_dice")
        val TOTAL_WINS = intPreferencesKey("total_wins")
        val TOURNAMENT_WINS = intPreferencesKey("tournament_wins")
    }

    override val walletFlow: Flow<WalletSnapshot> = context.walletDataStore.data.map { prefs ->
        WalletSnapshot(
            coins = prefs[Keys.COINS] ?: 10050,
            gems = prefs[Keys.GEMS] ?: 50,
            playerName = prefs[Keys.PLAYER_NAME] ?: "রাজা",
            level = prefs[Keys.LEVEL] ?: 5,
            lastDailyClaimEpochDay = prefs[Keys.LAST_DAILY_DAY] ?: -1L,
            dailyStreak = prefs[Keys.DAILY_STREAK] ?: 0,
            freeSpinsAvailable = prefs[Keys.FREE_SPINS] ?: 1,
            lastSpinEpochDay = prefs[Keys.LAST_SPIN_DAY] ?: -1L,
            inviteBonusClaimed = prefs[Keys.INVITE_CLAIMED] ?: false,
            claimedEventIds = prefs[Keys.CLAIMED_EVENTS] ?: emptySet(),
            unlockedItemIds = prefs[Keys.UNLOCKED_ITEMS] ?: setOf("board_classic", "dice_ivory"),
            equippedBoardId = prefs[Keys.EQUIPPED_BOARD] ?: "board_classic",
            equippedDiceId = prefs[Keys.EQUIPPED_DICE] ?: "dice_ivory",
            totalWins = prefs[Keys.TOTAL_WINS] ?: 0,
            tournamentWins = prefs[Keys.TOURNAMENT_WINS] ?: 0
        )
    }

    override suspend fun updateWallet(transform: (WalletSnapshot) -> WalletSnapshot) {
        context.walletDataStore.edit { prefs ->
            val current = WalletSnapshot(
                coins = prefs[Keys.COINS] ?: 10050,
                gems = prefs[Keys.GEMS] ?: 50,
                playerName = prefs[Keys.PLAYER_NAME] ?: "রাজা",
                level = prefs[Keys.LEVEL] ?: 5,
                lastDailyClaimEpochDay = prefs[Keys.LAST_DAILY_DAY] ?: -1L,
                dailyStreak = prefs[Keys.DAILY_STREAK] ?: 0,
                freeSpinsAvailable = prefs[Keys.FREE_SPINS] ?: 1,
                lastSpinEpochDay = prefs[Keys.LAST_SPIN_DAY] ?: -1L,
                inviteBonusClaimed = prefs[Keys.INVITE_CLAIMED] ?: false,
                claimedEventIds = prefs[Keys.CLAIMED_EVENTS] ?: emptySet(),
                unlockedItemIds = prefs[Keys.UNLOCKED_ITEMS] ?: setOf("board_classic", "dice_ivory"),
                equippedBoardId = prefs[Keys.EQUIPPED_BOARD] ?: "board_classic",
                equippedDiceId = prefs[Keys.EQUIPPED_DICE] ?: "dice_ivory",
                totalWins = prefs[Keys.TOTAL_WINS] ?: 0,
                tournamentWins = prefs[Keys.TOURNAMENT_WINS] ?: 0
            )
            val next = transform(current)
            prefs[Keys.COINS] = next.coins.coerceAtLeast(0)
            prefs[Keys.GEMS] = next.gems.coerceAtLeast(0)
            prefs[Keys.PLAYER_NAME] = next.playerName
            prefs[Keys.LEVEL] = next.level.coerceAtLeast(1)
            prefs[Keys.LAST_DAILY_DAY] = next.lastDailyClaimEpochDay
            prefs[Keys.DAILY_STREAK] = next.dailyStreak
            prefs[Keys.FREE_SPINS] = next.freeSpinsAvailable.coerceAtLeast(0)
            prefs[Keys.LAST_SPIN_DAY] = next.lastSpinEpochDay
            prefs[Keys.INVITE_CLAIMED] = next.inviteBonusClaimed
            prefs[Keys.CLAIMED_EVENTS] = next.claimedEventIds
            prefs[Keys.UNLOCKED_ITEMS] = next.unlockedItemIds
            prefs[Keys.EQUIPPED_BOARD] = next.equippedBoardId
            prefs[Keys.EQUIPPED_DICE] = next.equippedDiceId
            prefs[Keys.TOTAL_WINS] = next.totalWins
            prefs[Keys.TOURNAMENT_WINS] = next.tournamentWins
        }
    }
}

class InMemoryWalletStore(initial: WalletSnapshot = WalletSnapshot()) : WalletStore {
    private val state = MutableStateFlow(initial)
    override val walletFlow: Flow<WalletSnapshot> = state.asStateFlow()

    override suspend fun updateWallet(transform: (WalletSnapshot) -> WalletSnapshot) {
        state.update { transform(it) }
    }
}
