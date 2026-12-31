package com.music.bitchord.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.sin

/**
 * Optimized single-Animatable vector transitions for the 4 main navigation tabs
 * (Home, Explore, Radio, Library). Runs strictly on the GPU graphicsLayer with ZERO
 * steady-state overhead, zero multi-coroutine churn, and zero recomposition during travel.
 */
@Composable
fun AnimatedNavTabIcon(
    tabIndex: Int,
    imageVector: ImageVector,
    contentDescription: String,
    tint: Color,
    selected: Boolean,
    tapTrigger: Int,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    val pulse = remember { Animatable(0f) }
    val density = LocalDensity.current
    val maxLiftPx = remember(density) { with(density) { 3.2.dp.toPx() } }
    val initialized = remember { booleanArrayOf(false) }

    LaunchedEffect(selected, tapTrigger) {
        if (!initialized[0]) {
            initialized[0] = true
            return@LaunchedEffect
        }
        if (!selected) return@LaunchedEffect
        pulse.snapTo(1f)
        pulse.animateTo(
            targetValue = 0f,
            animationSpec = spring(dampingRatio = 0.56f, stiffness = 420f),
        )
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size),
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier
                .size(size)
                .graphicsLayer {
                    val p = pulse.value
                    if (p > 0.001f || p < -0.001f) {
                        val s = 1f - 0.14f * p
                        scaleX = s
                        scaleY = s
                        when (tabIndex) {
                            0 -> translationY = -maxLiftPx * p
                            1 -> rotationZ = p * 28f
                            2 -> {
                                rotationZ = sin(p * kotlin.math.PI).toFloat() * 11f
                                translationY = -maxLiftPx * 0.65f * p
                            }
                            else -> {
                                rotationZ = -p * 10f
                                translationY = -maxLiftPx * 0.55f * p
                            }
                        }
                    }
                },
        )
    }
}

/**
 * Lightweight vector animation badge for Settings rows: pops/tilts/pulses whenever
 * the row's bound setting value or switch state changes (zero cost at rest).
 */
@Composable
fun AnimatedSettingsIconBadge(
    changeKey: Any?,
    modifier: Modifier = Modifier,
    pulseColor: Color = Color(0xFF1C1C1E),
    content: @Composable () -> Unit,
) {
    val scale = remember { Animatable(1f) }
    val tilt = remember { Animatable(0f) }
    val ring = remember { Animatable(0f) }
    val initialized = remember { booleanArrayOf(false) }

    LaunchedEffect(changeKey) {
        if (!initialized[0]) {
            initialized[0] = true
            return@LaunchedEffect
        }
        val turnedOn = changeKey == true
        launch {
            scale.snapTo(if (turnedOn) 1.22f else 0.88f)
            scale.animateTo(1f, spring(dampingRatio = 0.48f, stiffness = 520f))
        }
        launch {
            tilt.snapTo(if (turnedOn) -13f else 9f)
            tilt.animateTo(0f, spring(dampingRatio = 0.50f, stiffness = 460f))
        }
        launch {
            ring.snapTo(0f)
            ring.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
            ring.snapTo(0f)
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .drawBehind {
                val p = ring.value
                if (p > 0.01f && p < 0.99f) {
                    drawCircle(
                        color = pulseColor.copy(alpha = (1f - p) * 0.28f),
                        radius = size.minDimension * (0.50f + p * 0.28f),
                        style = Stroke(width = 1.6.dp.toPx()),
                    )
                }
            }
            .graphicsLayer {
                val s = scale.value
                scaleX = s
                scaleY = s
                rotationZ = tilt.value
            },
    ) {
        content()
    }
}
