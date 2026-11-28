package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.local.*
import com.example.streaming.BeautyFilter
import com.example.ui.components.*
import com.example.ui.state.GiftEffectState
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.VipGold
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveRoomScreen(
  stream: LiveStreamEntity?,
  comments: List<LiveCommentEntity>,
  gifts: List<VirtualGiftEntity>,
  currentUser: UserEntity?,
  allUsers: List<UserEntity>,
  followingUids: Set<String>,
  activeGiftEffect: GiftEffectState?,
  onClearGiftEffect: () -> Unit,
  onSendComment: (String) -> Unit,
  onSendGift: (receiverUid: String, gift: VirtualGiftEntity, toPkOpponent: Boolean) -> Unit,
  onToggleFollow: (String) -> Unit,
  onUpdateControls: (mic: Boolean?, frontCam: Boolean?, filter: String?, multiGuest: Boolean?) -> Unit,
  onStartPk: (String) -> Unit,
  onToggleModerator: (uid: String, name: String) -> Unit,
  onJoinMultiSeat: () -> Unit,
  onOpenWallet: () -> Unit,
  onEndOrLeave: (isHost: Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (stream == null || !stream.isLive) {
    Box(
      modifier = modifier
        .fillMaxSize()
        .background(Color(0xFF0A0B12)),
      contentAlignment = Alignment.Center,
    ) {
      Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Broadcast Ended", color = Color.White, style = MaterialTheme.typography.headlineSmall)
        Button(onClick = { onEndOrLeave(false) }) { Text("Back to Home") }
      }
    }
    return
  }

  val context = LocalContext.current
  val isHost = currentUser?.uid == stream.hostUid
  val isFollowingHost = followingUids.contains(stream.hostUid)
  val hasCameraPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
  val beautyFilter = BeautyFilter.entries.firstOrNull { it.label == stream.beautyFilter } ?: BeautyFilter.Natural

  var commentInput by remember { mutableStateOf("") }
  var showGiftSheet by remember { mutableStateOf(false) }
  var showBeautySheet by remember { mutableStateOf(false) }
  var showPkPicker by remember { mutableStateOf(false) }
  var sendGiftToOpponent by remember { mutableStateOf(false) }
  var selectedModCandidate by remember { mutableStateOf<LiveCommentEntity?>(null) }

  // Live PK Countdown Timer
  var remainingSeconds by remember(stream.pkEndTimeMillis, stream.isPkBattle) {
    mutableIntStateOf(
      if (stream.isPkBattle) ((stream.pkEndTimeMillis - System.currentTimeMillis()) / 1000L).toInt().coerceAtLeast(0) else 0
    )
  }
  LaunchedEffect(stream.isPkBattle, stream.pkEndTimeMillis) {
    while (stream.isPkBattle && remainingSeconds > 0) {
      delay(1000L)
      remainingSeconds = ((stream.pkEndTimeMillis - System.currentTimeMillis()) / 1000L).toInt().coerceAtLeast(0)
    }
  }

  val listState = rememberLazyListState()
  LaunchedEffect(comments.size) {
    if (comments.isNotEmpty()) {
      listState.animateScrollToItem(comments.size - 1)
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Color(0xFF0A0B12))
  ) {
    // Video Stage (Solo or 1v1 PK Split-Screen)
    if (stream.isPkBattle) {
      Row(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
          if (isHost && hasCameraPerm) {
            CameraPreviewSurface(
              isFrontCamera = stream.isFrontCamera,
              beautyFilter = beautyFilter,
              modifier = Modifier.fillMaxSize(),
            )
          } else {
            StreamCoverArtwork(
              coverResKey = stream.coverResKey,
              hostAvatarColor = stream.hostAvatarColor,
              modifier = Modifier.fillMaxSize(),
            )
          }
          Box(
            modifier = Modifier
              .fillMaxSize()
              .border(2.dp, NeonCoral.copy(alpha = 0.7f))
          )
        }
        Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
          StreamCoverArtwork(
            coverResKey = "music",
            hostAvatarColor = stream.pkOpponentAvatarColor,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .border(2.dp, ElectricCyan.copy(alpha = 0.7f))
          )
        }
      }
    } else {
      if (isHost && hasCameraPerm) {
        CameraPreviewSurface(
          isFrontCamera = stream.isFrontCamera,
          beautyFilter = beautyFilter,
          modifier = Modifier.fillMaxSize(),
        )
      } else {
        StreamCoverArtwork(
          coverResKey = stream.coverResKey,
          hostAvatarColor = stream.hostAvatarColor,
          modifier = Modifier.fillMaxSize(),
        )
      }
    }

    // Scrim for legibility
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(
              Color.Black.copy(alpha = 0.55f),
              Color.Transparent,
              Color.Black.copy(alpha = 0.78f),
            )
          )
        )
    )

    // Top Host & Viewer Bar
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .align(Alignment.TopCenter)
        .statusBarsPadding()
        .padding(horizontal = 12.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(
          modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.Black.copy(alpha = 0.55f))
            .padding(horizontal = 8.dp, vertical = 5.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          UserAvatar(
            name = stream.hostName,
            avatarColorHex = stream.hostAvatarColor,
            size = 34.dp,
            isLive = true,
          )
          Column {
            Text(
              text = stream.hostName,
              color = Color.White,
              style = MaterialTheme.typography.labelLarge,
            )
            Text(
              text = "${stream.countryFlag} 👁 ${formatCompactCount(stream.viewerCount.toLong())}",
              color = Color.White.copy(alpha = 0.8f),
              style = MaterialTheme.typography.labelMedium,
            )
          }
          if (!isHost) {
            Button(
              onClick = { onToggleFollow(stream.hostUid) },
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = if (isFollowingHost) Color.White.copy(alpha = 0.2f) else NeonCoral
              ),
              shape = RoundedCornerShape(50),
              modifier = Modifier.height(30.dp).testTag("room_follow_button"),
            ) {
              Text(
                if (isFollowingHost) "Following" else "+ Follow",
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
              )
            }
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
          GlassPill(text = "✨ ${stream.beautyFilter}")
          IconButton(
            onClick = {
              val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, "Watch ${stream.hostName} live on PulseLive!")
                putExtra(Intent.EXTRA_TEXT, "Join ${stream.hostName}'s live room '${stream.title}' on PulseLive! Room ID: ${stream.roomId}")
              }
              context.startActivity(Intent.createChooser(shareIntent, "Share Live Stream"))
            },
            modifier = Modifier
              .clip(CircleShape)
              .background(Color.Black.copy(alpha = 0.5f))
              .testTag("room_share_button"),
          ) {
            Icon(Icons.Filled.Share, contentDescription = "Share Live", tint = Color.White)
          }
          IconButton(
            onClick = { onEndOrLeave(isHost) },
            modifier = Modifier
              .clip(CircleShape)
              .background(if (isHost) NeonCoral else Color.Black.copy(alpha = 0.5f))
              .testTag("room_close_button"),
          ) {
            Icon(Icons.Filled.Close, contentDescription = if (isHost) "End Broadcast" else "Leave Room", tint = Color.White)
          }
        }
      }

      // PK Battle Scoreboard & Timer
      if (stream.isPkBattle) {
        val total = (stream.pkHostScore + stream.pkOpponentScore).coerceAtLeast(1L)
        val ratio = (stream.pkHostScore.toFloat() / total.toFloat()).coerceIn(0.15f, 0.85f)
        val mins = remainingSeconds / 60
        val secs = remainingSeconds % 60
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            GlassPill(text = "${stream.hostName}: ${stream.pkHostScore}", containerColor = NeonCoral.copy(alpha = 0.9f))
            GlassPill(text = String.format("⚔️ %02d:%02d", mins, secs), containerColor = Color.Black.copy(alpha = 0.78f))
            GlassPill(text = "${stream.pkOpponentName ?: "Opponent"}: ${stream.pkOpponentScore}", containerColor = ElectricCyan.copy(alpha = 0.85f), contentColor = Color.Black)
          }
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .height(10.dp)
              .clip(RoundedCornerShape(50))
          ) {
            Box(modifier = Modifier.weight(ratio).fillMaxHeight().background(NeonCoral))
            Box(modifier = Modifier.weight(1f - ratio).fillMaxHeight().background(ElectricCyan))
          }
        }

        if (remainingSeconds == 0) {
          val isDraw = stream.pkHostScore == stream.pkOpponentScore
          val winner = if (stream.pkHostScore > stream.pkOpponentScore) stream.hostName else (stream.pkOpponentName ?: "Opponent")
          PkResultBanner(
            winnerName = winner,
            isDraw = isDraw,
            modifier = Modifier.align(Alignment.CenterHorizontally),
          )
        }
      }

      // Multi-Guest Seats Grid
      if (stream.isMultiGuest) {
        val seats = stream.guestNamesCsv.split(",").filter { it.isNotBlank() }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(seats) { seat ->
            val isOpen = seat.startsWith("Seat ")
            Surface(
              onClick = { if (isOpen) onJoinMultiSeat() },
              shape = RoundedCornerShape(14.dp),
              color = Color.Black.copy(alpha = 0.6f),
              modifier = Modifier.border(1.dp, ElectricCyan.copy(alpha = 0.6f), RoundedCornerShape(14.dp)),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  if (isOpen) Icons.Filled.PersonAdd else Icons.Filled.Mic,
                  contentDescription = null,
                  tint = ElectricCyan,
                  modifier = Modifier.size(16.dp),
                )
                Text(if (isOpen) "Join Seat" else seat, color = Color.White, style = MaterialTheme.typography.labelMedium)
              }
            }
          }
        }
      }
    }

    // Center Gift Animation Overlay
    GiftEffectsOverlay(
      effect = activeGiftEffect,
      onFinished = onClearGiftEffect,
      modifier = Modifier.align(Alignment.Center),
    )

    // Bottom Comments + Controls
    Column(
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .navigationBarsPadding()
        .padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      // Quick Emoji Reaction Bar
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(listOf("🔥", "❤️", "👏", "😍", "🎉", "💎")) { emoji ->
          Surface(
            onClick = { onSendComment(emoji) },
            shape = CircleShape,
            color = Color.Black.copy(alpha = 0.5f),
          ) {
            Text(emoji, fontSize = 18.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
          }
        }
      }

      // Live Comments Stream
      LazyColumn(
        state = listState,
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 180.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        items(comments, key = { it.id }) { comment ->
          val bgColor = when {
            comment.isGiftNotice -> VipGold.copy(alpha = 0.35f)
            comment.isSystemNotice -> ElectricCyan.copy(alpha = 0.25f)
            else -> Color.Black.copy(alpha = 0.45f)
          }
          Row(
            modifier = Modifier
              .clip(RoundedCornerShape(14.dp))
              .background(bgColor)
              .clickable(enabled = isHost && !comment.isSystemNotice && comment.senderUid != currentUser?.uid) {
                selectedModCandidate = comment
              }
              .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            if (!comment.isSystemNotice) {
              LevelBadge(comment.senderLevel)
            }
            if (comment.isModerator) {
              GlassPill(text = "MOD", containerColor = ElectricCyan, contentColor = Color.Black)
            }
            Text(
              text = "${comment.senderName}: ${comment.message}",
              color = Color.White,
              style = MaterialTheme.typography.bodySmall,
            )
          }
        }
      }

      // Host Hardware Controls Row
      if (isHost) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          item {
            AssistChip(
              onClick = { onUpdateControls(null, !stream.isFrontCamera, null, null) },
              label = { Text(if (stream.isFrontCamera) "Front Cam" else "Back Cam", color = Color.White) },
              leadingIcon = { Icon(Icons.Filled.Cameraswitch, null, tint = Color.White) },
            )
          }
          item {
            AssistChip(
              onClick = { onUpdateControls(!stream.micEnabled, null, null, null) },
              label = { Text(if (stream.micEnabled) "Mic On" else "Mic Off", color = Color.White) },
              leadingIcon = { Icon(if (stream.micEnabled) Icons.Filled.Mic else Icons.Filled.MicOff, null, tint = if (stream.micEnabled) Color.White else NeonCoral) },
            )
          }
          item {
            AssistChip(
              onClick = { showBeautySheet = true },
              label = { Text("Beauty", color = Color.White) },
              leadingIcon = { Icon(Icons.Filled.AutoFixHigh, null, tint = ElectricCyan) },
            )
          }
          if (!stream.isPkBattle) {
            item {
              AssistChip(
                onClick = { showPkPicker = true },
                label = { Text("Start PK", color = Color.White) },
                leadingIcon = { Icon(Icons.Filled.SportsKabaddi, null, tint = VipGold) },
              )
            }
          }
          if (!stream.isMultiGuest) {
            item {
              AssistChip(
                onClick = { onUpdateControls(null, null, null, true) },
                label = { Text("Enable Multi-Guest", color = Color.White) },
                leadingIcon = { Icon(Icons.Filled.Groups, null, tint = ElectricCyan) },
              )
            }
          }
        }
      }

      // Bottom Chat Input & Gift Trigger
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        OutlinedTextField(
          value = commentInput,
          onValueChange = { commentInput = it },
          placeholder = { Text("Say something nice...", color = Color.White.copy(alpha = 0.6f)) },
          singleLine = true,
          shape = RoundedCornerShape(50),
          colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedContainerColor = Color.Black.copy(alpha = 0.55f),
            unfocusedContainerColor = Color.Black.copy(alpha = 0.55f),
          ),
          modifier = Modifier
            .weight(1f)
            .testTag("room_comment_input"),
        )
        IconButton(
          onClick = {
            if (commentInput.isNotBlank()) {
              onSendComment(commentInput)
              commentInput = ""
            }
          },
          modifier = Modifier
            .clip(CircleShape)
            .background(ElectricCyan)
            .testTag("room_send_comment_button"),
        ) {
          Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send Comment", tint = Color.Black)
        }
        FloatingActionButton(
          onClick = { showGiftSheet = true },
          containerColor = NeonCoral,
          contentColor = Color.White,
          shape = CircleShape,
          modifier = Modifier.size(48.dp).testTag("room_open_gifts_button"),
        ) {
          Icon(Icons.Filled.CardGiftcard, contentDescription = "Send Virtual Gift")
        }
      }
    }
  }

  // Virtual Gift Tray Sheet
  if (showGiftSheet) {
    ModalBottomSheet(onDismissRequest = { showGiftSheet = false }) {
      Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Send Virtual Gift", style = MaterialTheme.typography.headlineSmall)
          Surface(
            onClick = {
              showGiftSheet = false
              onOpenWallet()
            },
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.primaryContainer,
          ) {
            Text(
              "🪙 ${currentUser?.coinsBalance ?: 0} + Recharge",
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
              style = MaterialTheme.typography.labelLarge,
              color = VipGold,
            )
          }
        }

        if (stream.isPkBattle && stream.pkOpponentUid != null) {
          Spacer(Modifier.height(8.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
              selected = !sendGiftToOpponent,
              onClick = { sendGiftToOpponent = false },
              label = { Text("Support ${stream.hostName}") },
            )
            FilterChip(
              selected = sendGiftToOpponent,
              onClick = { sendGiftToOpponent = true },
              label = { Text("Support ${stream.pkOpponentName ?: "Opponent"}") },
            )
          }
        }

        Spacer(Modifier.height(12.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          items(gifts, key = { it.giftId }) { gift ->
            Card(
              onClick = {
                onSendGift(stream.hostUid, gift, sendGiftToOpponent)
                showGiftSheet = false
              },
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
              modifier = Modifier
                .width(104.dp)
                .testTag("gift_item_${gift.giftId}"),
            ) {
              Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Text(gift.emoji, fontSize = 34.sp)
                Text(gift.name, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                Text("🪙 ${gift.coinCost}", color = VipGold, style = MaterialTheme.typography.labelMedium)
              }
            }
          }
        }
        Spacer(Modifier.height(24.dp))
      }
    }
  }

  // Beauty Filter Sheet
  if (showBeautySheet) {
    ModalBottomSheet(onDismissRequest = { showBeautySheet = false }) {
      Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Beauty & Video Filters", style = MaterialTheme.typography.headlineSmall)
        BeautyFilter.entries.forEach { filter ->
          ListItem(
            headlineContent = { Text(filter.label) },
            trailingContent = {
              if (stream.beautyFilter == filter.label) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = NeonCoral)
              }
            },
            modifier = Modifier.clickable {
              onUpdateControls(null, null, filter.label, null)
              showBeautySheet = false
            },
          )
        }
      }
    }
  }

  // Start PK Opponent Picker
  if (showPkPicker) {
    val candidates = allUsers.filter { it.uid != stream.hostUid }
    ModalBottomSheet(onDismissRequest = { showPkPicker = false }) {
      Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Select 1v1 PK Opponent", style = MaterialTheme.typography.headlineSmall)
        candidates.forEach { opp ->
          ListItem(
            headlineContent = { Text("${opp.countryFlag} ${opp.username}") },
            supportingContent = { Text("Level ${opp.level} • ${opp.language}") },
            leadingContent = { UserAvatar(opp.username, opp.avatarColorHex, size = 40.dp) },
            modifier = Modifier.clickable {
              onStartPk(opp.uid)
              showPkPicker = false
            },
          )
        }
      }
    }
  }

  // Moderator Promotion Dialog
  selectedModCandidate?.let { candidate ->
    val isMod = stream.moderatorsCsv.split(",").contains(candidate.senderUid)
    AlertDialog(
      onDismissRequest = { selectedModCandidate = null },
      title = { Text("Manage Viewer") },
      text = { Text("Do you want to ${if (isMod) "remove Moderator role from" else "make"} ${candidate.senderName} a Room Moderator?") },
      confirmButton = {
        Button(onClick = {
          onToggleModerator(candidate.senderUid, candidate.senderName)
          selectedModCandidate = null
        }) {
          Text(if (isMod) "Remove Mod" else "Make Moderator")
        }
      },
      dismissButton = {
        TextButton(onClick = { selectedModCandidate = null }) { Text("Cancel") }
      },
    )
  }
}
