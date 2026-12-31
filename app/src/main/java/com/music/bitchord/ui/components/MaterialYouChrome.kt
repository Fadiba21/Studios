package com.music.bitchord.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Radio
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.bitchord.data.model.Song
import com.music.bitchord.ui.haptics.Haptic
import com.music.bitchord.ui.haptics.rememberHaptics
import com.music.bitchord.ui.player.PlayerDock
import kotlin.math.abs
import kotlin.math.roundToInt

private val M3ExpressiveSpring = spring<Float>(dampingRatio = 0.72f, stiffness = 420f)

private fun materialTabIcons(tab: BottomTab): Pair<ImageVector, ImageVector> {
    val key = tab.label.lowercase()
    return when {
        key.contains("home") || key.contains("beranda") -> Icons.Rounded.Home to Icons.Outlined.Home
        key.contains("explore") || key.contains("jelajahi") || key.contains("discover") -> Icons.Rounded.Explore to Icons.Outlined.Explore
        key.contains("radio") || key.contains("listen") || key.contains("dengar") -> Icons.Rounded.Radio to Icons.Outlined.Radio
        key.contains("search") || key.contains("cari") -> Icons.Rounded.Search to Icons.Outlined.Search
        else -> Icons.Rounded.LibraryMusic to Icons.Outlined.LibraryMusic
    }
}

private fun materialTabAnimIndex(tab: BottomTab): Int {
    val key = tab.label.lowercase()
    return when {
        key.contains("home") || key.contains("beranda") -> 0
        key.contains("explore") || key.contains("jelajahi") || key.contains("discover") -> 1
        key.contains("radio") || key.contains("listen") || key.contains("dengar") -> 2
        else -> 3
    }
}

/**
 * Floating pill Material 3 Expressive bottom navigation bar.
 * Matches Dark mode's floating pill geometry ([NAV_BAR_GUTTER], [NAV_BAR_LIFT], [floatingBarInsets]),
 * liquid stretch/squash spring indicator ([GlassSpring], [STRETCH], [SQUASH]), horizontal swipe drag,
 * and zero-overhead GPU-animated icons — using solid Material You tonal surfaces (zero blur).
 */
@Composable
fun MaterialYouNavigationBar(
    tabs: List<BottomTab>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onActiveTabTap: () -> Unit = {},
) {
    val haptics = rememberHaptics()
    val scheme = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val pillShape = remember { RoundedCornerShape(percent = 50) }

    var dragOffset by remember { mutableFloatStateOf(0f) }
    var rowSize by remember { mutableStateOf(IntSize.Zero) }
    val gapPx = with(density) { 4.dp.toPx() }
    val n = tabs.size
    val tabWidthPx = if (rowSize.width > 0 && n > 0) (rowSize.width - gapPx * (n - 1)) / n else 0f
    val tabStepPx = if (rowSize.width > 0 && n > 0) (rowSize.width + gapPx) / n else 0f

    val currentSelectedIndex by rememberUpdatedState(selectedIndex)
    val currentTabStepPx by rememberUpdatedState(tabStepPx)
    val currentLastIndex by rememberUpdatedState(tabs.lastIndex)
    val currentOnTabSelected by rememberUpdatedState(onTabSelected)

    val pillTargetPx = if (tabStepPx > 0f) selectedIndex * tabStepPx + dragOffset else 0f
    val currentPillTargetPx by rememberUpdatedState(pillTargetPx)
    val animatedPillOffsetState = animateFloatAsState(
        targetValue = pillTargetPx,
        animationSpec = GlassSpring,
        label = "m3PillOffset",
    )

    var lastHapticTab by remember { mutableIntStateOf(selectedIndex) }
    val tapTicks = remember(tabs.size) { mutableStateListOf(*Array(tabs.size) { 0 }) }

    LaunchedEffect(selectedIndex) {
        dragOffset = 0f
        lastHapticTab = selectedIndex
    }

    Box(
        modifier = modifier
            .windowInsetsPadding(floatingBarInsets)
            .padding(horizontal = NAV_BAR_GUTTER)
            .padding(bottom = NAV_BAR_LIFT)
            .fillMaxWidth()
            .clip(pillShape)
            .background(scheme.surfaceContainerHigh)
            .border(0.75.dp, scheme.outlineVariant.copy(alpha = 0.28f), pillShape)
            .padding(horizontal = PILL_INSET, vertical = PILL_INSET),
    ) {
        if (tabWidthPx > 0f && rowSize.height > 0) {
            Box(
                modifier = Modifier
                    .width(with(density) { tabWidthPx.toDp() })
                    .height(with(density) { rowSize.height.toDp() })
                    .graphicsLayer {
                        val off = animatedPillOffsetState.value
                        val lag = if (tabStepPx > 0f) {
                            (abs(currentPillTargetPx - off) / tabStepPx).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                        translationX = off
                        scaleX = 1f + lag * STRETCH
                        scaleY = 1f - lag * STRETCH * SQUASH
                    }
                    .clip(pillShape)
                    .background(scheme.secondaryContainer),
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { rowSize = it }
                .pointerInput(Unit) {
                    var totalDrag = 0f
                    var dragStartIndex = currentSelectedIndex
                    detectHorizontalDragGestures(
                        onDragStart = {
                            totalDrag = 0f
                            dragStartIndex = currentSelectedIndex
                        },
                        onDragCancel = { dragOffset = 0f },
                        onDragEnd = {
                            val step = currentTabStepPx
                            if (step > 0f) {
                                val absoluteIndexFloat = (dragStartIndex + totalDrag / step)
                                    .coerceIn(0f, currentLastIndex.toFloat())
                                val newIndex = absoluteIndexFloat.roundToInt()
                                if (newIndex != currentSelectedIndex) {
                                    currentOnTabSelected(newIndex)
                                }
                            }
                            dragOffset = 0f
                        },
                        onHorizontalDrag = { _, delta ->
                            val step = currentTabStepPx
                            if (step <= 0f) return@detectHorizontalDragGestures
                            totalDrag += delta
                            val absoluteIndexFloat = (dragStartIndex + totalDrag / step)
                                .coerceIn(0f, currentLastIndex.toFloat())
                            dragOffset = absoluteIndexFloat * step - currentSelectedIndex * step
                            val approxTab = absoluteIndexFloat.roundToInt()
                            if (approxTab != lastHapticTab) {
                                haptics.play(Haptic.Tick)
                                lastHapticTab = approxTab
                            }
                        },
                    )
                },
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEachIndexed { index, tab ->
                val selected = index == selectedIndex
                val interaction = remember { MutableInteractionSource() }
                val contentTint by animateColorAsState(
                    targetValue = if (selected) scheme.onSecondaryContainer else scheme.onSurfaceVariant,
                    animationSpec = tween(180),
                    label = "m3NavTint",
                )
                val (filledIcon, outlinedIcon) = remember(tab.label) { materialTabIcons(tab) }
                val animIdx = remember(tab.label) { materialTabAnimIndex(tab) }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(pillShape)
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                        ) {
                            if (index in tapTicks.indices) tapTicks[index] = tapTicks[index] + 1
                            haptics.play(Haptic.Select)
                            if (selected) onActiveTabTap() else onTabSelected(index)
                        }
                        .padding(vertical = TAB_VERTICAL_PADDING),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    AnimatedNavTabIcon(
                        tabIndex = animIdx,
                        imageVector = if (selected) filledIcon else outlinedIcon,
                        contentDescription = tab.label,
                        tint = contentTint,
                        selected = selected,
                        tapTrigger = tapTicks.getOrElse(index) { 0 },
                        size = 24.dp,
                    )
                    Spacer(Modifier.height(TAB_ICON_LABEL_GAP))
                    Text(
                        text = tab.label,
                        style = tabLabelStyle().copy(
                            fontSize = 10.5.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = contentTint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Floating rounded Material 3 Expressive mini player docked directly above [MaterialYouNavigationBar].
 * Features matching [NAV_BAR_GUTTER] horizontal margin, tonal surfaceContainerHigh, rounded album art,
 * primaryContainer play button with M3 Expressive morphing [ExpressiveLoadingIndicator], and dock hooks.
 */
@Composable
fun MaterialYouMiniPlayer(
    song: Song,
    isPlaying: Boolean,
    isLoading: Boolean,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onExpand: () -> Unit,
    controlsLocked: Boolean = false,
    onBlockedControl: () -> Unit = {},
    dock: PlayerDock? = null,
    pull: MiniPlayerPull? = null,
    modifier: Modifier = Modifier,
    autoMixArtwork: (@Composable (String?, Modifier) -> Unit)? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val haptics = rememberHaptics()
    val cardShape = remember { RoundedCornerShape(26.dp) }
    val artShape = remember { RoundedCornerShape(14.dp) }

    val playInteraction = remember { MutableInteractionSource() }
    val playPressed by playInteraction.collectIsPressedAsState()
    val playScale by animateFloatAsState(
        targetValue = if (playPressed) 0.88f else 1f,
        animationSpec = M3ExpressiveSpring,
        label = "m3MiniPlayScale",
    )

    Surface(
        modifier = modifier
            .padding(horizontal = NAV_BAR_GUTTER)
            .miniPlayerGestures(
                pull = pull,
                onNext = {
                    haptics.play(Haptic.SkipNext)
                    onNext()
                },
                onPrevious = {
                    haptics.play(Haptic.SkipPrevious)
                    onPrevious()
                },
                locked = controlsLocked,
                onBlocked = onBlockedControl,
            )
            .playerDockPill(dock)
            .graphicsLayer {
                val open = dock?.openFraction() ?: 0f
                val u = (1f - open / 0.26f).coerceIn(0f, 1f)
                alpha = u * u * (3f - 2f * u)
            }
            .clip(cardShape)
            .border(0.7.dp, scheme.outlineVariant.copy(alpha = 0.24f), cardShape)
            .clickable(onClick = onExpand),
        shape = cardShape,
        color = scheme.surfaceContainerHigh,
        contentColor = scheme.onSurface,
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .playerDockArt(dock, 14.dp)
                    .clip(artShape)
                    .background(scheme.surfaceContainerHighest),
            ) {
                MiniPlayerArtwork(song, autoMixArtwork)
            }
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = song.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = scheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = song.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            FilledTonalIconButton(
                onClick = {
                    if (controlsLocked) onBlockedControl() else {
                        haptics.play(Haptic.Tap)
                        onPlayPause()
                    }
                },
                interactionSource = playInteraction,
                colors = IconButtonDefaults.filledTonalIconButtonColors(
                    containerColor = scheme.primaryContainer,
                    contentColor = scheme.onPrimaryContainer,
                ),
                modifier = Modifier
                    .size(42.dp)
                    .graphicsLayer {
                        scaleX = playScale
                        scaleY = playScale
                    },
            ) {
                if (isLoading) {
                    ExpressiveLoadingIndicator(
                        size = 22.dp,
                        color = scheme.onPrimaryContainer,
                    )
                } else {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            IconButton(
                onClick = {
                    if (controlsLocked) onBlockedControl() else {
                        haptics.play(Haptic.SkipNext)
                        onNext()
                    }
                },
                modifier = Modifier.size(40.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = null,
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

/**
 * Rounded Material 3 Expressive segmented control for Settings choices & Theme picker.
 */
@Composable
fun MaterialYouSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    disabled: Set<Int> = emptySet(),
) {
    if (options.isEmpty()) return
    val scheme = MaterialTheme.colorScheme
    val haptics = rememberHaptics()
    val trackShape = remember { RoundedCornerShape(50) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(trackShape)
            .background(scheme.surfaceContainerHighest)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val isDisabled = !enabled || index in disabled
            val bg by animateColorAsState(
                targetValue = if (selected) scheme.primaryContainer else Color.Transparent,
                animationSpec = tween(220),
                label = "m3SegBg",
            )
            val fg by animateColorAsState(
                targetValue = when {
                    isDisabled -> scheme.onSurface.copy(alpha = 0.36f)
                    selected -> scheme.onPrimaryContainer
                    else -> scheme.onSurfaceVariant
                },
                animationSpec = tween(200),
                label = "m3SegFg",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(CircleShape)
                    .background(bg)
                    .clickable(enabled = !isDisabled) {
                        if (!selected) {
                            haptics.play(Haptic.Select)
                            onSelect(index)
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
