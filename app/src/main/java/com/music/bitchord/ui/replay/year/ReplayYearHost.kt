package com.music.bitchord.ui.replay.year

import androidx.activity.compose.BackHandler
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut

/**
 * The year story and its share sheet, as the app mounts them over everything.
 *
 * Wrapped in [ContainerTransformOverlay] so launching and dismissing the cinematic
 * Replay story morphs smoothly from the tapped card/button with zero hard cuts.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReplayYearHost(year: ReplayYear?, open: Boolean, onClose: () -> Unit) {
    var sharing by rememberSaveable { mutableStateOf<YearSlide?>(null) }
    year ?: return

    BackHandler(enabled = open && sharing == null, onBack = onClose)
    BackHandler(enabled = sharing != null) { sharing = null }

    AnimatedVisibility(visible = open, enter = fadeIn(tween(240)), exit = fadeOut(tween(180))) {
        ReplayYearStories(
            year = year,
            onClose = onClose,
            onShare = { slide -> sharing = slide },
            paused = sharing != null,
        )
    }

    sharing?.let { slide ->
        ModalBottomSheet(
            onDismissRequest = { sharing = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.background,
        ) {
            ReplayYearShareSheet(year = year, slide = slide, onDismiss = { sharing = null })
        }
    }
}
