package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.data.repository.PulseLiveRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class GiftEffectState(
  val id: Long = System.currentTimeMillis(),
  val giftName: String,
  val giftEmoji: String,
  val senderName: String,
  val receiverName: String,
  val animationStyle: String,
  val coinsSpent: Long,
)

@OptIn(ExperimentalCoroutinesApi::class)
class PulseLiveViewModel(application: Application) : AndroidViewModel(application) {
  private val repo = PulseLiveRepository.get(application)

  init {
    viewModelScope.launch {
      repo.ensureSeeded()
    }
  }

  val isDarkTheme: StateFlow<Boolean> = repo.isDarkTheme
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

  val activeUid: StateFlow<String> = repo.activeUid
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "user_me")

  val commissionPercent: StateFlow<Int> = repo.commissionPercent
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 20)

  val isAdminUnlocked: StateFlow<Boolean> = repo.isAdminUnlocked
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

  val currentUser: StateFlow<UserEntity?> = activeUid
    .flatMapLatest { uid -> repo.observeUser(uid) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

  val allUsers: StateFlow<List<UserEntity>> = repo.observeAllUsers()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val activeStreams: StateFlow<List<LiveStreamEntity>> = repo.observeActiveStreams()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allStreams: StateFlow<List<LiveStreamEntity>> = repo.observeAllStreams()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val activeGifts: StateFlow<List<VirtualGiftEntity>> = repo.observeActiveGifts()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allGifts: StateFlow<List<VirtualGiftEntity>> = repo.observeAllGifts()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val followingUids: StateFlow<Set<String>> = activeUid
    .flatMapLatest { repo.observeFollowingUids(it) }
    .map { it.toSet() }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

  val blockedUids: StateFlow<Set<String>> = activeUid
    .flatMapLatest { repo.observeBlockedUids(it) }
    .map { it.toSet() }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

  val notifications: StateFlow<List<NotificationEntity>> = activeUid
    .flatMapLatest { repo.observeNotifications(it) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val agencies: StateFlow<List<AgencyEntity>> = repo.observeAllAgencies()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val walletTransactions: StateFlow<List<WalletTransactionEntity>> = activeUid
    .flatMapLatest { repo.observeWalletTransactions(it) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val receivedGifts: StateFlow<List<GiftTransactionEntity>> = activeUid
    .flatMapLatest { repo.observeReceivedGifts(it) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allGiftTransactions: StateFlow<List<GiftTransactionEntity>> = repo.observeAllGiftTransactions()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val userWithdrawals: StateFlow<List<WithdrawalRequestEntity>> = activeUid
    .flatMapLatest { repo.observeUserWithdrawals(it) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allWithdrawals: StateFlow<List<WithdrawalRequestEntity>> = repo.observeAllWithdrawals()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allReports: StateFlow<List<ReportEntity>> = repo.observeAllReports()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  val allMessages: StateFlow<List<ChatMessageEntity>> = activeUid
    .flatMapLatest { repo.observeAllUserMessages(it) }
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

  private val _snackMessage = MutableStateFlow<String?>(null)
  val snackMessage: StateFlow<String?> = _snackMessage.asStateFlow()

  private val _activeGiftEffect = MutableStateFlow<GiftEffectState?>(null)
  val activeGiftEffect: StateFlow<GiftEffectState?> = _activeGiftEffect.asStateFlow()

  fun clearSnack() { _snackMessage.value = null }
  fun showSnack(msg: String) { _snackMessage.value = msg }
  fun clearGiftEffect() { _activeGiftEffect.value = null }

  fun observeStream(roomId: String): Flow<LiveStreamEntity?> = repo.observeStream(roomId)
  fun observeRoomComments(roomId: String): Flow<List<LiveCommentEntity>> = repo.observeRoomComments(roomId)
  fun observeThreadMessages(otherUid: String): Flow<List<ChatMessageEntity>> = activeUid
    .flatMapLatest { me -> repo.observeThreadMessages(repo.threadId(me, otherUid)) }
  fun observeAgencyHosts(agencyId: String): Flow<List<UserEntity>> = repo.observeAgencyHosts(agencyId)

  fun toggleTheme() {
    viewModelScope.launch { repo.setDarkTheme(!isDarkTheme.value) }
  }

  fun switchAccount(uid: String) {
    viewModelScope.launch {
      repo.setActiveUid(uid)
      showSnack("Switched active account")
    }
  }

  fun updateProfile(
    username: String,
    bio: String,
    country: String,
    countryFlag: String,
    language: String,
    avatarUri: String?,
    coverUri: String?,
  ) {
    viewModelScope.launch {
      repo.updateProfile(activeUid.value, username, bio, country, countryFlag, language, avatarUri, coverUri)
        .onSuccess { showSnack("Profile updated") }
        .onFailure { showSnack(it.message ?: "Failed to update profile") }
    }
  }

  fun toggleFollow(targetUid: String) {
    viewModelScope.launch {
      repo.toggleFollow(activeUid.value, targetUid)
        .onSuccess { followed -> showSnack(if (followed) "Followed creator!" else "Unfollowed") }
        .onFailure { showSnack(it.message ?: "Action failed") }
    }
  }

  fun startBroadcast(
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
    onCreated: (String) -> Unit,
  ) {
    viewModelScope.launch {
      repo.startLiveBroadcast(
        hostUid = activeUid.value,
        title = title,
        category = category,
        country = country,
        countryFlag = countryFlag,
        language = language,
        isPkBattle = isPkBattle,
        pkOpponentUid = pkOpponentUid,
        isMultiGuest = isMultiGuest,
        beautyFilter = beautyFilter,
        isFrontCamera = isFrontCamera,
        micEnabled = micEnabled,
      ).onSuccess { stream ->
        onCreated(stream.roomId)
      }.onFailure {
        showSnack(it.message ?: "Could not start broadcast")
      }
    }
  }

  fun updateStreamControls(
    roomId: String,
    micEnabled: Boolean? = null,
    isFrontCamera: Boolean? = null,
    beautyFilter: String? = null,
    isMultiGuest: Boolean? = null,
  ) {
    viewModelScope.launch {
      repo.updateStreamControls(roomId, micEnabled, isFrontCamera, beautyFilter, isMultiGuest)
    }
  }

  fun startPkInRoom(roomId: String, opponentUid: String) {
    viewModelScope.launch {
      repo.startPkInRoom(roomId, opponentUid)
        .onSuccess { showSnack("1v1 PK Battle Started!") }
        .onFailure { showSnack(it.message ?: "Failed to start PK") }
    }
  }

  fun toggleModerator(roomId: String, targetUid: String, targetName: String) {
    viewModelScope.launch {
      repo.toggleModerator(roomId, targetUid, targetName)
        .onSuccess { added -> showSnack(if (added) "$targetName is now a Moderator" else "Removed Moderator") }
        .onFailure { showSnack(it.message ?: "Failed") }
    }
  }

  fun joinMultiGuestSeat(roomId: String) {
    viewModelScope.launch {
      val name = currentUser.value?.username ?: "Guest"
      repo.joinMultiGuestSeat(roomId, name)
    }
  }

  fun endBroadcast(roomId: String) {
    viewModelScope.launch { repo.endLiveBroadcast(roomId) }
  }

  fun sendRoomComment(roomId: String, text: String) {
    viewModelScope.launch {
      repo.sendRoomComment(roomId, activeUid.value, text)
        .onFailure { showSnack(it.message ?: "Failed to send comment") }
    }
  }

  fun sendVirtualGift(
    receiverUid: String,
    roomId: String,
    gift: VirtualGiftEntity,
    toPkOpponent: Boolean = false,
  ) {
    viewModelScope.launch {
      repo.sendVirtualGift(activeUid.value, receiverUid, roomId, gift.giftId, toPkOpponent)
        .onSuccess { tx ->
          _activeGiftEffect.value = GiftEffectState(
            giftName = tx.giftName,
            giftEmoji = tx.giftEmoji,
            senderName = tx.senderName,
            receiverName = tx.receiverName,
            animationStyle = gift.animationStyle,
            coinsSpent = tx.coinsSpent,
          )
        }
        .onFailure { showSnack(it.message ?: "Could not send gift") }
    }
  }

  fun rechargeCoins(coinsAmount: Long, usdPrice: Double, gateway: String) {
    viewModelScope.launch {
      repo.rechargeCoins(activeUid.value, coinsAmount, usdPrice, gateway)
        .onSuccess { showSnack("+$coinsAmount Coins added via $gateway!") }
        .onFailure { showSnack(it.message ?: "Recharge failed") }
    }
  }

  fun requestWithdrawal(diamondsAmount: Long, payoutMethod: String, accountDetails: String) {
    viewModelScope.launch {
      repo.requestWithdrawal(activeUid.value, diamondsAmount, payoutMethod, accountDetails)
        .onSuccess { showSnack("Withdrawal request submitted!") }
        .onFailure { showSnack(it.message ?: "Withdrawal failed") }
    }
  }

  fun sendChatMessage(
    receiverUid: String,
    type: String,
    textContent: String,
    mediaUri: String? = null,
    voiceDurationSec: Int = 0,
  ) {
    viewModelScope.launch {
      repo.sendChatMessage(activeUid.value, receiverUid, type, textContent, mediaUri, voiceDurationSec)
        .onFailure { showSnack(it.message ?: "Failed to send message") }
    }
  }

  fun markThreadRead(otherUid: String) {
    viewModelScope.launch {
      repo.markThreadRead(repo.threadId(activeUid.value, otherUid), activeUid.value)
    }
  }

  fun toggleBlock(targetUid: String) {
    viewModelScope.launch {
      val currentlyBlocked = blockedUids.value.contains(targetUid)
      repo.toggleBlockUser(activeUid.value, targetUid, currentlyBlocked)
      showSnack(if (currentlyBlocked) "User unblocked" else "User blocked")
    }
  }

  fun reportUser(targetUid: String, targetName: String, reason: String, details: String) {
    viewModelScope.launch {
      repo.submitUserReport(activeUid.value, targetUid, targetName, reason, details)
        .onSuccess { showSnack("Report submitted for admin review") }
        .onFailure { showSnack(it.message ?: "Report failed") }
    }
  }

  fun registerAgency(name: String, country: String, description: String, commissionPercent: Int) {
    viewModelScope.launch {
      repo.registerAgency(activeUid.value, name, country, description, commissionPercent)
        .onSuccess { showSnack("Agency '${it.name}' registered!") }
        .onFailure { showSnack(it.message ?: "Registration failed") }
    }
  }

  fun recruitHost(agencyId: String, userCode: String) {
    viewModelScope.launch {
      repo.recruitHostToAgency(agencyId, userCode)
        .onSuccess { showSnack("${it.username} recruited to agency!") }
        .onFailure { showSnack(it.message ?: "Recruitment failed") }
    }
  }

  fun markNotificationsRead() {
    viewModelScope.launch { repo.markNotificationsRead(activeUid.value) }
  }

  // Admin Operations
  fun unlockAdmin(pin: String): Boolean {
    val valid = pin == "2026" || currentUser.value?.isAdmin == true && pin == "admin"
    if (valid) {
      viewModelScope.launch { repo.setAdminUnlocked(true) }
    }
    return valid
  }

  fun lockAdmin() {
    viewModelScope.launch { repo.setAdminUnlocked(false) }
  }

  fun adminToggleBan(targetUid: String) {
    viewModelScope.launch {
      repo.adminToggleBan(targetUid)
        .onSuccess { banned -> showSnack(if (banned) "User banned" else "User unbanned") }
    }
  }

  fun adminAdjustWallet(targetUid: String, coinsDelta: Long, diamondsDelta: Long) {
    viewModelScope.launch {
      repo.adminAdjustWallet(targetUid, coinsDelta, diamondsDelta)
        .onSuccess { showSnack("Wallet adjusted") }
    }
  }

  fun adminProcessWithdrawal(withdrawalId: Long, approve: Boolean) {
    viewModelScope.launch {
      repo.adminProcessWithdrawal(withdrawalId, approve)
        .onSuccess { showSnack(if (approve) "Withdrawal approved" else "Withdrawal rejected & refunded") }
        .onFailure { showSnack(it.message ?: "Action failed") }
    }
  }

  fun adminUpsertGift(gift: VirtualGiftEntity) {
    viewModelScope.launch {
      repo.adminUpsertGift(gift)
      showSnack("Gift catalog updated")
    }
  }

  fun adminCloseRoom(roomId: String) {
    viewModelScope.launch {
      repo.adminCloseRoom(roomId)
      showSnack("Live room closed by Admin")
    }
  }

  fun adminUpdateReport(reportId: Long, status: String) {
    viewModelScope.launch {
      repo.adminUpdateReport(reportId, status)
      showSnack("Report marked $status")
    }
  }

  fun adminToggleAgencyVerified(agencyId: String) {
    viewModelScope.launch {
      repo.adminToggleAgencyVerified(agencyId)
      showSnack("Agency status updated")
    }
  }

  fun adminUpdateCommission(percent: Int) {
    viewModelScope.launch {
      repo.setCommissionPercent(percent)
      showSnack("Platform commission set to $percent%")
    }
  }
}
