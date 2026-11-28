package com.example.streaming

import com.example.BuildConfig

enum class BeautyFilter(val label: String, val brightnessBoost: Float, val saturation: Float) {
  Natural("Natural", 0f, 1.0f),
  SoftGlow("Soft Glow", 14f, 1.08f),
  Vivid("Vivid", 6f, 1.32f),
  Warm("Warm Sunset", 10f, 1.15f),
  Cinema("Cinema", -6f, 0.88f),
}

data class RtcConnectionStatus(
  val engineName: String,
  val isAgoraConfigured: Boolean,
  val channelName: String,
  val isBroadcasting: Boolean,
  val latencyMs: Int,
)

object RtcStreamEngine {
  fun isAgoraConfigured(): Boolean {
    val key = BuildConfig.AGORA_APP_ID
    return key.isNotBlank() && key != "MY_AGORA_APP_ID"
  }

  fun getStatus(channelName: String, isBroadcasting: Boolean): RtcConnectionStatus {
    val agoraReady = isAgoraConfigured()
    return RtcConnectionStatus(
      engineName = if (agoraReady) "Agora RTC + CameraX" else "CameraX WebRTC Local Studio",
      isAgoraConfigured = agoraReady,
      channelName = channelName,
      isBroadcasting = isBroadcasting,
      latencyMs = if (agoraReady) 48 else 24,
    )
  }
}
