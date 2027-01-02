package com.windtrip.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.windtrip.app.ui.theme.AppThemeMode
import com.windtrip.app.ui.theme.WindColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * 全局单时钟（仅驱动全屏动态背景层，卡片本身保持纯净半透明玻璃、零逐帧重绘负担）
 */
val LocalWindClock = staticCompositionLocalOf<State<Float>> { mutableFloatStateOf(0f) }

@Composable
fun ProvideWindAnimationClock(content: @Composable () -> Unit) {
  val transition = rememberInfiniteTransition(label = "wind_global_clock")
  val clockState = transition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 16000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "global_clock_tick",
  )
  CompositionLocalProvider(LocalWindClock provides clockState, content = content)
}

private data class StarSeed(
  val x: Float,
  val y: Float,
  val radius: Float,
  val phase: Float,
  val speed: Float,
)

private data class MeteorSeed(
  val startX: Float,
  val startY: Float,
  val length: Float,
  val phaseOffset: Float,
  val activeWindow: Float,
)

private data class ParticleSeed(
  val x: Float,
  val y: Float,
  val size: Float,
  val speedY: Float,
  val swayAmp: Float,
  val phase: Float,
  val rotationSpeed: Float,
)

private const val TWO_PI = (2.0 * PI).toFloat()

/**
 * 全屏 120Hz 独立硬件层动态主题背景：
 * 透过半透明磨砂玻璃卡片，可以看到流星划过、樱花瓣飘落、流云轻风、晚霞流萤与森屿晨露。
 */
@Composable
fun WindDynamicBackground(
  themeMode: AppThemeMode,
  modifier: Modifier = Modifier,
) {
  val tokens = WindColors
  val clockState = LocalWindClock.current

  val stars = remember {
    val rng = Random(20270501)
    List(64) {
      StarSeed(
        x = rng.nextFloat(),
        y = rng.nextFloat() * 0.96f,
        radius = 1.0f + rng.nextFloat() * 2.2f,
        phase = rng.nextFloat() * TWO_PI,
        speed = 1f + rng.nextFloat() * 2.2f,
      )
    }
  }

  // 分布覆盖上、中、下视口的多道错峰流星，透过半透明卡片都能看到划过夜空
  val meteors = remember {
    listOf(
      MeteorSeed(startX = 0.90f, startY = 0.05f, length = 0.26f, phaseOffset = 0.03f, activeWindow = 0.16f),
      MeteorSeed(startX = 0.72f, startY = 0.24f, length = 0.24f, phaseOffset = 0.24f, activeWindow = 0.15f),
      MeteorSeed(startX = 0.98f, startY = 0.42f, length = 0.28f, phaseOffset = 0.48f, activeWindow = 0.16f),
      MeteorSeed(startX = 0.56f, startY = 0.10f, length = 0.22f, phaseOffset = 0.69f, activeWindow = 0.14f),
      MeteorSeed(startX = 0.88f, startY = 0.60f, length = 0.25f, phaseOffset = 0.86f, activeWindow = 0.15f),
    )
  }

  val particles = remember {
    val rng = Random(778899)
    List(28) {
      ParticleSeed(
        x = rng.nextFloat(),
        y = rng.nextFloat(),
        size = 5.5f + rng.nextFloat() * 7.5f,
        speedY = 0.55f + rng.nextFloat() * 0.75f,
        swayAmp = 16f + rng.nextFloat() * 24f,
        phase = rng.nextFloat() * TWO_PI,
        rotationSpeed = (if (it % 2 == 0) 1f else -1f) * (120f + rng.nextFloat() * 170f),
      )
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .graphicsLayer()
      .drawWithCache {
        val bgBrush = Brush.verticalGradient(listOf(tokens.bgTop, tokens.bgMid, tokens.bgBottom))
        val w = size.width
        val h = size.height
        val starGlow1 = Brush.radialGradient(
          colors = listOf(Color(0x3D4DA8FF), Color.Transparent),
          center = Offset(w * 0.82f, h * 0.16f),
          radius = w * 0.68f,
        )
        val starGlow2 = Brush.radialGradient(
          colors = listOf(Color(0x2F6B5BFF), Color.Transparent),
          center = Offset(w * 0.16f, h * 0.54f),
          radius = w * 0.62f,
        )
        val breezeGlow = Brush.radialGradient(
          colors = listOf(Color(0x70FFFFFF), Color.Transparent),
          center = Offset(w * 0.84f, h * 0.10f),
          radius = w * 0.62f,
        )
        val breezeLineBrush = Brush.horizontalGradient(
          listOf(Color.Transparent, Color(0x6670BBFA), Color(0x77FFFFFF), Color.Transparent),
        )
        val sakuraGlow = Brush.radialGradient(
          colors = listOf(Color(0x4DFF98B9), Color.Transparent),
          center = Offset(w * 0.18f, h * 0.12f),
          radius = w * 0.66f,
        )
        val sunsetGlow = Brush.radialGradient(
          colors = listOf(Color(0x5EFFAA70), Color(0x28FF8EA6), Color.Transparent),
          center = Offset(w * 0.78f, h * 0.18f),
          radius = w * 0.68f,
        )
        val forestGlow = Brush.radialGradient(
          colors = listOf(Color(0x4D66C49B), Color.Transparent),
          center = Offset(w * 0.20f, h * 0.14f),
          radius = w * 0.66f,
        )
        val windPath = Path()

        onDrawBehind {
          drawRect(brush = bgBrush)
          val clock = clockState.value
          when (themeMode) {
            AppThemeMode.STARLIGHT_METEOR -> {
              drawCircle(brush = starGlow1, radius = w * 0.68f, center = Offset(w * 0.82f, h * 0.16f))
              drawCircle(brush = starGlow2, radius = w * 0.62f, center = Offset(w * 0.16f, h * 0.54f))
              drawStarlightMeteor(clock, stars, meteors)
            }
            AppThemeMode.WIND_BREEZE -> {
              drawCircle(brush = breezeGlow, radius = w * 0.62f, center = Offset(w * 0.84f, h * 0.10f))
              drawWindBreeze(clock, particles, breezeLineBrush, windPath)
            }
            AppThemeMode.SAKURA_PETALS -> {
              drawCircle(brush = sakuraGlow, radius = w * 0.66f, center = Offset(w * 0.18f, h * 0.12f))
              drawSakuraPetals(clock, particles)
            }
            AppThemeMode.ERHAI_SUNSET -> {
              drawCircle(brush = sunsetGlow, radius = w * 0.68f, center = Offset(w * 0.78f, h * 0.18f))
              drawErhaiSunset(clock, particles)
            }
            AppThemeMode.FOREST_MIST -> {
              drawCircle(brush = forestGlow, radius = w * 0.66f, center = Offset(w * 0.20f, h * 0.14f))
              drawForestMist(clock, particles)
            }
          }
        }
      },
  )
}

private fun DrawScope.drawStarlightMeteor(
  clock: Float,
  stars: List<StarSeed>,
  meteors: List<MeteorSeed>,
) {
  val w = size.width
  val h = size.height

  stars.forEach { star ->
    val twinkle = 0.28f + 0.72f * ((sin(clock * TWO_PI * star.speed + star.phase) + 1f) * 0.5f)
    drawCircle(
      color = Color(0xFFEAF5FF).copy(alpha = twinkle),
      radius = star.radius.dp.toPx() * 0.68f,
      center = Offset(star.x * w, star.y * h),
    )
  }

  meteors.forEach { m ->
    val rawT = (clock - m.phaseOffset + 1f) % 1f
    if (rawT in 0f..m.activeWindow) {
      val p = rawT / m.activeWindow
      val fade = when {
        p < 0.18f -> p / 0.18f
        p > 0.72f -> (1f - p) / 0.28f
        else -> 1f
      }.coerceIn(0f, 1f)

      val head = Offset(
        x = m.startX * w - w * 0.62f * p,
        y = m.startY * h + h * 0.28f * p,
      )
      val mid = Offset(
        x = head.x + w * m.length * 0.36f,
        y = head.y - h * m.length * 0.16f,
      )
      val tail = Offset(
        x = head.x + w * m.length * 0.92f,
        y = head.y - h * m.length * 0.42f,
      )

      drawLine(
        color = Color(0xFF8CD3FF).copy(alpha = 0.30f * fade),
        start = mid,
        end = tail,
        strokeWidth = 1.8.dp.toPx(),
        cap = StrokeCap.Round,
      )
      drawLine(
        color = Color(0xFFF2F9FF).copy(alpha = 0.92f * fade),
        start = head,
        end = mid,
        strokeWidth = 2.8.dp.toPx(),
        cap = StrokeCap.Round,
      )
      drawCircle(
        color = Color(0xFF8CD3FF).copy(alpha = 0.25f * fade),
        radius = 9.dp.toPx(),
        center = head,
      )
      drawCircle(
        color = Color.White.copy(alpha = 0.98f * fade),
        radius = 2.9.dp.toPx(),
        center = head,
      )
    }
  }
}

private fun DrawScope.drawWindBreeze(
  clock: Float,
  particles: List<ParticleSeed>,
  lineBrush: Brush,
  reusablePath: Path,
) {
  val w = size.width
  val h = size.height

  val cloud1X = ((clock * 1.0f + 0.10f) % 1.4f - 0.2f) * w
  val cloud2X = ((clock * 0.7f + 0.62f) % 1.4f - 0.2f) * w
  val cloud3X = ((clock * 0.55f + 0.35f) % 1.4f - 0.2f) * w
  drawSoftCloud(Offset(cloud1X, h * 0.14f), scale = 1.08f, alpha = 0.46f)
  drawSoftCloud(Offset(cloud2X, h * 0.38f), scale = 0.88f, alpha = 0.36f)
  drawSoftCloud(Offset(cloud3X, h * 0.68f), scale = 0.95f, alpha = 0.30f)

  for (i in 0..2) {
    val baseY = h * (0.22f + i * 0.26f)
    val shift = sin(clock * TWO_PI + i * 1.8f) * 20.dp.toPx()
    reusablePath.reset()
    reusablePath.moveTo(-40f, baseY)
    reusablePath.cubicTo(
      w * 0.30f, baseY - 36.dp.toPx() + shift,
      w * 0.65f, baseY + 34.dp.toPx() - shift,
      w + 40f, baseY - 12.dp.toPx(),
    )
    drawPath(
      path = reusablePath,
      brush = lineBrush,
      style = Stroke(width = (2.2f - i * 0.3f).dp.toPx(), cap = StrokeCap.Round),
    )
  }

  particles.take(18).forEach { p ->
    val px = ((p.x + clock * p.speedY) % 1.1f - 0.05f) * w
    val py = ((p.y - clock * 0.35f * p.speedY + 1.1f) % 1.1f - 0.05f) * h +
      sin(clock * TWO_PI * 2f + p.phase) * 14f
    drawCircle(
      color = Color(0xFF5CB4FA).copy(alpha = 0.26f),
      radius = p.size * 0.58f,
      center = Offset(px, py),
    )
  }
}

private fun DrawScope.drawSoftCloud(center: Offset, scale: Float, alpha: Float) {
  val r = 46.dp.toPx() * scale
  val color = Color.White.copy(alpha = alpha)
  drawCircle(color = color, radius = r * 0.72f, center = Offset(center.x - r * 0.65f, center.y + r * 0.12f))
  drawCircle(color = color, radius = r, center = center)
  drawCircle(color = color, radius = r * 0.78f, center = Offset(center.x + r * 0.72f, center.y + r * 0.10f))
}

private fun DrawScope.drawSakuraPetals(
  clock: Float,
  particles: List<ParticleSeed>,
) {
  val w = size.width
  val h = size.height

  particles.forEach { p ->
    val progress = (p.y + clock * p.speedY) % 1.15f - 0.08f
    val py = progress * h
    val px = ((p.x + clock * 0.28f) % 1.1f - 0.05f) * w +
      sin(clock * TWO_PI * 2f + p.phase) * p.swayAmp
    val angle = p.phase * 57f + clock * p.rotationSpeed

    rotate(degrees = angle, pivot = Offset(px, py)) {
      drawOval(
        color = Color(0xFFFF93B5).copy(alpha = 0.52f),
        topLeft = Offset(px - p.size * 0.90f, py - p.size * 0.48f),
        size = Size(p.size * 1.80f, p.size * 0.96f),
      )
      drawOval(
        color = Color(0xFFFFD9E6).copy(alpha = 0.66f),
        topLeft = Offset(px - p.size * 0.46f, py - p.size * 0.26f),
        size = Size(p.size * 0.92f, p.size * 0.52f),
      )
    }
  }
}

private fun DrawScope.drawErhaiSunset(
  clock: Float,
  particles: List<ParticleSeed>,
) {
  val w = size.width
  val h = size.height

  particles.take(22).forEach { p ->
    val py = (1.1f - ((p.y + clock * p.speedY * 0.7f) % 1.15f)) * h
    val px = p.x * w + cos(clock * TWO_PI * 1.5f + p.phase) * p.swayAmp
    val pulse = 0.35f + 0.65f * ((sin(clock * TWO_PI * 3f + p.phase) + 1f) * 0.5f)
    val c = Offset(px, py)
    drawCircle(
      color = Color(0xFFFFB266).copy(alpha = 0.20f * pulse),
      radius = p.size * 2.0f,
      center = c,
    )
    drawCircle(
      color = Color(0xFFFFE0A3).copy(alpha = 0.60f * pulse),
      radius = p.size * 0.80f,
      center = c,
    )
  }
}

private fun DrawScope.drawForestMist(
  clock: Float,
  particles: List<ParticleSeed>,
) {
  val w = size.width
  val h = size.height

  particles.take(22).forEach { p ->
    val py = (1.08f - ((p.y + clock * p.speedY * 0.55f) % 1.12f)) * h
    val px = p.x * w + sin(clock * TWO_PI * 1.6f + p.phase) * p.swayAmp
    val pulse = 0.3f + 0.7f * ((sin(clock * TWO_PI * 2.5f + p.phase) + 1f) * 0.5f)
    val c = Offset(px, py)
    drawCircle(
      color = Color(0xFF47B88B).copy(alpha = 0.20f * pulse),
      radius = p.size * 1.9f,
      center = c,
    )
    drawCircle(
      color = Color(0xFF7BE0B6).copy(alpha = 0.52f * pulse),
      radius = p.size * 0.75f,
      center = c,
    )
  }
}
