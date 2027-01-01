package com.windtrip.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.DirectionsTransit
import androidx.compose.material.icons.rounded.Hotel
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LocalTaxi
import androidx.compose.material.icons.rounded.PedalBike
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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

/**
 * 根据当前全局动态主题，生成与之完全协调的 4 种行程卡片渐变配色
 */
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
