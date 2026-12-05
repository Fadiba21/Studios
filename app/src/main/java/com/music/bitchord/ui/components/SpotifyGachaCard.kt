package com.music.bitchord.ui.components

import android.content.Context
import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RenderEffect
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.music.bitchord.R
import com.music.bitchord.ui.SpotifyModState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

data class GachaTrack(
    val id: String,
    val title: String,
    val artist: String,
    val artworkUrl: String?,
)

private val YtmSizeRegex = Regex("=w\\d+-h\\d+[^&]*")
private val GoogleSizeRegex = Regex("=s\\d+[^&]*")

/** Upscale YTM/Google thumbnail URLs to razor-sharp 1200x1200 HD just like Mochy-Music's `url.resize(1200, 1200)`. */
private fun String?.toHeroHdUrl(): String? {
    if (this.isNullOrBlank()) return null
    return when {
        YtmSizeRegex.containsMatchIn(this) -> YtmSizeRegex.replace(this, "=w1200-h1200-l90-rj")
        GoogleSizeRegex.containsMatchIn(this) -> GoogleSizeRegex.replace(this, "=s1200")
        else -> this
    }
}

private class MochyGachaSounds(private val context: Context) {
    private var pool: SoundPool? = null
    private var tickSound = 0
    private var winSound = 0
    private var lastTick = 0L

    fun prepare() {
        if (pool != null) return
        runCatching {
            val created = SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .build()
            tickSound = created.load(context, R.raw.gacha_tick, 1)
            winSound = created.load(context, R.raw.gacha_win, 1)
            pool = created
        }
    }

    fun tick() {
        val now = SystemClock.uptimeMillis()
        if (now - lastTick < 28L) return
        lastTick = now
        pool?.play(tickSound, 0.5f, 0.5f, 1, 0, 0.94f + Random.nextFloat() * 0.12f)
    }

    fun win() {
        pool?.play(winSound, 0.75f, 0.75f, 2, 0, 1f)
    }

    fun release() {
        pool?.release()
        pool = null
    }
}

private val HeroSlideEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
private val GachaRollEasing = CubicBezierEasing(0.10f, 0.88f, 0.16f, 1.0f)

private sealed interface MochyHeroPage {
    data class Spotlight(val label: String, val track: GachaTrack) : MochyHeroPage
    data object Gacha : MochyHeroPage
    data object SpeedDial : MochyHeroPage
    data object Recap : MochyHeroPage
    data object Rewrap : MochyHeroPage
}

/**
 * Full-bleed edge-to-edge Mochy-Music `HeroCarousel`:
 * - 1200x1200 HD upscaled artwork (`toHeroHdUrl`) so covers are crystal sharp
 * - Unlimited infinite horizontal swiping (`Int.MAX_VALUE`)
 * - Mochy `PageWipe` curved wipe + 18dp blur + `pageMediaDrift` + `pageTextDrift`
 * - Mochy scroll-down blur/dim/scale animation (`scrollProgress`) matching video `452222.mp4`
 */
@Composable
fun SpotifyHomeMochyHero(
    candidates: List<GachaTrack>,
    scrollProgress: () -> Float = { 0f },
    onPlayTrack: (GachaTrack) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pool = remember(candidates) {
        candidates.distinctBy { it.id }.take(18).map { it.copy(artworkUrl = it.artworkUrl.toHeroHdUrl()) }
    }
    if (pool.size < 2) return

    val pages = remember(pool) {
        buildList<MochyHeroPage> {
            add(MochyHeroPage.Spotlight("Continue", pool[0]))
            add(MochyHeroPage.SpeedDial)
            if (pool.size > 1) add(MochyHeroPage.Spotlight("On repeat", pool[1]))
            add(MochyHeroPage.Gacha)
            if (pool.size > 2) add(MochyHeroPage.Spotlight("Because you listen to ${pool[2].artist}", pool[2]))
            add(MochyHeroPage.Recap)
            if (pool.size > 3) add(MochyHeroPage.Spotlight("Because you listen to ${pool[3].artist}", pool[3]))
            add(MochyHeroPage.Rewrap)
        }
    }

    val startPage = remember(pages.size) {
        val mid = Int.MAX_VALUE / 2
        mid - mid.mod(pages.size)
    }
    val pagerState = rememberPagerState(initialPage = startPage) { Int.MAX_VALUE }
    val isDragged by pagerState.interactionSource.collectIsDraggedAsState()
    var gachaRolling by remember { mutableStateOf(false) }
    var showSpeedDial by remember { mutableStateOf(false) }

    var userSwipe by remember { mutableStateOf(false) }
    LaunchedEffect(isDragged) { if (isDragged) userSwipe = true }
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.isScrollInProgress }.collect { if (!it) userSwipe = false }
    }
    val wipeCurve by animateFloatAsState(if (userSwipe) 1f else 0f, tween(260), label = "heroWipeCurve")
    val edgeBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    // Quantized scroll-down blur cache (Mochy-Music Home scroll-away blur)
    val scrollBlurCache = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (1..16).associateWith { step ->
                val r = step * 2f
                AndroidRenderEffect
                    .createBlurEffect(r, r, Shader.TileMode.CLAMP)
                    .asComposeRenderEffect()
            }
        } else {
            emptyMap<Int, RenderEffect>()
        }
    }

    LaunchedEffect(isDragged, gachaRolling, pages.size) {
        if (isDragged || gachaRolling) return@LaunchedEffect
        while (true) {
            val curHeroPage = pages[pagerState.currentPage.mod(pages.size)]
            val isGacha = curHeroPage is MochyHeroPage.Gacha
            delay(if (isGacha) 9500L else 5500L)
            if (!isDragged && !gachaRolling && scrollProgress() < 0.35f) {
                pagerState.animateScrollToPage(
                    pagerState.currentPage + 1,
                    animationSpec = tween(560, easing = HeroSlideEasing),
                )
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(456.dp)
            .padding(bottom = 8.dp)
            .graphicsLayer {
                val p = scrollProgress().coerceIn(0f, 1f)
                if (p > 0.005f) {
                    val sc = 1f - 0.06f * p
                    scaleX = sc
                    scaleY = sc
                    alpha = (1f - 0.78f * p).coerceIn(0.18f, 1f)
                    translationY = p * size.height * 0.22f
                    if (scrollBlurCache.isNotEmpty()) {
                        val step = (p * scrollBlurCache.size).roundToInt().coerceIn(0, scrollBlurCache.size)
                        renderEffect = scrollBlurCache[step]
                    }
                }
            },
    ) {
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = !gachaRolling,
            modifier = Modifier.fillMaxSize(),
        ) { pageIdx ->
            val pageOffset: () -> Float = {
                (pageIdx - pagerState.currentPage) - pagerState.currentPageOffsetFraction
            }
            when (val item = pages[pageIdx.mod(pages.size)]) {
                is MochyHeroPage.Spotlight -> MochySpotlightHeroPage(
                    label = item.label,
                    track = item.track,
                    pageOffset = pageOffset,
                    wipeCurve = { wipeCurve },
                    edgeBlur = edgeBlur,
                    onPlay = { onPlayTrack(item.track) },
                )
                MochyHeroPage.SpeedDial -> MochySpeedDialHeroPage(
                    covers = pool.mapNotNull { it.artworkUrl }.distinct().take(16),
                    pageOffset = pageOffset,
                    wipeCurve = { wipeCurve },
                    edgeBlur = edgeBlur,
                    onSummon = { showSpeedDial = true },
                )
                MochyHeroPage.Gacha -> MochyFullGachaHeroPage(
                    pool = pool,
                    pageOffset = pageOffset,
                    wipeCurve = { wipeCurve },
                    edgeBlur = edgeBlur,
                    onRollingChanged = { gachaRolling = it },
                    onPlayTrack = onPlayTrack,
                )
                MochyHeroPage.Rewrap -> MochyAnimatedRewrapHeroPage(
                    covers = pool.mapNotNull { it.artworkUrl }.distinct().take(4),
                    isCurrentPage = (pageIdx == pagerState.currentPage) && !isDragged && scrollProgress() < 0.35f,
                    pageOffset = pageOffset,
                    wipeCurve = { wipeCurve },
                    edgeBlur = edgeBlur,
                    onOpenRewrap = { SpotifyModState.showRewrapModal.value = true },
                )
                MochyHeroPage.Recap -> MochyRecapHeroPage(
                    artworkUrl = pool.firstOrNull()?.artworkUrl,
                    pageOffset = pageOffset,
                    wipeCurve = { wipeCurve },
                    edgeBlur = edgeBlur,
                    onOpenRecap = { SpotifyModState.showRecapModal.value = true },
                )
            }
        }
    }
    if (showSpeedDial) {
        MochySpeedDialSheet(
            tracks = pool,
            onPlayTrack = onPlayTrack,
            onDismiss = { showSpeedDial = false },
        )
    }
}

/**
 * Authentic animated Mochy-Music `RewrapHeroPage` ported 1:1 from RewrapHero.kt:
 * Drifting teal-to-peach liquid wash, giant breathing 2-digit year, staggered floating 4-cover staircase,
 * and zero-cost clock that pauses automatically when off-screen or scrolled away.
 */
@Composable
private fun MochyAnimatedRewrapHeroPage(
    covers: List<String>,
    isCurrentPage: Boolean,
    pageOffset: () -> Float,
    wipeCurve: () -> Float,
    edgeBlur: Boolean,
    onOpenRewrap: () -> Unit,
) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val yearShort = remember {
        (java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) % 100).toString().padStart(2, '0')
    }
    val clockSec = remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    LaunchedEffect(isCurrentPage) {
        if (!isCurrentPage) return@LaunchedEffect
        var last = -1L
        while (true) {
            androidx.compose.runtime.withFrameNanos { now ->
                if (last >= 0L) {
                    clockSec.floatValue += ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                }
                last = now
            }
        }
    }
    val stairSteps = remember {
        arrayOf(
            floatArrayOf(0.84f, 0.20f),
            floatArrayOf(0.68f, 0.31f),
            floatArrayOf(0.50f, 0.43f),
            floatArrayOf(0.34f, 0.56f),
        )
    }
    val yearBrush = remember {
        Brush.linearGradient(
            listOf(Color(0xFFA9E1E6).copy(alpha = 0.92f), Color(0xFFE6B07A).copy(alpha = 0.78f)),
        )
    }

    PageWipe(pageOffset = pageOffset, curve = wipeCurve, blur = edgeBlur) {
        androidx.compose.foundation.layout.BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clickable(interactionSource = null, indication = null, onClick = onOpenRewrap)
                .background(
                    Brush.linearGradient(
                        0f to Color(0xFF2E6168),
                        0.45f to Color(0xFF1A2A32),
                        0.78f to Color(0xFF6A4630),
                        1f to Color(0xFF12191C),
                    ),
                ),
        ) {
            val w = maxWidth
            val h = maxHeight
            val t = clockSec.floatValue

            // Drifting ambient peach & teal glow orbs
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationX = kotlin.math.sin(t * 0.45f) * 24.dp.toPx()
                        translationY = kotlin.math.cos(t * 0.35f) * 18.dp.toPx()
                    }
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFFD69A62).copy(alpha = 0.42f), Color.Transparent),
                            center = Offset(with(density) { (w * 0.85f).toPx() }, with(density) { (h * 0.18f).toPx() }),
                            radius = with(density) { (w * 0.8f).toPx() },
                        ),
                    ),
            )

            // Giant breathing 2-digit year typography
            androidx.compose.foundation.text.BasicText(
                text = yearShort,
                style = androidx.compose.ui.text.TextStyle(
                    fontWeight = FontWeight.Black,
                    fontSize = with(density) { (w * 0.72f).toSp() },
                    letterSpacing = (-4).sp,
                    brush = yearBrush,
                ),
                softWrap = false,
                overflow = TextOverflow.Visible,
                modifier = Modifier
                    .offset(x = -w * 0.05f, y = h * 0.14f)
                    .graphicsLayer {
                        translationX = kotlin.math.sin(t * 0.32f) * 8.dp.toPx()
                        alpha = 0.88f
                    },
            )

            // Animated 4-cover staircase stepping down to the left
            val stair = w * 0.48f
            val shape = remember(stair) { RoundedCornerShape(stair * 0.13f) }
            stairSteps.forEachIndexed { k, step ->
                val url = covers.getOrNull(k % covers.size.coerceAtLeast(1))
                AsyncImage(
                    model = url,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .offset(x = w * step[0] - stair * 0.35f, y = h * step[1])
                        .size(stair)
                        .graphicsLayer {
                            translationY = kotlin.math.sin(t * 0.85f + k * 1.15f) * 4.dp.toPx()
                            rotationZ = -4f + k * 1.5f
                        }
                        .clip(shape)
                        .background(Color(0xFF282C34)),
                )
            }

            // Hero scrims
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.25f),
                            0.55f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.92f),
                        ),
                    ),
            )

            // Title & View pill
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 20.dp, end = 20.dp, bottom = 26.dp),
            ) {
                Text(
                    text = "YEARLY REWRAP",
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFA9E1E6),
                    letterSpacing = 1.6.sp,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Your yearly rewrap\nis here",
                    fontSize = 32.sp,
                    lineHeight = 35.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                )
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f))
                        .clickable(onClick = onOpenRewrap)
                        .padding(horizontal = 20.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = "View",
                        color = Color.White,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun MochySpotlightHeroPage(
    label: String,
    track: GachaTrack,
    pageOffset: () -> Float,
    wipeCurve: () -> Float,
    edgeBlur: Boolean,
    onPlay: () -> Unit,
) {
    PageWipe(pageOffset = pageOffset, curve = wipeCurve, blur = edgeBlur) {
        AsyncImage(
            model = track.artworkUrl,
            contentDescription = track.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .pageMediaDrift(pageOffset)
                .background(Color(0xFF141418))
                .clickable(onClick = onPlay),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Black.copy(alpha = 0.52f),
                        0.26f to Color.Transparent,
                        0.60f to Color.Black.copy(alpha = 0.65f),
                        0.86f to Color.Black.copy(alpha = 0.92f),
                        1.0f to Color.Black,
                    ),
                ),
        )
        Box(modifier = Modifier.matchParentSize().pageTextDrift(pageOffset)) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(0.90f)
                    .padding(start = 20.dp, end = 20.dp, bottom = 22.dp),
            ) {
                Text(
                    text = label,
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.80f),
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (track.artist.isNotBlank()) "${track.title} - ${track.artist}" else track.title,
                    fontSize = 25.sp,
                    lineHeight = 29.sp,
                    letterSpacing = (-0.5).sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.24f))
                        .clickable(onClick = onPlay)
                        .padding(horizontal = 18.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = "▶  Play",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }
        }
    }
}

@Composable
private fun MochyFullGachaHeroPage(
    pool: List<GachaTrack>,
    pageOffset: () -> Float,
    wipeCurve: () -> Float,
    edgeBlur: Boolean,
    onRollingChanged: (Boolean) -> Unit,
    onPlayTrack: (GachaTrack) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val sounds = remember(context) { MochyGachaSounds(context.applicationContext) }

    LaunchedEffect(sounds) { sounds.prepare() }
    DisposableEffect(sounds) { onDispose { sounds.release() } }

    val reel = remember { Animatable(0f) }
    val pointerKick = remember { Animatable(0f) }
    val landPop = remember { Animatable(1f) }
    val burst = remember { Animatable(0f) }
    val dieSpin = remember { Animatable(0f) }

    var isRolling by remember { mutableStateOf(false) }
    var landedTrack by remember { mutableStateOf<GachaTrack?>(null) }
    var lastTickIndex by remember { mutableIntStateOf(0) }

    PageWipe(pageOffset = pageOffset, curve = wipeCurve, blur = edgeBlur) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pageMediaDrift(pageOffset)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF2B352D), Color(0xFF171A19), Color.Black),
                    ),
                ),
        ) {
            Canvas(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 28.dp, top = 20.dp)
                    .size(72.dp)
                    .graphicsLayer {
                        rotationZ = -pointerKick.value * 14f
                        scaleX = 1f + pointerKick.value * 0.1f
                        scaleY = 1f + pointerKick.value * 0.1f
                    },
            ) {
                val p = Path().apply {
                    moveTo(size.width * 0.14f, size.height * 0.12f)
                    lineTo(size.width * 0.90f, size.height * 0.50f)
                    lineTo(size.width * 0.14f, size.height * 0.88f)
                    close()
                }
                drawPath(p, color = Color(0xFFFF7A7A).copy(alpha = 0.88f))
            }

            val currentPos = reel.value
            val baseIdx = currentPos.roundToInt()
            if (isRolling && baseIdx != lastTickIndex) {
                lastTickIndex = baseIdx
                sounds.tick()
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                scope.launch {
                    pointerKick.snapTo(1f)
                    pointerKick.animateTo(0f, tween(110, easing = FastOutSlowInEasing))
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 10.dp)
                    .width(184.dp)
                    .fillMaxHeight(),
                contentAlignment = Alignment.Center,
            ) {
                if (burst.value > 0f && burst.value < 1f) {
                    Canvas(modifier = Modifier.size(174.dp)) {
                        val b = burst.value
                        drawCircle(
                            color = Color(0xFF1ED760).copy(alpha = (1f - b) * 0.72f),
                            radius = size.minDimension * (0.44f + 0.34f * b),
                            style = Stroke(width = (8f * (1f - b) + 2f)),
                        )
                    }
                }
                for (offsetSlot in -1..1) {
                    val idx = ((baseIdx + offsetSlot) % pool.size + pool.size) % pool.size
                    val item = pool[idx]
                    val dist = offsetSlot - (currentPos - baseIdx)
                    val yShiftDp = dist * 176f
                    val focusScale = (1f - abs(dist) * 0.16f).coerceIn(0.76f, 1.0f) *
                        if (offsetSlot == 0) landPop.value else 1f
                    AsyncImage(
                        model = item.artworkUrl,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .offset { IntOffset(0, (yShiftDp * density).roundToInt()) }
                            .graphicsLayer {
                                scaleX = focusScale
                                scaleY = focusScale
                                alpha = (1f - abs(dist) * 0.38f).coerceIn(0.4f, 1f)
                            }
                            .size(166.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(Color(0xFF282830)),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .align(Alignment.BottomCenter)
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black))),
            )
        }

        Box(modifier = Modifier.matchParentSize().pageTextDrift(pageOffset)) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(0.62f)
                    .padding(start = 20.dp, bottom = 22.dp),
            ) {
                Text(
                    text = if (landedTrack != null && !isRolling) "You got" else "Gacha here!",
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.78f),
                    fontWeight = FontWeight.Medium,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = if (landedTrack != null && !isRolling) {
                        "${landedTrack!!.title} - ${landedTrack!!.artist}"
                    } else {
                        "Random plays"
                    },
                    fontSize = 25.sp,
                    lineHeight = 29.sp,
                    letterSpacing = (-0.5).sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.24f))
                        .clickable(enabled = !isRolling) {
                            scope.launch {
                                isRolling = true
                                onRollingChanged(true)
                                val spins = Random.nextInt(16, 26)
                                val target = reel.value.roundToInt() + spins
                                val duration = Random.nextInt(1850, 2400)
                                launch {
                                    dieSpin.snapTo(0f)
                                    dieSpin.animateTo(720f, tween(duration, easing = GachaRollEasing))
                                }
                                reel.animateTo(
                                    targetValue = target.toFloat(),
                                    animationSpec = tween(durationMillis = duration, easing = GachaRollEasing),
                                )
                                val winnerIdx = ((target % pool.size) + pool.size) % pool.size
                                val winner = pool[winnerIdx]
                                landedTrack = winner
                                isRolling = false
                                onRollingChanged(false)
                                sounds.win()
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                launch {
                                    landPop.snapTo(1.14f)
                                    landPop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                                }
                                launch {
                                    burst.snapTo(0f)
                                    burst.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
                                }
                                onPlayTrack(winner)
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Canvas(
                        modifier = Modifier
                            .size(16.dp)
                            .graphicsLayer { rotationZ = dieSpin.value },
                    ) {
                        drawRoundRect(
                            color = Color.White,
                            cornerRadius = CornerRadius(3.5.dp.toPx()),
                            style = Stroke(width = 1.6.dp.toPx()),
                        )
                        val r = 1.4.dp.toPx()
                        drawCircle(Color.White, r, Offset(size.width * 0.32f, size.height * 0.32f))
                        drawCircle(Color.White, r, Offset(size.width * 0.68f, size.height * 0.32f))
                        drawCircle(Color.White, r, Offset(size.width * 0.50f, size.height * 0.50f))
                        drawCircle(Color.White, r, Offset(size.width * 0.32f, size.height * 0.68f))
                        drawCircle(Color.White, r, Offset(size.width * 0.68f, size.height * 0.68f))
                    }
                    Text(
                        text = if (isRolling) "rolling!!" else "roll!!",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                }
            }
        }
    }
}

@Composable
private fun MochyRecapHeroPage(
    artworkUrl: String?,
    pageOffset: () -> Float,
    wipeCurve: () -> Float,
    edgeBlur: Boolean,
    onOpenRecap: () -> Unit,
) {
    PageWipe(pageOffset = pageOffset, curve = wipeCurve, blur = edgeBlur) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pageMediaDrift(pageOffset)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF0E3A24), Color(0xFF101815), Color.Black),
                    ),
                )
                .clickable(onClick = onOpenRecap),
        ) {
            if (artworkUrl != null) {
                AsyncImage(
                    model = artworkUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 22.dp, top = 28.dp)
                        .size(156.dp)
                        .clip(RoundedCornerShape(24.dp)),
                )
            }
        }
        Box(modifier = Modifier.matchParentSize().pageTextDrift(pageOffset)) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(0.72f)
                    .padding(start = 20.dp, bottom = 22.dp),
            ) {
                Text(
                    text = "Spotify Monthly Recap",
                    fontSize = 13.sp,
                    color = Color(0xFF1ED760),
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Scratch ID Card & View Receipt",
                    fontSize = 25.sp,
                    lineHeight = 29.sp,
                    letterSpacing = (-0.5).sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                )
                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0xFF1ED760))
                        .clickable(onClick = onOpenRecap)
                        .padding(horizontal = 18.dp, vertical = 9.dp),
                ) {
                    Text(
                        text = "Open Recap →",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                    )
                }
            }
        }
    }
}
