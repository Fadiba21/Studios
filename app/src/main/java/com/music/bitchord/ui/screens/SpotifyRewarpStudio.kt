package com.music.bitchord.ui.screens

import androidx.compose.runtime.Composable
import com.music.bitchord.ui.rewarp.RewarpStoryHost

/**
 * Launches Mochy-Music's authentic original Rewrap Story (`com.music.bitchord.ui.rewarp.RewarpStoryHost`)
 * with all original AGSL shaders, streaked backdrop photos, timeline choreography, kinetic scenes,
 * and Rewrap share card wired directly to Studios' local ListeningStats.
 */
@Composable
fun SpotifyRewarpOverlay(
    onDismiss: () -> Unit,
) {
    RewarpStoryHost(onClosed = onDismiss, anytime = true)
}
