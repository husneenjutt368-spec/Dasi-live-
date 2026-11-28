package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.VipGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
  currentUser: UserEntity?,
  commissionPercent: Int,
  walletTransactions: List<WalletTransactionEntity>,
  receivedGifts: List<GiftTransactionEntity>,
  withdrawals: List<WithdrawalRequestEntity>,
  onBack: () -> Unit,
  onRecharge: (coins: Long, usd: Double, gateway: String) -> Unit,
  onRequestWithdrawal: (diamonds: Long, method: String, details: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedTab by remember { mutableIntStateOf(0) }
  var selectedPack by remember { mutableStateOf<Pair<Long, Double>?>(null) }
  var selectedGateway by remember { mutableStateOf("Google Play Billing") }

  var withdrawDiamonds by remember { mutableStateOf("1000") }
  var withdrawMethod by remember { mutableStateOf("JazzCash / EasyPaisa") }
  var withdrawAccount by remember { mutableStateOf("") }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("wallet_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        title = { Text("Wallet & Payments") },
      )
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      // Balance Cards
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Card(
          shape = RoundedCornerShape(20.dp),
          modifier = Modifier.weight(1f),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(Brush.linearGradient(listOf(Color(0xFF3E2A00), Color(0xFF1D1606))))
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text("🪙 Coins Balance", color = VipGold, style = MaterialTheme.typography.labelLarge)
            Text(
              "${currentUser?.coinsBalance ?: 0}",
              color = Color.White,
              style = MaterialTheme.typography.headlineMedium,
            )
            Text("For sending gifts", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
          }
        }
        Card(
          shape = RoundedCornerShape(20.dp),
          modifier = Modifier.weight(1f),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(Brush.linearGradient(listOf(Color(0xFF002E3D), Color(0xFF0A1624))))
              .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text("💎 Diamonds", color = ElectricCyan, style = MaterialTheme.typography.labelLarge)
            Text(
              "${currentUser?.diamondsBalance ?: 0}",
              color = Color.White,
              style = MaterialTheme.typography.headlineMedium,
            )
            Text("≈ $${String.format("%.2f", (currentUser?.diamondsBalance ?: 0L) / 100.0)}", color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
          }
        }
      }

      TabRow(selectedTabIndex = selectedTab) {
        Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Recharge") })
        Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Withdraw") })
        Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Earnings") })
        Tab(selected = selectedTab == 3, onClick = { selectedTab = 3 }, text = { Text("History") })
      }

      LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
      ) {
        when (selectedTab) {
          0 -> {
            val packs = listOf(
              100L to 0.99,
              500L to 4.49,
              1500L to 12.99,
              5000L to 39.99,
              15000L to 99.99,
            )
            items(packs) { (coins, price) ->
              Card(
                onClick = { selectedPack = coins to price },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth().testTag("coin_pack_$coins"),
              ) {
                Row(
                  modifier = Modifier.padding(16.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("🪙", style = MaterialTheme.typography.headlineSmall)
                    Column {
                      Text("$coins Coins", style = MaterialTheme.typography.titleMedium)
                      Text("Instant wallet top-up", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                  }
                  Button(onClick = { selectedPack = coins to price }) {
                    Text("$${String.format("%.2f", price)}")
                  }
                }
              }
            }
          }
          1 -> {
            item {
              val diamondsVal = withdrawDiamonds.toLongOrNull() ?: 0L
              val gross = diamondsVal / 100.0
              val net = gross * (1.0 - commissionPercent / 100.0)
              Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                  Text("Request Payout", style = MaterialTheme.typography.titleMedium)
                  Text(
                    "Platform Admin Commission: $commissionPercent% (Min 500 Diamonds)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                  OutlinedTextField(
                    value = withdrawDiamonds,
                    onValueChange = { withdrawDiamonds = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Diamonds to Withdraw") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("withdraw_diamonds_input"),
                  )
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("JazzCash / EasyPaisa", "PayPal", "Bank Transfer", "USDT TRC20").forEach { method ->
                      FilterChip(
                        selected = withdrawMethod == method,
                        onClick = { withdrawMethod = method },
                        label = { Text(method) },
                      )
                    }
                  }
                  OutlinedTextField(
                    value = withdrawAccount,
                    onValueChange = { withdrawAccount = it },
                    label = { Text("Account / Wallet Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("withdraw_account_input"),
                  )
                  Text(
                    "Net Payout: $${String.format("%.2f", net)} (Gross $${String.format("%.2f", gross)})",
                    style = MaterialTheme.typography.titleSmall,
                    color = EmeraldLive,
                  )
                  Button(
                    onClick = {
                      onRequestWithdrawal(diamondsVal, withdrawMethod, withdrawAccount)
                      withdrawAccount = ""
                    },
                    modifier = Modifier.fillMaxWidth().testTag("submit_withdraw_button"),
                  ) {
                    Icon(Icons.Filled.AccountBalance, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Submit Withdrawal Request")
                  }
                }
              }
            }
            items(withdrawals, key = { it.id }) { req ->
              ListItem(
                headlineContent = { Text("${req.diamondsAmount} 💎 → $${String.format("%.2f", req.netUsd)}") },
                supportingContent = { Text("${req.payoutMethod} • ${req.accountDetails}") },
                trailingContent = {
                  Text(
                    req.status,
                    fontWeight = FontWeight.Bold,
                    color = when (req.status) {
                      "APPROVED" -> EmeraldLive
                      "REJECTED" -> NeonCoral
                      else -> VipGold
                    },
                  )
                },
              )
              HorizontalDivider()
            }
          }
          2 -> {
            if (receivedGifts.isEmpty()) {
              item { Text("No gift earnings yet.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            } else {
              items(receivedGifts, key = { it.id }) { tx ->
                ListItem(
                  headlineContent = { Text("${tx.giftEmoji} ${tx.giftName} from ${tx.senderName}") },
                  supportingContent = { Text("Admin fee: ${tx.adminCommissionDiamonds} 💎") },
                  trailingContent = {
                    Text("+${tx.diamondsEarned} 💎", color = ElectricCyan, fontWeight = FontWeight.Bold)
                  },
                )
                HorizontalDivider()
              }
            }
          }
          else -> {
            items(walletTransactions, key = { it.id }) { tx ->
              ListItem(
                headlineContent = { Text(tx.title) },
                supportingContent = { Text("${tx.gateway} • ${tx.status}") },
                trailingContent = {
                  val deltaText = when {
                    tx.coinsDelta != 0L -> "${if (tx.coinsDelta > 0) "+" else ""}${tx.coinsDelta} 🪙"
                    else -> "${if (tx.diamondsDelta > 0) "+" else ""}${tx.diamondsDelta} 💎"
                  }
                  Text(deltaText, fontWeight = FontWeight.Bold)
                },
              )
              HorizontalDivider()
            }
          }
        }
      }
    }
  }

  // Payment Gateway Checkout Sheet
  selectedPack?.let { (coins, price) ->
    ModalBottomSheet(onDismissRequest = { selectedPack = null }) {
      Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Payment Gateway Checkout", style = MaterialTheme.typography.headlineSmall)
        Text("Package: $coins Coins — $${String.format("%.2f", price)}", style = MaterialTheme.typography.titleMedium, color = VipGold)
        listOf("Google Play Billing", "Visa / MasterCard", "JazzCash / EasyPaisa", "PayPal").forEach { gw ->
          ListItem(
            headlineContent = { Text(gw) },
            leadingContent = { Icon(Icons.Filled.Payment, contentDescription = null) },
            trailingContent = {
              RadioButton(selected = selectedGateway == gw, onClick = { selectedGateway = gw })
            },
            modifier = Modifier.fillMaxWidth(),
          )
        }
        Button(
          onClick = {
            onRecharge(coins, price, selectedGateway)
            selectedPack = null
          },
          modifier = Modifier.fillMaxWidth().testTag("confirm_recharge_button"),
        ) {
          Text("Pay $${String.format("%.2f", price)} & Credit Coins")
        }
        Spacer(Modifier.height(16.dp))
      }
    }
  }
}
