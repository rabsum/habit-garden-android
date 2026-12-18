package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import com.example.domain.GrowthStage
import com.example.domain.PlantHealth
import com.example.domain.PlantSpecies
import com.example.domain.PotStyle
import com.example.ui.theme.SoilDry
import com.example.ui.theme.SoilMoist
import com.example.ui.theme.WaterDropletBlue
import com.example.ui.theme.WiltDryAmber
import com.example.ui.theme.WiltThirstyOlive
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PlantIllustration(
  species: PlantSpecies,
  potStyle: PotStyle,
  stage: GrowthStage,
  health: PlantHealth,
  completedToday: Boolean,
  modifier: Modifier = Modifier,
) {
  val animatedStage by animateFloatAsState(
    targetValue = stage.level.toFloat(),
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessLow,
    ),
    label = "plantStage",
  )

  val targetWilt = when (health) {
    PlantHealth.THRIVING -> 0f
    PlantHealth.UNWATERED_SEED -> 0.12f
    PlantHealth.THIRSTY -> 0.48f
    PlantHealth.WILTED -> 1f
  }
  val wiltAmount by animateFloatAsState(
    targetValue = targetWilt,
    animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
    label = "plantWilt",
  )

  // Celebratory water splash burst when a habit is checked off
  var previousCompleted by remember { mutableStateOf(completedToday) }
  val waterBurst = remember { Animatable(0f) }
  LaunchedEffect(completedToday) {
    if (completedToday && !previousCompleted) {
      waterBurst.snapTo(0f)
      waterBurst.animateTo(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing),
      )
      waterBurst.snapTo(0f)
    }
    previousCompleted = completedToday
  }

  val infiniteTransition = rememberInfiniteTransition(label = "plantSway")
  val swayAngle by infiniteTransition.animateFloat(
    initialValue = -1.6f,
    targetValue = 1.6f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "swayAngle",
  )

  val effectiveSway = swayAngle * (1f - wiltAmount) * if (stage.level > 0) 1f else 0f
  val burstProgress = waterBurst.value

  Box(modifier = modifier) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      val w = size.width
      val h = size.height
      val centerX = w * 0.5f

      // Soft sunlit halo behind thriving mature plants
      if (health == PlantHealth.THRIVING && animatedStage >= 1.5f) {
        val haloAlpha = ((animatedStage - 1f) / 4f).coerceIn(0.08f, 0.24f)
        val haloColor = Color(species.bloomHex)
        drawCircle(
          brush = Brush.radialGradient(
            colors = listOf(haloColor.copy(alpha = haloAlpha), Color.Transparent),
            center = Offset(centerX, h * 0.42f),
            radius = w * 0.46f,
          ),
          radius = w * 0.46f,
          center = Offset(centerX, h * 0.42f),
        )
      }

      // Ground shadow under pot
      val potBottomY = h * 0.90f
      val potTopY = h * 0.67f
      val potTopHalfW = w * 0.22f
      val potBottomHalfW = w * 0.15f
      drawOval(
        color = Color.Black.copy(alpha = 0.12f),
        topLeft = Offset(centerX - potBottomHalfW * 1.25f, potBottomY - h * 0.025f),
        size = Size(potBottomHalfW * 2.5f, h * 0.055f),
      )

      // Soil mound inside pot rim
      val soilColor = lerp(SoilMoist, SoilDry, wiltAmount)
      drawOval(
        color = soilColor,
        topLeft = Offset(centerX - potTopHalfW * 0.92f, potTopY - h * 0.03f),
        size = Size(potTopHalfW * 1.84f, h * 0.065f),
      )

      // Draw plant emerging from soil
      val soilCenter = Offset(centerX, potTopY - h * 0.005f)
      val foliagePrimary = adjustForWilt(Color(species.primaryHex), wiltAmount)
      val foliageSecondary = adjustForWilt(Color(species.secondaryHex), wiltAmount)
      val bloomColor = adjustForWilt(Color(species.bloomHex), wiltAmount * 0.85f)

      rotate(degrees = effectiveSway, pivot = soilCenter) {
        drawSpeciesPlant(
          species = species,
          origin = soilCenter,
          canvasWidth = w,
          canvasHeight = h,
          stageLevel = animatedStage,
          wilt = wiltAmount,
          primaryColor = foliagePrimary,
          secondaryColor = foliageSecondary,
          bloomColor = bloomColor,
        )
      }

      // Draw pot in front of plant base
      drawPot(
        centerX = centerX,
        topY = potTopY,
        bottomY = potBottomY,
        topHalfW = potTopHalfW,
        bottomHalfW = potBottomHalfW,
        potStyle = potStyle,
        wilt = wiltAmount,
      )

      // Dry soil crack lines when wilted
      if (wiltAmount > 0.55f) {
        val crackAlpha = ((wiltAmount - 0.55f) / 0.45f).coerceIn(0f, 0.7f)
        drawLine(
          color = Color(0xFF4A3828).copy(alpha = crackAlpha),
          start = Offset(centerX - potTopHalfW * 0.45f, potTopY - h * 0.005f),
          end = Offset(centerX - potTopHalfW * 0.12f, potTopY + h * 0.006f),
          strokeWidth = w * 0.01f,
          cap = StrokeCap.Round,
        )
      }

      // Watering celebration splash & sparkles
      if (burstProgress > 0f) {
        val alpha = (1f - burstProgress).coerceIn(0f, 1f)
        val spread = w * 0.36f * burstProgress
        for (i in 0 until 8) {
          val angle = (i * 45.0) * (PI / 180.0)
          val px = centerX + (cos(angle) * spread).toFloat()
          val py = h * 0.46f + (sin(angle) * spread * 0.85f).toFloat() - burstProgress * h * 0.08f
          val dropColor = if (i % 2 == 0) WaterDropletBlue else Color(species.bloomHex)
          drawCircle(
            color = dropColor.copy(alpha = alpha),
            radius = w * (0.025f * (1f - burstProgress * 0.4f)),
            center = Offset(px, py),
          )
        }
        drawCircle(
          color = WaterDropletBlue.copy(alpha = alpha * 0.5f),
          radius = w * 0.18f + spread * 0.7f,
          center = Offset(centerX, h * 0.50f),
          style = Stroke(width = w * 0.012f),
        )
      }
    }
  }
}

private fun adjustForWilt(base: Color, wilt: Float): Color {
  val thirstyTarget = lerp(base, WiltThirstyOlive, 0.55f)
  val dryTarget = lerp(base, WiltDryAmber, 0.72f)
  return if (wilt <= 0.5f) {
    lerp(base, thirstyTarget, wilt * 2f)
  } else {
    lerp(thirstyTarget, dryTarget, (wilt - 0.5f) * 2f)
  }
}

private fun DrawScope.drawPot(
  centerX: Float,
  topY: Float,
  bottomY: Float,
  topHalfW: Float,
  bottomHalfW: Float,
  potStyle: PotStyle,
  wilt: Float,
) {
  val bodyColor = Color(potStyle.bodyHex)
  val rimColor = Color(potStyle.rimHex)
  val darkEdge = lerp(bodyColor, Color.Black, 0.22f)
  val potHeight = bottomY - topY

  val bodyPath = Path().apply {
    moveTo(centerX - topHalfW * 0.92f, topY + potHeight * 0.18f)
    lineTo(centerX + topHalfW * 0.92f, topY + potHeight * 0.18f)
    lineTo(centerX + bottomHalfW, bottomY - potHeight * 0.08f)
    quadraticTo(
      centerX + bottomHalfW,
      bottomY,
      centerX + bottomHalfW * 0.7f,
      bottomY,
    )
    lineTo(centerX - bottomHalfW * 0.7f, bottomY)
    quadraticTo(
      centerX - bottomHalfW,
      bottomY,
      centerX - bottomHalfW,
      bottomY - potHeight * 0.08f,
    )
    close()
  }

  drawPath(
    path = bodyPath,
    brush = Brush.horizontalGradient(
      colors = listOf(bodyColor, rimColor, darkEdge),
      startX = centerX - topHalfW,
      endX = centerX + topHalfW,
    ),
  )

  // Rim
  val rimH = potHeight * 0.24f
  drawRoundRect(
    brush = Brush.horizontalGradient(
      colors = listOf(rimColor, lerp(rimColor, Color.White, 0.15f), bodyColor),
      startX = centerX - topHalfW,
      endX = centerX + topHalfW,
    ),
    topLeft = Offset(centerX - topHalfW * 1.05f, topY),
    size = Size(topHalfW * 2.1f, rimH),
    cornerRadius = CornerRadius(rimH * 0.45f, rimH * 0.45f),
  )

  // Subtle rim shadow
  drawLine(
    color = Color.Black.copy(alpha = 0.14f),
    start = Offset(centerX - topHalfW * 0.9f, topY + rimH),
    end = Offset(centerX + topHalfW * 0.9f, topY + rimH),
    strokeWidth = potHeight * 0.04f,
  )

  // Tiny water status dot on pot when thirsty/wilted
  if (wilt > 0.35f) {
    drawCircle(
      color = if (wilt > 0.75f) WiltDryAmber else WiltThirstyOlive,
      radius = topHalfW * 0.11f,
      center = Offset(centerX, topY + potHeight * 0.58f),
    )
  }
}

private fun DrawScope.drawSpeciesPlant(
  species: PlantSpecies,
  origin: Offset,
  canvasWidth: Float,
  canvasHeight: Float,
  stageLevel: Float,
  wilt: Float,
  primaryColor: Color,
  secondaryColor: Color,
  bloomColor: Color,
) {
  // Stage 0: Seed / pebble / tiny green nub
  if (stageLevel < 0.5f) {
    val seedProgress = (stageLevel * 2f).coerceIn(0f, 1f)
    drawOval(
      color = lerp(Color(0xFF7A5C3E), primaryColor, 0.35f),
      topLeft = Offset(origin.x - canvasWidth * 0.032f, origin.y - canvasHeight * 0.032f),
      size = Size(canvasWidth * 0.064f, canvasHeight * 0.042f),
    )
    if (seedProgress > 0.2f) {
      drawLeaf(
        base = Offset(origin.x, origin.y - canvasHeight * 0.02f),
        length = canvasHeight * 0.08f * seedProgress,
        width = canvasWidth * 0.05f * seedProgress,
        angleDeg = -18f + wilt * 35f,
        color = secondaryColor,
      )
    }
    return
  }

  val growth = ((stageLevel - 0.5f) / 4.5f).coerceIn(0.08f, 1f)

  when (species) {
    PlantSpecies.MONSTERA -> drawMonstera(origin, canvasWidth, canvasHeight, stageLevel, growth, wilt, primaryColor, secondaryColor, bloomColor)
    PlantSpecies.SUNFLOWER -> drawSunflower(origin, canvasWidth, canvasHeight, stageLevel, growth, wilt, primaryColor, secondaryColor, bloomColor)
    PlantSpecies.LAVENDER -> drawLavender(origin, canvasWidth, canvasHeight, stageLevel, growth, wilt, primaryColor, secondaryColor, bloomColor)
    PlantSpecies.CACTUS -> drawCactus(origin, canvasWidth, canvasHeight, stageLevel, growth, wilt, primaryColor, secondaryColor, bloomColor)
    PlantSpecies.FERN -> drawFern(origin, canvasWidth, canvasHeight, stageLevel, growth, wilt, primaryColor, secondaryColor)
    PlantSpecies.BONSAI -> drawBonsai(origin, canvasWidth, canvasHeight, stageLevel, growth, wilt, primaryColor, secondaryColor, bloomColor)
    PlantSpecies.CHERRY_BLOSSOM -> drawSakura(origin, canvasWidth, canvasHeight, stageLevel, growth, wilt, primaryColor, secondaryColor, bloomColor)
  }
}

private fun DrawScope.drawStem(
  start: Offset,
  end: Offset,
  control: Offset,
  width: Float,
  color: Color,
) {
  val path = Path().apply {
    moveTo(start.x, start.y)
    quadraticTo(control.x, control.y, end.x, end.y)
  }
  drawPath(
    path = path,
    color = color,
    style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round),
  )
}

private fun DrawScope.drawLeaf(
  base: Offset,
  length: Float,
  width: Float,
  angleDeg: Float,
  color: Color,
  veinColor: Color? = null,
) {
  rotate(degrees = angleDeg, pivot = base) {
    val path = Path().apply {
      moveTo(base.x, base.y)
      cubicTo(
        base.x - width,
        base.y - length * 0.35f,
        base.x - width * 0.65f,
        base.y - length * 0.85f,
        base.x,
        base.y - length,
      )
      cubicTo(
        base.x + width * 0.65f,
        base.y - length * 0.85f,
        base.x + width,
        base.y - length * 0.35f,
        base.x,
        base.y,
      )
      close()
    }
    drawPath(path = path, color = color)
    if (veinColor != null) {
      drawLine(
        color = veinColor.copy(alpha = 0.45f),
        start = base,
        end = Offset(base.x, base.y - length * 0.78f),
        strokeWidth = (width * 0.08f).coerceAtLeast(1.5f),
        cap = StrokeCap.Round,
      )
    }
  }
}

private fun DrawScope.drawMonstera(
  origin: Offset,
  w: Float,
  h: Float,
  stage: Float,
  growth: Float,
  wilt: Float,
  primary: Color,
  secondary: Color,
  bloom: Color,
) {
  val stemW = w * 0.022f
  val droop = wilt * 38f
  val heightScale = 0.22f + growth * 0.34f

  // Center main stem
  val mainTop = Offset(origin.x + wilt * w * 0.08f, origin.y - h * heightScale * (1f - wilt * 0.18f))
  drawStem(origin, mainTop, Offset(origin.x + wilt * w * 0.12f, (origin.y + mainTop.y) * 0.5f), stemW, primary)
  drawLeaf(mainTop, h * (0.14f + growth * 0.12f), w * (0.09f + growth * 0.07f), wilt * 44f, secondary, bloom)

  if (stage >= 1.2f) {
    val leftTip = Offset(origin.x - w * (0.13f + growth * 0.08f), origin.y - h * (0.15f + growth * 0.16f) + wilt * h * 0.08f)
    drawStem(origin, leftTip, Offset(origin.x - w * 0.06f, origin.y - h * 0.16f), stemW * 0.85f, primary)
    drawLeaf(leftTip, h * (0.12f + growth * 0.09f), w * (0.08f + growth * 0.05f), -38f - droop, primary, bloom)
  }

  if (stage >= 2.2f) {
    val rightTip = Offset(origin.x + w * (0.13f + growth * 0.09f), origin.y - h * (0.16f + growth * 0.17f) + wilt * h * 0.09f)
    drawStem(origin, rightTip, Offset(origin.x + w * 0.07f, origin.y - h * 0.17f), stemW * 0.85f, primary)
    drawLeaf(rightTip, h * (0.12f + growth * 0.09f), w * (0.08f + growth * 0.05f), 38f + droop, secondary, bloom)
  }

  if (stage >= 3.5f) {
    val upperLeft = Offset(origin.x - w * 0.12f, origin.y - h * 0.38f + wilt * h * 0.09f)
    drawStem(Offset(origin.x, origin.y - h * 0.14f), upperLeft, Offset(origin.x - w * 0.06f, origin.y - h * 0.30f), stemW * 0.75f, primary)
    drawLeaf(upperLeft, h * 0.16f, w * 0.10f, -22f - droop, bloom, primary)
  }

  if (stage >= 4.5f) {
    val upperRight = Offset(origin.x + w * 0.12f, origin.y - h * 0.40f + wilt * h * 0.09f)
    drawStem(Offset(origin.x, origin.y - h * 0.16f), upperRight, Offset(origin.x + w * 0.07f, origin.y - h * 0.32f), stemW * 0.75f, primary)
    drawLeaf(upperRight, h * 0.16f, w * 0.10f, 22f + droop, primary, bloom)
  }
}

private fun DrawScope.drawSunflower(
  origin: Offset,
  w: Float,
  h: Float,
  stage: Float,
  growth: Float,
  wilt: Float,
  primary: Color,
  secondary: Color,
  bloom: Color,
) {
  val stemW = w * 0.025f
  val topY = origin.y - h * (0.20f + growth * 0.33f) * (1f - wilt * 0.15f)
  val top = Offset(origin.x + wilt * w * 0.10f, topY)
  drawStem(origin, top, Offset(origin.x + wilt * w * 0.15f, (origin.y + topY) * 0.5f), stemW, primary)

  val droop = wilt * 40f
  drawLeaf(Offset(origin.x, origin.y - h * 0.12f), h * (0.10f + growth * 0.06f), w * 0.06f, -45f - droop, secondary, primary)
  if (stage >= 2f) {
    drawLeaf(Offset(origin.x, origin.y - h * 0.21f), h * (0.10f + growth * 0.07f), w * 0.065f, 45f + droop, primary, secondary)
  }
  if (stage >= 3f) {
    drawLeaf(Offset(origin.x + wilt * w * 0.04f, origin.y - h * 0.31f), h * 0.11f, w * 0.06f, -34f - droop, secondary, primary)
  }

  // Bud or radiant Sunflower head
  if (stage >= 3.8f) {
    val petalCount = if (stage >= 4.6f) 12 else 8
    val headRadius = w * (if (stage >= 4.6f) 0.085f else 0.055f)
    val petalLen = w * (if (stage >= 4.6f) 0.145f else 0.085f)
    rotate(degrees = wilt * 35f, pivot = top) {
      for (i in 0 until petalCount) {
        val deg = i * (360f / petalCount)
        drawLeaf(
          base = top,
          length = petalLen,
          width = headRadius * 0.42f,
          angleDeg = deg,
          color = bloom,
        )
      }
      drawCircle(color = Color(0xFF5D4037), radius = headRadius, center = top)
      drawCircle(color = Color(0xFF8D6E63), radius = headRadius * 0.45f, center = top)
    }
  } else {
    drawLeaf(top, h * 0.10f, w * 0.055f, wilt * 30f, secondary)
  }
}

private fun DrawScope.drawLavender(
  origin: Offset,
  w: Float,
  h: Float,
  stage: Float,
  growth: Float,
  wilt: Float,
  primary: Color,
  secondary: Color,
  bloom: Color,
) {
  val stems = when {
    stage >= 4f -> listOf(-0.14f, -0.07f, 0f, 0.07f, 0.14f)
    stage >= 2.5f -> listOf(-0.10f, 0f, 0.10f)
    else -> listOf(-0.04f, 0.04f)
  }
  val stemW = w * 0.015f
  stems.forEachIndexed { idx, spread ->
    val heightFactor = 0.24f + growth * 0.28f - (if (idx % 2 == 0) 0.03f else 0f)
    val tip = Offset(
      origin.x + w * spread + wilt * w * 0.07f,
      origin.y - h * heightFactor * (1f - wilt * 0.14f),
    )
    drawStem(origin, tip, Offset(origin.x + w * spread * 0.4f, (origin.y + tip.y) * 0.5f), stemW, primary)
    drawLeaf(
      base = Offset(origin.x + w * spread * 0.35f, origin.y - h * 0.09f),
      length = h * 0.09f,
      width = w * 0.025f,
      angleDeg = (spread * 180f) + (wilt * 25f),
      color = secondary,
    )
    if (stage >= 2.8f) {
      val florets = if (stage >= 4.4f) 5 else 3
      for (f in 0 until florets) {
        val fy = tip.y + f * h * 0.032f
        val fx = tip.x - spread * w * (f * 0.06f)
        drawOval(
          color = bloom,
          topLeft = Offset(fx - w * 0.026f, fy - h * 0.022f),
          size = Size(w * 0.052f, h * 0.036f),
        )
      }
    }
  }
}

private fun DrawScope.drawCactus(
  origin: Offset,
  w: Float,
  h: Float,
  stage: Float,
  growth: Float,
  wilt: Float,
  primary: Color,
  secondary: Color,
  bloom: Color,
) {
  val bodyW = w * (0.09f + growth * 0.045f)
  val bodyH = h * (0.16f + growth * 0.32f)
  val lean = wilt * w * 0.05f
  val topY = origin.y - bodyH

  // Main ribbed column
  rotate(degrees = wilt * 10f, pivot = origin) {
    drawRoundRect(
      brush = Brush.horizontalGradient(listOf(primary, secondary, primary)),
      topLeft = Offset(origin.x - bodyW * 0.5f + lean * 0.2f, topY),
      size = Size(bodyW, bodyH + h * 0.02f),
      cornerRadius = CornerRadius(bodyW * 0.5f, bodyW * 0.5f),
    )

    // Left arm
    if (stage >= 2.4f) {
      val armW = bodyW * 0.62f
      val armH = bodyH * 0.42f
      val armBaseY = origin.y - bodyH * 0.48f
      drawRoundRect(
        color = primary,
        topLeft = Offset(origin.x - bodyW * 1.15f, armBaseY - armH * 0.55f),
        size = Size(armW, armH),
        cornerRadius = CornerRadius(armW * 0.5f, armW * 0.5f),
      )
      drawRoundRect(
        color = primary,
        topLeft = Offset(origin.x - bodyW * 1.1f, armBaseY),
        size = Size(bodyW * 0.75f, armW * 0.85f),
        cornerRadius = CornerRadius(armW * 0.4f, armW * 0.4f),
      )
    }

    // Right arm
    if (stage >= 3.6f) {
      val armW = bodyW * 0.60f
      val armH = bodyH * 0.38f
      val armBaseY = origin.y - bodyH * 0.62f
      drawRoundRect(
        color = secondary,
        topLeft = Offset(origin.x + bodyW * 0.55f, armBaseY - armH * 0.55f),
        size = Size(armW, armH),
        cornerRadius = CornerRadius(armW * 0.5f, armW * 0.5f),
      )
      drawRoundRect(
        color = secondary,
        topLeft = Offset(origin.x + bodyW * 0.32f, armBaseY),
        size = Size(bodyW * 0.75f, armW * 0.85f),
        cornerRadius = CornerRadius(armW * 0.4f, armW * 0.4f),
      )
    }

    // Crown flower at full bloom
    if (stage >= 4.4f) {
      val flowerCenter = Offset(origin.x, topY - h * 0.01f)
      for (i in 0 until 6) {
        drawLeaf(flowerCenter, h * 0.065f, w * 0.032f, -50f + i * 20f, bloom)
      }
      drawCircle(color = Color(0xFFFFD54F), radius = w * 0.02f, center = flowerCenter)
    }
  }
}

private fun DrawScope.drawFern(
  origin: Offset,
  w: Float,
  h: Float,
  stage: Float,
  growth: Float,
  wilt: Float,
  primary: Color,
  secondary: Color,
) {
  val frondAngles = when {
    stage >= 4f -> listOf(-56f, -32f, -10f, 12f, 34f, 56f)
    stage >= 2.5f -> listOf(-42f, -16f, 16f, 42f)
    else -> listOf(-24f, 24f)
  }
  val droop = wilt * 28f
  frondAngles.forEachIndexed { index, baseAngle ->
    val angle = baseAngle + (if (baseAngle < 0) -droop else droop)
    val len = h * (0.20f + growth * 0.28f) * (if (index % 2 == 0) 1f else 0.88f)
    val color = if (index % 2 == 0) primary else secondary
    rotate(degrees = angle, pivot = origin) {
      drawStem(origin, Offset(origin.x, origin.y - len), Offset(origin.x + w * 0.02f, origin.y - len * 0.5f), w * 0.013f, primary)
      val pairCount = (3 + stage.toInt()).coerceIn(3, 7)
      for (p in 1..pairCount) {
        val t = p.toFloat() / (pairCount + 1)
        val leafBase = Offset(origin.x, origin.y - len * t)
        val leafletLen = len * 0.24f * (1f - t * 0.45f)
        drawLeaf(leafBase, leafletLen, leafletLen * 0.42f, -55f - droop * 0.5f, color)
        drawLeaf(leafBase, leafletLen, leafletLen * 0.42f, 55f + droop * 0.5f, color)
      }
      drawLeaf(Offset(origin.x, origin.y - len * 0.92f), len * 0.18f, len * 0.08f, 0f, color)
    }
  }
}

private fun DrawScope.drawBonsai(
  origin: Offset,
  w: Float,
  h: Float,
  stage: Float,
  growth: Float,
  wilt: Float,
  primary: Color,
  secondary: Color,
  bloom: Color,
) {
  val trunkColor = Color(0xFF6D4C3D)
  val trunkW = w * (0.045f + growth * 0.025f)
  val top = Offset(origin.x + w * 0.04f, origin.y - h * (0.18f + growth * 0.24f))

  val trunkPath = Path().apply {
    moveTo(origin.x, origin.y)
    cubicTo(
      origin.x - w * 0.10f,
      origin.y - h * 0.12f,
      origin.x + w * 0.12f,
      origin.y - h * 0.24f,
      top.x,
      top.y,
    )
  }
  drawPath(trunkPath, trunkColor, style = Stroke(width = trunkW, cap = StrokeCap.Round))

  val padDrop = wilt * h * 0.045f
  // Top canopy pad
  drawOval(
    color = primary,
    topLeft = Offset(top.x - w * (0.11f + growth * 0.08f), top.y - h * 0.09f + padDrop),
    size = Size(w * (0.22f + growth * 0.16f), h * (0.10f + growth * 0.05f)),
  )
  drawOval(
    color = secondary,
    topLeft = Offset(top.x - w * (0.08f + growth * 0.05f), top.y - h * 0.11f + padDrop),
    size = Size(w * (0.16f + growth * 0.10f), h * (0.07f + growth * 0.03f)),
  )

  if (stage >= 2.3f) {
    val leftBranch = Offset(origin.x - w * 0.15f, origin.y - h * 0.22f + padDrop)
    drawStem(Offset(origin.x - w * 0.02f, origin.y - h * 0.16f), leftBranch, Offset(origin.x - w * 0.09f, origin.y - h * 0.20f), trunkW * 0.55f, trunkColor)
    drawOval(
      color = primary,
      topLeft = Offset(leftBranch.x - w * 0.10f, leftBranch.y - h * 0.05f),
      size = Size(w * 0.20f, h * 0.09f),
    )
  }

  if (stage >= 3.8f) {
    val rightBranch = Offset(origin.x + w * 0.18f, origin.y - h * 0.29f + padDrop)
    drawStem(Offset(origin.x + w * 0.03f, origin.y - h * 0.24f), rightBranch, Offset(origin.x + w * 0.11f, origin.y - h * 0.27f), trunkW * 0.5f, trunkColor)
    drawOval(
      color = bloom,
      topLeft = Offset(rightBranch.x - w * 0.09f, rightBranch.y - h * 0.05f),
      size = Size(w * 0.18f, h * 0.08f),
    )
  }
}

private fun DrawScope.drawSakura(
  origin: Offset,
  w: Float,
  h: Float,
  stage: Float,
  growth: Float,
  wilt: Float,
  primary: Color,
  secondary: Color,
  bloom: Color,
) {
  val branchColor = Color(0xFF5D4037)
  val top = Offset(origin.x - w * 0.03f + wilt * w * 0.06f, origin.y - h * (0.22f + growth * 0.28f))
  drawStem(origin, top, Offset(origin.x + w * 0.07f, (origin.y + top.y) * 0.5f), w * 0.032f, branchColor)

  val leftTwig = Offset(origin.x - w * 0.18f, origin.y - h * (0.18f + growth * 0.18f) + wilt * h * 0.05f)
  val rightTwig = Offset(origin.x + w * 0.18f, origin.y - h * (0.20f + growth * 0.19f) + wilt * h * 0.05f)

  if (stage >= 1.5f) {
    drawStem(Offset(origin.x, origin.y - h * 0.14f), leftTwig, Offset(origin.x - w * 0.09f, origin.y - h * 0.22f), w * 0.02f, branchColor)
    drawLeaf(leftTwig, h * 0.09f, w * 0.045f, -35f - wilt * 35f, primary)
  }
  if (stage >= 2.5f) {
    drawStem(Offset(origin.x + w * 0.02f, origin.y - h * 0.18f), rightTwig, Offset(origin.x + w * 0.11f, origin.y - h * 0.26f), w * 0.02f, branchColor)
    drawLeaf(rightTwig, h * 0.09f, w * 0.045f, 35f + wilt * 35f, secondary)
  }

  // Leaves or cherry blossoms
  if (stage >= 3.2f) {
    val clusters = buildList {
      add(top)
      add(Offset(top.x - w * 0.09f, top.y + h * 0.04f))
      add(Offset(top.x + w * 0.10f, top.y + h * 0.05f))
      if (stage >= 4.2f) {
        add(leftTwig)
        add(rightTwig)
      }
    }
    clusters.forEachIndexed { idx, center ->
      val r = w * (if (stage >= 4.5f) 0.048f else 0.036f)
      for (p in 0 until 5) {
        val deg = p * 72f + idx * 18f
        drawLeaf(center, r * 1.4f, r * 0.65f, deg, bloom)
      }
      drawCircle(color = Color(0xFFFFF59D), radius = r * 0.35f, center = center)
    }
  } else {
    drawLeaf(top, h * 0.11f, w * 0.05f, wilt * 30f, secondary)
  }
}
