package com.music.bitchord.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Exact Mochy-Music SpeedDialHero.kt constants
private const val TileShare = 0.44f
private const val TileGapShare = 0.05f
private const val TileTilt = -17f
private const val TileColumns = 4
private const val TileRows = 4
private const val GridCenterX = 0.56f
private const val GridCenterY = 0.36f
private val TileBlank = Color(0xFF28282E)

// Exact Mochy-Music SpeedDialSheet.kt constants
private const val TilesPerPage = 9
private const val TilesPerRow = 3
private const val PickHops = 9
private val SheetInset = 24.dp
private val PageGap = 12.dp
private val PageShape = RoundedCornerShape(26.dp)
private val PagePadding = 14.dp
private val TileGap = 10.dp

/**
 * Authentic Mochy-Music `SpeedDialHeroPage` ported 1:1 from SpeedDialHero.kt:
 * Tilted -17deg overflowing 4x4 wall of covers + signature SummonChevrons + "Summon speed dial" CTA.
 */
@Composable
fun MochySpeedDialHeroPage(
    covers: List<String>,
    pageOffset: () -> Float,
    wipeCurve: () -> Float,
    edgeBlur: Boolean,
    onSummon: () -> Unit,
) {
    PageWipe(pageOffset = pageOffset, curve = wipeCurve, blur = edgeBlur) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(interactionSource = null, indication = null, onClick = onSummon)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF222430), Color(0xFF14151C), Color(0xFF0A0A0D)),
                    ),
                ),
        ) {
            if (covers.isNotEmpty()) {
                SpeedDialTiles(covers)
            }

            // Hero scrims matching Mochy HeroScrims()
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.32f),
                            0.38f to Color.Transparent,
                            0.66f to Color.Black.copy(alpha = 0.56f),
                            1f to Color.Black.copy(alpha = 0.94f),
                        ),
                    ),
            )

            // Signature Mochy SummonChevrons on right
            SummonChevrons(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 92.dp)
                    .offset(x = 18.dp),
            )

            // Bottom-left "Summon speed dial" title + Summon pill
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            ) {
                Text(
                    text = "Summon\nspeed dial",
                    color = Color.White,
                    fontSize = 36.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.04).em,
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f))
                        .border(0.7.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                        .clickable(onClick = onSummon)
                        .padding(horizontal = 18.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Summon",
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
private fun SpeedDialTiles(covers: List<String>) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val tile = maxWidth * TileShare
        val gap = maxWidth * TileGapShare
        val gridWidth = tile * TileColumns + gap * (TileColumns - 1)
        val gridHeight = tile * TileRows + gap * (TileRows - 1)
        val shape = RoundedCornerShape(tile * 0.14f)
        val blank = remember { ColorPainter(TileBlank) }
        Column(
            verticalArrangement = Arrangement.spacedBy(gap),
            modifier = Modifier
                .requiredSize(gridWidth, gridHeight)
                .offset(x = maxWidth * (GridCenterX - 0.5f), y = maxHeight * (GridCenterY - 0.5f))
                .graphicsLayer { rotationZ = TileTilt },
        ) {
            repeat(TileRows) { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    repeat(TileColumns) { column ->
                        val url = covers[(row * TileColumns + column + row) % covers.size]
                        AsyncImage(
                            model = url,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            placeholder = blank,
                            error = blank,
                            fallback = blank,
                            modifier = Modifier
                                .size(tile)
                                .clip(shape),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummonChevrons(modifier: Modifier = Modifier) {
    Spacer(
        modifier = modifier
            .size(width = 96.dp, height = 60.dp)
            .drawWithCache {
                val stroke = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                val brush = Brush.verticalGradient(
                    0f to Color.White.copy(alpha = 0.42f),
                    1f to Color.White.copy(alpha = 0.08f),
                )
                val arm = size.height / 2f - stroke.width
                val reach = arm * 0.8f
                val chevrons = Path().apply {
                    listOf(size.width * 0.3f, size.width * 0.72f).forEach { tipX ->
                        moveTo(tipX - reach, size.height / 2f - arm)
                        lineTo(tipX, size.height / 2f)
                        lineTo(tipX - reach, size.height / 2f + arm)
                    }
                }
                onDrawBehind { drawPath(chevrons, brush, style = stroke) }
            },
    )
}

/**
 * Authentic Mochy-Music `SpeedDialSheet` ported 1:1 from SpeedDialSheet.kt:
 * 3x3 paged cover grid (9 tiles per page) with signature hopping Random picker + haptic ticks.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MochySpeedDialSheet(
    tracks: List<GachaTrack>,
    onPlayTrack: (GachaTrack) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    val pages = remember(tracks) { tracks.take(27).chunked(TilesPerPage) }
    val pagerState = rememberPagerState { pages.size.coerceAtLeast(1) }

    var picking by remember { mutableStateOf(false) }
    var pickedId by remember { mutableStateOf<String?>(null) }
    val pickPop = remember { Animatable(1f) }

    fun pickRandom() {
        if (picking || tracks.isEmpty()) return
        picking = true
        scope.launch {
            try {
                val pool = tracks.take(27)
                val winner = pool.random()
                val page = (pool.indexOfFirst { it.id == winner.id }.coerceAtLeast(0)) / TilesPerPage
                pagerState.animateScrollToPage(page)
                val onPage = pages.getOrNull(page).orEmpty()
                repeat(PickHops) { hop ->
                    pickedId = onPage.filter { it.id != pickedId }.randomOrNull()?.id ?: winner.id
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    delay(45L + hop * 20L)
                }
                pickedId = winner.id
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                pickPop.snapTo(1f)
                pickPop.animateTo(1.09f, tween(120))
                pickPop.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 380f))
                delay(180L)
                onPlayTrack(winner)
                onDismiss()
            } finally {
                picking = false
                pickedId = null
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF131317),
        contentColor = Color.White,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.24f)),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
        ) {
            // Mochy SpeedDialHeader
            Row(
                verticalAlignment = Alignment.Bottom,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SheetInset),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF24242C)),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Your Speed Dial",
                        color = Color.White,
                        fontSize = 32.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.04).em,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Speed Dial",
                        color = Color.White.copy(alpha = 0.65f),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
                if (tracks.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (picking) Color(0xFF1ED760) else Color.White.copy(alpha = 0.16f))
                            .clickable(enabled = !picking) { pickRandom() }
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = null,
                            tint = if (picking) Color.Black else Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = if (picking) "Picking…" else "Random",
                            color = if (picking) Color.Black else Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            HorizontalPager(
                state = pagerState,
                contentPadding = PaddingValues(horizontal = SheetInset),
                pageSpacing = PageGap,
                userScrollEnabled = !picking,
                modifier = Modifier.fillMaxWidth(),
            ) { page ->
                val pageTiles = pages.getOrNull(page).orEmpty()
                Column(
                    verticalArrangement = Arrangement.spacedBy(TileGap),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(PageShape)
                        .background(Color(0xFF1C1C22))
                        .padding(PagePadding),
                ) {
                    for (r in 0 until 3) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(TileGap),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            for (c in 0 until TilesPerRow) {
                                val tile = pageTiles.getOrNull(r * TilesPerRow + c)
                                if (tile != null) {
                                    val isPicked = pickedId == tile.id
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .graphicsLayer {
                                                val sc = if (isPicked) pickPop.value else 1f
                                                scaleX = sc
                                                scaleY = sc
                                            }
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color(0xFF282830))
                                            .then(
                                                if (isPicked) {
                                                    Modifier.border(2.5.dp, Color(0xFF1ED760), RoundedCornerShape(14.dp))
                                                } else Modifier,
                                            )
                                            .clickable(enabled = !picking) {
                                                onPlayTrack(tile)
                                                onDismiss()
                                            },
                                    ) {
                                        AsyncImage(
                                            model = tile.artworkUrl,
                                            contentDescription = tile.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        0.52f to Color.Transparent,
                                                        1f to Color.Black.copy(alpha = 0.82f),
                                                    ),
                                                ),
                                        )
                                        Text(
                                            text = tile.title,
                                            color = Color.White,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(horizontal = 7.dp, vertical = 5.dp),
                                        )
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color.White.copy(alpha = 0.04f)),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
