package com.music.bitchord.ui.rewarp

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.view.ViewGroup
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.imageLoader
import coil3.request.ImageRequest
import com.music.bitchord.R
import com.music.bitchord.data.stats.ReplayPeriod
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.Locale
import kotlin.math.abs

internal val InterFontFamily: FontFamily = FontFamily.SansSerif

internal val WindowInsets.Companion.stableStatusBars: WindowInsets
    @Composable get() = WindowInsets.statusBars

internal fun String.resize(w: Int, h: Int): String = this

// ---- Mochy exact easing & timeline math primitives ----

internal val AppleSmooth = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1.0f)
internal val AppleEaseInOut = CubicBezierEasing(0.42f, 0.0f, 0.58f, 1.0f)
internal val Emphasized = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
internal val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)

internal fun lerpF(a: Float, b: Float, t: Float): Float = a + (b - a) * t

internal fun seg(t: Float, start: Float, end: Float): Float {
    val span = end - start
    if (span <= 0f) return if (t >= start) 1f else 0f
    return ((t - start) / span).coerceIn(0f, 1f)
}

internal fun smootherStep(x: Float): Float {
    val t = x.coerceIn(0f, 1f)
    return t * t * t * (t * (t * 6f - 15f) + 10f)
}

internal fun easeOutCubic(x: Float): Float {
    val t = 1f - x.coerceIn(0f, 1f)
    return 1f - t * t * t
}

internal fun smoothSeg(t: Float, start: Float, end: Float): Float = smootherStep(seg(t, start, end))

internal fun morphSeg(t: Float, start: Float, end: Float): Float = AppleEaseInOut.transform(seg(t, start, end))

internal fun exitSeg(t: Float, start: Float, end: Float): Float = EmphasizedAccelerate.transform(seg(t, start, end))

internal fun presence(t: Float, inStart: Float, inEnd: Float, outStart: Float, outEnd: Float): Float =
    smoothSeg(t, inStart, inEnd) * (1f - exitSeg(t, outStart, outEnd))

internal fun frames(count: Int, fps: Float = 60f): Float = count / fps

// ---- Mochy visual helpers ----

internal fun GraphicsLayerScope.motionBlur(radiusPx: Float) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && radiusPx > 0.5f) {
        val r = radiusPx.coerceAtMost(48f)
        renderEffect = RenderEffect.createBlurEffect(r, r, Shader.TileMode.CLAMP).asComposeRenderEffect()
    }
}

internal fun GraphicsLayerScope.motionBlurX(radiusPx: Float) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && abs(radiusPx) > 0.5f) {
        val r = abs(radiusPx).coerceAtMost(48f)
        renderEffect = RenderEffect.createBlurEffect(r, 0.01f, Shader.TileMode.CLAMP).asComposeRenderEffect()
    }
}

internal fun GraphicsLayerScope.motionBlurY(radiusPx: Float) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && abs(radiusPx) > 0.5f) {
        val r = abs(radiusPx).coerceAtMost(48f)
        renderEffect = RenderEffect.createBlurEffect(0.01f, r, Shader.TileMode.CLAMP).asComposeRenderEffect()
    }
}

internal fun cachedRecapCornerShape(radiusPx: Float): Shape = RoundedCornerShape(radiusPx.coerceAtLeast(0f))

@Composable
internal fun RecapArtwork(
    url: String?,
    decodePx: Int = ArtTile,
    shape: Shape = RoundedCornerShape(16.dp),
    modifier: Modifier = Modifier,
    fallbackTint: Color = Color.White.copy(alpha = 0.12f),
) {
    Box(
        modifier = modifier.clip(shape).background(fallbackTint),
    ) {
        if (!url.isNullOrBlank()) {
            AsyncImage(
                model = url.resize(decodePx, decodePx),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
internal fun OdometerText(
    text: String,
    style: TextStyle,
    progress: () -> Float,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Start,
    maxLines: Int = 1,
) {
    val p = progress().coerceIn(0f, 1f)
    val numeric = text.filter { it.isDigit() }.toLongOrNull()
    val shown = if (numeric != null && p < 0.999f) {
        formatNumber((numeric * p).toLong())
    } else {
        text
    }
    Text(
        text = shown,
        style = style,
        textAlign = textAlign,
        maxLines = maxLines,
        modifier = modifier,
    )
}

/** Mochy's exact 401 x 874 concept coordinate mapper. */
@Immutable
internal class Mock(val w: Float, val h: Float) {
    fun x(v: Float): Float = v / 401f * w
    fun y(v: Float): Float = v / 874f * h
    fun s(v: Float): Float = v / 401f * w
}

internal const val RecapArtPx = 720
internal fun recapArt(url: String?): String? = url?.resize(RecapArtPx, RecapArtPx)

internal const val ArtFull = 720
internal const val ArtTile = 480
internal const val ArtStream = 240
internal const val ArtSmall = 160

internal fun editorialText(
    sizeSp: Float,
    weight: FontWeight = FontWeight.Bold,
    color: Color = Color.White,
    trackingEm: Float = -0.035f,
    lineHeightRatio: Float = 1.08f,
) = TextStyle(
    fontFamily = InterFontFamily,
    fontWeight = weight,
    fontSize = sizeSp.sp,
    lineHeight = (sizeSp * lineHeightRatio).sp,
    letterSpacing = (sizeSp * trackingEm).sp,
    color = color,
)

internal fun formatNumber(value: Long): String = NumberFormat.getIntegerInstance(Locale.getDefault()).format(value)

internal fun Modifier.placeOrigin(): Modifier = layout { measurable, constraints ->
    val p = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
    layout(p.width, p.height) { p.place(0, 0) }
}

// ---- Mochy Recap data models adapted cleanly for Studios ListeningStats ----

data class StatsRange(val kind: Kind, val year: Int, val month: Int = 1) {
    enum class Kind { Month, Year }
    companion object {
        fun monthOf(date: LocalDate) = StatsRange(Kind.Month, date.year, date.monthValue)
        fun yearOf(date: LocalDate) = StatsRange(Kind.Year, date.year)
    }
}

@Immutable
data class RecapSong(
    val id: String,
    val title: String,
    val artistName: String,
    val artistThumbnailUrl: String?,
    val thumbnailUrl: String?,
    val playTimeMs: Long,
    val plays: Int,
)

@Immutable
data class RecapArtist(
    val id: String,
    val name: String,
    val thumbnailUrl: String?,
    val playTimeMs: Long,
    val plays: Int,
    val topSong: RecapSong?,
)

@Immutable
data class RepeatDay(val song: RecapSong, val date: LocalDate, val plays: Int)

@Immutable
data class ListeningHabits(
    val activeDays: Int,
    val elapsedDays: Int,
    val longestStreak: Int,
    val biggestDay: LocalDate?,
    val biggestDayMs: Long,
    val longestSessionMs: Long,
    val longestSessionStart: LocalDateTime?,
)

@Immutable
class ListeningStats(
    val range: StatsRange,
    val totalMs: Long,
    val plays: Int,
    val songCount: Int,
    val artistCount: Int,
    val albumCount: Int,
    val topSongs: List<RecapSong>,
    val topArtists: List<RecapArtist>,
    val weekdayMs: List<Long>,
    val hourMs: List<Long>,
    val bucketMs: List<Long>,
    val habits: ListeningHabits? = null,
    val newSongs: List<RecapSong> = emptyList(),
    val newSongCount: Int = 0,
    val newMs: Long = 0L,
    val repeat: RepeatDay? = null,
    val previousTotalMs: Long? = null,
    val previousIsPartial: Boolean = false,
) {
    val isEmpty: Boolean get() = plays == 0
}

@Immutable
data class GenreShare(val name: String, val fraction: Float, val playTimeMs: Long)

// ---- Studios ListeningStats -> Mochy RewarpBundle loader ----

internal suspend fun loadStudiosRewarpBundle(): RewarpBundle? = withContext(Dispatchers.IO) {
    val today = LocalDate.now()
    val currentYear = today.year
    var yearData = runCatching { com.music.bitchord.data.stats.ListeningStats.year(currentYear) }.getOrNull()
    if (yearData == null || yearData.summary.isEmpty) {
        yearData = runCatching { com.music.bitchord.data.stats.ListeningStats.year(currentYear - 1) }.getOrNull()
    }
    val summary = yearData?.summary?.takeUnless { it.isEmpty }
        ?: runCatching { com.music.bitchord.data.stats.ListeningStats.summary(ReplayPeriod.ALL_TIME) }.getOrNull()
            ?.takeUnless { it.isEmpty }
        ?: return@withContext null

    val topSongs = summary.songs.take(20).map { rs ->
        RecapSong(
            id = rs.song.videoId,
            title = rs.song.title,
            artistName = rs.song.artist,
            artistThumbnailUrl = rs.song.thumbnailUrl,
            thumbnailUrl = rs.song.thumbnailUrl,
            playTimeMs = rs.ms,
            plays = rs.plays.coerceAtLeast(1),
        )
    }

    val topArtists = summary.artists.take(25).map { ra ->
        val matchedSong = topSongs.firstOrNull {
            it.artistName.contains(ra.title, ignoreCase = true)
        }
        RecapArtist(
            id = ra.browseId ?: ra.title,
            name = ra.title,
            thumbnailUrl = ra.artworkUrl ?: matchedSong?.thumbnailUrl,
            playTimeMs = ra.ms,
            plays = ra.plays.coerceAtLeast(1),
            topSong = matchedSong,
        )
    }

    val topAlbums = summary.albums.take(10).mapNotNull { al ->
        val art = al.artworkUrl ?: topSongs.firstOrNull()?.thumbnailUrl ?: return@mapNotNull null
        RewarpAlbum(
            title = al.title,
            artist = al.subtitle,
            coverUrl = art,
            plays = al.plays.coerceAtLeast(1),
            firstPlay = null,
        )
    }

    val biggestDate = summary.busiestDay?.let {
        runCatching { LocalDate.parse(it) }.getOrNull()
    }
    val habits = ListeningHabits(
        activeDays = (yearData?.dayMs?.count { it.value > 0L } ?: 1).coerceAtLeast(1),
        elapsedDays = today.dayOfYear.coerceAtLeast(1),
        longestStreak = 1,
        biggestDay = biggestDate,
        biggestDayMs = summary.busiestDayMs,
        longestSessionMs = summary.busiestDayMs,
        longestSessionStart = null,
    )

    val monthBuckets = MutableList(12) { 0L }
    yearData?.dayMs?.forEach { (dateStr, ms) ->
        val d = runCatching { LocalDate.parse(dateStr) }.getOrNull()
        if (d != null) {
            monthBuckets[(d.monthValue - 1).coerceIn(0, 11)] += ms
        }
    }

    val stats = ListeningStats(
        range = StatsRange.yearOf(LocalDate.of(yearData?.year ?: currentYear, 1, 1)),
        totalMs = summary.totalMs.coerceAtLeast(60_000L),
        plays = summary.totalPlays.coerceAtLeast(1),
        songCount = summary.distinctSongs.coerceAtLeast(topSongs.size),
        artistCount = summary.distinctArtists.coerceAtLeast(topArtists.size),
        albumCount = summary.distinctAlbums.coerceAtLeast(topAlbums.size),
        topSongs = topSongs,
        topArtists = topArtists,
        weekdayMs = List(7) { 0L },
        hourMs = summary.hourOfDay.ifEmpty { List(24) { 0L } },
        bucketMs = monthBuckets,
        habits = habits,
    )

    val albumCovers = topAlbums.map { it.coverUrl }.ifEmpty {
        topSongs.mapNotNull { it.thumbnailUrl }.distinct().take(8)
    }
    val extras = RewarpExtras(
        topAlbum = topAlbums.firstOrNull(),
        topAlbums = topAlbums,
        albumCovers = albumCovers,
        streak = null,
    )

    val totalGenreMs = summary.genres.sumOf { it.ms }.coerceAtLeast(1L)
    val genreShares = summary.genres.take(8).map { g ->
        GenreShare(
            name = g.title,
            fraction = (g.ms.toFloat() / totalGenreMs.toFloat()).coerceIn(0.05f, 1f),
            playTimeMs = g.ms,
        )
    }
    val genres = if (genreShares.isNotEmpty()) {
        RewarpGenres(
            shares = genreShares,
            covers = topSongs.mapNotNull { it.thumbnailUrl }.distinct().take(6),
        )
    } else null

    RewarpBundle(stats = stats, extras = extras, genres = genres)
}

// ---- Lightweight UI / Export / Audio shims for Mochy's original RewarpStory & RewrapCard ----

internal enum class RecapExportMode { Photo, Video }

internal class RecapSnippetPlayer {
    fun play(songId: String?, fadeInMs: Long = 0L) {}
    fun setPaused(paused: Boolean) {}
    fun stop(fadeOutMs: Long = 0L) {}
    fun release() {}
}

internal class RecapExportState {
    var activeMode by mutableStateOf<RecapExportMode?>(null)
    var progress by mutableFloatStateOf(0f)
    var statusRes by mutableStateOf<Int?>(null)
    var job: Job? = null
    val isBusy: Boolean get() = activeMode != null

    fun cancel() {
        job?.cancel()
        job = null
        activeMode = null
    }
}

internal class RewarpVideoRequest(
    val bundle: RewarpBundle,
    val chapter: RewarpChapter,
    val previous: RewarpChapter?,
    val photos: Map<String, RewarpPhoto>,
    val colors: ColorScheme,
    val typography: Typography,
    val screenWidthDp: Float,
)

internal suspend fun exportRewarpVideo(
    context: Context,
    host: ViewGroup,
    request: RewarpVideoRequest,
    state: RecapExportState,
): Boolean = false

internal interface PopupSheetHandle {
    fun dismiss()
}

internal data class SheetFrame(val heightPx: Float)

internal class PopupSheetState {
    internal var content by mutableStateOf<(@Composable ColumnScope.() -> Unit)?>(null)
    internal var onClosedCb: (() -> Unit)? = null
    internal var locked by mutableStateOf(false)

    val isVisible: Boolean get() = content != null
    val presence: Float get() = if (isVisible) 1f else 0f
    val frames: List<SheetFrame> get() = if (isVisible) listOf(SheetFrame(520f)) else emptyList()

    fun setLocked(value: Boolean) {
        locked = value
    }

    fun show(block: @Composable ColumnScope.() -> Unit) {
        onClosedCb = null
        content = block
    }

    fun showWithHandle(onClosed: () -> Unit = {}, block: @Composable ColumnScope.() -> Unit): PopupSheetHandle {
        onClosedCb = onClosed
        content = block
        return object : PopupSheetHandle {
            override fun dismiss() = this@PopupSheetState.dismiss()
        }
    }

    fun dismiss() {
        if (locked) return
        content = null
        val cb = onClosedCb
        onClosedCb = null
        cb?.invoke()
    }

    fun dismissAll() {
        locked = false
        dismiss()
    }
}

@Composable
internal fun PopupSheetHost(
    states: List<PopupSheetState>,
    recedeContent: Boolean = false,
    content: @Composable () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        content()
        val active = states.firstOrNull { it.isVisible }
        AnimatedVisibility(
            visible = active != null,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.56f))
                    .clickable { active?.dismiss() },
            )
        }
        AnimatedVisibility(
            visible = active != null,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                    .background(Color(0xFF16161C))
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
            ) {
                active?.content?.invoke(this)
            }
        }
    }
}

@Composable
internal fun SheetPillButton(
    text: String,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (enabled) Color.White else Color.White.copy(alpha = 0.35f))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 28.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = Color.Black,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
        )
    }
}

internal fun PopupSheetState.showRecapShare(
    state: RecapExportState,
    onPhoto: () -> Unit,
    onVideo: () -> Unit,
    onReceipt: (() -> Unit)? = null,
    @StringRes receiptTitle: Int = R.string.rw_card_title,
    @StringRes receiptSubtitle: Int = R.string.rw_card_sub,
    onClosed: () -> Unit,
): PopupSheetHandle = showWithHandle(onClosed = onClosed) {
    Text(
        text = "Share Rewrap",
        color = Color.White,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
    )
    Spacer(Modifier.height(14.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(
            Modifier
                .weight(1f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.12f))
                .clickable { onPhoto() }
                .padding(vertical = 14.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text("Save Photo", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        }
        if (onReceipt != null) {
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .clickable { onReceipt() }
                    .padding(vertical = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(stringResource(receiptTitle), color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

internal suspend fun exportRecapPhoto(context: Context, captureLayer: GraphicsLayer, label: String): Boolean {
    val bmp = runCatching { captureLayer.toImageBitmap().asAndroidBitmap() }.getOrNull() ?: return false
    return withContext(Dispatchers.IO) {
        runCatching {
            val filename = "${label}_${System.currentTimeMillis()}.png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Studios")
                }
            }
            val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: return@withContext false
            context.contentResolver.openOutputStream(uri)?.use { out ->
                bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            true
        }.getOrDefault(false)
    }
}

internal suspend fun warmPictures(context: Context, pictures: List<Pair<String?, Int>>) = coroutineScope {
    val loader = context.imageLoader
    pictures.distinctBy { it.first }.forEach { (url, px) ->
        if (!url.isNullOrBlank()) {
            launch(Dispatchers.IO) {
                runCatching {
                    loader.enqueue(ImageRequest.Builder(context).data(url).size(px).build())
                }
            }
        }
    }
}

internal fun showRewarpToast(context: Context, message: String) {
    runCatching { Toast.makeText(context, message, Toast.LENGTH_SHORT).show() }
}
