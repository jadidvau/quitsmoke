package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalQuitSmokeColors
import com.example.ui.util.rememberReducedMotion
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Subtle tactile card with 1dp hairline border, 16dp corner radius, and 0.97f press-scale physics.
 */
@Composable
fun TactileCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    cornerRadius: Dp = 16.dp,
    backgroundColor: Color? = null,
    borderColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(18.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalQuitSmokeColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = 0.72f),
        label = "card_press_scale"
    )

    val clickMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = androidx.compose.material3.ripple(),
            onClick = onClick
        )
    } else Modifier

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(cornerRadius))
            .then(clickMod),
        shape = RoundedCornerShape(cornerRadius),
        color = backgroundColor ?: colors.card,
        border = BorderStroke(1.dp, borderColor ?: colors.border),
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

fun Modifier.tactilePressScale(pressed: Boolean): Modifier = composed {
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium, dampingRatio = 0.7f),
        label = "press_scale"
    )
    graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Animated vertical rolling currency / counter text with tabular numerals.
 */
@Composable
fun RollingCounterText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    countDownward: Boolean = false
) {
    val reducedMotion = rememberReducedMotion()
    if (reducedMotion) {
        Text(text = text, style = style, color = color, modifier = modifier)
        return
    }
    AnimatedContent(
        targetState = text,
        transitionSpec = {
            val dir = if (countDownward) -1 else 1
            (slideInVertically(tween(240, easing = FastOutSlowInEasing)) { it / 3 * dir } +
                fadeIn(tween(200))) togetherWith
                (slideOutVertically(tween(200, easing = FastOutSlowInEasing)) { -it / 3 * dir } +
                    fadeOut(tween(150)))
        },
        label = "rolling_counter",
        modifier = modifier
    ) { target ->
        Text(
            text = target,
            style = style.copy(fontFeatureSettings = "tnum"),
            color = color
        )
    }
}

/**
 * Clearing Smoke Hero Background:
 * Layered sinusoidal curling translucent smoke wisps (alpha 0.04–0.12) that drift gently upward
 * and progressively thin out into calm air with soft floating sunlight motes as smoke-free days grow:
 * - Day 0: heavier haze
 * - Day 3: faint wisps
 * - Day 7+: crystal clear with soft floating sunlight motes
 */
@Composable
fun ClearingSmokeBackground(
    streakDays: Double,
    modifier: Modifier = Modifier
) {
    val colors = LocalQuitSmokeColors.current
    val reducedMotion = rememberReducedMotion()
    val hazeFactor = (1.0 - (streakDays / 7.0)).coerceIn(0.0, 1.0).toFloat()
    val moteFactor = ((streakDays - 1.5) / 5.5).coerceIn(0.0, 1.0).toFloat()

    val infiniteTransition = rememberInfiniteTransition(label = "clearing_smoke")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "smoke_phase"
    )
    val drift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mote_drift"
    )

    val effectivePhase = if (reducedMotion) 0.7f else phase
    val effectiveDrift = if (reducedMotion) 0.3f else drift
    val wispBaseColor = if (colors.isDark) Color(0xFFD8D5CE) else Color(0xFF4F5450)
    val sunMoteColor = if (colors.isDark) Color(0xFFE7C79B) else Color(0xFF2B6B56)

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Subtle emerald clarity wash that strengthens with streak
        if (moteFactor > 0.05f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.emerald.copy(alpha = 0.08f * moteFactor),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.85f, h * 0.12f),
                    radius = w * 0.85f
                ),
                center = Offset(w * 0.85f, h * 0.12f),
                radius = w * 0.85f
            )
        }

        // Layered sinusoidal curling smoke wisps
        if (hazeFactor > 0.02f) {
            val wispCount = 5
            for (i in 0 until wispCount) {
                val progress = i.toFloat() / wispCount
                val startX = w * (0.12f + progress * 0.78f)
                val alpha = (0.04f + 0.08f * hazeFactor) * (1f - i * 0.12f)
                val strokeWidth = (28f + i * 16f) * (0.55f + 0.45f * hazeFactor)

                val path = Path().apply {
                    val steps = 20
                    for (s in 0..steps) {
                        val t = s.toFloat() / steps
                        val y = h * (1.08f - t * 1.18f)
                        val wave = sin(t * 4.5f + effectivePhase + i * 1.35f) * (24f + t * 48f)
                        val secondary = cos(t * 2.2f - effectivePhase * 0.7f + i) * (10f + t * 22f)
                        val x = startX + wave + secondary
                        if (s == 0) moveTo(x, y) else lineTo(x, y)
                    }
                }
                drawPath(
                    path = path,
                    color = wispBaseColor.copy(alpha = alpha.coerceIn(0f, 0.12f)),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        // Soft floating sunlight motes emerging as air clears
        if (moteFactor > 0.08f) {
            val moteCount = 12
            for (m in 0 until moteCount) {
                val seedX = ((m * 73) % 97) / 97f
                val seedY = ((m * 41) % 89) / 89f
                val yNorm = (seedY - effectiveDrift * (0.25f + (m % 3) * 0.12f) + 2f) % 1f
                val x = w * (0.06f + seedX * 0.88f) + sin(effectivePhase + m * 1.1f) * 14f
                val y = h * yNorm
                val radius = (2.5f + (m % 4) * 1.4f) * density * 0.55f
                val moteAlpha = (0.10f + 0.12f * sin(effectivePhase + m).coerceAtLeast(0f)) * moteFactor
                drawCircle(
                    color = sunMoteColor.copy(alpha = moteAlpha),
                    radius = radius,
                    center = Offset(x, y)
                )
            }
        }
    }
}

/**
 * Interactive 2-second slip animation:
 * minimal burning-ember glow pulse accompanied by delicate rising smoke curls that dissipate softly.
 */
@Composable
fun SlipEmberOverlay(
    triggerKey: Int,
    modifier: Modifier = Modifier
) {
    if (triggerKey == 0) return
    val reducedMotion = rememberReducedMotion()
    val colors = LocalQuitSmokeColors.current
    val progress = remember(triggerKey) { Animatable(0f) }

    LaunchedEffect(triggerKey) {
        if (!reducedMotion) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 2000, easing = FastOutSlowInEasing)
            )
        }
    }

    if (reducedMotion || progress.value >= 1f || progress.value <= 0f) return

    val t = progress.value
    val wispColor = if (colors.isDark) Color(0xFFD5D2CB) else Color(0xFF5A5D5B)

    Canvas(modifier = modifier.fillMaxSize()) {
        val origin = Offset(size.width * 0.5f, size.height * 0.78f)
        // Soft ember glow pulse fading out
        val emberAlpha = (sin(t * PI).toFloat() * 0.55f).coerceIn(0f, 1f)
        val glowRadius = (26f + t * 52f) * density * 0.5f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.terracotta.copy(alpha = emberAlpha),
                    colors.terracotta.copy(alpha = emberAlpha * 0.25f),
                    Color.Transparent
                ),
                center = origin,
                radius = glowRadius
            ),
            radius = glowRadius,
            center = origin
        )
        drawCircle(
            color = Color(0xFFF29C58).copy(alpha = emberAlpha * 0.9f),
            radius = (4.5f + sin(t * PI).toFloat() * 3.5f) * density * 0.5f,
            center = origin
        )

        // Delicate rising curling wisps
        val smokeAlpha = ((1f - t) * (t * 3f).coerceAtMost(1f) * 0.28f).coerceIn(0f, 0.28f)
        for (i in 0..2) {
            val offsetX = (i - 1) * 18f * density * 0.5f
            val path = Path().apply {
                val segs = 14
                for (s in 0..segs) {
                    val f = s.toFloat() / segs
                    val rise = f * t * size.height * 0.58f
                    val curl = sin(f * 5f + t * 6f + i * 1.4f) * (12f + f * 32f)
                    val x = origin.x + offsetX + curl
                    val y = origin.y - rise
                    if (s == 0) moveTo(x, y) else lineTo(x, y)
                }
            }
            drawPath(
                path = path,
                color = wispColor.copy(alpha = smokeAlpha * (1f - i * 0.18f)),
                style = Stroke(width = (8f + t * 18f), cap = StrokeCap.Round)
            )
        }
    }
}

/**
 * Delicate emerald particle & ripple burst on hitting a milestone or defeating a craving.
 */
@Composable
fun CelebrationRippleBurst(
    triggerKey: Int,
    modifier: Modifier = Modifier
) {
    if (triggerKey == 0) return
    val reducedMotion = rememberReducedMotion()
    val colors = LocalQuitSmokeColors.current
    val progress = remember(triggerKey) { Animatable(0f) }

    LaunchedEffect(triggerKey) {
        if (!reducedMotion) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing)
            )
        }
    }

    if (reducedMotion || progress.value >= 1f || progress.value <= 0f) return

    val t = progress.value
    Canvas(modifier = modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height * 0.35f)
        val maxR = size.minDimension * 0.42f
        val ringAlpha = (1f - t) * 0.45f

        drawCircle(
            color = colors.emerald.copy(alpha = ringAlpha),
            radius = maxR * t,
            center = center,
            style = Stroke(width = 3.dp.toPx() * (1f - t * 0.5f))
        )
        drawCircle(
            color = colors.emerald.copy(alpha = ringAlpha * 0.6f),
            radius = maxR * t * 0.68f,
            center = center,
            style = Stroke(width = 1.5.dp.toPx())
        )

        val count = 14
        for (i in 0 until count) {
            val angle = (2 * PI * i / count).toFloat()
            val dist = maxR * (0.2f + t * 0.85f) * (0.85f + (i % 3) * 0.1f)
            val px = center.x + cos(angle) * dist
            val py = center.y + sin(angle) * dist
            drawCircle(
                color = colors.emerald.copy(alpha = (1f - t) * 0.7f),
                radius = (3f + (i % 2) * 1.5f) * density * 0.6f * (1f - t * 0.4f),
                center = Offset(px, py)
            )
        }
    }
}

/**
 * Ambient radial breathing glow behind the currently active recovery milestone card.
 */
@Composable
fun AmbientPulseBox(
    active: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = LocalQuitSmokeColors.current
    val reducedMotion = rememberReducedMotion()
    val pulse by rememberInfiniteTransition(label = "lung_pulse").animateFloat(
        initialValue = 0.05f,
        targetValue = 0.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    val effectiveAlpha = if (!active) 0f else if (reducedMotion) 0.08f else pulse

    Box(modifier = modifier) {
        if (active) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                colors.emerald.copy(alpha = effectiveAlpha),
                                Color.Transparent
                            )
                        )
                    )
            )
        }
        content()
    }
}
