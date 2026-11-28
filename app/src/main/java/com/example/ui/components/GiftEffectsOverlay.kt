package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.state.GiftEffectState
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonCoral
import com.example.ui.theme.VipGold
import kotlinx.coroutines.delay

@Composable
fun GiftEffectsOverlay(
  effect: GiftEffectState?,
  onFinished: () -> Unit,
  modifier: Modifier = Modifier,
) {
  LaunchedEffect(effect?.id) {
    if (effect != null) {
      delay(2800L)
      onFinished()
    }
  }

  AnimatedVisibility(
    visible = effect != null,
    enter = fadeIn(tween(220)) + scaleIn(initialScale = 0.65f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)),
    exit = fadeOut(tween(300)),
    modifier = modifier,
  ) {
    if (effect != null) {
      val infinite = rememberInfiniteTransition(label = "gift_anim")
      val bounceScale by infinite.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(tween(450), RepeatMode.Reverse),
        label = "emoji_bounce",
      )
      val offsetY by infinite.animateFloat(
        initialValue = 8f,
        targetValue = -14f,
        animationSpec = infiniteRepeatable(tween(550), RepeatMode.Reverse),
        label = "float_y",
      )

      val isLuxury = effect.coinsSpent >= 1000L
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          if (isLuxury) {
            Text(
              text = effect.giftEmoji,
              fontSize = 86.sp,
              modifier = Modifier
                .offset(y = offsetY.dp)
                .scale(bounceScale),
            )
          }
          Row(
            modifier = Modifier
              .clip(RoundedCornerShape(50))
              .background(
                Brush.horizontalGradient(
                  if (isLuxury) listOf(NeonCoral.copy(alpha = 0.92f), VipGold.copy(alpha = 0.92f))
                  else listOf(Color(0xFF1F243B).copy(alpha = 0.92f), ElectricCyan.copy(alpha = 0.78f))
                )
              )
              .border(1.5.dp, Color.White.copy(alpha = 0.45f), RoundedCornerShape(50))
              .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = effect.giftEmoji,
              fontSize = 34.sp,
              modifier = Modifier.scale(bounceScale),
            )
            Column {
              Text(
                text = "${effect.senderName} → ${effect.receiverName}",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleSmall,
              )
              Text(
                text = "Sent ${effect.giftName} (+${effect.coinsSpent} Coins)",
                color = Color.White.copy(alpha = 0.9f),
                style = MaterialTheme.typography.bodySmall,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun PkResultBanner(
  winnerName: String,
  isDraw: Boolean,
  modifier: Modifier = Modifier,
) {
  AnimatedVisibility(
    visible = true,
    enter = slideInVertically { -it } + fadeIn(),
    modifier = modifier,
  ) {
    Row(
      modifier = Modifier
        .clip(RoundedCornerShape(20.dp))
        .background(
          Brush.horizontalGradient(listOf(VipGold, NeonCoral))
        )
        .border(2.dp, Color.White, RoundedCornerShape(20.dp))
        .padding(horizontal = 20.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(text = if (isDraw) "🤝" else "🏆", fontSize = 28.sp)
      Column {
        Text(
          text = if (isDraw) "PK BATTLE DRAW!" else "PK WINNER: $winnerName!",
          color = Color.White,
          fontWeight = FontWeight.Bold,
          style = MaterialTheme.typography.titleMedium,
        )
        Text(
          text = if (isDraw) "Both hosts tied in gifts!" else "Victory Crown Awarded",
          color = Color.White.copy(alpha = 0.9f),
          style = MaterialTheme.typography.bodySmall,
        )
      }
    }
  }
}
