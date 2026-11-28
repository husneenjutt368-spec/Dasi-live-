package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.LiveStreamEntity
import com.example.data.local.UserEntity
import com.example.ui.components.*
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.VipGold

@Composable
fun ExploreScreen(
  currentUid: String,
  streams: List<LiveStreamEntity>,
  users: List<UserEntity>,
  followingUids: Set<String>,
  onOpenStream: (String) -> Unit,
  onToggleFollow: (String) -> Unit,
  onOpenChat: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  val tabs = listOf("⚔️ PK Battles", "🎙️ Multi-Guest", "🏆 Top Creators")

  val pkStreams = remember(streams) { streams.filter { it.isPkBattle } }
  val multiStreams = remember(streams) { streams.filter { it.isMultiGuest } }
  val topCreators = remember(users, currentUid) { users.filter { it.uid != currentUid } }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
      Text("Explore Arena", style = MaterialTheme.typography.headlineMedium)
      Text(
        "Live 1v1 PK Battles, Multi-Guest Rooms & Global Stars",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    TabRow(selectedTabIndex = selectedTab) {
      tabs.forEachIndexed { idx, title ->
        Tab(
          selected = selectedTab == idx,
          onClick = { selectedTab = idx },
          text = { Text(title, maxLines = 1) },
          modifier = Modifier.testTag("explore_tab_$idx"),
        )
      }
    }

    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.fillMaxSize(),
    ) {
      when (selectedTab) {
        0 -> {
          if (pkStreams.isEmpty()) {
            item {
              EmptyExploreCard("No active PK Battles right now. Start one from Go Live!")
            }
          } else {
            items(pkStreams, key = { it.roomId }) { pk ->
              PkShowcaseCard(stream = pk, onWatch = { onOpenStream(pk.roomId) })
            }
          }
        }
        1 -> {
          if (multiStreams.isEmpty()) {
            item {
              EmptyExploreCard("No Multi-Guest rooms active. Launch one from Go Live!")
            }
          } else {
            items(multiStreams, key = { it.roomId }) { room ->
              Card(
                onClick = { onOpenStream(room.roomId) },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(16.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                  UserAvatar(
                    name = room.hostName,
                    avatarColorHex = room.hostAvatarColor,
                    size = 54.dp,
                    isLive = true,
                  )
                  Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                      LiveBadge()
                      GlassPill(text = "${room.countryFlag} ${room.language}", containerColor = MaterialTheme.colorScheme.surface)
                    }
                    Text(room.title, style = MaterialTheme.typography.titleMedium)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                      Icon(Icons.Filled.Groups, contentDescription = null, modifier = Modifier.size(16.dp), tint = ElectricCyan)
                      Text(
                        "Guests: ${room.guestNamesCsv.ifBlank { "Open Seats" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                  }
                  FilledTonalIconButton(onClick = { onOpenStream(room.roomId) }) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = "Join Multi-Guest Room")
                  }
                }
              }
            }
          }
        }
        else -> {
          items(topCreators, key = { it.uid }) { user ->
            val isFollowing = followingUids.contains(user.uid)
            Card(
              shape = RoundedCornerShape(18.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                UserAvatar(
                  name = user.username,
                  avatarColorHex = user.avatarColorHex,
                  avatarUri = user.avatarUri,
                  size = 52.dp,
                  isOnline = user.isOnline,
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(user.username, style = MaterialTheme.typography.titleSmall)
                    Text(user.countryFlag)
                    LevelBadge(user.level)
                    VipBadge(user.vipTier)
                  }
                  Text(
                    "${user.language} • ${formatCompactCount(user.totalReceivedGifts)} 💎 Gifts",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                IconButton(onClick = { onOpenChat(user.uid) }) {
                  Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Message ${user.username}")
                }
                FilledTonalButton(
                  onClick = { onToggleFollow(user.uid) },
                  colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (isFollowing) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primary,
                    contentColor = if (isFollowing) MaterialTheme.colorScheme.onSurface else Color.White,
                  ),
                ) {
                  Text(if (isFollowing) "Following" else "Follow")
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun PkShowcaseCard(
  stream: LiveStreamEntity,
  onWatch: () -> Unit,
) {
  val total = (stream.pkHostScore + stream.pkOpponentScore).coerceAtLeast(1L)
  val hostRatio = (stream.pkHostScore.toFloat() / total.toFloat()).coerceIn(0.15f, 0.85f)

  Card(
    onClick = onWatch,
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
          LiveBadge()
          Text("1v1 PK BATTLE", style = MaterialTheme.typography.labelLarge, color = VipGold)
        }
        Text("👁 ${formatCompactCount(stream.viewerCount.toLong())}", style = MaterialTheme.typography.labelMedium)
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          UserAvatar(name = stream.hostName, avatarColorHex = stream.hostAvatarColor, size = 44.dp, isLive = true)
          Column {
            Text(stream.hostName, style = MaterialTheme.typography.titleSmall)
            Text("${formatCompactCount(stream.pkHostScore)} pts", color = NeonCoral, style = MaterialTheme.typography.labelLarge)
          }
        }
        Icon(Icons.Filled.EmojiEvents, contentDescription = "VS", tint = VipGold)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Column(horizontalAlignment = Alignment.End) {
            Text(stream.pkOpponentName ?: "Challenger", style = MaterialTheme.typography.titleSmall)
            Text("${formatCompactCount(stream.pkOpponentScore)} pts", color = ElectricCyan, style = MaterialTheme.typography.labelLarge)
          }
          UserAvatar(name = stream.pkOpponentName ?: "C", avatarColorHex = stream.pkOpponentAvatarColor, size = 44.dp, isLive = true)
        }
      }

      // PK Progress Bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .height(10.dp)
          .clip(RoundedCornerShape(50))
      ) {
        Box(
          modifier = Modifier
            .weight(hostRatio)
            .fillMaxHeight()
            .background(Brush.horizontalGradient(listOf(NeonCoral, Color(0xFFFF6E40))))
        )
        Box(
          modifier = Modifier
            .weight(1f - hostRatio)
            .fillMaxHeight()
            .background(Brush.horizontalGradient(listOf(Color(0xFF0091EA), ElectricCyan)))
        )
      }
    }
  }
}

@Composable
private fun EmptyExploreCard(message: String) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Text(
      text = message,
      modifier = Modifier.padding(24.dp),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}
