package com.music.bitchord.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/**
 * Material 3 Expressive motion physics specs (spring-first, matching Material 3 1.5.x guidance).
 */
internal val ExpressiveMorphEasing = CubicBezierEasing(0.38f, 1.21f, 0.22f, 1.0f)

private const val MORPH_SAMPLES = 72
private const val MORPH_SHAPE_COUNT = 7
private const val MORPH_STEP_MS = 650

private object ExpressiveShapeLibrary {
    private val radiiTable: Array<FloatArray> by lazy {
        Array(MORPH_SHAPE_COUNT) { shapeIdx ->
            FloatArray(MORPH_SAMPLES) { i ->
                val theta = (i.toFloat() / MORPH_SAMPLES) * (2.0 * PI)
                when (shapeIdx) {
                    0 -> 0.80f + 0.19f * cos(theta * 8.0).toFloat() // 8-lobe soft cookie / burst
                    1 -> 0.80f + 0.20f * cos(theta * 4.0).toFloat() // 4-leaf clover
                    2 -> polygonRadius(theta, sides = 3, roundness = 0.42f) // soft triangle
                    3 -> 0.82f + 0.17f * cos(theta * 6.0).toFloat() // 6-lobe flower
                    4 -> 0.84f + 0.16f * cos(theta * 2.0).toFloat() // soft pill / oval
                    5 -> polygonRadius(theta, sides = 5, roundness = 0.48f) // soft pentagon
                    else -> squircleRadius(theta, n = 4.0) // rounded squircle
                }
            }
        }
    }

    private fun polygonRadius(theta: Double, sides: Int, roundness: Float): Float {
        val sector = (2.0 * PI) / sides
        val local = ((theta % sector) + sector) % sector - sector * 0.5
        val poly = (cos(sector * 0.5) / cos(local)).toFloat().coerceIn(0.65f, 1.15f)
        return (poly * (1f - roundness) + 0.90f * roundness).coerceIn(0.66f, 0.98f)
    }

    private fun squircleRadius(theta: Double, n: Double): Float {
        val c = kotlin.math.abs(cos(theta)).pow(n)
        val s = kotlin.math.abs(sin(theta)).pow(n)
        return (0.94 / (c + s).pow(1.0 / n)).toFloat().coerceIn(0.70f, 0.98f)
    }

    fun buildMorphedPath(
        out: Path,
        cx: Float,
        cy: Float,
        radius: Float,
        progress: Float,
    ) {
        val wrapped = ((progress % MORPH_SHAPE_COUNT) + MORPH_SHAPE_COUNT) % MORPH_SHAPE_COUNT
        val idxA = wrapped.toInt() % MORPH_SHAPE_COUNT
        val idxB = (idxA + 1) % MORPH_SHAPE_COUNT
        val frac = ExpressiveMorphEasing.transform((wrapped - wrapped.toInt()).coerceIn(0f, 1f))
        val a = radiiTable[idxA]
        val b = radiiTable[idxB]

        out.reset()
        for (i in 0 until MORPH_SAMPLES) {
            val theta = (i.toFloat() / MORPH_SAMPLES) * (2.0 * PI)
            val r = (a[i] + (b[i] - a[i]) * frac) * radius
            val x = cx + (cos(theta) * r).toFloat()
            val y = cy + (sin(theta) * r).toFloat()
            if (i == 0) out.moveTo(x, y) else out.lineTo(x, y)
        }
        out.close()
    }
}

/**
 * Authentic Material 3 Expressive LoadingIndicator (morphing 7-shape organic polygon loop,
 * rotating continuously with expressive spring rhythm — zero per-frame allocations).
 */
@Composable
fun ExpressiveLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    val infinite = rememberInfiniteTransition(label = "m3eLoad")
    val shapeStep by infinite.animateFloat(
        initialValue = 0f,
        targetValue = MORPH_SHAPE_COUNT.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = MORPH_STEP_MS * MORPH_SHAPE_COUNT, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "m3eShapeStep",
    )
    val spinDeg by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "m3eSpin",
    )
    val path = remember { Path() }

    Canvas(modifier = modifier.size(size)) {
        val cx = this.size.width * 0.5f
        val cy = this.size.height * 0.5f
        val r = this.size.minDimension * 0.46f
        ExpressiveShapeLibrary.buildMorphedPath(path, cx, cy, r, shapeStep)
        rotate(degrees = spinDeg + shapeStep * 36f, pivot = androidx.compose.ui.geometry.Offset(cx, cy)) {
            drawPath(path = path, color = color)
        }
    }
}

/**
 * Contained variant of [ExpressiveLoadingIndicator] seated inside a primaryContainer circle
 * (recommended by Material 3 Expressive over busy surfaces or media artwork).
 */
@Composable
fun ContainedExpressiveLoadingIndicator(
    modifier: Modifier = Modifier,
    containerSize: Dp = 42.dp,
    indicatorSize: Dp = 24.dp,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    indicatorColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
) {
    Box(
        modifier = modifier
            .size(containerSize)
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        ExpressiveLoadingIndicator(
            size = indicatorSize,
            color = indicatorColor,
        )
    }
}
