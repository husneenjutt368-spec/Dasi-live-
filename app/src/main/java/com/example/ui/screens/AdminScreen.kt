package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.VipGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
  isAdminUnlocked: Boolean,
  commissionPercent: Int,
  users: List<UserEntity>,
  streams: List<LiveStreamEntity>,
  gifts: List<VirtualGiftEntity>,
  giftTransactions: List<GiftTransactionEntity>,
  withdrawals: List<WithdrawalRequestEntity>,
  reports: List<ReportEntity>,
  agencies: List<AgencyEntity>,
  onBack: () -> Unit,
  onUnlockAdmin: (String) -> Boolean,
  onLockAdmin: () -> Unit,
  onToggleBan: (String) -> Unit,
  onAdjustWallet: (uid: String, coins: Long, diamonds: Long) -> Unit,
  onCloseRoom: (String) -> Unit,
  onUpsertGift: (VirtualGiftEntity) -> Unit,
  onProcessWithdrawal: (id: Long, approve: Boolean) -> Unit,
  onUpdateReport: (id: Long, status: String) -> Unit,
  onToggleAgencyVerified: (String) -> Unit,
  onUpdateCommission: (Int) -> Unit,
  modifier: Modifier = Modifier,
) {
  var pinInput by remember { mutableStateOf("") }
  var pinError by remember { mutableStateOf<String?>(null) }
  var selectedSection by remember { mutableIntStateOf(0) }
  var adjustTargetUser by remember { mutableStateOf<UserEntity?>(null) }
  var showAddGiftDialog by remember { mutableStateOf(false) }

  val sections = listOf("Analytics", "Users", "Live Rooms", "Gifts", "Withdrawals", "Reports", "Agencies")

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("admin_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        title = { Text("Admin Console") },
        actions = {
          if (isAdminUnlocked) {
            IconButton(onClick = onLockAdmin) {
              Icon(Icons.Filled.Lock, contentDescription = "Lock Admin Console")
            }
          }
        },
      )
    },
  ) { innerPadding ->
    if (!isAdminUnlocked) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(innerPadding)
          .padding(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        Card(
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
          modifier = Modifier.fillMaxWidth().widthIn(max = 420.dp),
        ) {
          Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
          ) {
            Icon(Icons.Filled.Security, contentDescription = null, tint = NeonCoral, modifier = Modifier.size(48.dp))
            Text("Admin Authentication", style = MaterialTheme.typography.headlineSmall)
            Text(
              "Enter Admin PIN (default: 2026) to manage users, live rooms, payouts, gifts & commission.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            OutlinedTextField(
              value = pinInput,
              onValueChange = { pinInput = it; pinError = null },
              label = { Text("Admin PIN") },
              visualTransformation = PasswordVisualTransformation(),
              singleLine = true,
              isError = pinError != null,
              supportingText = pinError?.let { { Text(it) } },
              modifier = Modifier.fillMaxWidth().testTag("admin_pin_input"),
            )
            Button(
              onClick = {
                if (!onUnlockAdmin(pinInput)) {
                  pinError = "Invalid Admin PIN"
                }
              },
              modifier = Modifier.fillMaxWidth().testTag("admin_unlock_button"),
            ) {
              Text("Unlock Admin Panel")
            }
          }
        }
      }
      return@Scaffold
    }

    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        items(sections.indices.toList()) { idx ->
          FilterChip(
            selected = selectedSection == idx,
            onClick = { selectedSection = idx },
            label = { Text(sections[idx]) },
            modifier = Modifier.testTag("admin_tab_$idx"),
          )
        }
      }

      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        when (selectedSection) {
          0 -> {
            // Analytics & Commission Control
            val activeRooms = streams.count { it.isLive }
            val totalCoinsSpent = giftTransactions.sumOf { it.coinsSpent }
            val totalCommission = giftTransactions.sumOf { it.adminCommissionDiamonds }
            val pendingWithdrawals = withdrawals.count { it.status == "PENDING" }
            val openReports = reports.count { it.status == "OPEN" }

            item {
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AdminKpiCard("Users", "${users.size}", ElectricCyan, Modifier.weight(1f))
                AdminKpiCard("Active Rooms", "$activeRooms", NeonCoral, Modifier.weight(1f))
              }
            }
            item {
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AdminKpiCard("Gifts Volume", "${formatCompactCount(totalCoinsSpent)} 🪙", VipGold, Modifier.weight(1f))
                AdminKpiCard("Admin Revenue", "${formatCompactCount(totalCommission)} 💎", EmeraldLive, Modifier.weight(1f))
              }
            }
            item {
              Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                AdminKpiCard("Pending Payouts", "$pendingWithdrawals", VipGold, Modifier.weight(1f))
                AdminKpiCard("Open Reports", "$openReports", NeonCoral, Modifier.weight(1f))
              }
            }
            item {
              Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Text("Platform Admin Commission: $commissionPercent%", style = MaterialTheme.typography.titleMedium)
                  Slider(
                    value = commissionPercent.toFloat(),
                    onValueChange = { onUpdateCommission(it.toInt()) },
                    valueRange = 5f..40f,
                  )
                  Text(
                    "Applied automatically to all gift diamond earnings and host withdrawal payouts.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
          1 -> {
            // Users Management
            items(users, key = { it.uid }) { user ->
              Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Row(
                  modifier = Modifier.padding(12.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                  UserAvatar(user.username, user.avatarColorHex, user.avatarUri, size = 44.dp)
                  Column(modifier = Modifier.weight(1f)) {
                    Text("${user.countryFlag} ${user.username}", style = MaterialTheme.typography.titleSmall)
                    Text(
                      "ID: ${user.userCode} • 🪙 ${user.coinsBalance} • 💎 ${user.diamondsBalance}",
                      style = MaterialTheme.typography.bodySmall,
                    )
                  }
                  TextButton(onClick = { adjustTargetUser = user }) { Text("Wallet") }
                  Button(
                    onClick = { onToggleBan(user.uid) },
                    colors = ButtonDefaults.buttonColors(
                      containerColor = if (user.isBanned) EmeraldLive else NeonCoral
                    ),
                  ) {
                    Text(if (user.isBanned) "Unban" else "Ban", color = Color.White)
                  }
                }
              }
            }
          }
          2 -> {
            // Live Rooms Management
            val active = streams.filter { it.isLive }
            if (active.isEmpty()) {
              item { Text("No active live rooms.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            } else {
              items(active, key = { it.roomId }) { room ->
                ListItem(
                  headlineContent = { Text(room.title, fontWeight = FontWeight.SemiBold) },
                  supportingContent = { Text("Host: ${room.hostName} • 👁 ${room.viewerCount}") },
                  trailingContent = {
                    Button(
                      onClick = { onCloseRoom(room.roomId) },
                      colors = ButtonDefaults.buttonColors(containerColor = NeonCoral),
                    ) {
                      Text("End Room", color = Color.White)
                    }
                  },
                )
                HorizontalDivider()
              }
            }
          }
          3 -> {
            // Virtual Gifts Management
            item {
              Button(
                onClick = { showAddGiftDialog = true },
                modifier = Modifier.fillMaxWidth(),
              ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Add New Virtual Gift")
              }
            }
            items(gifts, key = { it.giftId }) { gift ->
              ListItem(
                headlineContent = { Text("${gift.emoji} ${gift.name}") },
                supportingContent = { Text("${gift.coinCost} Coins • ${gift.category}") },
                trailingContent = {
                  Switch(
                    checked = gift.isActive,
                    onCheckedChange = { active -> onUpsertGift(gift.copy(isActive = active)) },
                  )
                },
              )
              HorizontalDivider()
            }
          }
          4 -> {
            // Withdrawals Approval
            if (withdrawals.isEmpty()) {
              item { Text("No withdrawal requests.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            } else {
              items(withdrawals, key = { it.id }) { req ->
                Card(
                  shape = RoundedCornerShape(16.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${req.username} — ${req.diamondsAmount} 💎 ($${String.format("%.2f", req.netUsd)})", style = MaterialTheme.typography.titleSmall)
                    Text("${req.payoutMethod}: ${req.accountDetails} • Status: ${req.status}", style = MaterialTheme.typography.bodySmall)
                    if (req.status == "PENDING") {
                      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                          onClick = { onProcessWithdrawal(req.id, true) },
                          colors = ButtonDefaults.buttonColors(containerColor = EmeraldLive),
                        ) { Text("Approve", color = Color.Black) }
                        OutlinedButton(onClick = { onProcessWithdrawal(req.id, false) }) {
                          Text("Reject & Refund")
                        }
                      }
                    }
                  }
                }
              }
            }
          }
          5 -> {
            // Reports & Complaints
            if (reports.isEmpty()) {
              item { Text("No user reports.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            } else {
              items(reports, key = { it.id }) { rep ->
                Card(
                  shape = RoundedCornerShape(16.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Reported: ${rep.targetName} (${rep.reason})", style = MaterialTheme.typography.titleSmall)
                    Text("${rep.details} • Status: ${rep.status}", style = MaterialTheme.typography.bodySmall)
                    if (rep.status == "OPEN") {
                      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                          onToggleBan(rep.targetUid)
                          onUpdateReport(rep.id, "RESOLVED")
                        }) { Text("Ban & Resolve") }
                        OutlinedButton(onClick = { onUpdateReport(rep.id, "DISMISSED") }) {
                          Text("Dismiss")
                        }
                      }
                    }
                  }
                }
              }
            }
          }
          else -> {
            // Agency Management
            items(agencies, key = { it.agencyId }) { ag ->
              ListItem(
                headlineContent = { Text(ag.name) },
                supportingContent = { Text("Owner: ${ag.ownerName} • ${formatCompactCount(ag.currentMonthDiamonds)} 💎") },
                trailingContent = {
                  Button(onClick = { onToggleAgencyVerified(ag.agencyId) }) {
                    Text(if (ag.isSuspended) "Restore" else "Suspend")
                  }
                },
              )
              HorizontalDivider()
            }
          }
        }
      }
    }
  }

  // Adjust Coins/Diamonds Dialog
  adjustTargetUser?.let { target ->
    var coinsDelta by remember { mutableStateOf("1000") }
    var diamondsDelta by remember { mutableStateOf("0") }
    AlertDialog(
      onDismissRequest = { adjustTargetUser = null },
      title = { Text("Adjust Wallet: ${target.username}") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = coinsDelta, onValueChange = { coinsDelta = it }, label = { Text("Coins Delta (+/-)") })
          OutlinedTextField(value = diamondsDelta, onValueChange = { diamondsDelta = it }, label = { Text("Diamonds Delta (+/-)") })
        }
      },
      confirmButton = {
        Button(onClick = {
          onAdjustWallet(target.uid, coinsDelta.toLongOrNull() ?: 0L, diamondsDelta.toLongOrNull() ?: 0L)
          adjustTargetUser = null
        }) { Text("Apply") }
      },
      dismissButton = {
        TextButton(onClick = { adjustTargetUser = null }) { Text("Cancel") }
      },
    )
  }

  // Add Gift Dialog
  if (showAddGiftDialog) {
    var name by remember { mutableStateOf("") }
    var emoji by remember { mutableStateOf("🌟") }
    var cost by remember { mutableStateOf("500") }
    AlertDialog(
      onDismissRequest = { showAddGiftDialog = false },
      title = { Text("Add Virtual Gift") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Gift Name") })
          OutlinedTextField(value = emoji, onValueChange = { emoji = it }, label = { Text("Emoji Icon") })
          OutlinedTextField(value = cost, onValueChange = { cost = it.filter { c -> c.isDigit() } }, label = { Text("Coin Price") })
        }
      },
      confirmButton = {
        Button(onClick = {
          val price = cost.toLongOrNull()?.coerceAtLeast(10L) ?: 100L
          onUpsertGift(
            VirtualGiftEntity(
              giftId = "g_${System.currentTimeMillis()}",
              name = name.ifBlank { "Starlight" },
              emoji = emoji.ifBlank { "🌟" },
              coinCost = price,
              diamondValue = price,
              category = if (price >= 1000L) "Luxury" else "Effect",
              animationStyle = "SPARKLE",
            )
          )
          showAddGiftDialog = false
        }) { Text("Save Gift") }
      },
      dismissButton = {
        TextButton(onClick = { showAddGiftDialog = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun AdminKpiCard(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
      Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text(value, style = MaterialTheme.typography.titleLarge, color = accent, fontWeight = FontWeight.Bold)
    }
  }
}
