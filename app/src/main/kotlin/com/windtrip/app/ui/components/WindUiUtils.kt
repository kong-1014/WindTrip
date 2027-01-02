package com.windtrip.app.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DirectionsTransit
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.PedalBike
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.windtrip.app.data.PhotoStorageHelper
import com.windtrip.app.model.StopCategory
import com.windtrip.app.model.TransportMode
import com.windtrip.app.ui.theme.WindColors

data class CategoryVisual(
  val icon: ImageVector,
  val accent: Color,
  val container: Color,
)

@Composable
fun StopCategory.visual(): CategoryVisual {
  val tokens = WindColors
  return when (this) {
    StopCategory.SCENIC -> CategoryVisual(Icons.Rounded.Landscape, tokens.scenicAccent, tokens.scenicSoft)
    StopCategory.HOTEL -> CategoryVisual(Icons.Rounded.Hotel, tokens.hotelAccent, tokens.hotelSoft)
    StopCategory.FOOD -> CategoryVisual(Icons.Rounded.Restaurant, tokens.foodAccent, tokens.foodSoft)
    StopCategory.TRANSIT -> CategoryVisual(Icons.Rounded.Train, tokens.transitAccent, tokens.transitSoft)
    StopCategory.OTHER -> CategoryVisual(Icons.Rounded.Place, tokens.otherAccent, tokens.otherSoft)
  }
}

fun TransportMode.icon(): ImageVector = when (this) {
  TransportMode.WALKING -> Icons.AutoMirrored.Rounded.DirectionsWalk
  TransportMode.TRANSIT -> Icons.Rounded.DirectionsTransit
  TransportMode.TAXI -> Icons.Rounded.LocalTaxi
  TransportMode.DRIVING -> Icons.Rounded.DirectionsCar
  TransportMode.CYCLING -> Icons.Rounded.PedalBike
  TransportMode.TRAIN -> Icons.Rounded.Train
}

@Composable
fun themedCoverPairFor(style: Int): Pair<Color, Color> {
  val pairs = WindColors.cardCoverPairs
  return pairs[style.mod(pairs.size)]
}

@Composable
fun themedCoverBrushFor(style: Int): Brush {
  val (start, end) = themedCoverPairFor(style)
  return Brush.horizontalGradient(listOf(start, end))
}

/**
 * 半透明彩色玻璃渐变（透出底层动态星空流星 / 飘落樱花 / 流云背景）
 */
@Composable
fun themedGlassCoverBrushFor(style: Int): Brush {
  val (start, end) = themedCoverPairFor(style)
  val isDark = WindColors.isDark
  val alphaStart = if (isDark) 0.56f else 0.66f
  val alphaEnd = if (isDark) 0.44f else 0.56f
  return Brush.linearGradient(listOf(start.copy(alpha = alphaStart), end.copy(alpha = alphaEnd)))
}

/**
 * 磨砂玻璃高光描边（左上角柔和玻璃反光，向右下自然过渡）
 */
@Composable
fun glassBorderBrush(): Brush {
  val tokens = WindColors
  val highlight = if (tokens.isDark) Color(0x80A8D6FF) else Color(0xE6FFFFFF)
  val subtle = if (tokens.isDark) Color(0x2E7AB8FF) else tokens.primary.copy(alpha = 0.18f)
  return Brush.linearGradient(listOf(highlight, subtle))
}

@Composable
fun windFieldColors() = OutlinedTextFieldDefaults.colors(
  focusedBorderColor = WindColors.primary,
  unfocusedBorderColor = WindColors.border,
  focusedLabelColor = WindColors.primary,
  unfocusedLabelColor = WindColors.textSecondary,
  focusedTextColor = WindColors.textPrimary,
  unfocusedTextColor = WindColors.textPrimary,
  cursorColor = WindColors.primary,
  focusedContainerColor = WindColors.surfaceSolid,
  unfocusedContainerColor = WindColors.surfaceSoft,
)

/**
 * 物理弹簧回弹按压动效 + 轻触觉反馈（支持单击与长按，交互感明显且零掉帧）
 */
@OptIn(ExperimentalFoundationApi::class)
fun Modifier.windBounceClickable(
  pressedScale: Float = 0.965f,
  onLongClick: (() -> Unit)? = null,
  onClick: () -> Unit,
): Modifier = composed {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val haptic = LocalHapticFeedback.current
  val scale by animateFloatAsState(
    targetValue = if (isPressed) pressedScale else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessMediumLow,
    ),
    label = "bounce_scale",
  )

  this
    .graphicsLayer {
      scaleX = scale
      scaleY = scale
    }
    .combinedClickable(
      interactionSource = interactionSource,
      indication = null,
      onClick = {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onClick()
      },
      onLongClick = onLongClick?.let { longAction ->
        {
          haptic.performHapticFeedback(HapticFeedbackType.LongPress)
          longAction()
        }
      },
    )
}

/**
 * 图形化环形打卡进度徽章（平滑弹簧进度动画）
 */
@Composable
fun CircularProgressBadge(
  progress: Float,
  centerText: String,
  accentColor: Color,
  trackColor: Color,
  size: Dp = 44.dp,
  modifier: Modifier = Modifier,
) {
  val animatedProgress by animateFloatAsState(
    targetValue = progress.coerceIn(0f, 1f),
    animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow),
    label = "ring_progress",
  )

  Box(
    modifier = modifier.size(size),
    contentAlignment = Alignment.Center,
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val strokePx = 3.8.dp.toPx()
      val inset = strokePx / 2f
      val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
      drawArc(
        color = trackColor,
        startAngle = 0f,
        sweepAngle = 360f,
        useCenter = false,
        topLeft = Offset(inset, inset),
        size = arcSize,
        style = Stroke(width = strokePx, cap = StrokeCap.Round),
      )
      if (animatedProgress > 0f) {
        drawArc(
          color = accentColor,
          startAngle = -90f,
          sweepAngle = 360f * animatedProgress,
          useCenter = false,
          topLeft = Offset(inset, inset),
          size = arcSize,
          style = Stroke(width = strokePx, cap = StrokeCap.Round),
        )
      }
    }
    Text(
      text = centerText,
      style = MaterialTheme.typography.labelSmall,
      color = accentColor,
      fontWeight = FontWeight.SemiBold,
    )
  }
}

/**
 * 带内存缓存的本地相册记忆墙缩略图组件
 */
@Composable
fun PhotoMemoryThumbnail(
  fileName: String,
  modifier: Modifier = Modifier,
  cornerRadius: Dp = 14.dp,
  reqWidth: Int = 380,
  onClick: (() -> Unit)? = null,
) {
  val context = LocalContext.current
  val tokens = WindColors
  val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = fileName, key2 = reqWidth) {
    value = PhotoStorageHelper.loadImageBitmap(context, fileName, reqWidth)
  }

  Surface(
    shape = RoundedCornerShape(cornerRadius),
    color = tokens.surfaceSoft,
    border = BorderStroke(1.dp, tokens.border),
    modifier = modifier
      .clip(RoundedCornerShape(cornerRadius))
      .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
  ) {
    val img = bitmap
    if (img != null) {
      Image(
        bitmap = img,
        contentDescription = "旅途记忆照片",
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
      )
    } else {
      Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
        Icon(Icons.Rounded.Image, contentDescription = null, tint = tokens.textMuted, modifier = Modifier.size(22.dp))
      }
    }
  }
}

/**
 * 点击照片放大查看的全屏灯箱弹窗
 */
@Composable
fun PhotoLightboxDialog(
  fileName: String,
  onDismiss: () -> Unit,
) {
  val context = LocalContext.current
  val fullBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = fileName) {
    value = PhotoStorageHelper.loadImageBitmap(context, fileName, reqWidth = 1280)
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(Color(0xE8060B14))
        .clickable { onDismiss() },
      contentAlignment = Alignment.Center,
    ) {
      val img = fullBitmap
      if (img != null) {
        Image(
          bitmap = img,
          contentDescription = "放大照片",
          contentScale = ContentScale.Fit,
          modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        )
      }
      Surface(
        onClick = onDismiss,
        shape = CircleShape,
        color = Color(0x88FFFFFF),
        modifier = Modifier
          .align(Alignment.TopEnd)
          .padding(top = 44.dp, end = 20.dp)
          .size(40.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(Icons.Rounded.Close, contentDescription = "关闭", tint = Color.Black)
        }
      }
    }
  }
}
