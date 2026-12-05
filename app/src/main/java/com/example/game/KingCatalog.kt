package com.example.game

import com.example.model.CountryCode
import com.example.model.OnlineSeatProfile
import com.example.model.PlayerColor
import kotlin.random.Random

enum class StoreItemCategory {
    BOARD_THEME,
    DICE_SKIN
}

data class StoreItem(
    val id: String,
    val category: StoreItemCategory,
    val titleBn: String,
    val subtitleBn: String,
    val priceCoins: Int,
    val priceGems: Int = 0
)

data class SpinSlice(
    val labelBn: String,
    val coins: Int,
    val gems: Int
)

data class EventChallenge(
    val id: String,
    val titleBn: String,
    val descBn: String,
    val requiredWins: Int,
    val rewardCoins: Int,
    val rewardGems: Int
)

data class FriendContact(
    val id: String,
    val name: String,
    val country: CountryCode,
    val level: Int,
    val isOnline: Boolean
)

data class LeaderboardEntry(
    val rank: Int,
    val name: String,
    val country: CountryCode,
    val wins: Int,
    val coins: Int,
    val isYou: Boolean = false
)

data class MailNotice(
    val id: String,
    val titleBn: String,
    val bodyBn: String,
    val tagBn: String
)

object KingCatalog {

    val STORE_ITEMS: List<StoreItem> = listOf(
        StoreItem(
            id = "board_classic",
            category = StoreItemCategory.BOARD_THEME,
            titleBn = "ক্লাসিক আইভরি বোর্ড",
            subtitleBn = "ঐতিহ্যবাহী উজ্জ্বল বোর্ড",
            priceCoins = 0
        ),
        StoreItem(
            id = "board_royal",
            category = StoreItemCategory.BOARD_THEME,
            titleBn = "রয়্যাল ব্লু বোর্ড",
            subtitleBn = "রাজকীয় নীল ও সোনালী ফ্রেম",
            priceCoins = 1200
        ),
        StoreItem(
            id = "board_emerald",
            category = StoreItemCategory.BOARD_THEME,
            titleBn = "সবুজ মখমল বোর্ড",
            subtitleBn = "পান্না সবুজ ও গোল্ডেন বর্ডার",
            priceCoins = 2000
        ),
        StoreItem(
            id = "dice_ivory",
            category = StoreItemCategory.DICE_SKIN,
            titleBn = "আইভরি ছক্কা",
            subtitleBn = "ক্লাসিক সাদা ডাইস",
            priceCoins = 0
        ),
        StoreItem(
            id = "dice_gold",
            category = StoreItemCategory.DICE_SKIN,
            titleBn = "সোনালী কিং ছক্কা",
            subtitleBn = "গোল্ডেন প্রিমিয়াম ডাইস",
            priceCoins = 0,
            priceGems = 15
        ),
        StoreItem(
            id = "dice_ruby",
            category = StoreItemCategory.DICE_SKIN,
            titleBn = "রুবি লাল ছক্কা",
            subtitleBn = "উজ্জ্বল ক্রিস্টাল ডাইস",
            priceCoins = 900
        )
    )

    val SPIN_SLICES: List<SpinSlice> = listOf(
        SpinSlice("১০০ কয়েন", coins = 100, gems = 0),
        SpinSlice("২৫০ কয়েন", coins = 250, gems = 0),
        SpinSlice("৫ রত্ন", coins = 0, gems = 5),
        SpinSlice("৫০০ কয়েন", coins = 500, gems = 0),
        SpinSlice("১৫০ কয়েন", coins = 150, gems = 0),
        SpinSlice("১,০০০ কয়েন", coins = 1000, gems = 0),
        SpinSlice("১০ রত্ন", coins = 0, gems = 10),
        SpinSlice("৩০০ কয়েন", coins = 300, gems = 0)
    )

    val EVENTS: List<EventChallenge> = listOf(
        EventChallenge(
            id = "event_welcome",
            titleBn = "স্বাগতম বোনাস",
            descBn = "লুডো বাংলায় যোগ দেওয়ার জন্য তাৎক্ষণিক উপহার সংগ্রহ করুন",
            requiredWins = 0,
            rewardCoins = 300,
            rewardGems = 5
        ),
        EventChallenge(
            id = "event_first_win",
            titleBn = "প্রথম বিজয় চ্যালেঞ্জ",
            descBn = "যেকোনো মোডে ১টি ম্যাচ জিতুন",
            requiredWins = 1,
            rewardCoins = 600,
            rewardGems = 8
        ),
        EventChallenge(
            id = "event_triple_crown",
            titleBn = "ট্রিপল ক্রাউন উৎসব",
            descBn = "মোট ৩টি ম্যাচ জিতে বড় পুরস্কার পান",
            requiredWins = 3,
            rewardCoins = 1500,
            rewardGems = 15
        )
    )

    val FRIENDS_LIST: List<FriendContact> = listOf(
        FriendContact("f1", "তানভীর আহমেদ", CountryCode.BD, level = 9, isOnline = true),
        FriendContact("f2", "Arjun Sharma", CountryCode.IN, level = 12, isOnline = true),
        FriendContact("f3", "Oliver Bennett", CountryCode.UK, level = 8, isOnline = false),
        FriendContact("f4", "সাদিয়া ইসলাম", CountryCode.BD, level = 14, isOnline = true),
        FriendContact("f5", "Chidi Okafor", CountryCode.NG, level = 11, isOnline = false)
    )

    val MAIL_NOTICES: List<MailNotice> = listOf(
        MailNotice(
            id = "m1",
            titleBn = "রয়্যাল বেঙ্গল কাপ শুরু হয়েছে!",
            bodyBn = "৫০০ কয়েনে টুর্নামেন্টে অংশ নিয়ে ২,৫০০ কয়েন ও ২৫ রত্ন জেতার সুযোগ নিন।",
            tagBn = "টুর্নামেন্ট"
        ),
        MailNotice(
            id = "m2",
            titleBn = "নতুন সাপ ও মই মোড",
            bodyBn = "হোম স্ক্রিন থেকেই এখন খেলুন ক্লাসিক ১০×১০ সাপ ও মই বোর্ড!",
            tagBn = "নতুন ফিচার"
        ),
        MailNotice(
            id = "m3",
            titleBn = "দৈনিক ফ্রি স্পিন ও ক্লেইম",
            bodyBn = "প্রতিদিন লগইন করে কয়েন ও রত্ন সংগ্রহ করতে ভুলবেন না।",
            tagBn = "পুরস্কার"
        )
    )

    private data class BotTemplate(
        val name: String,
        val country: CountryCode,
        val level: Int,
        val coins: Int,
        val seed: Int
    )

    private val ONLINE_BOT_POOL = listOf(
        BotTemplate("রাহুল সেন", CountryCode.IN, 12, 24500, 1),
        BotTemplate("Oliver UK", CountryCode.UK, 9, 18200, 2),
        BotTemplate("Tariq Ali", CountryCode.SD, 7, 14900, 3),
        BotTemplate("Elira K.", CountryCode.AL, 14, 31400, 4),
        BotTemplate("Chidi N.", CountryCode.NG, 11, 22800, 5),
        BotTemplate("সাবিনা আক্তার", CountryCode.BD, 10, 19600, 6)
    )

    val QUICK_VOICE_REACTIONS: List<String> = listOf(
        "ভালো চাল!",
        "হাহা!",
        "শুভকামনা!",
        "দারুণ!"
    )

    fun buildOnlineTableSeats(
        playerName: String,
        playerLevel: Int,
        playerCoins: Int,
        random: Random = Random.Default
    ): List<OnlineSeatProfile> {
        val bots = ONLINE_BOT_POOL.shuffled(random).take(3)
        return listOf(
            OnlineSeatProfile(
                color = PlayerColor.RED,
                name = playerName,
                country = CountryCode.BD,
                level = playerLevel,
                coins = playerCoins,
                isHuman = true,
                avatarSeed = 0,
                micEnabled = true,
                isSpeaking = false
            ),
            OnlineSeatProfile(
                color = PlayerColor.GREEN,
                name = bots[0].name,
                country = bots[0].country,
                level = bots[0].level,
                coins = bots[0].coins,
                isHuman = false,
                avatarSeed = bots[0].seed,
                micEnabled = true,
                isSpeaking = false
            ),
            OnlineSeatProfile(
                color = PlayerColor.YELLOW,
                name = bots[1].name,
                country = bots[1].country,
                level = bots[1].level,
                coins = bots[1].coins,
                isHuman = false,
                avatarSeed = bots[1].seed,
                micEnabled = true,
                isSpeaking = false
            ),
            OnlineSeatProfile(
                color = PlayerColor.BLUE,
                name = bots[2].name,
                country = bots[2].country,
                level = bots[2].level,
                coins = bots[2].coins,
                isHuman = false,
                avatarSeed = bots[2].seed,
                micEnabled = false,
                isSpeaking = false
            )
        )
    }

    fun buildLeaderboard(playerName: String, playerWins: Int, playerCoins: Int): List<LeaderboardEntry> {
        val base = listOf(
            LeaderboardEntry(1, "Elira K.", CountryCode.AL, wins = 18, coins = 34200),
            LeaderboardEntry(2, "রাহুল সেন", CountryCode.IN, wins = 14, coins = 27800),
            LeaderboardEntry(3, "Chidi N.", CountryCode.NG, wins = 11, coins = 21500),
            LeaderboardEntry(4, "Oliver UK", CountryCode.UK, wins = 7, coins = 15400),
            LeaderboardEntry(5, playerName, CountryCode.BD, wins = playerWins, coins = playerCoins, isYou = true)
        )
        return base.sortedWith(compareByDescending<LeaderboardEntry> { it.wins }.thenByDescending { it.coins })
            .mapIndexed { idx, entry -> entry.copy(rank = idx + 1) }
    }
}
