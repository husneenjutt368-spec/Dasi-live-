package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AgencyEntity
import com.example.data.local.UserEntity
import com.example.ui.components.UserAvatar
import com.example.ui.components.formatCompactCount
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.VipGold

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgencyScreen(
  currentUser: UserEntity?,
  agencies: List<AgencyEntity>,
  allUsers: List<UserEntity>,
  onBack: () -> Unit,
  onRegisterAgency: (name: String, country: String, desc: String, commission: Int) -> Unit,
  onRecruitHost: (agencyId: String, userCode: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val myAgency = remember(agencies, currentUser) {
    agencies.firstOrNull { it.agencyId == currentUser?.agencyId || it.ownerUid == currentUser?.uid }
  }
  val agencyHosts = remember(allUsers, myAgency) {
    if (myAgency == null) emptyList() else allUsers.filter { it.agencyId == myAgency.agencyId }
  }

  var showRegisterDialog by remember { mutableStateOf(false) }
  var recruitCode by remember { mutableStateOf("") }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("agency_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        title = { Text("Agency Center") },
        actions = {
          TextButton(onClick = { showRegisterDialog = true }, modifier = Modifier.testTag("open_register_agency_button")) {
            Icon(Icons.Filled.AddBusiness, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(4.dp))
            Text("Register")
          }
        },
      )
    },
  ) { innerPadding ->
    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      if (myAgency != null) {
        item {
          val progress = (myAgency.currentMonthDiamonds.toFloat() / myAgency.monthlyTargetDiamonds.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(myAgency.name, style = MaterialTheme.typography.titleLarge)
                if (myAgency.isVerified) {
                  Icon(Icons.Filled.Verified, contentDescription = "Verified Agency", tint = ElectricCyan, modifier = Modifier.size(20.dp))
                }
              }
              Text(myAgency.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Monthly Diamonds: ${formatCompactCount(myAgency.currentMonthDiamonds)} / ${formatCompactCount(myAgency.monthlyTargetDiamonds)}", style = MaterialTheme.typography.labelLarge)
                Text("${myAgency.commissionPercent}% Share", color = VipGold, style = MaterialTheme.typography.labelLarge)
              }
              LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(10.dp),
                color = ElectricCyan,
              )
            }
          }
        }

        // Monthly Performance Canvas Chart
        item {
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text("Monthly Host Performance (6M)", style = MaterialTheme.typography.titleMedium)
              val monthlyValues = listOf(0.42f, 0.58f, 0.51f, 0.74f, 0.85f, (myAgency.currentMonthDiamonds.toFloat() / myAgency.monthlyTargetDiamonds.coerceAtLeast(1L)).coerceIn(0.2f, 1f))
              val labels = listOf("Jun", "Jul", "Aug", "Sep", "Oct", "Nov")
              Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                val barCount = monthlyValues.size
                val slotWidth = size.width / barCount
                val barWidth = slotWidth * 0.5f
                monthlyValues.forEachIndexed { idx, frac ->
                  val barHeight = size.height * frac
                  val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                  drawRoundRect(
                    color = if (idx == barCount - 1) NeonCoral else ElectricCyan,
                    topLeft = Offset(left, size.height - barHeight),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(12f, 12f),
                  )
                }
              }
              Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                labels.forEach { Text(it, style = MaterialTheme.typography.labelSmall) }
              }
            }
          }
        }

        // Host Recruitment Card
        item {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
              Text("Host Recruitment", style = MaterialTheme.typography.titleMedium)
              Text(
                "Enter a creator's User ID (e.g. 3391840) to recruit them into ${myAgency.name}.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                  value = recruitCode,
                  onValueChange = { recruitCode = it },
                  label = { Text("Creator User ID") },
                  singleLine = true,
                  modifier = Modifier.weight(1f).testTag("recruit_user_id_input"),
                )
                Button(
                  onClick = {
                    onRecruitHost(myAgency.agencyId, recruitCode)
                    recruitCode = ""
                  },
                  modifier = Modifier.testTag("recruit_host_button"),
                ) {
                  Icon(Icons.Filled.PersonAdd, contentDescription = null)
                  Spacer(Modifier.width(4.dp))
                  Text("Recruit")
                }
              }
            }
          }
        }

        item {
          Text("Managed Hosts (${agencyHosts.size}) & Earnings", style = MaterialTheme.typography.titleMedium)
        }
        items(agencyHosts, key = { it.uid }) { host ->
          Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(14.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              UserAvatar(host.username, host.avatarColorHex, host.avatarUri, size = 46.dp, isOnline = host.isOnline)
              Column(modifier = Modifier.weight(1f)) {
                Text("${host.countryFlag} ${host.username}", style = MaterialTheme.typography.titleSmall)
                Text("ID: ${host.userCode} • Lv.${host.level}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
              Column(horizontalAlignment = Alignment.End) {
                Text("${formatCompactCount(host.diamondsBalance)} 💎", color = ElectricCyan, fontWeight = FontWeight.Bold)
                Text("Total ${formatCompactCount(host.totalReceivedGifts)}", style = MaterialTheme.typography.labelSmall)
              }
            }
          }
        }
      }

      item {
        Text("All Verified Agencies", style = MaterialTheme.typography.titleMedium)
      }
      items(agencies, key = { it.agencyId }) { ag ->
        ListItem(
          headlineContent = { Text(ag.name, fontWeight = FontWeight.SemiBold) },
          supportingContent = { Text("${ag.country} • Owner: ${ag.ownerName}") },
          trailingContent = {
            Text(
              if (ag.isSuspended) "Suspended" else "${formatCompactCount(ag.currentMonthDiamonds)} 💎",
              color = if (ag.isSuspended) NeonCoral else EmeraldLive,
              fontWeight = FontWeight.Bold,
            )
          },
        )
        HorizontalDivider()
      }
    }
  }

  if (showRegisterDialog) {
    var name by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("Pakistan") }
    var desc by remember { mutableStateOf("") }
    var commission by remember { mutableStateOf("10") }

    AlertDialog(
      onDismissRequest = { showRegisterDialog = false },
      title = { Text("Register New Agency") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Agency Name") }, singleLine = true)
          OutlinedTextField(value = country, onValueChange = { country = it }, label = { Text("Country") }, singleLine = true)
          OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
          OutlinedTextField(
            value = commission,
            onValueChange = { commission = it.filter { ch -> ch.isDigit() } },
            label = { Text("Agency Fee % (5-30)") },
            singleLine = true,
          )
        }
      },
      confirmButton = {
        Button(onClick = {
          onRegisterAgency(name, country, desc, commission.toIntOrNull() ?: 10)
          showRegisterDialog = false
        }) { Text("Create Agency") }
      },
      dismissButton = {
        TextButton(onClick = { showRegisterDialog = false }) { Text("Cancel") }
      },
    )
  }
}
