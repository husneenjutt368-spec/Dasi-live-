package com.example.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.example.data.local.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.util.UUID

class PulseLiveRepository(
  private val db: PulseLiveDatabase,
  private val prefs: UserPreferences,
) {
  private val dao = db.dao()

  val isDarkTheme: Flow<Boolean> = prefs.isDarkTheme
  val activeUid: Flow<String> = prefs.activeUid
  val commissionPercent: Flow<Int> = prefs.commissionPercent
  val isAdminUnlocked: Flow<Boolean> = prefs.isAdminUnlocked

  fun observeAllUsers(): Flow<List<UserEntity>> = dao.observeAllUsers()
  fun observeUser(uid: String): Flow<UserEntity?> = dao.observeUser(uid)
  fun observeActiveStreams(): Flow<List<LiveStreamEntity>> = dao.observeActiveStreams()
  fun observeAllStreams(): Flow<List<LiveStreamEntity>> = dao.observeAllStreams()
  fun observeStream(roomId: String): Flow<LiveStreamEntity?> = dao.observeStream(roomId)
  fun observeRoomComments(roomId: String): Flow<List<LiveCommentEntity>> = dao.observeRoomComments(roomId)
  fun observeAllGifts(): Flow<List<VirtualGiftEntity>> = dao.observeAllGifts()
  fun observeActiveGifts(): Flow<List<VirtualGiftEntity>> = dao.observeActiveGifts()
  fun observeAllGiftTransactions(): Flow<List<GiftTransactionEntity>> = dao.observeAllGiftTransactions()
  fun observeReceivedGifts(uid: String): Flow<List<GiftTransactionEntity>> = dao.observeReceivedGifts(uid)
  fun observeWalletTransactions(uid: String): Flow<List<WalletTransactionEntity>> = dao.observeWalletTransactions(uid)
  fun observeUserWithdrawals(uid: String): Flow<List<WithdrawalRequestEntity>> = dao.observeUserWithdrawals(uid)
  fun observeAllWithdrawals(): Flow<List<WithdrawalRequestEntity>> = dao.observeAllWithdrawals()
  fun observeAllUserMessages(uid: String): Flow<List<ChatMessageEntity>> = dao.observeAllUserMessages(uid)
  fun observeThreadMessages(threadId: String): Flow<List<ChatMessageEntity>> = dao.observeThreadMessages(threadId)
  fun observeFollowingUids(uid: String): Flow<List<String>> = dao.observeFollowingUids(uid)
  fun observeBlockedUids(uid: String): Flow<List<String>> = dao.observeBlockedUids(uid)
  fun observeAllReports(): Flow<List<ReportEntity>> = dao.observeAllReports()
  fun observeAllAgencies(): Flow<List<AgencyEntity>> = dao.observeAllAgencies()
  fun observeAgencyHosts(agencyId: String): Flow<List<UserEntity>> = dao.observeAgencyHosts(agencyId)
  fun observeNotifications(uid: String): Flow<List<NotificationEntity>> = dao.observeNotifications(uid)

  suspend fun setDarkTheme(dark: Boolean) = prefs.setDarkTheme(dark)
  suspend fun setActiveUid(uid: String) = prefs.setActiveUid(uid)
  suspend fun setCommissionPercent(percent: Int) = prefs.setCommissionPercent(percent)
  suspend fun setAdminUnlocked(unlocked: Boolean) = prefs.setAdminUnlocked(unlocked)

  suspend fun ensureSeeded() {
    val existingMe = dao.getUserById("user_me")
    if (existingMe != null) return

    val now = System.currentTimeMillis()
    val users = listOf(
      UserEntity(
        uid = "user_me",
        username = "Zainab Noor",
        userCode = "8849201",
        bio = "Live Music, Travel & Good Vibes ✨ | Host @ StarWave",
        avatarColorHex = 0xFFFF2E63,
        country = "Pakistan",
        countryFlag = "🇵🇰",
        language = "Urdu / English",
        level = 24,
        vipTier = 3,
        followersCount = 14820,
        followingCount = 264,
        coinsBalance = 8500L,
        diamondsBalance = 12400L,
        totalReceivedGifts = 48200L,
        isOnline = true,
        isAdmin = true,
        agencyId = "ag_starwave",
      ),
      UserEntity(
        uid = "host_maya",
        username = "Maya Lin",
        userCode = "7731042",
        bio = "Late night gaming & chill Q&A 🎮💜",
        avatarColorHex = 0xFF7C4DFF,
        country = "USA",
        countryFlag = "🇺🇸",
        language = "English",
        level = 36,
        vipTier = 4,
        followersCount = 62400,
        followingCount = 118,
        coinsBalance = 12000L,
        diamondsBalance = 89000L,
        totalReceivedGifts = 215000L,
        isOnline = true,
        agencyId = "ag_starwave",
      ),
      UserEntity(
        uid = "host_aria",
        username = "Aria Melody",
        userCode = "6612098",
        bio = "Acoustic sessions live from the loft 🎸🎤",
        avatarColorHex = 0xFFFF9100,
        country = "UK",
        countryFlag = "🇬🇧",
        language = "English",
        level = 41,
        vipTier = 5,
        followersCount = 94100,
        followingCount = 85,
        coinsBalance = 24000L,
        diamondsBalance = 142000L,
        totalReceivedGifts = 410000L,
        isOnline = true,
        agencyId = "ag_auraglobal",
      ),
      UserEntity(
        uid = "host_omar",
        username = "Omar Al-Mansoor",
        userCode = "5520194",
        bio = "Dubai Night Drive & Luxury Talks 🇦🇪🔥",
        avatarColorHex = 0xFF00E5FF,
        country = "UAE",
        countryFlag = "🇦🇪",
        language = "Arabic / English",
        level = 29,
        vipTier = 4,
        followersCount = 41200,
        followingCount = 310,
        coinsBalance = 35000L,
        diamondsBalance = 64000L,
        totalReceivedGifts = 162000L,
        isOnline = true,
        agencyId = "ag_auraglobal",
      ),
      UserEntity(
        uid = "host_sora",
        username = "Sora Takahashi",
        userCode = "4490312",
        bio = "Tokyo Street Food & J-Pop Covers 🇯🇵🌸",
        avatarColorHex = 0xFFFF4081,
        country = "Japan",
        countryFlag = "🇯🇵",
        language = "Japanese",
        level = 32,
        vipTier = 3,
        followersCount = 53800,
        followingCount = 142,
        coinsBalance = 9800L,
        diamondsBalance = 71000L,
        totalReceivedGifts = 198000L,
        isOnline = true,
        agencyId = "ag_starwave",
      ),
      UserEntity(
        uid = "host_lucas",
        username = "Lucas Silva",
        userCode = "3391840",
        bio = "Rio Samba & Freestyle Football 🇧🇷⚽",
        avatarColorHex = 0xFF00E676,
        country = "Brazil",
        countryFlag = "🇧🇷",
        language = "Portuguese",
        level = 27,
        vipTier = 2,
        followersCount = 31500,
        followingCount = 204,
        coinsBalance = 6400L,
        diamondsBalance = 42000L,
        totalReceivedGifts = 96000L,
        isOnline = false,
      ),
      UserEntity(
        uid = "host_hamza",
        username = "Hamza Tariq",
        userCode = "2289401",
        bio = "Lahore Food Walk & Shayari Nights 🇵🇰✨",
        avatarColorHex = 0xFFFFB300,
        country = "Pakistan",
        countryFlag = "🇵🇰",
        language = "Urdu",
        level = 21,
        vipTier = 2,
        followersCount = 18900,
        followingCount = 175,
        coinsBalance = 4200L,
        diamondsBalance = 27500L,
        totalReceivedGifts = 63000L,
        isOnline = true,
        agencyId = "ag_starwave",
      ),
    )
    dao.upsertUsers(users)

    val agencies = listOf(
      AgencyEntity(
        agencyId = "ag_starwave",
        name = "StarWave Talent Agency",
        ownerUid = "user_me",
        ownerName = "Zainab Noor",
        country = "Pakistan",
        description = "Premier creator network for music, gaming, and PK battles across South Asia & MENA.",
        commissionPercent = 10,
        monthlyTargetDiamonds = 500000L,
        currentMonthDiamonds = 384000L,
        isVerified = true,
      ),
      AgencyEntity(
        agencyId = "ag_auraglobal",
        name = "Aura Global Live",
        ownerUid = "host_aria",
        ownerName = "Aria Melody",
        country = "UK",
        description = "International acoustic & lifestyle broadcasters agency.",
        commissionPercent = 12,
        monthlyTargetDiamonds = 800000L,
        currentMonthDiamonds = 672000L,
        isVerified = true,
      ),
    )
    dao.upsertAgencies(agencies)

    val gifts = listOf(
      VirtualGiftEntity("g_rose", "Rose", "🌹", 10L, 10L, "Classic", "PULSE"),
      VirtualGiftEntity("g_heart", "Neon Heart", "💖", 50L, 50L, "Classic", "HEARTS"),
      VirtualGiftEntity("g_diamond", "Blue Diamond", "💎", 200L, 200L, "Effect", "SPARKLE"),
      VirtualGiftEntity("g_car", "Hyper Car", "🏎️", 1500L, 1500L, "Luxury", "CAR"),
      VirtualGiftEntity("g_rocket", "Galaxy Rocket", "🚀", 3000L, 3000L, "Luxury", "ROCKET"),
      VirtualGiftEntity("g_crown", "Royal Crown", "👑", 5000L, 5000L, "Luxury", "CROWN"),
      VirtualGiftEntity("g_yacht", "Golden Yacht", "🛥️", 10000L, 10000L, "Luxury", "ROCKET"),
    )
    dao.upsertGifts(gifts)

    val streams = listOf(
      LiveStreamEntity(
        roomId = "room_maya",
        hostUid = "host_maya",
        hostName = "Maya Lin",
        hostLevel = 36,
        hostVipTier = 4,
        hostAvatarColor = 0xFF7C4DFF,
        title = "Cyberpunk Co-op + PK Showdown!",
        category = "Trending",
        country = "USA",
        countryFlag = "🇺🇸",
        language = "English",
        coverResKey = "studio",
        viewerCount = 4820,
        isPkBattle = true,
        pkOpponentUid = "host_omar",
        pkOpponentName = "Omar Al-Mansoor",
        pkOpponentAvatarColor = 0xFF00E5FF,
        pkHostScore = 18400L,
        pkOpponentScore = 15200L,
        pkEndTimeMillis = now + 240_000L,
        moderatorsCsv = "user_me",
        beautyFilter = "Vivid",
      ),
      LiveStreamEntity(
        roomId = "room_aria",
        hostUid = "host_aria",
        hostName = "Aria Melody",
        hostLevel = 41,
        hostVipTier = 5,
        hostAvatarColor = 0xFFFF9100,
        title = "Live at the Loft: Acoustic Requests 🎸",
        category = "Popular",
        country = "UK",
        countryFlag = "🇬🇧",
        language = "English",
        coverResKey = "music",
        viewerCount = 6310,
        isMultiGuest = true,
        guestNamesCsv = "Zainab,Sora,Lucas",
        beautyFilter = "Warm Sunset",
      ),
      LiveStreamEntity(
        roomId = "room_hamza",
        hostUid = "host_hamza",
        hostName = "Hamza Tariq",
        hostLevel = 21,
        hostVipTier = 2,
        hostAvatarColor = 0xFFFFB300,
        title = "Lahore Chai & Late Night Poetry ☕",
        category = "Nearby",
        country = "Pakistan",
        countryFlag = "🇵🇰",
        language = "Urdu",
        coverResKey = "gradient_amber",
        viewerCount = 2190,
        beautyFilter = "Soft Glow",
      ),
      LiveStreamEntity(
        roomId = "room_omar",
        hostUid = "host_omar",
        hostName = "Omar Al-Mansoor",
        hostLevel = 29,
        hostVipTier = 4,
        hostAvatarColor = 0xFF00E5FF,
        title = "Marina Skyline Chill & VIP Lounge 🇦🇪",
        category = "Popular",
        country = "UAE",
        countryFlag = "🇦🇪",
        language = "Arabic / English",
        coverResKey = "pk",
        viewerCount = 3450,
        isPkBattle = true,
        pkOpponentUid = "host_sora",
        pkOpponentName = "Sora Takahashi",
        pkOpponentAvatarColor = 0xFFFF4081,
        pkHostScore = 9200L,
        pkOpponentScore = 10400L,
        pkEndTimeMillis = now + 180_000L,
      ),
      LiveStreamEntity(
        roomId = "room_sora",
        hostUid = "host_sora",
        hostName = "Sora Takahashi",
        hostLevel = 32,
        hostVipTier = 3,
        hostAvatarColor = 0xFFFF4081,
        title = "Shibuya Night Walk + Karaoke 🌸",
        category = "Trending",
        country = "Japan",
        countryFlag = "🇯🇵",
        language = "Japanese",
        coverResKey = "gradient_pink",
        viewerCount = 3980,
        isMultiGuest = true,
        guestNamesCsv = "Aria,Maya",
      ),
      LiveStreamEntity(
        roomId = "room_lucas",
        hostUid = "host_lucas",
        hostName = "Lucas Silva",
        hostLevel = 27,
        hostVipTier = 2,
        hostAvatarColor = 0xFF00E676,
        title = "Copa Vibes & Dance Challenge 🇧🇷",
        category = "Nearby",
        country = "Brazil",
        countryFlag = "🇧🇷",
        language = "Portuguese",
        coverResKey = "gradient_cyan",
        viewerCount = 1740,
      ),
    )
    dao.upsertStreams(streams)

    dao.insertComments(
      listOf(
        LiveCommentEntity(roomId = "room_maya", senderUid = "host_omar", senderName = "Omar", senderLevel = 29, message = "Let's go PK round 2! 🔥"),
        LiveCommentEntity(roomId = "room_maya", senderUid = "host_sora", senderName = "Sora", senderLevel = 32, message = "Sent 💎 Blue Diamond to Maya!", isGiftNotice = true),
        LiveCommentEntity(roomId = "room_aria", senderUid = "host_lucas", senderName = "Lucas", senderLevel = 27, message = "Play Wonderwall next please 🎸"),
        LiveCommentEntity(roomId = "room_hamza", senderUid = "host_maya", senderName = "Maya", senderLevel = 36, message = "Salaam from USA! Love the vibes 🇵🇰"),
      )
    )

    dao.insertChatMessages(
      listOf(
        ChatMessageEntity(
          threadId = threadId("user_me", "host_maya"),
          senderUid = "host_maya",
          receiverUid = "user_me",
          type = "TEXT",
          textContent = "Hey Zainab! Ready for our 1v1 PK Battle tonight?",
          createdAt = now - 3600_000L,
        ),
        ChatMessageEntity(
          threadId = threadId("user_me", "host_aria"),
          senderUid = "host_aria",
          receiverUid = "user_me",
          type = "TEXT",
          textContent = "Thanks for joining the multi-guest jam earlier!",
          createdAt = now - 7200_000L,
        ),
        ChatMessageEntity(
          threadId = threadId("user_me", "host_hamza"),
          senderUid = "host_hamza",
          receiverUid = "user_me",
          type = "TEXT",
          textContent = "StarWave agency monthly target is almost hit 🎉",
          createdAt = now - 10800_000L,
        ),
      )
    )

    dao.insertNotification(
      NotificationEntity(
        uid = "user_me",
        title = "Welcome to PulseLive!",
        body = "Your VIP 3 creator account & StarWave Agency dashboard are active.",
        category = "SYSTEM",
      )
    )
    dao.insertNotification(
      NotificationEntity(
        uid = "user_me",
        title = "PK Challenge Invite",
        body = "Maya Lin invited you to a 1v1 PK Battle!",
        category = "LIVE",
      )
    )

    dao.insertWalletTransaction(
      WalletTransactionEntity(
        uid = "user_me",
        type = "RECHARGE",
        title = "Starter VIP Coin Pack",
        coinsDelta = 8500L,
        diamondsDelta = 0L,
        amountUsd = 49.99,
        gateway = "Google Play",
        status = "COMPLETED",
      )
    )
    dao.insertGiftTransaction(
      GiftTransactionEntity(
        giftId = "g_rocket",
        giftName = "Galaxy Rocket",
        giftEmoji = "🚀",
        senderUid = "host_omar",
        senderName = "Omar Al-Mansoor",
        receiverUid = "user_me",
        receiverName = "Zainab Noor",
        roomId = "room_seed",
        coinsSpent = 3000L,
        diamondsEarned = 2400L,
        adminCommissionDiamonds = 600L,
      )
    )
  }

  fun threadId(uid1: String, uid2: String): String =
    if (uid1 < uid2) "${uid1}__${uid2}" else "${uid2}__${uid1}"

  suspend fun updateProfile(
    uid: String,
    username: String,
    bio: String,
    country: String,
    countryFlag: String,
    language: String,
    avatarUri: String?,
    coverUri: String?,
  ): Result<Unit> = runCatching {
    require(username.trim().length >= 2) { "Username must be at least 2 characters" }
    val user = dao.getUserById(uid) ?: error("User not found")
    dao.updateUser(
      user.copy(
        username = username.trim(),
        bio = bio.trim().take(200),
        country = country,
        countryFlag = countryFlag,
        language = language,
        avatarUri = avatarUri ?: user.avatarUri,
        coverUri = coverUri ?: user.coverUri,
      )
    )
  }

  suspend fun toggleFollow(followerUid: String, targetUid: String): Result<Boolean> = runCatching {
    require(followerUid != targetUid) { "Cannot follow yourself" }
    db.withTransaction {
      val currentlyFollowing = dao.isFollowing(followerUid, targetUid)
      val follower = dao.getUserById(followerUid) ?: error("User not found")
      val target = dao.getUserById(targetUid) ?: error("Target not found")
      if (currentlyFollowing) {
        dao.deleteFollow(followerUid, targetUid)
        dao.updateUser(follower.copy(followingCount = (follower.followingCount - 1).coerceAtLeast(0)))
        dao.updateUser(target.copy(followersCount = (target.followersCount - 1).coerceAtLeast(0)))
        false
      } else {
        dao.insertFollow(FollowEntity(followerUid, targetUid))
        dao.updateUser(follower.copy(followingCount = follower.followingCount + 1))
        dao.updateUser(target.copy(followersCount = target.followersCount + 1))
        dao.insertNotification(
          NotificationEntity(
            uid = targetUid,
            title = "New Follower",
            body = "${follower.username} started following you!",
            category = "LIVE",
          )
        )
        true
      }
    }
  }

  suspend fun startLiveBroadcast(
    hostUid: String,
    title: String,
    category: String,
    country: String,
    countryFlag: String,
    language: String,
    isPkBattle: Boolean,
    pkOpponentUid: String?,
    isMultiGuest: Boolean,
    beautyFilter: String,
    isFrontCamera: Boolean,
    micEnabled: Boolean,
  ): Result<LiveStreamEntity> = runCatching {
    val host = dao.getUserById(hostUid) ?: error("Host profile missing")
    require(!host.isBanned) { "Your account is currently suspended." }
    val cleanTitle = title.trim().ifBlank { "${host.username}'s Live Room" }
    val opponent = if (isPkBattle && pkOpponentUid != null) dao.getUserById(pkOpponentUid) else null
    val roomId = "room_${hostUid}_${System.currentTimeMillis() % 100000}"
    val stream = LiveStreamEntity(
      roomId = roomId,
      hostUid = host.uid,
      hostName = host.username,
      hostLevel = host.level,
      hostVipTier = host.vipTier,
      hostAvatarColor = host.avatarColorHex,
      title = cleanTitle,
      category = category,
      country = country,
      countryFlag = countryFlag,
      language = language,
      coverResKey = if (isPkBattle) "pk" else "studio",
      viewerCount = 12,
      isLive = true,
      isPkBattle = isPkBattle,
      pkOpponentUid = opponent?.uid,
      pkOpponentName = opponent?.username,
      pkOpponentAvatarColor = opponent?.avatarColorHex ?: 0xFF00E5FF,
      pkHostScore = 0L,
      pkOpponentScore = 0L,
      pkEndTimeMillis = if (isPkBattle) System.currentTimeMillis() + 180_000L else 0L,
      isMultiGuest = isMultiGuest,
      guestNamesCsv = if (isMultiGuest) "Seat 1 Open,Seat 2 Open,Seat 3 Open" else "",
      moderatorsCsv = "",
      micEnabled = micEnabled,
      beautyFilter = beautyFilter,
      isFrontCamera = isFrontCamera,
    )
    dao.upsertStream(stream)
    dao.insertComment(
      LiveCommentEntity(
        roomId = roomId,
        senderUid = "system",
        senderName = "System",
        senderLevel = 99,
        message = "Welcome to ${host.username}'s room! Keep chat respectful.",
        isSystemNotice = true,
      )
    )
    stream
  }

  suspend fun updateStreamControls(
    roomId: String,
    micEnabled: Boolean? = null,
    isFrontCamera: Boolean? = null,
    beautyFilter: String? = null,
    isMultiGuest: Boolean? = null,
  ) {
    val stream = dao.getStreamById(roomId) ?: return
    dao.upsertStream(
      stream.copy(
        micEnabled = micEnabled ?: stream.micEnabled,
        isFrontCamera = isFrontCamera ?: stream.isFrontCamera,
        beautyFilter = beautyFilter ?: stream.beautyFilter,
        isMultiGuest = isMultiGuest ?: stream.isMultiGuest,
      )
    )
  }

  suspend fun startPkInRoom(roomId: String, opponentUid: String): Result<Unit> = runCatching {
    val stream = dao.getStreamById(roomId) ?: error("Room not found")
    val opponent = dao.getUserById(opponentUid) ?: error("Opponent not found")
    dao.upsertStream(
      stream.copy(
        isPkBattle = true,
        pkOpponentUid = opponent.uid,
        pkOpponentName = opponent.username,
        pkOpponentAvatarColor = opponent.avatarColorHex,
        pkHostScore = 0L,
        pkOpponentScore = 0L,
        pkEndTimeMillis = System.currentTimeMillis() + 180_000L,
      )
    )
    dao.insertComment(
      LiveCommentEntity(
        roomId = roomId,
        senderUid = "system",
        senderName = "PK Arena",
        senderLevel = 99,
        message = "⚔️ 3-Minute 1v1 PK Battle started against ${opponent.username}!",
        isSystemNotice = true,
      )
    )
  }

  suspend fun toggleModerator(roomId: String, targetUid: String, targetName: String): Result<Boolean> = runCatching {
    val stream = dao.getStreamById(roomId) ?: error("Room not found")
    val mods = stream.moderatorsCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
    val added = if (mods.contains(targetUid)) {
      mods.remove(targetUid)
      false
    } else {
      mods.add(targetUid)
      true
    }
    dao.upsertStream(stream.copy(moderatorsCsv = mods.joinToString(",")))
    dao.insertComment(
      LiveCommentEntity(
        roomId = roomId,
        senderUid = "system",
        senderName = "System",
        senderLevel = 99,
        message = if (added) "🛡️ $targetName was promoted to Room Moderator." else "$targetName is no longer a Moderator.",
        isSystemNotice = true,
      )
    )
    added
  }

  suspend fun joinMultiGuestSeat(roomId: String, guestName: String): Result<Unit> = runCatching {
    val stream = dao.getStreamById(roomId) ?: error("Room not found")
    val seats = stream.guestNamesCsv.split(",").filter { it.isNotBlank() }.toMutableList()
    if (!seats.contains(guestName)) {
      val openIdx = seats.indexOfFirst { it.startsWith("Seat ") }
      if (openIdx >= 0) seats[openIdx] = guestName else if (seats.size < 4) seats.add(guestName)
      dao.upsertStream(stream.copy(isMultiGuest = true, guestNamesCsv = seats.joinToString(",")))
      dao.insertComment(
        LiveCommentEntity(
          roomId = roomId,
          senderUid = "system",
          senderName = "Multi-Guest",
          senderLevel = 99,
          message = "🎙️ $guestName joined a guest seat!",
          isSystemNotice = true,
        )
      )
    }
  }

  suspend fun endLiveBroadcast(roomId: String) {
    dao.endStream(roomId)
  }

  suspend fun sendRoomComment(roomId: String, senderUid: String, text: String): Result<Unit> = runCatching {
    val clean = text.trim()
    require(clean.isNotEmpty()) { "Message cannot be empty" }
    val user = dao.getUserById(senderUid) ?: error("User not found")
    require(!user.isBanned) { "Account is banned from commenting" }
    val stream = dao.getStreamById(roomId) ?: error("Stream ended")
    val isMod = stream.moderatorsCsv.split(",").contains(senderUid)
    dao.insertComment(
      LiveCommentEntity(
        roomId = roomId,
        senderUid = user.uid,
        senderName = user.username,
        senderLevel = user.level,
        message = clean.take(220),
        isModerator = isMod,
      )
    )
  }

  /**
   * Server-style atomic gift transaction:
   * Validates sender balance, deducts coins, calculates platform admin commission,
   * credits net diamonds to receiver, updates agency monthly performance, and scores PK battle.
   */
  suspend fun sendVirtualGift(
    senderUid: String,
    receiverUid: String,
    roomId: String,
    giftId: String,
    toPkOpponent: Boolean = false,
  ): Result<GiftTransactionEntity> = runCatching {
    val commissionRate = prefs.commissionPercent.first()
    db.withTransaction {
      val sender = dao.getUserById(senderUid) ?: error("Sender not found")
      require(!sender.isBanned) { "Suspended accounts cannot send gifts." }
      val gift = dao.getGiftById(giftId) ?: error("Gift unavailable")
      require(gift.isActive) { "This gift is currently disabled." }
      require(sender.coinsBalance >= gift.coinCost) {
        "Insufficient Coins! Need ${gift.coinCost} Coins, you have ${sender.coinsBalance}."
      }

      val stream = dao.getStreamById(roomId)
      val actualReceiverUid = if (toPkOpponent && stream?.pkOpponentUid != null) stream.pkOpponentUid else receiverUid
      val receiver = dao.getUserById(actualReceiverUid) ?: error("Host not found")

      val adminCut = (gift.diamondValue * commissionRate) / 100L
      val netDiamonds = (gift.diamondValue - adminCut).coerceAtLeast(1L)

      dao.updateUser(
        sender.copy(
          coinsBalance = sender.coinsBalance - gift.coinCost,
          level = (sender.level + (gift.coinCost / 1000L).toInt()).coerceAtLeast(sender.level),
        )
      )

      if (receiver.uid != sender.uid) {
        dao.updateUser(
          receiver.copy(
            diamondsBalance = receiver.diamondsBalance + netDiamonds,
            totalReceivedGifts = receiver.totalReceivedGifts + gift.diamondValue,
          )
        )
      } else {
        // Re-fetch in case sender == receiver in test room
        val refreshed = dao.getUserById(sender.uid)!!
        dao.updateUser(
          refreshed.copy(
            diamondsBalance = refreshed.diamondsBalance + netDiamonds,
            totalReceivedGifts = refreshed.totalReceivedGifts + gift.diamondValue,
          )
        )
      }

      if (receiver.agencyId != null) {
        dao.getAgencyById(receiver.agencyId)?.let { ag ->
          dao.upsertAgency(ag.copy(currentMonthDiamonds = ag.currentMonthDiamonds + netDiamonds))
        }
      }

      if (stream != null && stream.isPkBattle) {
        val updatedStream = if (toPkOpponent) {
          stream.copy(pkOpponentScore = stream.pkOpponentScore + gift.coinCost)
        } else {
          stream.copy(pkHostScore = stream.pkHostScore + gift.coinCost)
        }
        dao.upsertStream(updatedStream)
      }

      val tx = GiftTransactionEntity(
        giftId = gift.giftId,
        giftName = gift.name,
        giftEmoji = gift.emoji,
        senderUid = sender.uid,
        senderName = sender.username,
        receiverUid = receiver.uid,
        receiverName = receiver.username,
        roomId = roomId,
        coinsSpent = gift.coinCost,
        diamondsEarned = netDiamonds,
        adminCommissionDiamonds = adminCut,
      )
      dao.insertGiftTransaction(tx)

      dao.insertWalletTransaction(
        WalletTransactionEntity(
          uid = sender.uid,
          type = "GIFT_SENT",
          title = "Sent ${gift.emoji} ${gift.name} to ${receiver.username}",
          coinsDelta = -gift.coinCost,
          diamondsDelta = 0L,
          amountUsd = 0.0,
          gateway = "Coin Ledger",
          status = "COMPLETED",
        )
      )
      dao.insertWalletTransaction(
        WalletTransactionEntity(
          uid = receiver.uid,
          type = "GIFT_RECEIVED",
          title = "Gift ${gift.emoji} ${gift.name} from ${sender.username} (-${commissionRate}% fee)",
          coinsDelta = 0L,
          diamondsDelta = netDiamonds,
          amountUsd = 0.0,
          gateway = "Host Earnings",
          status = "COMPLETED",
        )
      )

      if (stream != null) {
        dao.insertComment(
          LiveCommentEntity(
            roomId = roomId,
            senderUid = sender.uid,
            senderName = sender.username,
            senderLevel = sender.level,
            message = "sent ${gift.emoji} ${gift.name} (${gift.coinCost} Coins) to ${receiver.username}!",
            isGiftNotice = true,
          )
        )
      }

      dao.insertNotification(
        NotificationEntity(
          uid = receiver.uid,
          title = "Gift Received ${gift.emoji}",
          body = "${sender.username} sent you ${gift.name} (+${netDiamonds} Diamonds).",
          category = "GIFT",
        )
      )

      tx
    }
  }

  suspend fun rechargeCoins(
    uid: String,
    coinsAmount: Long,
    usdPrice: Double,
    gateway: String,
  ): Result<Unit> = runCatching {
    require(coinsAmount > 0) { "Invalid coin package" }
    db.withTransaction {
      val user = dao.getUserById(uid) ?: error("User not found")
      require(!user.isBanned) { "Account is banned." }
      dao.updateUser(user.copy(coinsBalance = user.coinsBalance + coinsAmount))
      dao.insertWalletTransaction(
        WalletTransactionEntity(
          uid = uid,
          type = "RECHARGE",
          title = "Recharged $coinsAmount Coins",
          coinsDelta = coinsAmount,
          diamondsDelta = 0L,
          amountUsd = usdPrice,
          gateway = gateway,
          status = "COMPLETED",
        )
      )
      dao.insertNotification(
        NotificationEntity(
          uid = uid,
          title = "Coins Added!",
          body = "$coinsAmount Coins credited via $gateway.",
          category = "WALLET",
        )
      )
    }
  }

  suspend fun requestWithdrawal(
    uid: String,
    diamondsAmount: Long,
    payoutMethod: String,
    accountDetails: String,
  ): Result<Unit> = runCatching {
    require(diamondsAmount >= 500L) { "Minimum withdrawal is 500 Diamonds." }
    require(accountDetails.trim().length >= 4) { "Enter valid payout account details." }
    val commissionRate = prefs.commissionPercent.first()
    db.withTransaction {
      val user = dao.getUserById(uid) ?: error("User not found")
      require(!user.isBanned) { "Suspended accounts cannot withdraw." }
      require(user.diamondsBalance >= diamondsAmount) {
        "Insufficient Diamonds! Available: ${user.diamondsBalance}"
      }
      val grossUsd = diamondsAmount / 100.0
      val netUsd = grossUsd * (1.0 - commissionRate / 100.0)
      dao.updateUser(user.copy(diamondsBalance = user.diamondsBalance - diamondsAmount))
      dao.insertWithdrawal(
        WithdrawalRequestEntity(
          uid = uid,
          username = user.username,
          diamondsAmount = diamondsAmount,
          grossUsd = grossUsd,
          commissionPercent = commissionRate,
          netUsd = netUsd,
          payoutMethod = payoutMethod,
          accountDetails = accountDetails.trim(),
          status = "PENDING",
        )
      )
      dao.insertWalletTransaction(
        WalletTransactionEntity(
          uid = uid,
          type = "WITHDRAWAL",
          title = "Withdrawal Request ($payoutMethod)",
          coinsDelta = 0L,
          diamondsDelta = -diamondsAmount,
          amountUsd = netUsd,
          gateway = payoutMethod,
          status = "PENDING",
        )
      )
    }
  }

  suspend fun sendChatMessage(
    senderUid: String,
    receiverUid: String,
    type: String,
    textContent: String,
    mediaUri: String? = null,
    voiceDurationSec: Int = 0,
  ): Result<Unit> = runCatching {
    val tid = threadId(senderUid, receiverUid)
    val sender = dao.getUserById(senderUid) ?: error("Sender missing")
    dao.insertChatMessage(
      ChatMessageEntity(
        threadId = tid,
        senderUid = senderUid,
        receiverUid = receiverUid,
        type = type,
        textContent = textContent,
        mediaUri = mediaUri,
        voiceDurationSec = voiceDurationSec,
      )
    )
    dao.insertNotification(
      NotificationEntity(
        uid = receiverUid,
        title = "New Message from ${sender.username}",
        body = when (type) {
          "IMAGE" -> "📷 Sent a photo"
          "VOICE" -> "🎤 Voice message (${voiceDurationSec}s)"
          else -> textContent.take(60)
        },
        category = "SYSTEM",
      )
    )
  }

  suspend fun markThreadRead(threadId: String, uid: String) = dao.markThreadRead(threadId, uid)

  suspend fun toggleBlockUser(blockerUid: String, blockedUid: String, currentlyBlocked: Boolean) {
    if (currentlyBlocked) {
      dao.deleteBlock(blockerUid, blockedUid)
    } else {
      dao.insertBlock(BlockEntity(blockerUid, blockedUid))
    }
  }

  suspend fun submitUserReport(
    reporterUid: String,
    targetUid: String,
    targetName: String,
    reason: String,
    details: String,
  ): Result<Unit> = runCatching {
    require(reason.isNotBlank()) { "Select a report reason" }
    dao.insertReport(
      ReportEntity(
        reporterUid = reporterUid,
        targetUid = targetUid,
        targetName = targetName,
        reason = reason,
        details = details.trim().ifBlank { "Reported via in-app moderation" },
      )
    )
  }

  // Agency System
  suspend fun registerAgency(
    ownerUid: String,
    name: String,
    country: String,
    description: String,
    commissionPercent: Int,
  ): Result<AgencyEntity> = runCatching {
    require(name.trim().length >= 3) { "Agency name must be at least 3 characters" }
    val owner = dao.getUserById(ownerUid) ?: error("User not found")
    val agencyId = "ag_${UUID.randomUUID().toString().take(8)}"
    val agency = AgencyEntity(
      agencyId = agencyId,
      name = name.trim(),
      ownerUid = ownerUid,
      ownerName = owner.username,
      country = country,
      description = description.trim(),
      commissionPercent = commissionPercent.coerceIn(5, 30),
      monthlyTargetDiamonds = 100000L,
      currentMonthDiamonds = 0L,
      isVerified = true,
    )
    db.withTransaction {
      dao.upsertAgency(agency)
      dao.updateUser(owner.copy(agencyId = agencyId))
    }
    agency
  }

  suspend fun recruitHostToAgency(agencyId: String, userCode: String): Result<UserEntity> = runCatching {
    val cleanCode = userCode.trim()
    val target = dao.getUserByCode(cleanCode) ?: error("No user found with User ID $cleanCode")
    val updated = target.copy(agencyId = agencyId)
    dao.updateUser(updated)
    dao.insertNotification(
      NotificationEntity(
        uid = target.uid,
        title = "Agency Recruitment",
        body = "You joined an official Creator Agency!",
        category = "AGENCY",
      )
    )
    updated
  }

  // Admin Panel Operations
  suspend fun adminToggleBan(targetUid: String): Result<Boolean> = runCatching {
    val user = dao.getUserById(targetUid) ?: error("User not found")
    val nextBanned = !user.isBanned
    dao.updateUser(user.copy(isBanned = nextBanned))
    if (nextBanned) {
      // End active streams if banned
      dao.observeActiveStreams().first().filter { it.hostUid == targetUid }.forEach {
        dao.endStream(it.roomId)
      }
    }
    nextBanned
  }

  suspend fun adminAdjustWallet(targetUid: String, coinsDelta: Long, diamondsDelta: Long): Result<Unit> = runCatching {
    db.withTransaction {
      val user = dao.getUserById(targetUid) ?: error("User not found")
      val nextCoins = (user.coinsBalance + coinsDelta).coerceAtLeast(0L)
      val nextDiamonds = (user.diamondsBalance + diamondsDelta).coerceAtLeast(0L)
      dao.updateUser(user.copy(coinsBalance = nextCoins, diamondsBalance = nextDiamonds))
      dao.insertWalletTransaction(
        WalletTransactionEntity(
          uid = targetUid,
          type = "ADMIN_ADJUST",
          title = "Admin Adjustment",
          coinsDelta = coinsDelta,
          diamondsDelta = diamondsDelta,
          amountUsd = 0.0,
          gateway = "Admin Console",
          status = "COMPLETED",
        )
      )
    }
  }

  suspend fun adminProcessWithdrawal(withdrawalId: Long, approve: Boolean): Result<Unit> = runCatching {
    db.withTransaction {
      val req = dao.getWithdrawalById(withdrawalId) ?: error("Request not found")
      require(req.status == "PENDING") { "Withdrawal already processed" }
      val newStatus = if (approve) "APPROVED" else "REJECTED"
      dao.updateWithdrawal(req.copy(status = newStatus))
      if (!approve) {
        // Refund diamonds on rejection
        val user = dao.getUserById(req.uid)
        if (user != null) {
          dao.updateUser(user.copy(diamondsBalance = user.diamondsBalance + req.diamondsAmount))
        }
      }
      dao.insertNotification(
        NotificationEntity(
          uid = req.uid,
          title = if (approve) "Withdrawal Approved ✅" else "Withdrawal Rejected",
          body = if (approve) {
            "$${String.format("%.2f", req.netUsd)} payout approved via ${req.payoutMethod}."
          } else {
            "${req.diamondsAmount} Diamonds refunded to your wallet."
          },
          category = "WALLET",
        )
      )
    }
  }

  suspend fun adminUpsertGift(gift: VirtualGiftEntity) = dao.upsertGift(gift)
  suspend fun adminCloseRoom(roomId: String) = dao.endStream(roomId)
  suspend fun adminUpdateReport(reportId: Long, status: String) = dao.updateReportStatus(reportId, status)
  suspend fun adminToggleAgencyVerified(agencyId: String) {
    val ag = dao.getAgencyById(agencyId) ?: return
    dao.upsertAgency(ag.copy(isVerified = !ag.isVerified, isSuspended = !ag.isSuspended))
  }

  suspend fun markNotificationsRead(uid: String) = dao.markAllNotificationsRead(uid)

  companion object {
    @Volatile
    private var INSTANCE: PulseLiveRepository? = null

    fun get(context: Context): PulseLiveRepository {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: PulseLiveRepository(
          PulseLiveDatabase.getInstance(context),
          UserPreferences(context.applicationContext),
        ).also { INSTANCE = it }
      }
    }
  }
}
