package com.music.bitchord.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.bitchord.data.model.Song
import com.music.bitchord.ui.haptics.Haptic
import com.music.bitchord.ui.haptics.rememberHaptics
import com.music.bitchord.ui.player.PlayerDock

private val M3ExpressiveSpring = spring<Float>(dampingRatio = 0.72f, stiffness = 420f)

private fun materialTabIcons(tab: BottomTab): Pair<ImageVector, ImageVector> {
    val key = tab.label.lowercase()
    return when {
        key.contains("home") || key.contains("beranda") -> Icons.Rounded.Home to Icons.Outlined.Home
        key.contains("explore") || key.contains("jelajah") || key.contains("discover") -> Icons.Rounded.Explore to Icons.Outlined.Explore
        key.contains("radio") || key.contains("listen") || key.contains("dengar") -> Icons.Rounded.Radio to Icons.Outlined.Radio
        key.contains("search") || key.contains("cari") -> Icons.Rounded.Search to Icons.Outlined.Search
        else -> Icons.Rounded.LibraryMusic to Icons.Outlined.LibraryMusic
    }
}

/**
 * Metrolist / Material 3 Expressive bottom navigation bar.
 * Solid tonal surfaceContainer (zero RenderEffect/Liquid Glass blur), bouncy pill indicator,
 * smooth color morph, and outlined/filled Material icon swap.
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

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = scheme.surfaceContainer,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .height(74.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEachIndexed { index, tab ->
                val selected = index == selectedIndex
                val interaction = remember { MutableInteractionSource() }
                val pressed by interaction.collectIsPressedAsState()
                val scale by animateFloatAsState(
                    targetValue = if (pressed) 0.90f else if (selected) 1.0f else 0.98f,
                    animationSpec = M3ExpressiveSpring,
                    label = "m3NavScale",
                )
                val pillWidth by animateDpAsState(
                    targetValue = if (selected) 64.dp else 32.dp,
                    animationSpec = spring(dampingRatio = 0.74f, stiffness = 420f),
                    label = "m3NavPillWidth",
                )
                val pillColor by animateColorAsState(
                    targetValue = if (selected) scheme.secondaryContainer else Color.Transparent,
                    animationSpec = tween(220),
                    label = "m3NavPillColor",
                )
                val contentTint by animateColorAsState(
                    targetValue = if (selected) scheme.onSecondaryContainer else scheme.onSurfaceVariant,
                    animationSpec = tween(200),
                    label = "m3NavTint",
                )
                val labelTint by animateColorAsState(
                    targetValue = if (selected) scheme.onSurface else scheme.onSurfaceVariant,
                    animationSpec = tween(200),
                    label = "m3NavLabel",
                )
                val (filledIcon, outlinedIcon) = remember(tab.label) { materialTabIcons(tab) }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(
                            interactionSource = interaction,
                            indication = null,
                        ) {
                            haptics.play(Haptic.Select)
                            if (selected) onActiveTabTap() else onTabSelected(index)
                        }
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .width(pillWidth)
                            .height(32.dp)
                            .clip(CircleShape)
                            .background(pillColor),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (selected) filledIcon else outlinedIcon,
                            contentDescription = tab.label,
                            tint = contentTint,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.5.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = labelTint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/**
 * Metrolist / Material 3 Expressive mini player docked cleanly above [MaterialYouNavigationBar].
 * Zero RenderEffect blur — tonal surfaceContainerHigh with rounded cover art, primaryContainer
 * play/pause button, and subtle bottom hairline. Keeps all expand/swipe/dock hooks intact.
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
    val cardShape = remember { RoundedCornerShape(20.dp) }
    val artShape = remember { RoundedCornerShape(12.dp) }

    val playInteraction = remember { MutableInteractionSource() }
    val playPressed by playInteraction.collectIsPressedAsState()
    val playScale by animateFloatAsState(
        targetValue = if (playPressed) 0.88f else 1f,
        animationSpec = M3ExpressiveSpring,
        label = "m3MiniPlayScale",
    )

    Surface(
        modifier = modifier
            .padding(horizontal = 10.dp)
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
            .clickable(onClick = onExpand),
        shape = cardShape,
        color = scheme.surfaceContainerHigh,
        contentColor = scheme.onSurface,
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .playerDockArt(dock, 12.dp)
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
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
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
                    tint = scheme.onSurface,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
    }
}

/**
 * Material 3 Expressive segmented pill bar used for Theme / Settings pickers when Material UI is active.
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
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(CircleShape)
            .background(scheme.surfaceContainerHighest)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        options.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            val itemEnabled = enabled && idx !in disabled
            val bg by animateColorAsState(
                targetValue = if (selected) scheme.primaryContainer else Color.Transparent,
                animationSpec = tween(220),
                label = "m3SegBg",
            )
            val fg by animateColorAsState(
                targetValue = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                animationSpec = tween(200),
                label = "m3SegFg",
            )
            val corner by animateDpAsState(
                targetValue = if (selected) 20.dp else 12.dp,
                animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
                label = "m3SegCorner",
            )
            val shape = RoundedCornerShape(corner)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(shape)
                    .background(bg)
                    .clickable(enabled = itemEnabled) { onSelect(idx) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = fg.copy(alpha = if (itemEnabled) 1f else 0.4f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
