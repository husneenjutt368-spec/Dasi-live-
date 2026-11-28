package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.RoyalViolet
import com.example.ui.theme.VipGold

@Composable
fun UserAvatar(
  name: String,
  avatarColorHex: Long,
  avatarUri: String? = null,
  size: Dp = 44.dp,
  isOnline: Boolean = false,
  isLive: Boolean = false,
  modifier: Modifier = Modifier,
) {
  val baseColor = Color(avatarColorHex)
  Box(modifier = modifier.size(size)) {
    val ringBrush = if (isLive) {
      Brush.linearGradient(listOf(NeonCoral, ElectricCyan))
    } else {
      Brush.linearGradient(listOf(baseColor.copy(alpha = 0.8f), baseColor))
    }
    Box(
      modifier = Modifier
        .fillMaxSize()
        .clip(CircleShape)
        .border(width = if (isLive) 2.5.dp else 1.5.dp, brush = ringBrush, shape = CircleShape)
        .padding(if (isLive) 3.dp else 0.dp)
        .clip(CircleShape)
        .background(
          Brush.linearGradient(listOf(baseColor, baseColor.copy(alpha = 0.65f)))
        ),
      contentAlignment = Alignment.Center,
    ) {
      if (!avatarUri.isNullOrBlank()) {
        AsyncImage(
          model = avatarUri,
          contentDescription = "$name avatar",
          modifier = Modifier.fillMaxSize(),
          contentScale = ContentScale.Crop,
        )
      } else {
        Text(
          text = name.take(1).uppercase(),
          color = Color.White,
          fontWeight = FontWeight.Bold,
          fontSize = (size.value * 0.4f).sp,
        )
      }
    }
    if (isOnline && !isLive) {
      Box(
        modifier = Modifier
          .size((size.value * 0.28f).dp)
          .align(Alignment.BottomEnd)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.surface)
          .padding(2.dp)
          .clip(CircleShape)
          .background(EmeraldLive)
      )
    }
  }
}

@Composable
fun LiveBadge(modifier: Modifier = Modifier) {
  val infiniteTransition = rememberInfiniteTransition(label = "live_pulse")
  val scale by infiniteTransition.animateFloat(
    initialValue = 0.85f,
    targetValue = 1.25f,
    animationSpec = infiniteRepeatable(
      animation = tween(750, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "dot_scale",
  )
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(50))
      .background(Brush.horizontalGradient(listOf(NeonCoral, Color(0xFFFF6E40))))
      .padding(horizontal = 8.dp, vertical = 3.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Box(
      modifier = Modifier
        .size(6.dp)
        .scale(scale)
        .clip(CircleShape)
        .background(Color.White)
    )
    Text(
      text = "LIVE",
      color = Color.White,
      style = MaterialTheme.typography.labelSmall,
    )
  }
}

@Composable
fun LevelBadge(level: Int, modifier: Modifier = Modifier) {
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(50))
      .background(Brush.horizontalGradient(listOf(RoyalViolet, ElectricCyan)))
      .padding(horizontal = 7.dp, vertical = 2.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Icon(
      imageVector = Icons.Filled.Star,
      contentDescription = null,
      tint = Color.White,
      modifier = Modifier.size(10.dp),
    )
    Text(
      text = "Lv.$level",
      color = Color.White,
      style = MaterialTheme.typography.labelSmall,
    )
  }
}

@Composable
fun VipBadge(vipTier: Int, modifier: Modifier = Modifier) {
  if (vipTier <= 0) return
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(50))
      .background(Brush.horizontalGradient(listOf(VipGold, Color(0xFFFF8F00))))
      .padding(horizontal = 7.dp, vertical = 2.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    Icon(
      imageVector = Icons.Filled.Verified,
      contentDescription = "VIP",
      tint = Color(0xFF281C00),
      modifier = Modifier.size(10.dp),
    )
    Text(
      text = "VIP $vipTier",
      color = Color(0xFF281C00),
      style = MaterialTheme.typography.labelSmall,
    )
  }
}

@Composable
fun StreamCoverArtwork(
  coverResKey: String,
  hostAvatarColor: Long,
  modifier: Modifier = Modifier,
) {
  when (coverResKey) {
    "studio" -> Image(
      painter = painterResource(id = R.drawable.img_stream_studio),
      contentDescription = "Live stream studio preview",
      contentScale = ContentScale.Crop,
      modifier = modifier,
    )
    "music" -> Image(
      painter = painterResource(id = R.drawable.img_stream_music),
      contentDescription = "Live music stream preview",
      contentScale = ContentScale.Crop,
      modifier = modifier,
    )
    "pk" -> Image(
      painter = painterResource(id = R.drawable.img_hero_pk),
      contentDescription = "PK battle stream preview",
      contentScale = ContentScale.Crop,
      modifier = modifier,
    )
    else -> {
      val c1 = Color(hostAvatarColor)
      val c2 = when (coverResKey) {
        "gradient_amber" -> Color(0xFFFF6D00)
        "gradient_pink" -> NeonCoral
        else -> ElectricCyan
      }
      Box(
        modifier = modifier.background(
          Brush.linearGradient(listOf(c1.copy(alpha = 0.9f), c2.copy(alpha = 0.75f), Color(0xFF101324)))
        )
      )
    }
  }
}

@Composable
fun GlassPill(
  text: String,
  modifier: Modifier = Modifier,
  containerColor: Color = Color.Black.copy(alpha = 0.55f),
  contentColor: Color = Color.White,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(50),
    color = containerColor,
  ) {
    Text(
      text = text,
      color = contentColor,
      style = MaterialTheme.typography.labelMedium,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
    )
  }
}

fun formatCompactCount(count: Long): String {
  return when {
    count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000.0)
    count >= 1_000 -> String.format("%.1fK", count / 1_000.0)
    else -> count.toString()
  }
}
