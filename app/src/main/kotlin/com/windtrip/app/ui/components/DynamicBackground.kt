package com.windtrip.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.windtrip.app.ui.theme.AppThemeMode
import com.windtrip.app.ui.theme.WindColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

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

/**
 * 全屏 60fps 动态主题背景层（星夜流星 / 晴空微风 / 樱吹雪 / 洱海晚霞 / 森屿晨雾）
 */
@Composable
fun WindDynamicBackground(
  themeMode: AppThemeMode,
  modifier: Modifier = Modifier,
) {
  val tokens = WindColors
  val transition = rememberInfiniteTransition(label = "wind_dynamic_bg")
  val clock by transition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 16000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "bg_clock",
  )

  val stars = remember {
    val rng = Random(20270501)
    List(58) {
      StarSeed(
        x = rng.nextFloat(),
        y = rng.nextFloat() * 0.78f,
        radius = 1.0f + rng.nextFloat() * 2.1f,
        phase = rng.nextFloat() * 6.28f,
        speed = 1f + rng.nextFloat() * 2.5f,
      )
    }
  }

  val meteors = remember {
    listOf(
      MeteorSeed(startX = 0.88f, startY = 0.06f, length = 0.24f, phaseOffset = 0.05f, activeWindow = 0.16f),
      MeteorSeed(startX = 0.62f, startY = 0.03f, length = 0.20f, phaseOffset = 0.34f, activeWindow = 0.14f),
      MeteorSeed(startX = 0.96f, startY = 0.22f, length = 0.26f, phaseOffset = 0.61f, activeWindow = 0.15f),
      MeteorSeed(startX = 0.45f, startY = 0.08f, length = 0.18f, phaseOffset = 0.82f, activeWindow = 0.13f),
    )
  }

  val particles = remember {
    val rng = Random(778899)
    List(24) {
      ParticleSeed(
        x = rng.nextFloat(),
        y = rng.nextFloat(),
        size = 5f + rng.nextFloat() * 7.5f,
        speedY = 0.55f + rng.nextFloat() * 0.75f,
        swayAmp = 14f + rng.nextFloat() * 24f,
        phase = rng.nextFloat() * 6.28f,
        rotationSpeed = (if (it % 2 == 0) 1f else -1f) * (120f + rng.nextFloat() * 180f),
      )
    }
  }

  Box(
    modifier = modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(tokens.bgTop, tokens.bgMid, tokens.bgBottom),
        ),
      ),
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      when (themeMode) {
        AppThemeMode.STARLIGHT_METEOR -> drawStarlightMeteor(clock, stars, meteors)
        AppThemeMode.WIND_BREEZE -> drawWindBreeze(clock, particles)
        AppThemeMode.SAKURA_PETALS -> drawSakuraPetals(clock, particles)
        AppThemeMode.ERHAI_SUNSET -> drawErhaiSunset(clock, particles)
        AppThemeMode.FOREST_MIST -> drawForestMist(clock, particles)
      }
    }
  }
}

private fun DrawScope.drawStarlightMeteor(
  clock: Float,
  stars: List<StarSeed>,
  meteors: List<MeteorSeed>,
) {
  val w = size.width
  val h = size.height

  // 柔和深空星云光晕
  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(Color(0x364DA8FF), Color.Transparent),
      center = Offset(w * 0.82f, h * 0.14f),
      radius = w * 0.65f,
    ),
    radius = w * 0.65f,
    center = Offset(w * 0.82f, h * 0.14f),
  )
  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(Color(0x286B5BFF), Color.Transparent),
      center = Offset(w * 0.15f, h * 0.48f),
      radius = w * 0.58f,
    ),
    radius = w * 0.58f,
    center = Offset(w * 0.15f, h * 0.48f),
  )

  // 闪烁星海
  val twoPi = (2.0 * PI).toFloat()
  stars.forEach { star ->
    val twinkle = 0.30f + 0.70f * ((sin(clock * twoPi * star.speed + star.phase) + 1f) * 0.5f)
    drawCircle(
      color = Color(0xFFEAF5FF).copy(alpha = twinkle),
      radius = star.radius.dp.toPx() * 0.65f,
      center = Offset(star.x * w, star.y * h),
    )
  }

  // 划过夜空的柔光流星（斜向左下方滑落，带光晕头部与渐变星尾）
  meteors.forEach { m ->
    val rawT = (clock - m.phaseOffset + 1f) % 1f
    if (rawT in 0f..m.activeWindow) {
      val p = rawT / m.activeWindow
      val fade = when {
        p < 0.18f -> p / 0.18f
        p > 0.72f -> (1f - p) / 0.28f
        else -> 1f
      }.coerceIn(0f, 1f)

      val travelX = w * 0.55f
      val travelY = h * 0.26f
      val head = Offset(
        x = m.startX * w - travelX * p,
        y = m.startY * h + travelY * p,
      )
      val tail = Offset(
        x = head.x + w * m.length * 0.9f,
        y = head.y - h * m.length * 0.42f,
      )

      drawLine(
        brush = Brush.linearGradient(
          colors = listOf(
            Color(0xFFFFFFFF).copy(alpha = 0.95f * fade),
            Color(0xFF8CD3FF).copy(alpha = 0.55f * fade),
            Color.Transparent,
          ),
          start = head,
          end = tail,
        ),
        start = head,
        end = tail,
        strokeWidth = 2.6.dp.toPx(),
        cap = StrokeCap.Round,
      )
      // 流星头部柔和星芒
      drawCircle(
        brush = Brush.radialGradient(
          colors = listOf(
            Color.White.copy(alpha = 0.95f * fade),
            Color(0xFF8CD3FF).copy(alpha = 0.35f * fade),
            Color.Transparent,
          ),
          center = head,
          radius = 11.dp.toPx(),
        ),
        radius = 11.dp.toPx(),
        center = head,
      )
    }
  }
}

private fun DrawScope.drawWindBreeze(
  clock: Float,
  particles: List<ParticleSeed>,
) {
  val w = size.width
  val h = size.height
  val twoPi = (2.0 * PI).toFloat()

  // 顶部晴空柔光
  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(Color(0x66FFFFFF), Color.Transparent),
      center = Offset(w * 0.85f, h * 0.08f),
      radius = w * 0.6f,
    ),
    radius = w * 0.6f,
    center = Offset(w * 0.85f, h * 0.08f),
  )

  // 缓慢飘移的轻盈流云
  val cloud1X = ((clock * 1.0f + 0.1f) % 1.4f - 0.2f) * w
  val cloud2X = ((clock * 0.7f + 0.65f) % 1.4f - 0.2f) * w
  drawSoftCloud(Offset(cloud1X, h * 0.13f), scale = 1.05f, alpha = 0.42f)
  drawSoftCloud(Offset(cloud2X, h * 0.26f), scale = 0.82f, alpha = 0.30f)

  // 两条轻盈舒展的微风曲线
  for (i in 0..1) {
    val baseY = h * (0.20f + i * 0.26f)
    val shift = sin(clock * twoPi + i * 1.8f) * 20.dp.toPx()
    val path = Path().apply {
      moveTo(-40f, baseY)
      cubicTo(
        w * 0.30f, baseY - 36.dp.toPx() + shift,
        w * 0.65f, baseY + 34.dp.toPx() - shift,
        w + 40f, baseY - 12.dp.toPx(),
      )
    }
    drawPath(
      path = path,
      brush = Brush.horizontalGradient(
        listOf(Color.Transparent, Color(0x5575BEF9), Color(0x66FFFFFF), Color.Transparent),
      ),
      style = Stroke(width = (2.2f - i * 0.4f).dp.toPx(), cap = StrokeCap.Round),
    )
  }

  // 随风斜向上漂浮的晴空微光点
  particles.take(16).forEach { p ->
    val px = ((p.x + clock * p.speedY) % 1.1f - 0.05f) * w
    val py = ((p.y - clock * 0.35f * p.speedY + 1.1f) % 1.1f - 0.05f) * h +
      sin(clock * twoPi * 2f + p.phase) * 14f
    drawCircle(
      color = Color(0xFF6BB9FA).copy(alpha = 0.22f),
      radius = p.size * 0.55f,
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
  val twoPi = (2.0 * PI).toFloat()

  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(Color(0x45FF9EBC), Color.Transparent),
      center = Offset(w * 0.18f, h * 0.10f),
      radius = w * 0.62f,
    ),
    radius = w * 0.62f,
    center = Offset(w * 0.18f, h * 0.10f),
  )

  particles.forEach { p ->
    val progress = (p.y + clock * p.speedY) % 1.15f - 0.08f
    val py = progress * h
    val px = ((p.x + clock * 0.28f) % 1.1f - 0.05f) * w +
      sin(clock * twoPi * 2f + p.phase) * p.swayAmp
    val angle = p.phase * 57f + clock * p.rotationSpeed

    rotate(degrees = angle, pivot = Offset(px, py)) {
      drawOval(
        color = Color(0xFFFFA5C0).copy(alpha = 0.42f),
        topLeft = Offset(px - p.size * 0.85f, py - p.size * 0.45f),
        size = Size(p.size * 1.7f, p.size * 0.9f),
      )
      drawOval(
        color = Color(0xFFFFD6E3).copy(alpha = 0.55f),
        topLeft = Offset(px - p.size * 0.45f, py - p.size * 0.25f),
        size = Size(p.size * 0.9f, p.size * 0.5f),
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
  val twoPi = (2.0 * PI).toFloat()

  // 温暖落日柔光
  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(Color(0x55FFAF78), Color(0x22FF92A8), Color.Transparent),
      center = Offset(w * 0.78f, h * 0.16f),
      radius = w * 0.65f,
    ),
    radius = w * 0.65f,
    center = Offset(w * 0.78f, h * 0.16f),
  )

  // 缓缓浮升的温暖金色光斑 / 流萤
  particles.take(18).forEach { p ->
    val py = (1.1f - ((p.y + clock * p.speedY * 0.7f) % 1.15f)) * h
    val px = p.x * w + cos(clock * twoPi * 1.5f + p.phase) * p.swayAmp
    val pulse = 0.35f + 0.65f * ((sin(clock * twoPi * 3f + p.phase) + 1f) * 0.5f)
    val radius = p.size * 1.15f
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(
          Color(0xFFFFBC75).copy(alpha = 0.52f * pulse),
          Color(0xFFFFE5B8).copy(alpha = 0.18f * pulse),
          Color.Transparent,
        ),
        center = Offset(px, py),
        radius = radius * 1.9f,
      ),
      radius = radius * 1.9f,
      center = Offset(px, py),
    )
  }
}

private fun DrawScope.drawForestMist(
  clock: Float,
  particles: List<ParticleSeed>,
) {
  val w = size.width
  val h = size.height
  val twoPi = (2.0 * PI).toFloat()

  drawCircle(
    brush = Brush.radialGradient(
      colors = listOf(Color(0x456EC7A0), Color.Transparent),
      center = Offset(w * 0.2f, h * 0.12f),
      radius = w * 0.65f,
    ),
    radius = w * 0.65f,
    center = Offset(w * 0.2f, h * 0.12f),
  )

  particles.take(18).forEach { p ->
    val py = (1.08f - ((p.y + clock * p.speedY * 0.55f) % 1.12f)) * h
    val px = p.x * w + sin(clock * twoPi * 1.6f + p.phase) * p.swayAmp
    val pulse = 0.3f + 0.7f * ((sin(clock * twoPi * 2.5f + p.phase) + 1f) * 0.5f)
    drawCircle(
      brush = Brush.radialGradient(
        colors = listOf(
          Color(0xFF4FB88E).copy(alpha = 0.42f * pulse),
          Color.Transparent,
        ),
        center = Offset(px, py),
        radius = p.size * 1.8f,
      ),
      radius = p.size * 1.8f,
      center = Offset(px, py),
    )
  }
}

/**
 * 行程封面卡片专属动态特效层（流星划过 / 轻风丝带 / 樱瓣飘落 / 落日流萤 / 晨雾微光 + 柔光流光扫掠）
 */
@Composable
fun TripCardCoverEffect(
  themeMode: AppThemeMode,
  seed: Int,
  modifier: Modifier = Modifier,
) {
  val transition = rememberInfiniteTransition(label = "card_cover_fx")
  val clock by transition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 9000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "card_cover_clock",
  )

  val phaseShift = remember(seed) { ((seed and 0x7FFFFFFF) % 100) / 100f }
  val miniParticles = remember(seed) {
    val rng = Random(seed.toLong() * 31L + 17L)
    List(14) {
      ParticleSeed(
        x = rng.nextFloat(),
        y = rng.nextFloat(),
        size = 2.6f + rng.nextFloat() * 4.2f,
        speedY = 0.5f + rng.nextFloat() * 0.8f,
        swayAmp = 8f + rng.nextFloat() * 14f,
        phase = rng.nextFloat() * 6.28f,
        rotationSpeed = (if (it % 2 == 0) 1f else -1f) * (100f + rng.nextFloat() * 140f),
      )
    }
  }

  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val t = (clock + phaseShift) % 1f
    val twoPi = (2.0 * PI).toFloat()

    // 1. 柔和斜向流光扫掠（所有主题都有的精致高级玻璃反光）
    val sheenX = (t * 2.2f - 0.6f) * w
    drawLine(
      brush = Brush.linearGradient(
        colors = listOf(
          Color.Transparent,
          Color.White.copy(alpha = 0.14f),
          Color.Transparent,
        ),
        start = Offset(sheenX - w * 0.22f, 0f),
        end = Offset(sheenX + w * 0.22f, h),
      ),
      start = Offset(sheenX, -h * 0.2f),
      end = Offset(sheenX - w * 0.28f, h * 1.2f),
      strokeWidth = w * 0.24f,
    )

    // 2. 主题专属封面微动效
    when (themeMode) {
      AppThemeMode.STARLIGHT_METEOR -> {
        // 闪烁微星
        miniParticles.forEach { p ->
          val alpha = 0.25f + 0.70f * ((sin(t * twoPi * 2f + p.phase) + 1f) * 0.5f)
          drawCircle(
            color = Color(0xFFEAF6FF).copy(alpha = alpha),
            radius = p.size * 0.55f,
            center = Offset(p.x * w, p.y * h),
          )
        }
        // 卡片专属迷你流星划过
        val meteorWindow = 0.28f
        if (t < meteorWindow) {
          val p = t / meteorWindow
          val fade = when {
            p < 0.2f -> p / 0.2f
            p > 0.7f -> (1f - p) / 0.3f
            else -> 1f
          }.coerceIn(0f, 1f)
          val head = Offset(w * (0.95f - 0.62f * p), h * (0.12f + 0.65f * p))
          val tail = Offset(head.x + w * 0.22f, head.y - h * 0.26f)
          drawLine(
            brush = Brush.linearGradient(
              listOf(
                Color.White.copy(alpha = 0.92f * fade),
                Color(0xFF8CD5FF).copy(alpha = 0.45f * fade),
                Color.Transparent,
              ),
              start = head,
              end = tail,
            ),
            start = head,
            end = tail,
            strokeWidth = 2.0.dp.toPx(),
            cap = StrokeCap.Round,
          )
          drawCircle(
            color = Color.White.copy(alpha = 0.95f * fade),
            radius = 2.6.dp.toPx(),
            center = head,
          )
        }
      }

      AppThemeMode.WIND_BREEZE -> {
        // 轻盈流动风纹曲线
        for (i in 0..1) {
          val baseY = h * (0.34f + i * 0.34f)
          val wave = sin(t * twoPi + i * 2.1f) * 10.dp.toPx()
          val path = Path().apply {
            moveTo(-20f, baseY + wave * 0.5f)
            cubicTo(
              w * 0.33f, baseY - 16.dp.toPx() + wave,
              w * 0.68f, baseY + 16.dp.toPx() - wave,
              w + 20f, baseY - wave * 0.5f,
            )
          }
          drawPath(
            path = path,
            brush = Brush.horizontalGradient(
              listOf(Color.Transparent, Color.White.copy(alpha = 0.32f), Color.Transparent),
            ),
            style = Stroke(width = (1.8f - i * 0.3f).dp.toPx(), cap = StrokeCap.Round),
          )
        }
        miniParticles.take(8).forEach { p ->
          val px = ((p.x + t * p.speedY) % 1.1f - 0.05f) * w
          val py = p.y * h + sin(t * twoPi * 2f + p.phase) * 6f
          drawCircle(
            color = Color.White.copy(alpha = 0.28f),
            radius = p.size * 0.5f,
            center = Offset(px, py),
          )
        }
      }

      AppThemeMode.SAKURA_PETALS -> {
        miniParticles.take(10).forEach { p ->
          val py = ((p.y + t * p.speedY) % 1.15f - 0.08f) * h
          val px = ((p.x + t * 0.35f) % 1.1f - 0.05f) * w + sin(t * twoPi * 2f + p.phase) * 8f
          val angle = p.phase * 57f + t * p.rotationSpeed
          rotate(degrees = angle, pivot = Offset(px, py)) {
            drawOval(
              color = Color.White.copy(alpha = 0.36f),
              topLeft = Offset(px - p.size * 1.1f, py - p.size * 0.55f),
              size = Size(p.size * 2.2f, p.size * 1.1f),
            )
          }
        }
      }

      AppThemeMode.ERHAI_SUNSET -> {
        miniParticles.take(10).forEach { p ->
          val py = (1.1f - ((p.y + t * p.speedY * 0.8f) % 1.15f)) * h
          val px = p.x * w + cos(t * twoPi * 1.5f + p.phase) * 9f
          val pulse = 0.35f + 0.65f * ((sin(t * twoPi * 2f + p.phase) + 1f) * 0.5f)
          drawCircle(
            brush = Brush.radialGradient(
              listOf(Color(0xFFFFF3CC).copy(alpha = 0.55f * pulse), Color.Transparent),
              center = Offset(px, py),
              radius = p.size * 2.4f,
            ),
            radius = p.size * 2.4f,
            center = Offset(px, py),
          )
        }
      }

      AppThemeMode.FOREST_MIST -> {
        miniParticles.take(10).forEach { p ->
          val py = (1.1f - ((p.y + t * p.speedY * 0.7f) % 1.15f)) * h
          val px = p.x * w + sin(t * twoPi * 1.5f + p.phase) * 9f
          val pulse = 0.3f + 0.7f * ((sin(t * twoPi * 2f + p.phase) + 1f) * 0.5f)
          drawCircle(
            brush = Brush.radialGradient(
              listOf(Color(0xFFE6FFF4).copy(alpha = 0.50f * pulse), Color.Transparent),
              center = Offset(px, py),
              radius = p.size * 2.2f,
            ),
            radius = p.size * 2.2f,
            center = Offset(px, py),
          )
        }
      }
    }
  }
}

/**
 * 磨砂玻璃内容卡片轻盈流光微动效（用于时间轴卡片、感悟卡片等，克制柔和不干扰文字阅读）
 */
@Composable
fun FrostedCardSheenEffect(
  themeMode: AppThemeMode,
  seed: Int,
  modifier: Modifier = Modifier,
) {
  val tokens = WindColors
  val transition = rememberInfiniteTransition(label = "frosted_card_sheen")
  val clock by transition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 11000, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "sheen_clock",
  )

  val phaseShift = remember(seed) { ((seed and 0x7FFFFFFF) % 100) / 100f }
  val dots = remember(seed) {
    val rng = Random(seed.toLong() * 19L + 7L)
    List(6) {
      StarSeed(
        x = 0.12f + rng.nextFloat() * 0.82f,
        y = 0.15f + rng.nextFloat() * 0.72f,
        radius = 1.6f + rng.nextFloat() * 2.4f,
        phase = rng.nextFloat() * 6.28f,
        speed = 1f + rng.nextFloat() * 1.5f,
      )
    }
  }

  Canvas(modifier = modifier) {
    val w = size.width
    val h = size.height
    val t = (clock + phaseShift) % 1f
    val twoPi = (2.0 * PI).toFloat()

    // 极轻的玻璃斜向流光扫掠
    val sheenWindow = 0.35f
    if (t < sheenWindow) {
      val p = t / sheenWindow
      val x = (p * 1.8f - 0.4f) * w
      val sheenColor = if (tokens.isDark) Color(0x229AD4FF) else Color.White.copy(alpha = 0.42f)
      drawLine(
        brush = Brush.linearGradient(
          listOf(Color.Transparent, sheenColor, Color.Transparent),
          start = Offset(x - w * 0.18f, 0f),
          end = Offset(x + w * 0.18f, h),
        ),
        start = Offset(x, -20f),
        end = Offset(x - w * 0.22f, h + 20f),
        strokeWidth = w * 0.16f,
      )
    }

    // 角落轻柔漂浮的主题氛围光点 / 星光
    val particleColor = when (themeMode) {
      AppThemeMode.STARLIGHT_METEOR -> Color(0xFF9ED5FF)
      AppThemeMode.WIND_BREEZE -> Color(0xFF5FB4FF)
      AppThemeMode.SAKURA_PETALS -> Color(0xFFFF8DB2)
      AppThemeMode.ERHAI_SUNSET -> Color(0xFFFFA566)
      AppThemeMode.FOREST_MIST -> Color(0xFF42B58A)
    }
    dots.forEach { d ->
      val pulse = 0.2f + 0.8f * ((sin(t * twoPi * d.speed + d.phase) + 1f) * 0.5f)
      val dy = sin(t * twoPi + d.phase) * 5.dp.toPx()
      drawCircle(
        color = particleColor.copy(alpha = (if (tokens.isDark) 0.26f else 0.16f) * pulse),
        radius = d.radius.dp.toPx(),
        center = Offset(d.x * w, d.y * h + dy),
      )
    }
  }
}
