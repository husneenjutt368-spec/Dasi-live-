package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.UserEntity
import com.example.streaming.RtcStreamEngine
import com.example.ui.components.*
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.VipGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
  currentUser: UserEntity?,
  allUsers: List<UserEntity>,
  isDarkTheme: Boolean,
  onToggleTheme: () -> Unit,
  onUpdateProfile: (
    username: String,
    bio: String,
    country: String,
    countryFlag: String,
    language: String,
    avatarUri: String?,
    coverUri: String?,
  ) -> Unit,
  onOpenWallet: () -> Unit,
  onOpenAgency: () -> Unit,
  onOpenAdmin: () -> Unit,
  onSwitchAccount: (String) -> Unit,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (currentUser == null) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
      CircularProgressIndicator()
    }
    return
  }

  val clipboard = LocalClipboardManager.current
  var showEditSheet by remember { mutableStateOf(false) }
  var showAccountSwitcher by remember { mutableStateOf(false) }
  val rtcStatus = remember { RtcStreamEngine.getStatus("profile", false) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .verticalScroll(rememberScrollState())
  ) {
    // Cover Banner + Avatar Header
    Box(modifier = Modifier.fillMaxWidth().height(210.dp)) {
      if (!currentUser.coverUri.isNullOrBlank()) {
        AsyncImage(
          model = currentUser.coverUri,
          contentDescription = "Profile cover photo",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxWidth().height(160.dp),
        )
      } else {
        Image(
          painter = painterResource(id = R.drawable.img_profile_cover),
          contentDescription = "Profile cover banner",
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxWidth().height(160.dp),
        )
      }
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(160.dp)
          .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f))))
      )

      Row(
        modifier = Modifier
          .align(Alignment.BottomStart)
          .fillMaxWidth()
          .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        UserAvatar(
          name = currentUser.username,
          avatarColorHex = currentUser.avatarColorHex,
          avatarUri = currentUser.avatarUri,
          size = 86.dp,
          isOnline = true,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = { showAccountSwitcher = true },
            shape = RoundedCornerShape(50),
            modifier = Modifier.testTag("switch_account_button"),
          ) {
            Text("Switch User")
          }
          Button(
            onClick = { showEditSheet = true },
            shape = RoundedCornerShape(50),
            modifier = Modifier.testTag("edit_profile_button"),
          ) {
            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Edit")
          }
        }
      }
    }

    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(currentUser.username, style = MaterialTheme.typography.headlineSmall)
        Text(currentUser.countryFlag)
        LevelBadge(currentUser.level)
        VipBadge(currentUser.vipTier)
      }

      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.clickable {
          clipboard.setText(AnnotatedString(currentUser.userCode))
          onShowMessage("User ID ${currentUser.userCode} copied!")
        },
      ) {
        Text(
          "ID: ${currentUser.userCode} • ${currentUser.country} (${currentUser.language})",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Icon(Icons.Filled.ContentCopy, contentDescription = "Copy ID", modifier = Modifier.size(14.dp), tint = ElectricCyan)
      }

      Text(currentUser.bio, style = MaterialTheme.typography.bodyMedium)

      // Stats Strip
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
          horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
          ProfileStatItem(formatCompactCount(currentUser.followersCount.toLong()), "Followers")
          ProfileStatItem(formatCompactCount(currentUser.followingCount.toLong()), "Following")
          ProfileStatItem(formatCompactCount(currentUser.totalReceivedGifts), "Gifts 💎")
        }
      }

      // Feature Hub Grid
      Text("Creator & Platform Hub", style = MaterialTheme.typography.titleMedium)

      ProfileHubRow(
        icon = Icons.Filled.AccountBalanceWallet,
        title = "Wallet & Payments",
        subtitle = "🪙 ${currentUser.coinsBalance} Coins  •  💎 ${currentUser.diamondsBalance} Diamonds",
        accent = VipGold,
        testTag = "open_wallet_card",
        onClick = onOpenWallet,
      )
      ProfileHubRow(
        icon = Icons.Filled.Business,
        title = "Agency Center",
        subtitle = "Agency registration, host recruitment & monthly performance",
        accent = ElectricCyan,
        testTag = "open_agency_card",
        onClick = onOpenAgency,
      )
      ProfileHubRow(
        icon = Icons.Filled.AdminPanelSettings,
        title = "Admin Panel",
        subtitle = "Users, live rooms, gifts, withdrawals, reports & analytics",
        accent = NeonCoral,
        testTag = "open_admin_card",
        onClick = onOpenAdmin,
      )

      // Settings & RTC Engine Info
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column {
              Text("Appearance", style = MaterialTheme.typography.titleSmall)
              Text(
                if (isDarkTheme) "Neon Velvet Dark Theme" else "Crisp Pearl Light Theme",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Switch(checked = isDarkTheme, onCheckedChange = { onToggleTheme() })
          }
          HorizontalDivider()
          Text(
            "Streaming Engine: ${rtcStatus.engineName}",
            style = MaterialTheme.typography.labelLarge,
          )
          Text(
            if (rtcStatus.isAgoraConfigured) "Agora RTC App ID active via BuildConfig."
            else "Using local CameraX WebRTC Studio. Add AGORA_APP_ID in AI Studio Secrets for cloud Agora RTC.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }

  // Edit Profile Modal Sheet
  if (showEditSheet) {
    var name by remember { mutableStateOf(currentUser.username) }
    var bio by remember { mutableStateOf(currentUser.bio) }
    var country by remember { mutableStateOf(currentUser.country) }
    var flag by remember { mutableStateOf(currentUser.countryFlag) }
    var language by remember { mutableStateOf(currentUser.language) }
    var pickedAvatar by remember { mutableStateOf(currentUser.avatarUri) }
    var pickedCover by remember { mutableStateOf(currentUser.coverUri) }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) pickedAvatar = uri.toString()
    }
    val coverPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
      if (uri != null) pickedCover = uri.toString()
    }

    ModalBottomSheet(onDismissRequest = { showEditSheet = false }) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text("Edit Profile", style = MaterialTheme.typography.headlineSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedButton(
            onClick = { avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            modifier = Modifier.weight(1f),
          ) {
            Text("Change Avatar")
          }
          OutlinedButton(
            onClick = { coverPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
            modifier = Modifier.weight(1f),
          ) {
            Text("Change Cover")
          }
        }
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Username") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("edit_username_input"),
        )
        OutlinedTextField(
          value = bio,
          onValueChange = { bio = it },
          label = { Text("Bio") },
          maxLines = 3,
          modifier = Modifier.fillMaxWidth().testTag("edit_bio_input"),
        )
        OutlinedTextField(
          value = language,
          onValueChange = { language = it },
          label = { Text("Language") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf("Pakistan" to "🇵🇰", "UAE" to "🇦🇪", "USA" to "🇺🇸", "UK" to "🇬🇧").forEach { (c, f) ->
            FilterChip(
              selected = country == c,
              onClick = { country = c; flag = f },
              label = { Text("$f $c") },
            )
          }
        }
        Button(
          onClick = {
            onUpdateProfile(name, bio, country, flag, language, pickedAvatar, pickedCover)
            showEditSheet = false
          },
          modifier = Modifier.fillMaxWidth().testTag("save_profile_button"),
        ) {
          Text("Save Changes")
        }
        Spacer(Modifier.height(20.dp))
      }
    }
  }

  // Account Switcher Sheet
  if (showAccountSwitcher) {
    ModalBottomSheet(onDismissRequest = { showAccountSwitcher = false }) {
      Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Switch Active Profile", style = MaterialTheme.typography.headlineSmall)
        allUsers.forEach { user ->
          ListItem(
            headlineContent = { Text("${user.countryFlag} ${user.username}") },
            supportingContent = { Text("ID: ${user.userCode} • 🪙 ${user.coinsBalance} • 💎 ${user.diamondsBalance}") },
            leadingContent = { UserAvatar(user.username, user.avatarColorHex, user.avatarUri, size = 40.dp) },
            trailingContent = {
              if (user.uid == currentUser.uid) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = NeonCoral)
              }
            },
            modifier = Modifier.clickable {
              onSwitchAccount(user.uid)
              showAccountSwitcher = false
            },
          )
        }
      }
    }
  }
}

@Composable
private fun ProfileStatItem(value: String, label: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
  }
}

@Composable
private fun ProfileHubRow(
  icon: ImageVector,
  title: String,
  subtitle: String,
  accent: Color,
  testTag: String,
  onClick: () -> Unit,
) {
  Card(
    onClick = onClick,
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    modifier = Modifier.fillMaxWidth().testTag(testTag),
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Box(
        modifier = Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(accent.copy(alpha = 0.16f)),
        contentAlignment = Alignment.Center,
      ) {
        Icon(icon, contentDescription = null, tint = accent)
      }
      Column(modifier = Modifier.weight(1f)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Icon(Icons.Filled.ChevronRight, contentDescription = null)
    }
  }
}
