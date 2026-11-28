package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [
    UserEntity::class,
    LiveStreamEntity::class,
    LiveCommentEntity::class,
    VirtualGiftEntity::class,
    GiftTransactionEntity::class,
    WalletTransactionEntity::class,
    WithdrawalRequestEntity::class,
    ChatMessageEntity::class,
    FollowEntity::class,
    BlockEntity::class,
    ReportEntity::class,
    AgencyEntity::class,
    NotificationEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class PulseLiveDatabase : RoomDatabase() {
  abstract fun dao(): PulseLiveDao

  companion object {
    @Volatile
    private var INSTANCE: PulseLiveDatabase? = null

    fun getInstance(context: Context): PulseLiveDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          PulseLiveDatabase::class.java,
          "pulselive_db",
        ).build().also { INSTANCE = it }
      }
    }
  }
}
