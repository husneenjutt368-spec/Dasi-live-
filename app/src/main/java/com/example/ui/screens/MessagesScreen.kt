package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.local.ChatMessageEntity
import com.example.data.local.UserEntity
import com.example.ui.components.UserAvatar
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.NeonCoral
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MessagesScreen(
  currentUid: String,
  users: List<UserEntity>,
  allMessages: List<ChatMessageEntity>,
  blockedUids: Set<String>,
  onOpenChat: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val otherUsers = remember(users, currentUid) { users.filter { it.uid != currentUid } }
  val onlineUsers = remember(otherUsers) { otherUsers.filter { it.isOnline } }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
  ) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
      Text("Messages", style = MaterialTheme.typography.headlineMedium)
      Text(
        "Private chats, voice notes & media sharing",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }

    if (onlineUsers.isNotEmpty()) {
      Text(
        "Online Now",
        style = MaterialTheme.typography.labelLarge,
        color = EmeraldLive,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
      )
      LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        items(onlineUsers, key = { "on_${it.uid}" }) { user ->
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
              .width(66.dp)
              .clickable { onOpenChat(user.uid) },
          ) {
            UserAvatar(
              name = user.username,
              avatarColorHex = user.avatarColorHex,
              avatarUri = user.avatarUri,
              size = 54.dp,
              isOnline = true,
            )
            Spacer(Modifier.height(4.dp))
            Text(
              user.username.substringBefore(" "),
              style = MaterialTheme.typography.labelMedium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }
      }
    }

    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

    LazyColumn(modifier = Modifier.fillMaxSize()) {
      items(otherUsers, key = { it.uid }) { user ->
        val threadMsgs = allMessages.filter {
          (it.senderUid == currentUid && it.receiverUid == user.uid) ||
            (it.senderUid == user.uid && it.receiverUid == currentUid)
        }
        val lastMsg = threadMsgs.maxByOrNull { it.createdAt }
        val unread = threadMsgs.count { it.receiverUid == currentUid && !it.isRead }
        val isBlocked = blockedUids.contains(user.uid)

        ListItem(
          leadingContent = {
            UserAvatar(
              name = user.username,
              avatarColorHex = user.avatarColorHex,
              avatarUri = user.avatarUri,
              size = 50.dp,
              isOnline = user.isOnline && !isBlocked,
            )
          },
          headlineContent = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(user.username, fontWeight = FontWeight.SemiBold)
              Text(user.countryFlag)
              if (isBlocked) {
                Text("Blocked", color = NeonCoral, style = MaterialTheme.typography.labelSmall)
              }
            }
          },
          supportingContent = {
            val preview = when {
              lastMsg == null -> "Tap to say hi 👋"
              lastMsg.type == "IMAGE" -> "📷 Photo"
              lastMsg.type == "VOICE" -> "🎤 Voice message (${lastMsg.voiceDurationSec}s)"
              else -> lastMsg.textContent
            }
            Text(preview, maxLines = 1, overflow = TextOverflow.Ellipsis)
          },
          trailingContent = {
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
              if (lastMsg != null) {
                Text(
                  SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(lastMsg.createdAt)),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              if (unread > 0) {
                Badge(containerColor = NeonCoral) {
                  Text("$unread", color = Color.White)
                }
              }
            }
          },
          modifier = Modifier
            .clickable { onOpenChat(user.uid) }
            .testTag("chat_thread_${user.uid}"),
        )
        HorizontalDivider(modifier = Modifier.padding(start = 76.dp))
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
  currentUid: String,
  otherUser: UserEntity?,
  messages: List<ChatMessageEntity>,
  isBlocked: Boolean,
  onBack: () -> Unit,
  onMarkRead: () -> Unit,
  onSendText: (String) -> Unit,
  onSendImage: (String) -> Unit,
  onSendVoice: (String, Int) -> Unit,
  onToggleBlock: () -> Unit,
  onReportUser: (reason: String, details: String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var inputText by remember { mutableStateOf("") }
  var showMenu by remember { mutableStateOf(false) }
  var showReportDialog by remember { mutableStateOf(false) }
  var reportReason by remember { mutableStateOf("Harassment / Abuse") }
  var reportDetails by remember { mutableStateOf("") }

  // Audio recording & playback state
  var isRecording by remember { mutableStateOf(false) }
  var recordStartMs by remember { mutableLongStateOf(0L) }
  var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
  var currentVoiceFile by remember { mutableStateOf<File?>(null) }
  var playingMsgId by remember { mutableStateOf<Long?>(null) }
  var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

  LaunchedEffect(otherUser?.uid, messages.size) {
    onMarkRead()
  }

  DisposableEffect(Unit) {
    onDispose {
      runCatching { recorder?.release() }
      runCatching { mediaPlayer?.release() }
    }
  }

  val photoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia()
  ) { uri ->
    if (uri != null) {
      onSendImage(uri.toString())
    }
  }

  fun startVoiceRecording() {
    val dir = File(context.filesDir, "voice_notes").apply { mkdirs() }
    val outFile = File(dir, "voice_${System.currentTimeMillis()}.m4a")
    runCatching {
      val rec = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        MediaRecorder(context)
      } else {
        @Suppress("DEPRECATION")
        MediaRecorder()
      }
      rec.setAudioSource(MediaRecorder.AudioSource.MIC)
      rec.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
      rec.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
      rec.setOutputFile(outFile.absolutePath)
      rec.prepare()
      rec.start()
      recorder = rec
      currentVoiceFile = outFile
      recordStartMs = System.currentTimeMillis()
      isRecording = true
    }
  }

  fun stopVoiceRecording() {
    runCatching {
      recorder?.stop()
      recorder?.release()
    }
    recorder = null
    isRecording = false
    val file = currentVoiceFile
    val durationSec = (((System.currentTimeMillis() - recordStartMs) / 1000L).toInt()).coerceAtLeast(1)
    if (file != null && file.exists() && file.length() > 0) {
      onSendVoice(file.absolutePath, durationSec)
    }
    currentVoiceFile = null
  }

  val micPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    if (granted) startVoiceRecording()
  }

  val listState = rememberLazyListState()
  LaunchedEffect(messages.size) {
    if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    topBar = {
      TopAppBar(
        navigationIcon = {
          IconButton(onClick = onBack, modifier = Modifier.testTag("chat_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
          }
        },
        title = {
          if (otherUser != null) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              UserAvatar(
                name = otherUser.username,
                avatarColorHex = otherUser.avatarColorHex,
                avatarUri = otherUser.avatarUri,
                size = 38.dp,
                isOnline = otherUser.isOnline && !isBlocked,
              )
              Column {
                Text(otherUser.username, style = MaterialTheme.typography.titleMedium)
                Text(
                  text = when {
                    isBlocked -> "Blocked"
                    otherUser.isOnline -> "Online • ${otherUser.countryFlag}"
                    else -> "Offline • ${otherUser.countryFlag}"
                  },
                  style = MaterialTheme.typography.labelSmall,
                  color = if (otherUser.isOnline && !isBlocked) EmeraldLive else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        },
        actions = {
          Box {
            IconButton(onClick = { showMenu = true }, modifier = Modifier.testTag("chat_more_button")) {
              Icon(Icons.Filled.MoreVert, contentDescription = "Chat Options")
            }
            DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
              DropdownMenuItem(
                text = { Text(if (isBlocked) "Unblock User" else "Block User") },
                leadingIcon = { Icon(Icons.Filled.Block, contentDescription = null) },
                onClick = {
                  showMenu = false
                  onToggleBlock()
                },
              )
              DropdownMenuItem(
                text = { Text("Report User") },
                leadingIcon = { Icon(Icons.Filled.Report, contentDescription = null, tint = NeonCoral) },
                onClick = {
                  showMenu = false
                  showReportDialog = true
                },
              )
            }
          }
        },
      )
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
    ) {
      LazyColumn(
        state = listState,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.weight(1f),
      ) {
        items(messages, key = { it.id }) { msg ->
          val isMe = msg.senderUid == currentUid
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
          ) {
            Surface(
              shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isMe) 18.dp else 4.dp,
                bottomEnd = if (isMe) 4.dp else 18.dp,
              ),
              color = if (isMe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.widthIn(max = 270.dp),
            ) {
              Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                when (msg.type) {
                  "IMAGE" -> {
                    AsyncImage(
                      model = msg.mediaUri,
                      contentDescription = "Shared photo",
                      contentScale = ContentScale.Crop,
                      modifier = Modifier
                        .size(width = 210.dp, height = 170.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    )
                  }
                  "VOICE" -> {
                    val isPlaying = playingMsgId == msg.id
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp),
                      modifier = Modifier.clickable {
                        if (isPlaying) {
                          runCatching { mediaPlayer?.stop(); mediaPlayer?.release() }
                          mediaPlayer = null
                          playingMsgId = null
                        } else {
                          runCatching { mediaPlayer?.release() }
                          val path = msg.mediaUri
                          if (!path.isNullOrBlank() && File(path).exists()) {
                            runCatching {
                              mediaPlayer = MediaPlayer().apply {
                                setDataSource(path)
                                prepare()
                                start()
                                setOnCompletionListener {
                                  playingMsgId = null
                                }
                              }
                              playingMsgId = msg.id
                            }
                          }
                        }
                      },
                    ) {
                      Icon(
                        if (isPlaying) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
                        contentDescription = "Play voice message",
                        tint = if (isMe) Color.White else ElectricCyan,
                        modifier = Modifier.size(32.dp),
                      )
                      Text(
                        "Voice Note • ${msg.voiceDurationSec}s",
                        color = if (isMe) Color.White else MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.bodyMedium,
                      )
                    }
                  }
                  else -> {
                    Text(
                      msg.textContent,
                      color = if (isMe) Color.White else MaterialTheme.colorScheme.onSurface,
                      style = MaterialTheme.typography.bodyMedium,
                    )
                  }
                }
              }
            }
          }
        }
      }

      if (isBlocked) {
        Surface(
          color = MaterialTheme.colorScheme.errorContainer,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            "You blocked this user. Unblock from menu to continue chatting.",
            modifier = Modifier.padding(12.dp),
            style = MaterialTheme.typography.bodySmall,
          )
        }
      } else {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          IconButton(
            onClick = {
              photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            modifier = Modifier.testTag("chat_pick_image_button"),
          ) {
            Icon(Icons.Filled.Image, contentDescription = "Share Image")
          }

          IconButton(
            onClick = {
              if (isRecording) {
                stopVoiceRecording()
              } else {
                val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                if (granted) startVoiceRecording() else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
              }
            },
            modifier = Modifier
              .clip(CircleShape)
              .background(if (isRecording) NeonCoral else Color.Transparent)
              .testTag("chat_voice_button"),
          ) {
            Icon(
              if (isRecording) Icons.Filled.Stop else Icons.Filled.Mic,
              contentDescription = if (isRecording) "Stop Recording Voice" else "Record Voice Message",
              tint = if (isRecording) Color.White else MaterialTheme.colorScheme.onSurface,
            )
          }

          OutlinedTextField(
            value = inputText,
            onValueChange = { inputText = it },
            placeholder = { Text(if (isRecording) "Recording voice..." else "Type a message...") },
            singleLine = true,
            shape = RoundedCornerShape(50),
            modifier = Modifier
              .weight(1f)
              .testTag("chat_message_input"),
          )

          IconButton(
            onClick = {
              if (inputText.isNotBlank()) {
                onSendText(inputText.trim())
                inputText = ""
              }
            },
            modifier = Modifier
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.primary)
              .testTag("chat_send_button"),
          ) {
            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send Message", tint = Color.White)
          }
        }
      }
    }
  }

  if (showReportDialog) {
    AlertDialog(
      onDismissRequest = { showReportDialog = false },
      title = { Text("Report ${otherUser?.username ?: "User"}") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf("Harassment / Abuse", "Spam / Scam", "Inappropriate Content").forEach { reason ->
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .fillMaxWidth()
                .clickable { reportReason = reason },
            ) {
              RadioButton(selected = reportReason == reason, onClick = { reportReason = reason })
              Text(reason)
            }
          }
          OutlinedTextField(
            value = reportDetails,
            onValueChange = { reportDetails = it },
            label = { Text("Details (optional)") },
            modifier = Modifier.fillMaxWidth(),
          )
        }
      },
      confirmButton = {
        Button(onClick = {
          onReportUser(reportReason, reportDetails)
          showReportDialog = false
        }) { Text("Submit Report") }
      },
      dismissButton = {
        TextButton(onClick = { showReportDialog = false }) { Text("Cancel") }
      },
    )
  }
}
