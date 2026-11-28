package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.local.UserEntity
import com.example.streaming.BeautyFilter
import com.example.streaming.RtcStreamEngine
import com.example.ui.components.GlassPill
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.VipGold

@Composable
fun GoLiveScreen(
  currentUser: UserEntity?,
  opponents: List<UserEntity>,
  onStartLive: (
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
  ) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  var hasPermissions by remember {
    mutableStateOf(
      ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    )
  }

  val permissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestMultiplePermissions()
  ) { result ->
    hasPermissions = result[Manifest.permission.CAMERA] == true &&
      result[Manifest.permission.RECORD_AUDIO] == true
  }

  var title by remember(currentUser) {
    mutableStateOf("${currentUser?.username ?: "Creator"}'s Live Studio ✨")
  }
  var selectedCategory by remember { mutableStateOf("Trending") }
  var selectedMode by remember { mutableStateOf("Solo") } // Solo, PK, Multi
  var selectedOpponentUid by remember(opponents) { mutableStateOf(opponents.firstOrNull()?.uid) }
  var selectedFilter by remember { mutableStateOf(BeautyFilter.SoftGlow) }
  var isFrontCamera by remember { mutableStateOf(true) }
  var micEnabled by remember { mutableStateOf(true) }

  val rtcStatus = remember { RtcStreamEngine.getStatus("studio_preview", false) }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(Color(0xFF0A0B12))
  ) {
    if (hasPermissions) {
      CameraPreviewSurface(
        isFrontCamera = isFrontCamera,
        beautyFilter = selectedFilter,
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(
            Brush.verticalGradient(listOf(Color(0xFF1A102F), Color(0xFF0A0B12)))
          ),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.padding(24.dp),
        ) {
          Icon(
            Icons.Filled.Videocam,
            contentDescription = null,
            tint = NeonCoral,
            modifier = Modifier.size(56.dp),
          )
          Text(
            "Enable Camera & Mic",
            color = Color.White,
            style = MaterialTheme.typography.headlineSmall,
          )
          Text(
            "Grant Camera and Microphone permissions for live broadcasting, front/back switching, and beauty filters.",
            color = Color.White.copy(alpha = 0.78f),
            style = MaterialTheme.typography.bodyMedium,
          )
          Button(
            onClick = {
              permissionLauncher.launch(
                arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
              )
            },
            modifier = Modifier.testTag("grant_camera_mic_button"),
          ) {
            Text("Grant Permissions")
          }
        }
      }
    }

    // Top Studio Controls
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp)
        .align(Alignment.TopCenter),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      GlassPill(text = "📡 ${rtcStatus.engineName}")
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        IconButton(
          onClick = { isFrontCamera = !isFrontCamera },
          modifier = Modifier
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.5f))
            .testTag("toggle_camera_button"),
        ) {
          Icon(Icons.Filled.Cameraswitch, contentDescription = "Switch Camera", tint = Color.White)
        }
        IconButton(
          onClick = { micEnabled = !micEnabled },
          modifier = Modifier
            .clip(CircleShape)
            .background(if (micEnabled) Color.Black.copy(alpha = 0.5f) else NeonCoral)
            .testTag("toggle_mic_button"),
        ) {
          Icon(
            if (micEnabled) Icons.Filled.Mic else Icons.Filled.MicOff,
            contentDescription = "Toggle Microphone",
            tint = Color.White,
          )
        }
      }
    }

    // Bottom Studio Config Card
    Card(
      shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
      colors = CardDefaults.cardColors(containerColor = Color(0xFF121522).copy(alpha = 0.92f)),
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth(),
    ) {
      Column(
        modifier = Modifier
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text("Stream Title") },
          singleLine = true,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("go_live_title_input"),
        )

        // Room Mode
        Text("Broadcast Mode", color = Color.White, style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf("Solo" to "🎥 Solo Live", "PK" to "⚔️ 1v1 PK", "Multi" to "🎙️ Multi-Guest").forEach { (key, label) ->
            FilterChip(
              selected = selectedMode == key,
              onClick = { selectedMode = key },
              label = { Text(label) },
            )
          }
        }

        if (selectedMode == "PK" && opponents.isNotEmpty()) {
          Text("Challenge Opponent", color = VipGold, style = MaterialTheme.typography.labelLarge)
          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(opponents, key = { it.uid }) { opp ->
              FilterChip(
                selected = selectedOpponentUid == opp.uid,
                onClick = { selectedOpponentUid = opp.uid },
                label = { Text("${opp.countryFlag} ${opp.username}") },
              )
            }
          }
        }

        // Beauty Filters
        Text("✨ Beauty & Video Effects", color = ElectricCyan, style = MaterialTheme.typography.labelLarge)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(BeautyFilter.entries) { filter ->
            FilterChip(
              selected = selectedFilter == filter,
              onClick = { selectedFilter = filter },
              label = { Text(filter.label) },
            )
          }
        }

        // Category
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          items(listOf("Trending", "Popular", "Nearby", "Music", "Gaming", "Talk")) { cat ->
            FilterChip(
              selected = selectedCategory == cat,
              onClick = { selectedCategory = cat },
              label = { Text(cat) },
            )
          }
        }

        Button(
          onClick = {
            onStartLive(
              title,
              selectedCategory,
              currentUser?.country ?: "Pakistan",
              currentUser?.countryFlag ?: "🇵🇰",
              currentUser?.language ?: "Urdu / English",
              selectedMode == "PK",
              if (selectedMode == "PK") selectedOpponentUid else null,
              selectedMode == "Multi",
              selectedFilter.label,
              isFrontCamera,
              micEnabled,
            )
          },
          shape = RoundedCornerShape(50),
          colors = ButtonDefaults.buttonColors(containerColor = NeonCoral),
          modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("start_live_button"),
        ) {
          Icon(Icons.Filled.Sensors, contentDescription = null, tint = Color.White)
          Spacer(Modifier.width(8.dp))
          Text(
            "GO LIVE NOW",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleMedium,
          )
        }
      }
    }
  }
}

@Composable
fun CameraPreviewSurface(
  isFrontCamera: Boolean,
  beautyFilter: BeautyFilter,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val previewView = remember { PreviewView(context) }

  LaunchedEffect(isFrontCamera) {
    val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
    cameraProviderFuture.addListener({
      runCatching {
        val cameraProvider = cameraProviderFuture.get()
        val preview = Preview.Builder().build().also {
          it.surfaceProvider = previewView.surfaceProvider
        }
        val selector = if (isFrontCamera) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
        cameraProvider.unbindAll()
        cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
      }
    }, ContextCompat.getMainExecutor(context))
  }

  DisposableEffect(Unit) {
    onDispose {
      runCatching {
        ProcessCameraProvider.getInstance(context).get().unbindAll()
      }
    }
  }

  Box(modifier = modifier) {
    AndroidView(
      factory = { previewView },
      modifier = Modifier.fillMaxSize(),
    )
    // Visual Beauty Filter tint overlay
    val overlayColor = when (beautyFilter) {
      BeautyFilter.Natural -> Color.Transparent
      BeautyFilter.SoftGlow -> Color(0xFFFFC1E3).copy(alpha = 0.14f)
      BeautyFilter.Vivid -> Color(0xFF00E5FF).copy(alpha = 0.08f)
      BeautyFilter.Warm -> Color(0xFFFF9100).copy(alpha = 0.14f)
      BeautyFilter.Cinema -> Color(0xFF0B1426).copy(alpha = 0.22f)
    }
    if (overlayColor != Color.Transparent) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(overlayColor)
      )
    }
  }
}
