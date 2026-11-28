package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PulseLiveDao {
  // Users
  @Query("SELECT * FROM users ORDER BY totalReceivedGifts DESC")
  fun observeAllUsers(): Flow<List<UserEntity>>

  @Query("SELECT * FROM users WHERE uid = :uid")
  fun observeUser(uid: String): Flow<UserEntity?>

  @Query("SELECT * FROM users WHERE uid = :uid")
  suspend fun getUserById(uid: String): UserEntity?

  @Query("SELECT * FROM users WHERE userCode = :code LIMIT 1")
  suspend fun getUserByCode(code: String): UserEntity?

  @Query("SELECT * FROM users WHERE agencyId = :agencyId ORDER BY totalReceivedGifts DESC")
  fun observeAgencyHosts(agencyId: String): Flow<List<UserEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertUser(user: UserEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertUsers(users: List<UserEntity>)

  @Update
  suspend fun updateUser(user: UserEntity)

  // Live Streams
  @Query("SELECT * FROM live_streams WHERE isLive = 1 ORDER BY viewerCount DESC")
  fun observeActiveStreams(): Flow<List<LiveStreamEntity>>

  @Query("SELECT * FROM live_streams ORDER BY createdAt DESC")
  fun observeAllStreams(): Flow<List<LiveStreamEntity>>

  @Query("SELECT * FROM live_streams WHERE roomId = :roomId")
  fun observeStream(roomId: String): Flow<LiveStreamEntity?>

  @Query("SELECT * FROM live_streams WHERE roomId = :roomId")
  suspend fun getStreamById(roomId: String): LiveStreamEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertStream(stream: LiveStreamEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertStreams(streams: List<LiveStreamEntity>)

  @Query("UPDATE live_streams SET isLive = 0 WHERE roomId = :roomId")
  suspend fun endStream(roomId: String)

  // Live Comments
  @Query("SELECT * FROM live_comments WHERE roomId = :roomId ORDER BY createdAt ASC")
  fun observeRoomComments(roomId: String): Flow<List<LiveCommentEntity>>

  @Insert
  suspend fun insertComment(comment: LiveCommentEntity)

  @Insert
  suspend fun insertComments(comments: List<LiveCommentEntity>)

  // Virtual Gifts
  @Query("SELECT * FROM virtual_gifts ORDER BY coinCost ASC")
  fun observeAllGifts(): Flow<List<VirtualGiftEntity>>

  @Query("SELECT * FROM virtual_gifts WHERE isActive = 1 ORDER BY coinCost ASC")
  fun observeActiveGifts(): Flow<List<VirtualGiftEntity>>

  @Query("SELECT * FROM virtual_gifts WHERE giftId = :giftId")
  suspend fun getGiftById(giftId: String): VirtualGiftEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertGift(gift: VirtualGiftEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertGifts(gifts: List<VirtualGiftEntity>)

  // Gift Transactions
  @Query("SELECT * FROM gift_transactions ORDER BY createdAt DESC")
  fun observeAllGiftTransactions(): Flow<List<GiftTransactionEntity>>

  @Query("SELECT * FROM gift_transactions WHERE receiverUid = :uid ORDER BY createdAt DESC")
  fun observeReceivedGifts(uid: String): Flow<List<GiftTransactionEntity>>

  @Insert
  suspend fun insertGiftTransaction(tx: GiftTransactionEntity)

  @Insert
  suspend fun insertGiftTransactions(txs: List<GiftTransactionEntity>)

  // Wallet Transactions
  @Query("SELECT * FROM wallet_transactions WHERE uid = :uid ORDER BY createdAt DESC")
  fun observeWalletTransactions(uid: String): Flow<List<WalletTransactionEntity>>

  @Query("SELECT * FROM wallet_transactions ORDER BY createdAt DESC")
  fun observeAllWalletTransactions(): Flow<List<WalletTransactionEntity>>

  @Insert
  suspend fun insertWalletTransaction(tx: WalletTransactionEntity)

  // Withdrawals
  @Query("SELECT * FROM withdrawal_requests WHERE uid = :uid ORDER BY createdAt DESC")
  fun observeUserWithdrawals(uid: String): Flow<List<WithdrawalRequestEntity>>

  @Query("SELECT * FROM withdrawal_requests ORDER BY createdAt DESC")
  fun observeAllWithdrawals(): Flow<List<WithdrawalRequestEntity>>

  @Query("SELECT * FROM withdrawal_requests WHERE id = :id")
  suspend fun getWithdrawalById(id: Long): WithdrawalRequestEntity?

  @Insert
  suspend fun insertWithdrawal(req: WithdrawalRequestEntity)

  @Update
  suspend fun updateWithdrawal(req: WithdrawalRequestEntity)

  // Chat Messages
  @Query("SELECT * FROM chat_messages WHERE senderUid = :uid OR receiverUid = :uid ORDER BY createdAt DESC")
  fun observeAllUserMessages(uid: String): Flow<List<ChatMessageEntity>>

  @Query("SELECT * FROM chat_messages WHERE threadId = :threadId ORDER BY createdAt ASC")
  fun observeThreadMessages(threadId: String): Flow<List<ChatMessageEntity>>

  @Insert
  suspend fun insertChatMessage(msg: ChatMessageEntity)

  @Insert
  suspend fun insertChatMessages(msgs: List<ChatMessageEntity>)

  @Query("UPDATE chat_messages SET isRead = 1 WHERE threadId = :threadId AND receiverUid = :uid")
  suspend fun markThreadRead(threadId: String, uid: String)

  // Follow & Block
  @Query("SELECT targetUid FROM follow_relations WHERE followerUid = :uid")
  fun observeFollowingUids(uid: String): Flow<List<String>>

  @Query("SELECT EXISTS(SELECT 1 FROM follow_relations WHERE followerUid = :followerUid AND targetUid = :targetUid)")
  suspend fun isFollowing(followerUid: String, targetUid: String): Boolean

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertFollow(follow: FollowEntity)

  @Query("DELETE FROM follow_relations WHERE followerUid = :followerUid AND targetUid = :targetUid")
  suspend fun deleteFollow(followerUid: String, targetUid: String)

  @Query("SELECT blockedUid FROM block_relations WHERE blockerUid = :uid")
  fun observeBlockedUids(uid: String): Flow<List<String>>

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertBlock(block: BlockEntity)

  @Query("DELETE FROM block_relations WHERE blockerUid = :blockerUid AND blockedUid = :blockedUid")
  suspend fun deleteBlock(blockerUid: String, blockedUid: String)

  // Reports
  @Query("SELECT * FROM user_reports ORDER BY createdAt DESC")
  fun observeAllReports(): Flow<List<ReportEntity>>

  @Insert
  suspend fun insertReport(report: ReportEntity)

  @Query("UPDATE user_reports SET status = :status WHERE id = :reportId")
  suspend fun updateReportStatus(reportId: Long, status: String)

  // Agencies
  @Query("SELECT * FROM agencies ORDER BY currentMonthDiamonds DESC")
  fun observeAllAgencies(): Flow<List<AgencyEntity>>

  @Query("SELECT * FROM agencies WHERE agencyId = :agencyId")
  suspend fun getAgencyById(agencyId: String): AgencyEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAgency(agency: AgencyEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAgencies(agencies: List<AgencyEntity>)

  // Notifications
  @Query("SELECT * FROM notifications WHERE uid = :uid ORDER BY createdAt DESC")
  fun observeNotifications(uid: String): Flow<List<NotificationEntity>>

  @Insert
  suspend fun insertNotification(notification: NotificationEntity)

  @Query("UPDATE notifications SET isRead = 1 WHERE uid = :uid")
  suspend fun markAllNotificationsRead(uid: String)
}
