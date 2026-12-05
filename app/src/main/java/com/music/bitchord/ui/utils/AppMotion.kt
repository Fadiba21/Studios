package com.music.bitchord.ui.utils

import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.graphics.TransformOrigin
import com.music.bitchord.ui.SpotifyModState

/**
 * Ported from Mochy-Music's AppMotion.kt + iOS App-Open Container Transform:
 * - Global MotionDurationScale controlled by SpotifyModState
 * - Tap-origin tracker so opening cards/items in Home, Explore, Library & Settings
 *   morphs smoothly out of the exact tapped element (and shrinks back to it on close).
 */
object AppMotion {
    private var systemScale by mutableFloatStateOf(1f)

    @Volatile
    private var lastTapX: Float = 0.5f

    @Volatile
    private var lastTapY: Float = 0.5f

    private val originStack = ArrayDeque<Pair<Float, Float>>()

    @Volatile
    private var predictiveCommitted: Boolean = false

    fun markPredictiveCommit() {
        predictiveCommitted = true
    }

    fun recordTap(normX: Float, normY: Float) {
        lastTapX = normX.coerceIn(0.08f, 0.92f)
        lastTapY = normY.coerceIn(0.08f, 0.92f)
    }

    fun currentTapOrigin(): TransformOrigin = TransformOrigin(lastTapX, lastTapY)

    private fun pushOrigin(): TransformOrigin {
        val pair = lastTapX to lastTapY
        if (originStack.size > 16) originStack.removeFirst()
        originStack.addLast(pair)
        return TransformOrigin(pair.first, pair.second)
    }

    private fun popOrigin(): TransformOrigin {
        val pair = if (originStack.isNotEmpty()) originStack.removeLast() else (0.5f to 0.5f)
        return TransformOrigin(pair.first, pair.second)
    }

    val durationScale: MotionDurationScale = object : MotionDurationScale {
        override val scaleFactor: Float
            get() {
                if (!SpotifyModState.animationsEnabled.value) return 0f
                val spd = SpotifyModState.animationSpeed.value.coerceAtLeast(0.1f)
                return systemScale / spd
            }
    }

    fun followSystemScale(context: Context): ContentObserver {
        val resolver = context.contentResolver
        fun read() = runCatching {
            Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        }.getOrDefault(1f)
        systemScale = read()
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                systemScale = read()
            }
        }
        runCatching {
            resolver.registerContentObserver(
                Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
                false,
                observer,
            )
        }
        return observer
    }

    fun screenTransition(
        forward: Boolean = true,
        isPush: Boolean = false,
        isPop: Boolean = false,
    ): ContentTransform {
        if (!SpotifyModState.animationsEnabled.value) {
            return EnterTransition.None togetherWith ExitTransition.None
        }
        val speed = SpotifyModState.animationSpeed.value.coerceIn(0.5f, 2.0f)
        val enterMs = (280 / speed).toInt().coerceAtLeast(90)
        val exitMs = (220 / speed).toInt().coerceAtLeast(70)

        // iOS App-Open Container Transform for pushing/popping pages (Home, Explore, Library, Settings subpages)
        if (isPush) {
            val origin = pushOrigin()
            // skydoves/TransformationLayout-inspired Container Transform:
            // emerges from tapped card origin with gentle vertical lift & spring settle
            return (scaleIn(
                initialScale = 0.72f,
                transformOrigin = origin,
                animationSpec = spring(dampingRatio = 0.85f, stiffness = 330f),
            ) + fadeIn(tween((enterMs * 0.82f).toInt().coerceAtLeast(85), easing = FastOutSlowInEasing))) togetherWith
                (scaleOut(
                    targetScale = 0.94f,
                    animationSpec = tween((exitMs * 1.1f).toInt().coerceAtLeast(90), easing = FastOutSlowInEasing),
                ) + fadeOut(tween(exitMs, easing = FastOutSlowInEasing)))
        }
        if (isPop) {
            val origin = popOrigin()
            if (predictiveCommitted) {
                predictiveCommitted = false
                return (scaleIn(
                    initialScale = 0.94f,
                    animationSpec = spring(dampingRatio = 0.86f, stiffness = 360f),
                ) + fadeIn(tween(200, easing = FastOutSlowInEasing))) togetherWith
                    fadeOut(tween(1))
            }
            return (scaleIn(
                initialScale = 0.94f,
                animationSpec = spring(dampingRatio = 0.86f, stiffness = 340f),
            ) + fadeIn(tween(enterMs, easing = FastOutSlowInEasing))) togetherWith
                (scaleOut(
                    targetScale = 0.74f,
                    transformOrigin = origin,
                    animationSpec = tween((exitMs * 1.05f).toInt().coerceAtLeast(90), easing = FastOutSlowInEasing),
                ) + fadeOut(tween((exitMs * 0.85f).toInt().coerceAtLeast(70), easing = FastOutSlowInEasing)))
        }

        return when (SpotifyModState.transitionStyle.value) {
            "SLIDE" -> {
                val dir = if (forward) 1 else -1
                (slideInHorizontally(tween(enterMs, easing = FastOutSlowInEasing)) { dir * it / 4 } +
                    fadeIn(tween(enterMs))) togetherWith
                    (slideOutHorizontally(tween(exitMs, easing = FastOutSlowInEasing)) { -dir * it / 5 } +
                        fadeOut(tween(exitMs)))
            }
            "SCALE_FADE" -> {
                (scaleIn(
                    initialScale = 0.94f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
                ) + fadeIn(tween(enterMs))) togetherWith
                    (scaleOut(targetScale = 0.96f, animationSpec = tween(exitMs)) + fadeOut(tween(exitMs)))
            }
            "FADE" -> {
                fadeIn(tween(enterMs)) togetherWith fadeOut(tween(exitMs))
            }
            else -> {
                val initScale = if (forward) 0.92f else 1.04f
                val exitScale = if (forward) 1.03f else 0.94f
                (scaleIn(
                    initialScale = initScale,
                    animationSpec = spring(dampingRatio = 0.80f, stiffness = 350f),
                ) + fadeIn(tween(enterMs, easing = FastOutSlowInEasing))) togetherWith
                    (scaleOut(targetScale = exitScale, animationSpec = tween(exitMs, easing = FastOutSlowInEasing)) +
                        fadeOut(tween(exitMs)))
            }
        }
    }
}
