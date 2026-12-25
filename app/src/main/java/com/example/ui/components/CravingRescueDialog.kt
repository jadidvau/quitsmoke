package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.localization.LocalAppStrings
import com.example.ui.theme.LocalQuitSmokeColors
import kotlinx.coroutines.delay
import java.util.Locale

private enum class BreathPhase(val seconds: Int) {
    INHALE(4),
    HOLD(7),
    EXHALE(8)
}

@Composable
fun CravingRescueDialog(
    hapticsEnabled: Boolean,
    onDismiss: () -> Unit,
    onDefeated: () -> Unit
) {
    val colors = LocalQuitSmokeColors.current
    val strings = LocalAppStrings.current
    val haptics = LocalHapticFeedback.current

    var phase by remember { mutableStateOf(BreathPhase.INHALE) }
    var phaseSecondsLeft by remember { mutableIntStateOf(BreathPhase.INHALE.seconds) }
    var countdownSeconds by remember { mutableIntStateOf(300) } // 5 minutes
    val haloScale = remember { Animatable(0.48f) }

    // 5-minute countdown timer
    LaunchedEffect(Unit) {
        while (countdownSeconds > 0) {
            delay(1000L)
            countdownSeconds -= 1
        }
    }

    // 4-7-8 Breathing loop with smooth halo physics
    LaunchedEffect(Unit) {
        while (true) {
            phase = BreathPhase.INHALE
            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            haloScale.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 4000, easing = FastOutSlowInEasing)
            )

            phase = BreathPhase.HOLD
            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            delay(7000L)

            phase = BreathPhase.EXHALE
            if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            haloScale.animateTo(
                targetValue = 0.48f,
                animationSpec = tween(durationMillis = 8000, easing = FastOutSlowInEasing)
            )
        }
    }

    // Per-second cue countdown inside current phase
    LaunchedEffect(phase) {
        phaseSecondsLeft = phase.seconds
        for (i in phase.seconds downTo 1) {
            phaseSecondsLeft = i
            delay(1000L)
        }
    }

    val phaseText = when (phase) {
        BreathPhase.INHALE -> strings.inhale
        BreathPhase.HOLD -> strings.hold
        BreathPhase.EXHALE -> strings.exhale
    }

    val mins = countdownSeconds / 60
    val secs = countdownSeconds % 60
    val timerLabel = String.format(Locale.US, "%02d:%02d", mins, secs)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 32.dp),
            shape = RoundedCornerShape(24.dp),
            color = colors.background,
            border = BorderStroke(1.dp, colors.border)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = strings.cravingRescue,
                            style = MaterialTheme.typography.headlineMedium,
                            color = colors.ink
                        )
                        Text(
                            text = "4 · 7 · 8 breathing",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.muted
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_rescue_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.close,
                            tint = colors.muted
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Organic expanding/contracting layered halo ring
                Box(
                    modifier = Modifier.size(260.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val scaleVal = haloScale.value
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val maxR = size.minDimension / 2f

                        // Outer soft breathing aura
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    colors.emerald.copy(alpha = 0.22f * scaleVal),
                                    colors.emerald.copy(alpha = 0.04f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = maxR * (0.6f + 0.4f * scaleVal)
                            ),
                            radius = maxR * (0.6f + 0.4f * scaleVal),
                            center = center
                        )

                        // Layered delicate concentric rings
                        drawCircle(
                            color = colors.emerald.copy(alpha = 0.24f),
                            radius = maxR * 0.88f * scaleVal,
                            center = center,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                        drawCircle(
                            color = colors.emerald.copy(alpha = 0.42f),
                            radius = maxR * 0.72f * scaleVal,
                            center = center,
                            style = Stroke(width = 2.dp.toPx())
                        )

                        // Calm solid core
                        drawCircle(
                            color = colors.emeraldSoft,
                            radius = maxR * 0.56f * scaleVal,
                            center = center
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$phaseSecondsLeft",
                            style = MaterialTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum"),
                            color = colors.emerald
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = phaseText,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.ink
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.card,
                    border = BorderStroke(1.dp, colors.border)
                ) {
                    Text(
                        text = timerLabel,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFeatureSettings = "tnum",
                            fontWeight = FontWeight.Medium
                        ),
                        color = colors.ink,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp)
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        if (hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDefeated()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("craving_defeated_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.emerald,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = strings.doneBeatCraving,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
