package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
  @PrimaryKey val uid: String,
  val username: String,
  val userCode: String,
  val bio: String,
  val avatarColorHex: Long,
  val avatarUri: String? = null,
  val coverResKey: String = "cover_default",
  val coverUri: String? = null,
  val country: String,
  val countryFlag: String,
  val language: String,
  val level: Int = 1,
  val vipTier: Int = 0,
  val followersCount: Int = 0,
  val followingCount: Int = 0,
  val coinsBalance: Long = 0L,
  val diamondsBalance: Long = 0L,
  val totalReceivedGifts: Long = 0L,
  val isOnline: Boolean = true,
  val isBanned: Boolean = false,
  val isAdmin: Boolean = false,
  val agencyId: String? = null,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "live_streams")
data class LiveStreamEntity(
  @PrimaryKey val roomId: String,
  val hostUid: String,
  val hostName: String,
  val hostLevel: Int,
  val hostVipTier: Int,
  val hostAvatarColor: Long,
  val title: String,
  val category: String, // Trending, Popular, Nearby, Music, Gaming, Talk
  val country: String,
  val countryFlag: String,
  val language: String,
  val coverResKey: String, // studio, music, pk, gradient
  val viewerCount: Int,
  val isLive: Boolean = true,
  val isPkBattle: Boolean = false,
  val pkOpponentUid: String? = null,
  val pkOpponentName: String? = null,
  val pkOpponentAvatarColor: Long = 0xFF00E5FF,
  val pkHostScore: Long = 0L,
  val pkOpponentScore: Long = 0L,
  val pkEndTimeMillis: Long = 0L,
  val isMultiGuest: Boolean = false,
  val guestNamesCsv: String = "",
  val moderatorsCsv: String = "",
  val micEnabled: Boolean = true,
  val beautyFilter: String = "Natural",
  val isFrontCamera: Boolean = true,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "live_comments")
data class LiveCommentEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val roomId: String,
  val senderUid: String,
  val senderName: String,
  val senderLevel: Int,
  val message: String,
  val isGiftNotice: Boolean = false,
  val isSystemNotice: Boolean = false,
  val isModerator: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "virtual_gifts")
data class VirtualGiftEntity(
  @PrimaryKey val giftId: String,
  val name: String,
  val emoji: String,
  val coinCost: Long,
  val diamondValue: Long,
  val category: String, // Classic, Luxury, Effect
  val animationStyle: String, // PULSE, HEARTS, SPARKLE, CAR, ROCKET, CROWN
  val isActive: Boolean = true,
)

@Entity(tableName = "gift_transactions")
data class GiftTransactionEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val giftId: String,
  val giftName: String,
  val giftEmoji: String,
  val senderUid: String,
  val senderName: String,
  val receiverUid: String,
  val receiverName: String,
  val roomId: String,
  val coinsSpent: Long,
  val diamondsEarned: Long,
  val adminCommissionDiamonds: Long,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "wallet_transactions")
data class WalletTransactionEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val uid: String,
  val type: String, // RECHARGE, GIFT_SENT, GIFT_RECEIVED, WITHDRAWAL, ADMIN_ADJUST
  val title: String,
  val coinsDelta: Long,
  val diamondsDelta: Long,
  val amountUsd: Double,
  val gateway: String,
  val status: String, // COMPLETED, PENDING, APPROVED, REJECTED
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "withdrawal_requests")
data class WithdrawalRequestEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val uid: String,
  val username: String,
  val diamondsAmount: Long,
  val grossUsd: Double,
  val commissionPercent: Int,
  val netUsd: Double,
  val payoutMethod: String,
  val accountDetails: String,
  val status: String, // PENDING, APPROVED, REJECTED
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val threadId: String,
  val senderUid: String,
  val receiverUid: String,
  val type: String, // TEXT, IMAGE, VOICE
  val textContent: String,
  val mediaUri: String? = null,
  val voiceDurationSec: Int = 0,
  val isRead: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "follow_relations", primaryKeys = ["followerUid", "targetUid"])
data class FollowEntity(
  val followerUid: String,
  val targetUid: String,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "block_relations", primaryKeys = ["blockerUid", "blockedUid"])
data class BlockEntity(
  val blockerUid: String,
  val blockedUid: String,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "user_reports")
data class ReportEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val reporterUid: String,
  val targetUid: String,
  val targetName: String,
  val reason: String,
  val details: String,
  val status: String = "OPEN", // OPEN, RESOLVED, DISMISSED
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "agencies")
data class AgencyEntity(
  @PrimaryKey val agencyId: String,
  val name: String,
  val ownerUid: String,
  val ownerName: String,
  val country: String,
  val description: String,
  val commissionPercent: Int = 10,
  val monthlyTargetDiamonds: Long = 50000L,
  val currentMonthDiamonds: Long = 0L,
  val isVerified: Boolean = true,
  val isSuspended: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "notifications")
data class NotificationEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val uid: String,
  val title: String,
  val body: String,
  val category: String, // GIFT, LIVE, SYSTEM, WALLET, AGENCY
  val isRead: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)
