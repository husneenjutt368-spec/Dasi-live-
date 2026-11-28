package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.*
import com.example.ui.state.PulseLiveViewModel
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonCoral

object Routes {
  const val HOME = "home"
  const val EXPLORE = "explore"
  const val GO_LIVE = "go_live"
  const val MESSAGES = "messages"
  const val PROFILE = "profile"
  const val LIVE_ROOM = "live_room/{roomId}"
  const val CHAT_DETAIL = "chat_detail/{userId}"
  const val WALLET = "wallet"
  const val AGENCY = "agency"
  const val ADMIN = "admin"

  fun liveRoom(roomId: String) = "live_room/$roomId"
  fun chatDetail(userId: String) = "chat_detail/$userId"
}

private data class BottomNavTab(
  val route: String,
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
)

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val vm: PulseLiveViewModel = viewModel()
      val isDarkTheme by vm.isDarkTheme.collectAsStateWithLifecycle()

      MyApplicationTheme(darkTheme = isDarkTheme) {
        PulseLiveApp(vm = vm, isDarkTheme = isDarkTheme)
      }
    }
  }
}

@Composable
fun PulseLiveApp(
  vm: PulseLiveViewModel,
  isDarkTheme: Boolean,
) {
  val navController = rememberNavController()
  val backStackEntry by navController.currentBackStackEntryAsState()
  val currentRoute = backStackEntry?.destination?.route

  val currentUser by vm.currentUser.collectAsStateWithLifecycle()
  val allUsers by vm.allUsers.collectAsStateWithLifecycle()
  val activeStreams by vm.activeStreams.collectAsStateWithLifecycle()
  val allStreams by vm.allStreams.collectAsStateWithLifecycle()
  val activeGifts by vm.activeGifts.collectAsStateWithLifecycle()
  val allGifts by vm.allGifts.collectAsStateWithLifecycle()
  val followingUids by vm.followingUids.collectAsStateWithLifecycle()
  val blockedUids by vm.blockedUids.collectAsStateWithLifecycle()
  val notifications by vm.notifications.collectAsStateWithLifecycle()
  val agencies by vm.agencies.collectAsStateWithLifecycle()
  val walletTransactions by vm.walletTransactions.collectAsStateWithLifecycle()
  val receivedGifts by vm.receivedGifts.collectAsStateWithLifecycle()
  val allGiftTransactions by vm.allGiftTransactions.collectAsStateWithLifecycle()
  val userWithdrawals by vm.userWithdrawals.collectAsStateWithLifecycle()
  val allWithdrawals by vm.allWithdrawals.collectAsStateWithLifecycle()
  val allReports by vm.allReports.collectAsStateWithLifecycle()
  val allMessages by vm.allMessages.collectAsStateWithLifecycle()
  val commissionPercent by vm.commissionPercent.collectAsStateWithLifecycle()
  val isAdminUnlocked by vm.isAdminUnlocked.collectAsStateWithLifecycle()
  val snackMessage by vm.snackMessage.collectAsStateWithLifecycle()
  val activeGiftEffect by vm.activeGiftEffect.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }
  LaunchedEffect(snackMessage) {
    snackMessage?.let {
      snackbarHostState.showSnackbar(it)
      vm.clearSnack()
    }
  }

  val unreadMessagesCount = remember(allMessages, currentUser?.uid) {
    val myUid = currentUser?.uid ?: "user_me"
    allMessages.count { it.receiverUid == myUid && !it.isRead }
  }

  val topLevelTabs = remember {
    listOf(
      BottomNavTab(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
      BottomNavTab(Routes.EXPLORE, "Explore", Icons.Filled.Explore, Icons.Outlined.Explore),
      BottomNavTab(Routes.GO_LIVE, "Go Live", Icons.Filled.Videocam, Icons.Outlined.Videocam),
      BottomNavTab(Routes.MESSAGES, "Messages", Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline),
      BottomNavTab(Routes.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.PersonOutline),
    )
  }

  val showMainNav = currentRoute in topLevelTabs.map { it.route }

  fun navigateTab(route: String) {
    navController.navigate(route) {
      popUpTo(navController.graph.findStartDestination().id) { saveState = true }
      launchSingleTop = true
      restoreState = true
    }
  }

  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val isExpanded = maxWidth >= 600.dp

    Row(modifier = Modifier.fillMaxSize()) {
      if (isExpanded && showMainNav) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.surface,
        ) {
          Spacer(Modifier.height(12.dp))
          topLevelTabs.forEach { tab ->
            val selected = currentRoute == tab.route
            NavigationRailItem(
              selected = selected,
              onClick = { navigateTab(tab.route) },
              icon = {
                Icon(
                  imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                  contentDescription = tab.label,
                )
              },
              label = { Text(tab.label) },
              modifier = Modifier.testTag("nav_${tab.route}"),
            )
          }
        }
      }

      Scaffold(
        modifier = Modifier.weight(1f).fillMaxHeight(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = if (showMainNav) WindowInsets.safeDrawing else WindowInsets(0, 0, 0, 0),
        bottomBar = {
          if (!isExpanded && showMainNav) {
            NavigationBar(
              containerColor = MaterialTheme.colorScheme.surface,
              tonalElevation = 8.dp,
            ) {
              topLevelTabs.forEach { tab ->
                val selected = currentRoute == tab.route
                if (tab.route == Routes.GO_LIVE) {
                  NavigationBarItem(
                    selected = selected,
                    onClick = { navigateTab(tab.route) },
                    icon = {
                      Box(
                        modifier = Modifier
                          .size(44.dp)
                          .clip(CircleShape)
                          .background(Brush.linearGradient(listOf(NeonCoral, ElectricCyan))),
                        contentAlignment = Alignment.Center,
                      ) {
                        Icon(
                          imageVector = Icons.Filled.Videocam,
                          contentDescription = "Go Live",
                          tint = Color.White,
                        )
                      }
                    },
                    label = { Text(tab.label) },
                    modifier = Modifier.testTag("nav_go_live"),
                  )
                } else {
                  NavigationBarItem(
                    selected = selected,
                    onClick = { navigateTab(tab.route) },
                    icon = {
                      if (tab.route == Routes.MESSAGES && unreadMessagesCount > 0) {
                        BadgedBox(
                          badge = {
                            Badge(containerColor = NeonCoral) {
                              Text("$unreadMessagesCount", color = Color.White)
                            }
                          }
                        ) {
                          Icon(
                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = tab.label,
                          )
                        }
                      } else {
                        Icon(
                          imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                          contentDescription = tab.label,
                        )
                      }
                    },
                    label = { Text(tab.label) },
                    modifier = Modifier.testTag("nav_${tab.route}"),
                  )
                }
              }
            }
          }
        },
      ) { innerPadding ->
        NavHost(
          navController = navController,
          startDestination = Routes.HOME,
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          composable(Routes.HOME) {
            HomeScreen(
              currentUser = currentUser,
              streams = activeStreams,
              notifications = notifications,
              isDarkTheme = isDarkTheme,
              onToggleTheme = { vm.toggleTheme() },
              onOpenStream = { roomId -> navController.navigate(Routes.liveRoom(roomId)) },
              onOpenWallet = { navController.navigate(Routes.WALLET) },
              onOpenExplore = { navigateTab(Routes.EXPLORE) },
              onMarkNotificationsRead = { vm.markNotificationsRead() },
            )
          }

          composable(Routes.EXPLORE) {
            ExploreScreen(
              currentUid = currentUser?.uid ?: "user_me",
              streams = activeStreams,
              users = allUsers,
              followingUids = followingUids,
              onOpenStream = { roomId -> navController.navigate(Routes.liveRoom(roomId)) },
              onToggleFollow = { uid -> vm.toggleFollow(uid) },
              onOpenChat = { uid -> navController.navigate(Routes.chatDetail(uid)) },
            )
          }

          composable(Routes.GO_LIVE) {
            GoLiveScreen(
              currentUser = currentUser,
              opponents = allUsers.filter { it.uid != currentUser?.uid },
              onStartLive = { title, category, country, flag, lang, isPk, oppUid, isMulti, filter, frontCam, mic ->
                vm.startBroadcast(title, category, country, flag, lang, isPk, oppUid, isMulti, filter, frontCam, mic) { roomId ->
                  navController.navigate(Routes.liveRoom(roomId))
                }
              },
            )
          }

          composable(Routes.MESSAGES) {
            MessagesScreen(
              currentUid = currentUser?.uid ?: "user_me",
              users = allUsers,
              allMessages = allMessages,
              blockedUids = blockedUids,
              onOpenChat = { uid -> navController.navigate(Routes.chatDetail(uid)) },
            )
          }

          composable(Routes.PROFILE) {
            ProfileScreen(
              currentUser = currentUser,
              allUsers = allUsers,
              isDarkTheme = isDarkTheme,
              onToggleTheme = { vm.toggleTheme() },
              onUpdateProfile = { name, bio, country, flag, lang, avatar, cover ->
                vm.updateProfile(name, bio, country, flag, lang, avatar, cover)
              },
              onOpenWallet = { navController.navigate(Routes.WALLET) },
              onOpenAgency = { navController.navigate(Routes.AGENCY) },
              onOpenAdmin = { navController.navigate(Routes.ADMIN) },
              onSwitchAccount = { uid -> vm.switchAccount(uid) },
              onShowMessage = { msg -> vm.showSnack(msg) },
            )
          }

          composable(
            route = Routes.LIVE_ROOM,
            arguments = listOf(navArgument("roomId") { type = NavType.StringType }),
          ) { entry ->
            val roomId = entry.arguments?.getString("roomId") ?: return@composable
            val stream by vm.observeStream(roomId).collectAsStateWithLifecycle(initialValue = null)
            val comments by vm.observeRoomComments(roomId).collectAsStateWithLifecycle(initialValue = emptyList())

            LiveRoomScreen(
              stream = stream,
              comments = comments,
              gifts = activeGifts,
              currentUser = currentUser,
              allUsers = allUsers,
              followingUids = followingUids,
              activeGiftEffect = activeGiftEffect,
              onClearGiftEffect = { vm.clearGiftEffect() },
              onSendComment = { text -> vm.sendRoomComment(roomId, text) },
              onSendGift = { receiverUid, gift, toOpp ->
                vm.sendVirtualGift(receiverUid, roomId, gift, toOpp)
              },
              onToggleFollow = { uid -> vm.toggleFollow(uid) },
              onUpdateControls = { mic, frontCam, filter, multi ->
                vm.updateStreamControls(roomId, mic, frontCam, filter, multi)
              },
              onStartPk = { oppUid -> vm.startPkInRoom(roomId, oppUid) },
              onToggleModerator = { uid, name -> vm.toggleModerator(roomId, uid, name) },
              onJoinMultiSeat = { vm.joinMultiGuestSeat(roomId) },
              onOpenWallet = { navController.navigate(Routes.WALLET) },
              onEndOrLeave = { isHost ->
                if (isHost) vm.endBroadcast(roomId)
                navController.popBackStack()
              },
            )
          }

          composable(
            route = Routes.CHAT_DETAIL,
            arguments = listOf(navArgument("userId") { type = NavType.StringType }),
          ) { entry ->
            val otherUid = entry.arguments?.getString("userId") ?: return@composable
            val otherUser = allUsers.firstOrNull { it.uid == otherUid }
            val threadMessages by vm.observeThreadMessages(otherUid).collectAsStateWithLifecycle(initialValue = emptyList())

            ChatDetailScreen(
              currentUid = currentUser?.uid ?: "user_me",
              otherUser = otherUser,
              messages = threadMessages,
              isBlocked = blockedUids.contains(otherUid),
              onBack = { navController.popBackStack() },
              onMarkRead = { vm.markThreadRead(otherUid) },
              onSendText = { text -> vm.sendChatMessage(otherUid, "TEXT", text) },
              onSendImage = { uri -> vm.sendChatMessage(otherUid, "IMAGE", "Photo", mediaUri = uri) },
              onSendVoice = { path, dur ->
                vm.sendChatMessage(otherUid, "VOICE", "Voice Note", mediaUri = path, voiceDurationSec = dur)
              },
              onToggleBlock = { vm.toggleBlock(otherUid) },
              onReportUser = { reason, details ->
                vm.reportUser(otherUid, otherUser?.username ?: "User", reason, details)
              },
            )
          }

          composable(Routes.WALLET) {
            WalletScreen(
              currentUser = currentUser,
              commissionPercent = commissionPercent,
              walletTransactions = walletTransactions,
              receivedGifts = receivedGifts,
              withdrawals = userWithdrawals,
              onBack = { navController.popBackStack() },
              onRecharge = { coins, usd, gw -> vm.rechargeCoins(coins, usd, gw) },
              onRequestWithdrawal = { diamonds, method, details ->
                vm.requestWithdrawal(diamonds, method, details)
              },
            )
          }

          composable(Routes.AGENCY) {
            AgencyScreen(
              currentUser = currentUser,
              agencies = agencies,
              allUsers = allUsers,
              onBack = { navController.popBackStack() },
              onRegisterAgency = { name, country, desc, comm ->
                vm.registerAgency(name, country, desc, comm)
              },
              onRecruitHost = { agId, code -> vm.recruitHost(agId, code) },
            )
          }

          composable(Routes.ADMIN) {
            AdminScreen(
              isAdminUnlocked = isAdminUnlocked,
              commissionPercent = commissionPercent,
              users = allUsers,
              streams = allStreams,
              gifts = allGifts,
              giftTransactions = allGiftTransactions,
              withdrawals = allWithdrawals,
              reports = allReports,
              agencies = agencies,
              onBack = { navController.popBackStack() },
              onUnlockAdmin = { pin -> vm.unlockAdmin(pin) },
              onLockAdmin = { vm.lockAdmin() },
              onToggleBan = { uid -> vm.adminToggleBan(uid) },
              onAdjustWallet = { uid, c, d -> vm.adminAdjustWallet(uid, c, d) },
              onCloseRoom = { roomId -> vm.adminCloseRoom(roomId) },
              onUpsertGift = { gift -> vm.adminUpsertGift(gift) },
              onProcessWithdrawal = { id, approve -> vm.adminProcessWithdrawal(id, approve) },
              onUpdateReport = { id, status -> vm.adminUpdateReport(id, status) },
              onToggleAgencyVerified = { id -> vm.adminToggleAgencyVerified(id) },
              onUpdateCommission = { pct -> vm.adminUpdateCommission(pct) },
            )
          }
        }
      }
    }
  }
}
