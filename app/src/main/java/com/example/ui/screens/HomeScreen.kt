package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.LiveStreamEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.UserEntity
import com.example.ui.components.*
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.VipGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  currentUser: UserEntity?,
  streams: List<LiveStreamEntity>,
  notifications: List<NotificationEntity>,
  isDarkTheme: Boolean,
  onToggleTheme: () -> Unit,
  onOpenStream: (String) -> Unit,
  onOpenWallet: () -> Unit,
  onOpenExplore: () -> Unit,
  onMarkNotificationsRead: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var searchQuery by remember { mutableStateOf("") }
  var selectedSection by remember { mutableStateOf("All") }
  var selectedCountry by remember { mutableStateOf("All") }
  var showNotifications by remember { mutableStateOf(false) }

  val sections = listOf("All", "Trending", "Popular", "Nearby", "PK Battle", "Multi-Guest")
  val countries = listOf(
    "All" to "🌍 All",
    "Pakistan" to "🇵🇰 Pakistan",
    "UAE" to "🇦🇪 UAE",
    "USA" to "🇺🇸 USA",
    "UK" to "🇬🇧 UK",
    "Japan" to "🇯🇵 Japan",
    "Brazil" to "🇧🇷 Brazil",
  )

  val filteredStreams = remember(streams, searchQuery, selectedSection, selectedCountry) {
    streams.filter { stream ->
      val matchesSearch = searchQuery.isBlank() ||
        stream.hostName.contains(searchQuery, ignoreCase = true) ||
        stream.title.contains(searchQuery, ignoreCase = true) ||
        stream.country.contains(searchQuery, ignoreCase = true) ||
        stream.language.contains(searchQuery, ignoreCase = true)
      val matchesSection = when (selectedSection) {
        "All" -> true
        "PK Battle" -> stream.isPkBattle
        "Multi-Guest" -> stream.isMultiGuest
        else -> stream.category.equals(selectedSection, ignoreCase = true)
      }
      val matchesCountry = selectedCountry == "All" || stream.country.equals(selectedCountry, ignoreCase = true)
      matchesSearch && matchesSection && matchesCountry
    }
  }

  val unreadCount = remember(notifications) { notifications.count { !it.isRead } }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    // Top Brand Header
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Image(
          painter = painterResource(id = R.drawable.app_icon_pulse),
          contentDescription = "PulseLive logo",
          modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp)),
          contentScale = ContentScale.Crop,
        )
        Column {
          Text(
            text = "PulseLive",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Global Live & PK",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Surface(
          onClick = onOpenWallet,
          shape = RoundedCornerShape(50),
          color = MaterialTheme.colorScheme.surfaceVariant,
          modifier = Modifier.testTag("home_wallet_pill"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text("🪙", style = MaterialTheme.typography.labelLarge)
            Text(
              text = formatCompactCount(currentUser?.coinsBalance ?: 0L),
              style = MaterialTheme.typography.labelLarge,
              color = VipGold,
            )
          }
        }

        IconButton(
          onClick = onToggleTheme,
          modifier = Modifier.testTag("theme_toggle_button"),
        ) {
          Icon(
            imageVector = if (isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
            contentDescription = "Toggle Light or Dark Theme",
          )
        }

        BadgedBox(
          badge = {
            if (unreadCount > 0) {
              Badge(containerColor = NeonCoral) {
                Text("$unreadCount", color = Color.White)
              }
            }
          }
        ) {
          IconButton(
            onClick = {
              showNotifications = true
              onMarkNotificationsRead()
            },
            modifier = Modifier.testTag("notifications_button"),
          ) {
            Icon(
              imageVector = Icons.Outlined.Notifications,
              contentDescription = "Notifications",
            )
          }
        }
      }
    }

    // Search Field
    OutlinedTextField(
      value = searchQuery,
      onValueChange = { searchQuery = it },
      placeholder = { Text("Search live hosts, countries, languages...") },
      leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
      trailingIcon = {
        if (searchQuery.isNotEmpty()) {
          IconButton(onClick = { searchQuery = "" }) {
            Icon(Icons.Filled.Close, contentDescription = "Clear search")
          }
        }
      },
      singleLine = true,
      shape = RoundedCornerShape(16.dp),
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 16.dp)
        .testTag("home_search_input"),
    )

    Spacer(Modifier.height(10.dp))

    // Section Filter Chips (Trending, Popular, Nearby, PK Battle, Multi-Guest)
    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(sections) { section ->
        val selected = selectedSection == section
        FilterChip(
          selected = selected,
          onClick = { selectedSection = section },
          label = { Text(section) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = Color.White,
          ),
          modifier = Modifier.testTag("section_chip_${section.lowercase().replace(" ", "_")}"),
        )
      }
    }

    // Country Chips
    LazyRow(
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      items(countries) { (countryKey, label) ->
        val selected = selectedCountry == countryKey
        AssistChip(
          onClick = { selectedCountry = countryKey },
          label = { Text(label) },
          colors = AssistChipDefaults.assistChipColors(
            containerColor = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
            labelColor = if (selected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface,
          ),
        )
      }
    }

    // Main Live Grid
    LazyVerticalGrid(
      columns = GridCells.Adaptive(minSize = 165.dp),
      contentPadding = PaddingValues(16.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.fillMaxSize(),
    ) {
      // Featured PK Arena Banner
      item(span = { GridItemSpan(maxLineSpan) }) {
        Card(
          onClick = onOpenExplore,
          shape = RoundedCornerShape(20.dp),
          modifier = Modifier
            .fillMaxWidth()
            .height(126.dp)
            .testTag("pk_hero_banner"),
        ) {
          Box(modifier = Modifier.fillMaxSize()) {
            Image(
              painter = painterResource(id = R.drawable.img_hero_pk),
              contentDescription = "PK Battle Arena",
              contentScale = ContentScale.Crop,
              modifier = Modifier.fillMaxSize(),
            )
            Box(
              modifier = Modifier
                .fillMaxSize()
                .background(
                  Brush.horizontalGradient(
                    listOf(Color.Black.copy(alpha = 0.78f), Color.Black.copy(alpha = 0.25f))
                  )
                )
            )
            Column(
              modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              GlassPill(
                text = "⚔️ 1v1 PK ARENA LIVE",
                containerColor = NeonCoral.copy(alpha = 0.9f),
              )
              Text(
                text = "Watch Live PK Battles",
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
              )
              Text(
                text = "Send gifts to boost your favorite host!",
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodySmall,
              )
            }
          }
        }
      }

      // Trending Highlights Strip
      if (selectedSection == "All" && searchQuery.isBlank()) {
        val trending = streams.take(4)
        if (trending.isNotEmpty()) {
          item(span = { GridItemSpan(maxLineSpan) }) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "🔥 Trending Hosts",
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text = "${streams.size} Live Now",
                  style = MaterialTheme.typography.labelMedium,
                  color = ElectricCyan,
                )
              }
              LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(trending, key = { "tr_${it.roomId}" }) { stream ->
                  Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                      .width(72.dp)
                      .clickable { onOpenStream(stream.roomId) },
                  ) {
                    UserAvatar(
                      name = stream.hostName,
                      avatarColorHex = stream.hostAvatarColor,
                      size = 58.dp,
                      isLive = true,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                      text = "${stream.countryFlag} ${stream.hostName.substringBefore(" ")}",
                      style = MaterialTheme.typography.labelMedium,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }
          }
        }
      }

      if (filteredStreams.isEmpty()) {
        item(span = { GridItemSpan(maxLineSpan) }) {
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
              horizontalAlignment = Alignment.CenterHorizontally,
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                imageVector = Icons.Filled.LiveTv,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.primary,
              )
              Text("No live rooms match your filter", style = MaterialTheme.typography.titleMedium)
              Text(
                "Tap Go Live below to start your own broadcast!",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      } else {
        items(filteredStreams, key = { it.roomId }) { stream ->
          LiveStreamCard(
            stream = stream,
            onClick = { onOpenStream(stream.roomId) },
          )
        }
      }
    }
  }

  if (showNotifications) {
    ModalBottomSheet(onDismissRequest = { showNotifications = false }) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 8.dp)
      ) {
        Text("Notifications", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))
        if (notifications.isEmpty()) {
          Text(
            "No notifications yet.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 24.dp),
          )
        } else {
          notifications.take(15).forEach { item ->
            ListItem(
              headlineContent = { Text(item.title, fontWeight = FontWeight.SemiBold) },
              supportingContent = { Text(item.body) },
              leadingContent = {
                Box(
                  modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(
                    when (item.category) {
                      "GIFT" -> "🎁"
                      "LIVE" -> "🔴"
                      "WALLET" -> "💎"
                      "AGENCY" -> "🏢"
                      else -> "🔔"
                    }
                  )
                }
              },
            )
            HorizontalDivider()
          }
        }
        Spacer(Modifier.height(24.dp))
      }
    }
  }
}

@Composable
fun LiveStreamCard(
  stream: LiveStreamEntity,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    modifier = modifier
      .fillMaxWidth()
      .height(235.dp)
      .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
      .testTag("stream_card_${stream.roomId}"),
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      StreamCoverArtwork(
        coverResKey = stream.coverResKey,
        hostAvatarColor = stream.hostAvatarColor,
        modifier = Modifier.fillMaxSize(),
      )
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(
              listOf(
                Color.Black.copy(alpha = 0.25f),
                Color.Transparent,
                Color.Black.copy(alpha = 0.85f),
              )
            )
          )
      )

      // Top Badges
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        LiveBadge()
        GlassPill(text = "👁 ${formatCompactCount(stream.viewerCount.toLong())}")
      }

      // PK or Multi-Guest Tag
      if (stream.isPkBattle || stream.isMultiGuest) {
        GlassPill(
          text = if (stream.isPkBattle) "⚔️ PK BATTLE" else "🎙️ MULTI-GUEST",
          containerColor = if (stream.isPkBattle) NeonCoral.copy(alpha = 0.9f) else ElectricCyan.copy(alpha = 0.85f),
          contentColor = if (stream.isPkBattle) Color.White else Color.Black,
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(top = 40.dp, start = 10.dp),
        )
      }

      // Bottom Host Info
      Column(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .fillMaxWidth()
          .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = stream.title,
          color = Color.White,
          style = MaterialTheme.typography.titleSmall,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          UserAvatar(
            name = stream.hostName,
            avatarColorHex = stream.hostAvatarColor,
            size = 24.dp,
          )
          Text(
            text = stream.hostName,
            color = Color.White.copy(alpha = 0.92f),
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
          )
          GlassPill(
            text = "${stream.countryFlag} ${stream.language.substringBefore("/")}",
            containerColor = Color.White.copy(alpha = 0.16f),
          )
        }
      }
    }
  }
}
