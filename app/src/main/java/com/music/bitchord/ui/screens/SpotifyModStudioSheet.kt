package com.music.bitchord.ui.screens

import android.content.Context
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.data.settings.SpotifyModPrefs
import com.music.bitchord.floating.SpotifyFloatingLyricsManager
import com.music.bitchord.floating.XiaomiHyperIslandLyrics
import com.music.bitchord.playback.AudioRouting
import com.music.bitchord.ui.BtConnectBanner
import com.music.bitchord.ui.SpotifyModState
import com.music.bitchord.ui.components.PosterRequest
import com.music.bitchord.ui.components.PosterStudioSheet
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.math.roundToInt

private val SpotifyGreen = Color(0xFF1ED760)
private val SheetBg = Color(0xFF121215)
private val CardBg = Color(0xFF1B1B20)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpotifyModStudioSheet(
    initialTab: Int = 0,
    onOpenPosterStudio: () -> Unit,
    onOpenSpotifyConnect: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var tab by remember { mutableIntStateOf(initialTab.coerceIn(0, 2)) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SheetBg,
        contentColor = Color.White,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 6.dp)
                    .width(42.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.25f)),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
        ) {
            Text(
                text = "Spotify Mod Studio",
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
            )

            Spacer(Modifier.height(12.dp))

            // Quick Action Buttons (Spotify Connect & Stats/Recap)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        onDismiss()
                        onOpenSpotifyConnect()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF26262C), contentColor = Color.White),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Connect", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }
                Button(
                    onClick = {
                        onDismiss()
                        SpotifyModState.showRecapModal.value = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SpotifyGreen, contentColor = Color.Black),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Stats & Recap", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }
            }

            Spacer(Modifier.height(14.dp))

            // 3 Studio Tabs (All English)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardBg)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                listOf("UI & Glass", "Player & Lyrics", "Motion & Island").forEachIndexed { idx, label ->
                    val selected = tab == idx
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (selected) Color(0xFF32323A) else Color.Transparent)
                            .clickable { tab = idx }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.65f),
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            when (tab) {
                0 -> UiScaleAndNavbarTab()
                1 -> PlayerAndLyricsTab()
                else -> MotionAndFloatingTab(context)
            }

            Spacer(Modifier.height(22.dp))
        }
    }
}

@Composable
private fun UiScaleAndNavbarTab() {
    val globalScale by SpotifyModState.globalUiScale.collectAsStateWithLifecycle()
    val fontScale by SpotifyModState.globalFontScale.collectAsStateWithLifecycle()

    val navScale by SpotifyModState.navbarScale.collectAsStateWithLifecycle()
    val navPadH by SpotifyModState.navbarHorizontalPaddingDp.collectAsStateWithLifecycle()
    val navH by SpotifyModState.navbarVerticalHeightDp.collectAsStateWithLifecycle()
    val navBottom by SpotifyModState.navbarBottomOffsetDp.collectAsStateWithLifecycle()
    val navCorner by SpotifyModState.navbarCornerPercent.collectAsStateWithLifecycle()
    val navLabels by SpotifyModState.navbarShowLabels.collectAsStateWithLifecycle()

    val lgBlur by SpotifyModState.liquidGlassBlurDp.collectAsStateWithLifecycle()
    val lgTint by SpotifyModState.liquidGlassTintAlpha.collectAsStateWithLifecycle()
    val lgRefract by SpotifyModState.liquidGlassRefraction.collectAsStateWithLifecycle()
    val lgVib by SpotifyModState.liquidGlassVibrancy.collectAsStateWithLifecycle()

    SectionCard("Global UI Scale") {
        ModSlider("Global UI Scale", globalScale, 0.75f..1.25f, "${(globalScale * 100).roundToInt()}%") {
            SpotifyModState.globalUiScale.value = it; SpotifyModPrefs.saveAll()
        }
        ModSlider("Global Font Scale", fontScale, 0.80f..1.30f, "${(fontScale * 100).roundToInt()}%") {
            SpotifyModState.globalFontScale.value = it; SpotifyModPrefs.saveAll()
        }
    }

    Spacer(Modifier.height(12.dp))

    SectionCard("Navigation Bar") {
        ModSlider("Navbar Scale", navScale, 0.80f..1.25f, "${(navScale * 100).roundToInt()}%") {
            SpotifyModState.navbarScale.value = it; SpotifyModPrefs.saveAll()
        }
        ModSlider("Horizontal Padding", navPadH, 4f..48f, "${navPadH.roundToInt()} dp") {
            SpotifyModState.navbarHorizontalPaddingDp.value = it; SpotifyModPrefs.saveAll()
        }
        ModSlider("Vertical Height", navH, 48f..80f, "${navH.roundToInt()} dp") {
            SpotifyModState.navbarVerticalHeightDp.value = it; SpotifyModPrefs.saveAll()
        }
        ModSlider("Bottom Offset", navBottom, 0f..40f, "${navBottom.roundToInt()} dp") {
            SpotifyModState.navbarBottomOffsetDp.value = it; SpotifyModPrefs.saveAll()
        }
        ModSlider("Corner Radius", navCorner.toFloat(), 12f..50f, "$navCorner%") {
            SpotifyModState.navbarCornerPercent.value = it.roundToInt(); SpotifyModPrefs.saveAll()
        }
        ModToggle("Show Tab Labels", navLabels) {
            SpotifyModState.navbarShowLabels.value = it; SpotifyModPrefs.saveAll()
        }
    }

    Spacer(Modifier.height(12.dp))

    SectionCard("Liquid Glass") {
        ModSlider("Glass Blur Radius", lgBlur, 4f..40f, "${lgBlur.roundToInt()} dp") {
            SpotifyModState.liquidGlassBlurDp.value = it; SpotifyModPrefs.saveAll()
        }
        ModSlider("Glass Tint Opacity", lgTint, 0.05f..0.65f, "${(lgTint * 100).roundToInt()}%") {
            SpotifyModState.liquidGlassTintAlpha.value = it; SpotifyModPrefs.saveAll()
        }
        ModSlider("Lens Refraction", lgRefract, 0.0f..1.5f, "${(lgRefract * 100).roundToInt()}%") {
            SpotifyModState.liquidGlassRefraction.value = it; SpotifyModPrefs.saveAll()
        }
        ModSlider("Color Vibrancy", lgVib, 0.0f..1.5f, "${(lgVib * 100).roundToInt()}%") {
            SpotifyModState.liquidGlassVibrancy.value = it; SpotifyModPrefs.saveAll()
        }
    }

    Spacer(Modifier.height(10.dp))
    Button(
        onClick = { SpotifyModState.resetUiScaleDefaults(); SpotifyModPrefs.saveAll() },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF282830), contentColor = Color.White),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text("Reset UI, Navbar & Glass to Defaults")
    }
}

@Composable
private fun PlayerAndLyricsTab() {
    val activeLine by SpotifyModState.lyricsActiveLinePosition.collectAsStateWithLifecycle()
    val lyrSpace by SpotifyModState.lyricsLineSpacingScale.collectAsStateWithLifecycle()
    val scrubH by SpotifyModState.playerScrubberHeightDp.collectAsStateWithLifecycle()

    val chordsOn by SpotifyModState.chordsEnabled.collectAsStateWithLifecycle()
    val chordStyle by SpotifyModState.chordStyle.collectAsStateWithLifecycle()
    val chordAccent by SpotifyModState.chordAccent.collectAsStateWithLifecycle()
    val chordScale by SpotifyModState.chordTextScale.collectAsStateWithLifecycle()
    val chordSens by SpotifyModState.chordSensitivity.collectAsStateWithLifecycle()
    val chordPos by SpotifyModState.chordPosition.collectAsStateWithLifecycle()
    val chordOffsetDp by SpotifyModState.chordVerticalOffsetDp.collectAsStateWithLifecycle()
    val chordSpaceDp by SpotifyModState.chordSpacingDp.collectAsStateWithLifecycle()
    val chordLayoutMode by SpotifyModState.chordLayoutMode.collectAsStateWithLifecycle()
    val chordTranspose by SpotifyModState.chordTranspose.collectAsStateWithLifecycle()
    val chordCapo by SpotifyModState.chordCapo.collectAsStateWithLifecycle()

    SectionCard("Live Chords (Auvalys 5.0 DSP Engine)") {
        ModToggle("Enable Real-Time Local Chords", chordsOn) {
            SpotifyModState.chordsEnabled.value = it
            if (!it) {
                SpotifyModState.livePrevChord.value = ""
                SpotifyModState.liveDetectedChord.value = ""
                SpotifyModState.liveNextChord.value = ""
                SpotifyModState.liveDetectedKey.value = ""
                SpotifyModState.liveChordHistory.value = emptyList()
            }
        }
        Spacer(Modifier.height(8.dp))
        Text("Chord Layout Mode", fontSize = 12.5.sp, color = Color.White.copy(alpha = 0.78f))
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                "CAROUSEL" to "Top Carousel",
                "INLINE_LYRICS" to "Over Lyrics",
                "BOTH" to "Both",
            ).forEach { (key, label) ->
                val active = chordLayoutMode == key
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) SpotifyGreen else Color(0xFF2A2A32))
                        .clickable {
                            SpotifyModState.chordLayoutMode.value = key
                            SpotifyModPrefs.saveAll()
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) Color.Black else Color.White,
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        ModSlider(
            label = "Transpose",
            value = chordTranspose.toFloat(),
            range = -6f..6f,
            valueLabel = if (chordTranspose > 0) "+$chordTranspose st" else "$chordTranspose st",
        ) {
            SpotifyModState.chordTranspose.value = it.toInt()
            SpotifyModPrefs.saveAll()
        }
        ModSlider(
            label = "Guitar Capo",
            value = chordCapo.toFloat(),
            range = 0f..7f,
            valueLabel = if (chordCapo == 0) "Off" else "Fret $chordCapo",
        ) {
            SpotifyModState.chordCapo.value = it.toInt()
            SpotifyModPrefs.saveAll()
        }
        Spacer(Modifier.height(6.dp))
        Text("Top Carousel Style", fontSize = 12.5.sp, color = Color.White.copy(alpha = 0.78f))
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(
                "BOLD_3ROW" to "3-Slot Slide",
                "MINIMAL_GLOW" to "Minimal Glow",
                "GLASS_PILL" to "Glass Pill",
                "STAGE_MONO" to "Stage Mono",
            ).forEach { (key, label) ->
                val active = chordStyle == key
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) SpotifyGreen else Color(0xFF2A2A32))
                        .clickable {
                            SpotifyModState.chordStyle.value = key
                            SpotifyModPrefs.saveAll()
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) Color.Black else Color.White,
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Text("Highlight Accent Color", fontSize = 12.5.sp, color = Color.White.copy(alpha = 0.78f))
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                "WHITE" to "Pure White",
                "SPOTIFY_GREEN" to "Spotify Green",
                "WARM_GOLD" to "Warm Gold",
            ).forEach { (key, label) ->
                val active = chordAccent == key
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) SpotifyGreen else Color(0xFF2A2A32))
                        .clickable {
                            SpotifyModState.chordAccent.value = key
                            SpotifyModPrefs.saveAll()
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) Color.Black else Color.White,
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        ModSlider("Chord Text Size", chordScale, 0.80f..1.40f, "${(chordScale * 100).roundToInt()}%") {
            SpotifyModState.chordTextScale.value = it
            SpotifyModPrefs.saveAll()
        }
        ModSlider("Chord Spacing", chordSpaceDp, 8f..36f, "${chordSpaceDp.roundToInt()} dp") {
            SpotifyModState.chordSpacingDp.value = it
            SpotifyModPrefs.saveAll()
        }
        ModSlider("Vertical Position Offset", chordOffsetDp, 0f..64f, "${chordOffsetDp.roundToInt()} dp") {
            SpotifyModState.chordVerticalOffsetDp.value = it
            SpotifyModPrefs.saveAll()
        }
        Text("Chord Position", fontSize = 12.5.sp, color = Color.White.copy(alpha = 0.78f))
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(
                "TOP_CENTER" to "Top Center",
                "TOP_START" to "Top Left",
                "TOP_END" to "Top Right",
                "BOTTOM_CENTER" to "Bottom Center",
            ).forEach { (key, label) ->
                val active = chordPos == key
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) SpotifyGreen else Color(0xFF2A2A32))
                        .clickable {
                            SpotifyModState.chordPosition.value = key
                            SpotifyModPrefs.saveAll()
                        }
                        .padding(horizontal = 11.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) Color.Black else Color.White,
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))

        Text("Detection Responsiveness", fontSize = 12.5.sp, color = Color.White.copy(alpha = 0.78f))
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                "FAST" to "Fast",
                "BALANCED" to "Balanced",
                "STABLE" to "Stable",
            ).forEach { (key, label) ->
                val active = chordSens == key
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) SpotifyGreen else Color(0xFF2A2A32))
                        .clickable {
                            SpotifyModState.chordSensitivity.value = key
                            SpotifyModPrefs.saveAll()
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) Color.Black else Color.White,
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(12.dp))

    SectionCard("Media Player Lyrics") {
        ModSlider("Highlight Start Line", activeLine.toFloat(), 1f..5f, "Line $activeLine") {
            SpotifyModState.lyricsActiveLinePosition.value = it.roundToInt().coerceIn(1, 5)
            SpotifyModPrefs.saveAll()
        }
        ModSlider("Lyric Line Spacing", lyrSpace, 0.75f..1.50f, "${(lyrSpace * 100).roundToInt()}%") {
            SpotifyModState.lyricsLineSpacingScale.value = it; SpotifyModPrefs.saveAll()
        }
    }

    Spacer(Modifier.height(12.dp))

    SectionCard("Media Player Scrubber") {
        ModSlider("Progress Bar Thickness", scrubH, 3f..12f, "${scrubH.roundToInt()} dp") {
            SpotifyModState.playerScrubberHeightDp.value = it; SpotifyModPrefs.saveAll()
        }
    }

    Spacer(Modifier.height(10.dp))
    Button(
        onClick = { SpotifyModState.resetPlayerLyricsDefaults(); SpotifyModPrefs.saveAll() },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF282830), contentColor = Color.White),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text("Reset Player, Lyrics & Chords to Defaults")
    }
}

@Composable
private fun MotionAndFloatingTab(context: Context) {
    val animEnabled by SpotifyModState.animationsEnabled.collectAsStateWithLifecycle()
    val predictiveBack by SpotifyModState.predictiveBackEnabled.collectAsStateWithLifecycle()
    val animSpeed by SpotifyModState.animationSpeed.collectAsStateWithLifecycle()
    val transStyle by SpotifyModState.transitionStyle.collectAsStateWithLifecycle()

    val islandEnabled by SpotifyModState.dynamicIslandLyricsEnabled.collectAsStateWithLifecycle()
    val islandNotifType by SpotifyModState.hyperIslandNotifType.collectAsStateWithLifecycle()
    val islandMode by SpotifyModState.hyperIslandMode.collectAsStateWithLifecycle()
    val islandMaxWords by SpotifyModState.hyperIslandMaxWords.collectAsStateWithLifecycle()
    val islandOffsetMs by SpotifyModState.hyperIslandOffsetMs.collectAsStateWithLifecycle()
    val islandPollMs by SpotifyModState.hyperIslandPollMs.collectAsStateWithLifecycle()
    val islandShowLogo by SpotifyModState.hyperIslandShowLogo.collectAsStateWithLifecycle()
    val islandShowFull by SpotifyModState.hyperIslandShowFullLine.collectAsStateWithLifecycle()
    val islandShowProg by SpotifyModState.hyperIslandShowProgress.collectAsStateWithLifecycle()
    val islandFloatAnim by SpotifyModState.hyperIslandFloatAnim.collectAsStateWithLifecycle()

    val floatEnabled by SpotifyModState.floatingLyricsEnabled.collectAsStateWithLifecycle()
    val floatTheme by SpotifyModState.floatingLyricsTheme.collectAsStateWithLifecycle()
    val floatFont by SpotifyModState.floatingLyricsFontSizeSp.collectAsStateWithLifecycle()
    val floatOpacity by SpotifyModState.floatingLyricsOpacity.collectAsStateWithLifecycle()
    val hasOverlay = SpotifyFloatingLyricsManager.canDrawOverlays(context)
    val canPromoted = XiaomiHyperIslandLyrics.canPostPromoted(context)

    SectionCard("Xiaomi Hyper Island (Live Notification)") {
        ModToggle("Live Lyrics on Xiaomi Hyper Island", islandEnabled) { enabled ->
            SpotifyModState.dynamicIslandLyricsEnabled.value = enabled
            SpotifyModPrefs.saveAll()
            SpotifyFloatingLyricsManager.syncState(context)
        }
        Text(
            text = if (canPromoted) {
                "Status: Live Notification active — real-time Media3 sync enabled."
            } else {
                "Status: Live Updates permission is not enabled in Xiaomi settings."
            },
            fontSize = 11.5.sp,
            color = if (canPromoted) SpotifyGreen else Color(0xFFFFB74D),
        )

        Spacer(Modifier.height(10.dp))
        Text("Notification Engine", fontSize = 12.5.sp, color = Color.White.copy(alpha = 0.78f))
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(
                "LIVE_UPDATE" to "Live Update",
                "FOCUS_PROGRESS" to "Focus Progress",
                "MEDIA_CAPSULE" to "Media Capsule",
                "STATUS_TICKER" to "Status Ticker",
            ).forEach { (key, label) ->
                val active = islandNotifType == key
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) SpotifyGreen else Color(0xFF2A2A32))
                        .clickable {
                            SpotifyModState.hyperIslandNotifType.value = key
                            SpotifyModPrefs.saveAll()
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) Color.Black else Color.White,
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        Text("Island Lyrics Display Mode", fontSize = 12.5.sp, color = Color.White.copy(alpha = 0.78f))
        Spacer(Modifier.height(6.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                "ROLLING" to "Rolling (Max $islandMaxWords)",
                "SINGLE_WORD" to "1 Word",
                "FULL_LINE" to "Full Line",
            ).forEach { (key, label) ->
                val active = islandMode == key
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) SpotifyGreen else Color(0xFF2A2A32))
                        .clickable {
                            SpotifyModState.hyperIslandMode.value = key
                            SpotifyModPrefs.saveAll()
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) Color.Black else Color.White,
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        if (islandMode == "ROLLING") {
            ModSlider("Max Visible Words", islandMaxWords.toFloat(), 1f..4f, "$islandMaxWords words") {
                SpotifyModState.hyperIslandMaxWords.value = it.roundToInt().coerceIn(1, 4)
                SpotifyModPrefs.saveAll()
            }
        }
        ModSlider(
            "Lyric Sync Offset",
            islandOffsetMs.toFloat(),
            -800f..800f,
            "${if (islandOffsetMs >= 0) "+" else ""}${islandOffsetMs} ms",
        ) {
            SpotifyModState.hyperIslandOffsetMs.value = (it / 20f).roundToInt() * 20
            SpotifyModPrefs.saveAll()
        }
        ModSlider("Refresh Interval", islandPollMs.toFloat(), 45f..200f, "${islandPollMs} ms") {
            SpotifyModState.hyperIslandPollMs.value = it.roundToInt().coerceIn(45, 200)
            SpotifyModPrefs.saveAll()
        }
        ModToggle("Show White Spotify Logo", islandShowLogo) {
            SpotifyModState.hyperIslandShowLogo.value = it
            SpotifyModPrefs.saveAll()
        }
        ModToggle("Show Full Line in Expanded Island", islandShowFull) {
            SpotifyModState.hyperIslandShowFullLine.value = it
            SpotifyModPrefs.saveAll()
        }
        if (islandNotifType == "FOCUS_PROGRESS" || islandNotifType == "LIVE_UPDATE") {
            ModToggle("Show Song Progress in Island", islandShowProg) {
                SpotifyModState.hyperIslandShowProgress.value = it
                SpotifyModPrefs.saveAll()
            }
        }
        if (islandNotifType == "MEDIA_CAPSULE" || islandNotifType == "FOCUS_PROGRESS") {
            ModToggle("Animated Float Burst on Line Change", islandFloatAnim) {
                SpotifyModState.hyperIslandFloatAnim.value = it
                SpotifyModPrefs.saveAll()
            }
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = { XiaomiHyperIslandLyrics.openLiveNotificationSettings(context) },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF26262C), contentColor = Color.White),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Open Xiaomi Live Notification Settings", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
        }
    }

    Spacer(Modifier.height(12.dp))

    SectionCard("Floating Lyrics (Overlay & Theme)") {
        ModToggle("Enable Floating Lyrics", floatEnabled) { enabled ->
            if (enabled && !SpotifyFloatingLyricsManager.canDrawOverlays(context)) {
                SpotifyFloatingLyricsManager.requestOverlayPermission(context)
            }
            SpotifyModState.floatingLyricsEnabled.value = enabled
            SpotifyModPrefs.saveAll()
            SpotifyFloatingLyricsManager.syncState(context)
        }
        if (!hasOverlay) {
            Button(
                onClick = { SpotifyFloatingLyricsManager.requestOverlayPermission(context) },
                colors = ButtonDefaults.buttonColors(containerColor = SpotifyGreen, contentColor = Color.Black),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Allow Display Over Other Apps", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
            }
            Spacer(Modifier.height(8.dp))
        }

        Text("Floating Lyrics Theme", fontSize = 12.5.sp, color = Color.White.copy(alpha = 0.78f))
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SpotifyFloatingLyricsManager.themes.forEach { t ->
                val active = floatTheme == t.id
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) SpotifyGreen else Color(0xFF2A2A32))
                        .clickable {
                            SpotifyModState.floatingLyricsTheme.value = t.id
                            SpotifyModPrefs.saveAll()
                            SpotifyFloatingLyricsManager.updateContent()
                        }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                ) {
                    Text(
                        text = t.label,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) Color.Black else Color.White,
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))
        ModSlider("Floating Font Size", floatFont, 11f..22f, "${floatFont.roundToInt()} sp") {
            SpotifyModState.floatingLyricsFontSizeSp.value = it
            SpotifyModPrefs.saveAll()
            SpotifyFloatingLyricsManager.updateContent()
        }
        ModSlider("Background Opacity", floatOpacity, 0.40f..1.0f, "${(floatOpacity * 100).roundToInt()}%") {
            SpotifyModState.floatingLyricsOpacity.value = it
            SpotifyModPrefs.saveAll()
            SpotifyFloatingLyricsManager.updateContent()
        }
    }

    Spacer(Modifier.height(12.dp))

    SectionCard("Mochy-Music Motion & Transitions") {
        ModToggle("Smooth UI Animations", animEnabled) {
            SpotifyModState.animationsEnabled.value = it; SpotifyModPrefs.saveAll()
        }
        ModToggle("Android Predictive Back Animation", predictiveBack) {
            SpotifyModState.predictiveBackEnabled.value = it; SpotifyModPrefs.saveAll()
        }
        ModSlider("Animation Speed", animSpeed, 0.50f..2.0f, "${(animSpeed * 100).roundToInt()}%") {
            SpotifyModState.animationSpeed.value = it; SpotifyModPrefs.saveAll()
        }
        Spacer(Modifier.height(4.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(
                "SHARED_AXIS" to "Zoom Morph",
                "FADE_THROUGH" to "Fade",
                "INSTANT" to "Instant",
            ).forEach { (key, label) ->
                val active = transStyle == key
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) SpotifyGreen else Color(0xFF2A2A32))
                        .clickable {
                            SpotifyModState.transitionStyle.value = key
                            SpotifyModPrefs.saveAll()
                        }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) Color.Black else Color.White,
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionCard(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBg)
            .padding(14.dp),
    ) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = SpotifyGreen,
        )
        Spacer(Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun ModSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    valueLabel: String,
    onChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, fontSize = 13.sp, color = Color.White.copy(alpha = 0.9f))
            Text(valueLabel, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = SpotifyGreen)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = SpotifyGreen,
                activeTrackColor = SpotifyGreen,
                inactiveTrackColor = Color.White.copy(alpha = 0.18f),
            ),
        )
    }
}

@Composable
private fun ModToggle(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            color = Color.White.copy(alpha = 0.9f),
            modifier = Modifier.weight(1f),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = SpotifyGreen,
                uncheckedThumbColor = Color.White.copy(alpha = 0.7f),
                uncheckedTrackColor = Color.White.copy(alpha = 0.16f),
            ),
        )
    }
}

/** Global trigger bus so SettingsSheet / NowPlaying / MainActivity can open overlays without prop drilling. */
object SpotifyModOverlays {
    val studioTab = MutableStateFlow<Int?>(null)
    val posterRequest = MutableStateFlow<PosterRequest?>(null)
    val showSpotifyConnect = MutableStateFlow(false)
    val showAbout = MutableStateFlow(false)
    var onSpotifySearchAndPlay: ((String) -> Unit)? = null

    fun openStudio(tab: Int = 0) {
        studioTab.value = tab
    }

    fun openPoster(req: PosterRequest) {
        posterRequest.value = req
    }

    fun openSpotifyConnect() {
        showSpotifyConnect.value = true
    }

    fun openAbout() {
        showAbout.value = true
    }

    fun closeAll() {
        studioTab.value = null
        posterRequest.value = null
        showSpotifyConnect.value = false
        showAbout.value = false
    }
}

/**
 * Lightweight root overlay host for Mod Studio, Poster Studio, Spotify Connect,
 * Recap ID Story, Bluetooth Audio Connect detector, and the real-time Hyper Island Lyrics ticker.
 */
@Composable
fun SpotifyModRootOverlay() {
    val context = LocalContext.current
    val studioTab by SpotifyModOverlays.studioTab.collectAsStateWithLifecycle()
    val posterReq by SpotifyModOverlays.posterRequest.collectAsStateWithLifecycle()
    val showConnect by SpotifyModOverlays.showSpotifyConnect.collectAsStateWithLifecycle()
    val showAbout by SpotifyModOverlays.showAbout.collectAsStateWithLifecycle()
    val showRewrap by SpotifyModState.showRewrapModal.collectAsStateWithLifecycle()

    val floatOn by SpotifyModState.floatingLyricsEnabled.collectAsStateWithLifecycle()
    val islandOn by SpotifyModState.dynamicIslandLyricsEnabled.collectAsStateWithLifecycle()
    val inBackground by SpotifyModState.isAppInBackground.collectAsStateWithLifecycle()
    val curTitle by SpotifyModState.floatingSongTitle.collectAsStateWithLifecycle()
    val curArtist by SpotifyModState.floatingSongArtist.collectAsStateWithLifecycle()
    val curPlaying by SpotifyModState.floatingIsPlaying.collectAsStateWithLifecycle()
    val timedLyrics by SpotifyModState.activeLyricsTimed.collectAsStateWithLifecycle()
    val timedEntries by SpotifyModState.activeLyricsEntries.collectAsStateWithLifecycle()

    // Zero-overhead Bluetooth Audio Connect & Disconnect Listener + Bluetooth AVRCP Volume Receiver
    DisposableEffect(context) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val mainHandler = Handler(Looper.getMainLooper())
        var initialized = false
        val knownBtInfo = HashMap<Int, Pair<String, String>>() // id -> (name, form)

        fun pollBatteryWithRetry(deviceName: String) {
            val delays = longArrayOf(0L, 450L, 1100L, 2100L, 3400L)
            for (d in delays) {
                mainHandler.postDelayed({
                    val lvl = com.music.bitchord.ui.components.readConnectedBtBattery(context, deviceName)
                    if (lvl in 0..100) {
                        SpotifyModState.activeBtBatteryPct.value = lvl
                    }
                }, d)
            }
        }

        val cb = object : AudioDeviceCallback() {
            override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>) {
                val manager = am ?: return
                val btOutputs = AudioRouting.outputs(manager).filter { it.kind == AudioRouting.Kind.BLUETOOTH }
                if (!initialized) {
                    initialized = true
                    btOutputs.forEach {
                        val nm = it.name.ifBlank { "Bluetooth Audio" }
                        knownBtInfo[it.id] = nm to it.form.name
                    }
                    btOutputs.firstOrNull()?.let { pollBatteryWithRetry(it.name) }
                    return
                }
                for (dev in btOutputs) {
                    if (!knownBtInfo.containsKey(dev.id)) {
                        val name = dev.name.ifBlank { "Bluetooth Audio" }
                        knownBtInfo[dev.id] = name to dev.form.name
                        val batt = com.music.bitchord.ui.components.readConnectedBtBattery(context, name)
                        if (batt in 0..100) SpotifyModState.activeBtBatteryPct.value = batt
                        pollBatteryWithRetry(name)
                        SpotifyModState.btConnectEvent.tryEmit(
                            BtConnectBanner(
                                deviceName = name,
                                form = dev.form.name,
                                subtitle = "Connected",
                                isDisconnected = false,
                                batteryPct = batt,
                                timestampMs = System.currentTimeMillis(),
                            ),
                        )
                    }
                }
            }

            override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>) {
                for (d in removedDevices) {
                    val info = knownBtInfo.remove(d.id) ?: continue
                    if (knownBtInfo.isEmpty()) {
                        SpotifyModState.activeBtBatteryPct.value = -1
                    }
                    SpotifyModState.btConnectEvent.tryEmit(
                        BtConnectBanner(
                            deviceName = info.first,
                            form = info.second,
                            subtitle = "Disconnected",
                            isDisconnected = true,
                            batteryPct = -1,
                            timestampMs = System.currentTimeMillis(),
                        ),
                    )
                }
            }
        }
        runCatching { am?.registerAudioDeviceCallback(cb, mainHandler) }

        // Listen for BOTH Bluetooth AVRCP volume changes AND Android Bluetooth battery level broadcasts!
        val volReceiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: android.content.Intent?) {
                when (intent?.action) {
                    "android.bluetooth.device.action.BATTERY_LEVEL_CHANGED" -> {
                        val lvl = intent.getIntExtra("android.bluetooth.device.extra.BATTERY_LEVEL", -1)
                        if (lvl in 0..100) {
                            SpotifyModState.activeBtBatteryPct.value = lvl
                        }
                    }
                    "android.media.VOLUME_CHANGED_ACTION" -> {
                        val stream = intent.getIntExtra("android.media.EXTRA_VOLUME_STREAM_TYPE", -1)
                        if (stream != AudioManager.STREAM_MUSIC) return
                        val now = System.currentTimeMillis()
                        if (now - SpotifyModState.lastInternalVolumeChangeMs < 220L) return
                        val newVal = intent.getIntExtra("android.media.EXTRA_VOLUME_STREAM_VALUE", -1)
                        val oldVal = intent.getIntExtra("android.media.EXTRA_PREV_VOLUME_STREAM_VALUE", -1)
                        if (newVal < 0 || newVal == oldVal) return
                        val max = am?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15
                        val dir = if (newVal >= oldVal) 1 else -1
                        SpotifyModState.volumeHudEvent.tryEmit(
                            Triple((newVal.toFloat() / max.toFloat()).coerceIn(0f, 1f), dir, now),
                        )
                    }
                }
            }
        }
        val filter = android.content.IntentFilter().apply {
            addAction("android.media.VOLUME_CHANGED_ACTION")
            addAction("android.bluetooth.device.action.BATTERY_LEVEL_CHANGED")
        }
        runCatching {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(volReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                @Suppress("DEPRECATION")
                context.registerReceiver(volReceiver, filter)
            }
        }

        onDispose {
            runCatching { am?.unregisterAudioDeviceCallback(cb) }
            runCatching { context.unregisterReceiver(volReceiver) }
        }
    }

    // Floating Lyrics foreground ticker (Hyper Island runs in its own background-safe coroutine inside XiaomiHyperIslandLyrics!)
    LaunchedEffect(floatOn, curPlaying, timedEntries, timedLyrics, curTitle) {
        if (!floatOn) return@LaunchedEffect
        SpotifyFloatingLyricsManager.syncState(context)
        if (!curPlaying) return@LaunchedEffect
        while (true) {
            val posMs = SpotifyModState.livePositionReader?.invoke() ?: 0L
            val offsetMs = SpotifyModState.hyperIslandOffsetMs.value.toLong()
            val syncPosMs = (posMs + offsetMs).coerceAtLeast(0L)
            val (islandText, lineText, isInstrumental) = findActiveIslandText(
                entries = timedEntries,
                fallbackLines = timedLyrics,
                posMs = syncPosMs,
                mode = "FULL_LINE",
                maxWords = 2,
            )
            val floatLine = if (isInstrumental) islandText else lineText
            if (floatLine != SpotifyModState.floatingCurrentLine.value) {
                SpotifyModState.floatingCurrentLine.value = floatLine
                SpotifyFloatingLyricsManager.updateContent()
            }
            delay(120L)
        }
    }

    studioTab?.let { tab ->
        SpotifyModStudioSheet(
            initialTab = tab,
            onOpenPosterStudio = {
                SpotifyModOverlays.openPoster(
                    PosterRequest(
                        title = SpotifyModState.floatingSongTitle.value.ifBlank { "My Spotify Poster" },
                        subtitle = SpotifyModState.floatingSongArtist.value.ifBlank { "Spotify Mod Studio" },
                        artworkUrl = SpotifyModState.floatingArtworkUrl.value,
                    ),
                )
            },
            onOpenSpotifyConnect = { SpotifyModOverlays.openSpotifyConnect() },
            onDismiss = { SpotifyModOverlays.studioTab.value = null },
        )
    }

    posterReq?.let { req ->
        PosterStudioSheet(
            request = req,
            onDismiss = { SpotifyModOverlays.posterRequest.value = null },
        )
    }

    if (showConnect) {
        SpotifyConnectSheet(
            onSearchAndPlay = { query ->
                SpotifyModOverlays.showSpotifyConnect.value = false
                SpotifyModOverlays.onSpotifySearchAndPlay?.invoke(query)
            },
            onDismiss = { SpotifyModOverlays.showSpotifyConnect.value = false },
        )
    }

    if (showAbout) {
        SpotifyAboutOverlay(
            onDismiss = { SpotifyModOverlays.showAbout.value = false },
        )
    }

    if (showRewrap) {
        SpotifyRewarpOverlay(
            onDismiss = { SpotifyModState.showRewrapModal.value = false },
        )
    }


}

private fun findActiveIslandText(
    entries: List<com.music.bitchord.ui.TimedLyricEntry>,
    fallbackLines: List<Pair<Long, String>>,
    posMs: Long,
    mode: String,
    maxWords: Int,
): Triple<String, String, Boolean> {
    if (entries.isEmpty()) {
        val line = findActiveLyricLine(fallbackLines, posMs)
        if (line.isBlank()) {
            val dots = formatFillDots(((posMs % 3200L) / 3200f))
            return Triple(dots, dots, true)
        }
        return Triple(line, line, false)
    }

    var lo = 0
    var hi = entries.lastIndex
    var rawIdx = -1
    while (lo <= hi) {
        val mid = (lo + hi) ushr 1
        if (entries[mid].timeMs <= posMs) {
            rawIdx = mid
            lo = mid + 1
        } else {
            hi = mid - 1
        }
    }

    // 1. Intro before first lyric line starts -> progressive ° ° ° -> • • •
    if (rawIdx < 0) {
        val firstTime = entries.first().timeMs.coerceAtLeast(1000L)
        val prog = (posMs.toFloat() / firstTime.toFloat()).coerceIn(0f, 1f)
        val dots = formatFillDots(prog)
        return Triple(dots, dots, true)
    }

    val activeEntry = entries[rawIdx]
    val trimmedText = activeEntry.text.trim()
    val isExplicitGap = trimmedText.isEmpty() ||
        trimmedText == "♪" || trimmedText == "♫" || trimmedText == "..." ||
        trimmedText.equals("instrumental", ignoreCase = true)

    // 2. Explicit instrumental gap line or post-line fill / outro gap -> progressive ° ° ° -> • • •
    val lastWordEnd = activeEntry.words.lastOrNull()?.endMs ?: activeEntry.endMs
    val effectiveEnd = minOf(activeEntry.endMs, lastWordEnd).coerceAtLeast(activeEntry.timeMs + 800L)
    val nextEntryTime = entries.getOrNull(rawIdx + 1)?.timeMs
    val inFillGap = (nextEntryTime != null && posMs > effectiveEnd + 500L && nextEntryTime - posMs > 400L) ||
        (nextEntryTime == null && posMs > effectiveEnd + 900L)

    if (isExplicitGap || inFillGap) {
        val gapStart = if (isExplicitGap) activeEntry.timeMs else (effectiveEnd + 500L)
        val gapEnd = nextEntryTime ?: (gapStart + 4000L)
        val span = (gapEnd - gapStart).coerceAtLeast(800L)
        val prog = ((posMs - gapStart).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        val dots = formatFillDots(prog)
        return Triple(dots, dots, true)
    }

    if (mode == "FULL_LINE") {
        return Triple(trimmedText, trimmedText, false)
    }
    val words = activeEntry.words
    if (words.isEmpty()) return Triple(trimmedText, trimmedText, false)

    var wLo = 0
    var wHi = words.lastIndex
    var wIdx = 0
    while (wLo <= wHi) {
        val mid = (wLo + wHi) ushr 1
        if (words[mid].startMs <= posMs) {
            wIdx = mid
            wLo = mid + 1
        } else {
            wHi = mid - 1
        }
    }

    if (mode == "SINGLE_WORD") {
        val curWord = words[wIdx].text.trim()
        return Triple(curWord.ifBlank { trimmedText }, trimmedText, false)
    }

    val win = maxWords.coerceIn(1, 4)
    val startIdx = (wIdx - (win - 1)).coerceAtLeast(0)
    val rolling = words.subList(startIdx, (wIdx + 1).coerceAtMost(words.size))
        .joinToString(" ") { it.text.trim() }
        .trim()
    return Triple(rolling.ifBlank { trimmedText }, trimmedText, false)
}

/** Progressive instrumental/fill indicator stepping smoothly ° ° ° -> • ° ° -> • • ° -> • • • */
private fun formatFillDots(progress: Float): String = when {
    progress < 0.25f -> "° ° °"
    progress < 0.50f -> "• ° °"
    progress < 0.75f -> "• • °"
    else -> "• • •"
}

private fun findActiveLyricLine(timed: List<Pair<Long, String>>, posMs: Long): String {
    if (timed.isEmpty()) return ""
    var lo = 0
    var hi = timed.lastIndex
    var ans = -1
    while (lo <= hi) {
        val mid = (lo + hi) ushr 1
        if (timed[mid].first <= posMs) {
            ans = mid
            lo = mid + 1
        } else {
            hi = mid - 1
        }
    }
    return if (ans >= 0) timed[ans].second else ""
}
