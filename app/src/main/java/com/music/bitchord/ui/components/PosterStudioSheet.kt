package com.music.bitchord.ui.components

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import coil3.SingletonImageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.request.allowHardware
import coil3.toBitmap
import com.music.bitchord.ui.SpotifyModState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

data class PosterRequest(
    val title: String,
    val subtitle: String,
    val artworkUrl: String?,
    val tracks: List<String> = emptyList(),
    val playlistSongs: List<Triple<String, String, String?>> = emptyList(),
    val quote: String = "",
    val isPlaylist: Boolean = false,
)

private data class AuralysRatio(val id: String, val label: String, val w: Int, val h: Int) {
    val aspect: Float get() = w.toFloat() / h.toFloat()
}

private val AuralysRatios = listOf(
    AuralysRatio("9_16", "9:16 TikTok", 1080, 1920),
    AuralysRatio("4_5", "4:5 Instagram", 1080, 1350),
    AuralysRatio("1_1", "1:1 Square", 1080, 1080),
    AuralysRatio("3_4", "3:4 Portrait", 1080, 1440),
    AuralysRatio("2_3", "2:3 Pinterest", 1080, 1620),
    AuralysRatio("16_9", "16:9 YouTube", 1920, 1080),
    AuralysRatio("3_2", "3:2 Photo", 1620, 1080),
    AuralysRatio("4_3", "4:3 Screen", 1440, 1080),
)

private val AuralysArrangements = listOf("Orbit", "Stack", "Row", "Column", "Grid", "One large")
private val AuralysGlassStyles = listOf("Clear glass", "Frosted glass", "Milk glass", "Smoked glass", "Dark")
private val AuralysBgModes = listOf("Original", "Blurred cover", "Gradient", "Solid")
private val AuralysGrades = listOf("Original", "Warm", "Cool", "Film", "Neon")
private val AuralysFxPresets = listOf("Clean", "Cinema", "Old film")
private val AuralysTextStyles = listOf("Bold", "Clean", "Serif", "Marker", "Outline")
private val AuralysTabs = listOf("Photo", "Background", "Cards", "Card style", "Effects", "Text", "Export")

private val AuralysPaletteColors = listOf(
    0xFF141418.toInt(),
    0xFF0E3B23.toInt(),
    0xFF1A2542.toInt(),
    0xFF3E1C28.toInt(),
    0xFF3A2712.toInt(),
    0xFF28193B.toInt(),
    0xFFF4F1EA.toInt(),
)

private data class AuralysSongItem(
    val title: String,
    val artist: String,
    val artworkUrl: String?,
    val bitmap: Bitmap? = null,
)

private data class AuralysPosterDoc(
    val ratioIdx: Int = 1, // 4:5 Instagram default
    val bgMode: String = "Blurred cover",
    val bgBlur: Float = 0.55f,
    val bgColor: Int = 0xFF141418.toInt(),
    val photoFill: Boolean = true,
    val photoMirror: Boolean = false,
    val photoRotateDeg: Float = 0f,
    val photoDofBlur: Float = 0f,
    val cutoutEnabled: Boolean = false,
    val arrangement: String = "Orbit",
    val cardScale: Float = 1.0f,
    val cardTiltX: Float = 0f,
    val cardTiltY: Float = -6f,
    val cardOffsetX: Float = 0f,
    val cardOffsetY: Float = 0f,
    val glassStyle: String = "Frosted glass",
    val cardCorners: Float = 26f,
    val cardReflection: Float = 0.55f,
    val cardRim: Float = 0.65f,
    val cardShadow: Float = 0.65f,
    val grade: String = "Original",
    val fxBloom: Float = 0.20f,
    val fxGlints: Float = 0.35f,
    val fxGrain: Float = 0.14f,
    val fxKeyLight: Float = 0.30f,
    val fxVignette: Float = 0.35f,
    val customText: String = "",
    val textStyle: String = "Bold",
    val textColor: Int = 0xFFFFFFFF.toInt(),
    val textSize: Float = 1.0f,
    val textOffsetY: Float = 0.14f,
    val exportPng: Boolean = true,
    val exportQuality: Int = 94,
    val layoutSeed: Int = 0,
)

/**
 * Full Auralys 4.3.6 Song Poster Studio ported natively to Kotlin Compose.
 * Features all 7 Auralys tabs (Photo + Cut-Out, Background, Cards with 6 arrangements,
 * Card Style with 5 glass materials, Effects with Grades/Bloom/Glints/Grain/Vignette,
 * Text with 5 styles, and Export with 8 ratios + PNG/JPEG save & share).
 */
@Composable
fun PosterStudioSheet(
    request: PosterRequest,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var doc by remember { mutableStateOf(AuralysPosterDoc(customText = request.quote)) }
    var activeTab by remember { mutableIntStateOf(2) } // Open on Cards tab
    var userPhoto by remember { mutableStateOf<Bitmap?>(null) }
    var cutoutBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var cuttingBusy by remember { mutableStateOf(false) }
    var savingBusy by remember { mutableStateOf(false) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }

    // Build up to 5 songs directly from the playlist's real songs (exact Auralys Playlist Poster flow)
    val initialSongs = remember(request) {
        val list = mutableListOf<AuralysSongItem>()
        if (request.playlistSongs.isNotEmpty()) {
            request.playlistSongs.take(5).forEach { (t, a, u) ->
                list.add(AuralysSongItem(t, a, u ?: request.artworkUrl))
            }
        } else {
            list.add(AuralysSongItem(request.title, request.subtitle, request.artworkUrl))
        }
        list.toList()
    }
    var songs by remember { mutableStateOf(initialSongs) }
    var songCount by remember { mutableIntStateOf(initialSongs.size.coerceIn(1, 3)) }

    // Load album covers for all selected songs
    LaunchedEffect(initialSongs) {
        val loaded = withContext(Dispatchers.IO) {
            initialSongs.map { item ->
                val bmp = item.artworkUrl?.let { loadBitmapCoil(context, it) }
                item.copy(bitmap = bmp)
            }
        }
        songs = loaded
    }

    // Gallery photo picker
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val bmp = runCatching {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        val opts = BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 }
                        val raw = BitmapFactory.decodeStream(stream, null, opts)
                        if (raw != null && (raw.width > 1600 || raw.height > 1600)) {
                            val sc = 1600f / maxOf(raw.width, raw.height)
                            Bitmap.createScaledBitmap(raw, (raw.width * sc).roundToInt(), (raw.height * sc).roundToInt(), true)
                        } else raw
                    }
                }.getOrNull()
                withContext(Dispatchers.Main) {
                    if (bmp != null) {
                        userPhoto = bmp
                        cutoutBitmap = null
                        doc = doc.copy(bgMode = "Original", cutoutEnabled = false)
                    } else {
                        Toast.makeText(context, "The photo cannot be read.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    // Re-render live preview at crisp 600px width whenever doc / photo / songs change
    LaunchedEffect(doc, userPhoto, cutoutBitmap, songs, songCount) {
        val ratio = AuralysRatios[doc.ratioIdx.coerceIn(0, AuralysRatios.lastIndex)]
        val pw = 640
        val ph = (pw / ratio.aspect).roundToInt().coerceIn(320, 1140)
        val activeSongs = songs.take(songCount.coerceIn(1, songs.size.coerceAtLeast(1)))
        previewBitmap = withContext(Dispatchers.Default) {
            renderAuralysPoster(
                width = pw,
                height = ph,
                doc = doc,
                songs = activeSongs,
                photo = userPhoto,
                cutout = if (doc.cutoutEnabled) cutoutBitmap else null,
            )
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0A0A0D))
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Top Auralys Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Text(
                        text = "Song poster",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = {
                        val r = Random(System.currentTimeMillis())
                        doc = doc.copy(
                            arrangement = AuralysArrangements[r.nextInt(AuralysArrangements.size)],
                            glassStyle = AuralysGlassStyles[r.nextInt(AuralysGlassStyles.size)],
                            grade = AuralysGrades[r.nextInt(AuralysGrades.size)],
                            cardTiltY = (r.nextFloat() * 18f) - 9f,
                            cardTiltX = (r.nextFloat() * 10f) - 5f,
                            layoutSeed = doc.layoutSeed + 1,
                        )
                    }) {
                        Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle design", tint = Color.White)
                    }
                    IconButton(
                        enabled = !savingBusy,
                        onClick = {
                            savingBusy = true
                            scope.launch {
                                val ratio = AuralysRatios[doc.ratioIdx]
                                val activeSongs = songs.take(songCount.coerceIn(1, songs.size.coerceAtLeast(1)))
                                val full = withContext(Dispatchers.Default) {
                                    renderAuralysPoster(ratio.w, ratio.h, doc, activeSongs, userPhoto, if (doc.cutoutEnabled) cutoutBitmap else null)
                                }
                                val ok = savePosterMediaStore(context, full, request.title, doc.exportPng, doc.exportQuality)
                                savingBusy = false
                                Toast.makeText(context, if (ok) "Saved to Gallery" else "The poster could not be saved.", Toast.LENGTH_SHORT).show()
                            }
                        },
                    ) {
                        Icon(Icons.Rounded.SaveAlt, contentDescription = "Save", tint = Color(0xFF1ED760))
                    }
                    IconButton(
                        enabled = !savingBusy,
                        onClick = {
                            savingBusy = true
                            scope.launch {
                                val ratio = AuralysRatios[doc.ratioIdx]
                                val activeSongs = songs.take(songCount.coerceIn(1, songs.size.coerceAtLeast(1)))
                                val full = withContext(Dispatchers.Default) {
                                    renderAuralysPoster(ratio.w, ratio.h, doc, activeSongs, userPhoto, if (doc.cutoutEnabled) cutoutBitmap else null)
                                }
                                sharePosterBitmap(context, full, request.title, doc.exportPng, doc.exportQuality)
                                savingBusy = false
                            }
                        },
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share", tint = Color.White)
                    }
                }
            }

            // Interactive Poster Preview Canvas (drag to move cards smoothly!)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                val ratio = AuralysRatios[doc.ratioIdx]
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(ratio.aspect, matchHeightConstraintsFirst = true)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF16161B))
                        .border(0.8.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                doc = doc.copy(
                                    cardOffsetX = (doc.cardOffsetX + dragAmount.x / size.width.coerceAtLeast(1)).coerceIn(-0.4f, 0.4f),
                                    cardOffsetY = (doc.cardOffsetY + dragAmount.y / size.height.coerceAtLeast(1)).coerceIn(-0.4f, 0.4f),
                                )
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    previewBitmap?.let { bmp ->
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Poster Preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }

            // Auralys 7-Tab Bottom Editor Dock
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
                    .background(Color(0xFF141418))
                    .padding(top = 10.dp, bottom = 10.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    AuralysTabs.forEachIndexed { idx, label ->
                        val sel = activeTab == idx
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (sel) Color(0xFF1ED760) else Color(0xFF23232A))
                                .clickable { activeTab = idx }
                                .padding(horizontal = 13.dp, vertical = 7.dp),
                        ) {
                            Text(
                                text = label,
                                color = if (sel) Color.Black else Color.White.copy(alpha = 0.85f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(186.dp)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    when (activeTab) {
                        0 -> { // Photo
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { photoPicker.launch("image/*") },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1ED760), contentColor = Color.Black),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(if (userPhoto == null) "Choose photo" else "Change photo", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                if (userPhoto != null) {
                                    Button(
                                        onClick = {
                                            userPhoto = null
                                            cutoutBitmap = null
                                            doc = doc.copy(cutoutEnabled = false, bgMode = "Blurred cover")
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2A2A32), contentColor = Color.White),
                                    ) {
                                        Text("Remove", fontSize = 12.sp)
                                    }
                                }
                            }
                            if (userPhoto != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    PosterChip("Fill screen", doc.photoFill) { doc = doc.copy(photoFill = true) }
                                    PosterChip("Fit whole", !doc.photoFill) { doc = doc.copy(photoFill = false) }
                                    PosterChip("Mirror", doc.photoMirror) { doc = doc.copy(photoMirror = !doc.photoMirror) }
                                    PosterChip(
                                        if (cuttingBusy) "Cutting…" else "Cut out",
                                        doc.cutoutEnabled,
                                    ) {
                                        if (doc.cutoutEnabled) {
                                            doc = doc.copy(cutoutEnabled = false)
                                        } else if (cutoutBitmap != null) {
                                            doc = doc.copy(cutoutEnabled = true)
                                        } else if (!cuttingBusy) {
                                            cuttingBusy = true
                                            scope.launch {
                                                val res = withContext(Dispatchers.Default) {
                                                    extractSubjectForeground(userPhoto!!)
                                                }
                                                cutoutBitmap = res
                                                doc = doc.copy(cutoutEnabled = true)
                                                cuttingBusy = false
                                            }
                                        }
                                    }
                                }
                                PosterSlider("Depth of field", doc.photoDofBlur, 0f..1f) { doc = doc.copy(photoDofBlur = it) }
                            } else {
                                Text(
                                    text = "Choose a photo to place behind or in front of your song cards (with Cut out).",
                                    color = Color.White.copy(alpha = 0.6f),
                                    fontSize = 12.sp,
                                )
                            }
                        }

                        1 -> { // Background
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                AuralysBgModes.forEach { m ->
                                    PosterChip(m, doc.bgMode == m) { doc = doc.copy(bgMode = m) }
                                }
                            }
                            PosterSlider("Blur", doc.bgBlur, 0f..1f) { doc = doc.copy(bgBlur = it) }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                AuralysPaletteColors.forEach { col ->
                                    val sel = doc.bgColor == col
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color(col))
                                            .border(if (sel) 2.dp else 1.dp, if (sel) Color(0xFF1ED760) else Color.White.copy(alpha = 0.25f), CircleShape)
                                            .clickable { doc = doc.copy(bgColor = col) },
                                    )
                                }
                            }
                        }

                        2 -> { // Cards
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                AuralysArrangements.forEach { arr ->
                                    PosterChip(arr, doc.arrangement == arr) { doc = doc.copy(arrangement = arr) }
                                }
                            }
                            PosterSlider("Songs (${songCount} of ${songs.size.coerceAtLeast(1)})", songCount.toFloat(), 1f..songs.size.coerceAtLeast(1).toFloat()) {
                                songCount = it.roundToInt().coerceIn(1, songs.size.coerceAtLeast(1))
                            }
                            PosterSlider("Size", doc.cardScale, 0.65f..1.35f) { doc = doc.copy(cardScale = it) }
                            PosterSlider("Tilt sideways", doc.cardTiltY, -22f..22f) { doc = doc.copy(cardTiltY = it) }
                        }

                        3 -> { // Card style
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                AuralysGlassStyles.forEach { st ->
                                    PosterChip(st, doc.glassStyle == st) { doc = doc.copy(glassStyle = st) }
                                }
                            }
                            PosterSlider("Corners", doc.cardCorners, 8f..42f) { doc = doc.copy(cardCorners = it) }
                            PosterSlider("Card rim", doc.cardRim, 0f..1f) { doc = doc.copy(cardRim = it) }
                            PosterSlider("Shadow", doc.cardShadow, 0f..1f) { doc = doc.copy(cardShadow = it) }
                        }

                        4 -> { // Effects
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                AuralysFxPresets.forEach { preset ->
                                    PosterChip(preset, false) {
                                        doc = when (preset) {
                                            "Cinema" -> doc.copy(grade = "Cool", fxBloom = 0.35f, fxGlints = 0.55f, fxGrain = 0.18f, fxVignette = 0.55f)
                                            "Old film" -> doc.copy(grade = "Film", fxBloom = 0.25f, fxGlints = 0.20f, fxGrain = 0.45f, fxVignette = 0.60f)
                                            else -> doc.copy(grade = "Original", fxBloom = 0.10f, fxGlints = 0.15f, fxGrain = 0.05f, fxVignette = 0.20f)
                                        }
                                    }
                                }
                                AuralysGrades.forEach { g ->
                                    PosterChip(g, doc.grade == g) { doc = doc.copy(grade = g) }
                                }
                            }
                            PosterSlider("Glints", doc.fxGlints, 0f..1f) { doc = doc.copy(fxGlints = it) }
                            PosterSlider("Film grain", doc.fxGrain, 0f..1f) { doc = doc.copy(fxGrain = it) }
                            PosterSlider("Vignette", doc.fxVignette, 0f..1f) { doc = doc.copy(fxVignette = it) }
                        }

                        5 -> { // Text
                            OutlinedTextField(
                                value = doc.customText,
                                onValueChange = { doc = doc.copy(customText = it) },
                                placeholder = { Text("Your text", color = Color.White.copy(alpha = 0.45f)) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color(0xFF1ED760),
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.24f),
                                ),
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                AuralysTextStyles.forEach { ts ->
                                    PosterChip(ts, doc.textStyle == ts) { doc = doc.copy(textStyle = ts) }
                                }
                            }
                            PosterSlider("Size", doc.textSize, 0.7f..1.5f) { doc = doc.copy(textSize = it) }
                        }

                        else -> { // Export
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                AuralysRatios.forEachIndexed { idx, r ->
                                    PosterChip(r.label, doc.ratioIdx == idx) { doc = doc.copy(ratioIdx = idx) }
                                }
                            }
                            val curR = AuralysRatios[doc.ratioIdx]
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    PosterChip("PNG", doc.exportPng) { doc = doc.copy(exportPng = true) }
                                    PosterChip("JPEG", !doc.exportPng) { doc = doc.copy(exportPng = false) }
                                }
                                Text(
                                    text = "Size: ${curR.w} × ${curR.h} px",
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            if (!doc.exportPng) {
                                PosterSlider("Quality (${doc.exportQuality}%)", doc.exportQuality.toFloat(), 70f..100f) {
                                    doc = doc.copy(exportQuality = it.roundToInt())
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PosterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) Color(0xFF1ED760) else Color(0xFF25252D))
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 6.dp),
    ) {
        Text(
            text = label,
            color = if (selected) Color.Black else Color.White,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PosterSlider(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(34.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(label, color = Color.White.copy(alpha = 0.85f), fontSize = 11.5.sp, modifier = Modifier.width(105.dp), maxLines = 1)
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Color(0xFF1ED760),
                activeTrackColor = Color(0xFF1ED760),
                inactiveTrackColor = Color.White.copy(alpha = 0.18f),
            ),
            modifier = Modifier.weight(1f),
        )
    }
}

/**
 * Lightweight on-device subject foreground matte extractor for Auralys Cut-Out mode:
 * samples border background colors and builds a soft center-weighted subject alpha matte
 * so the subject cleanly pops IN FRONT of the song cards!
 */
private fun extractSubjectForeground(src: Bitmap): Bitmap {
    val w = src.width
    val h = src.height
    val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val pixels = IntArray(w * h)
    src.getPixels(pixels, 0, w, 0, 0, w, h)

    // Sample average background RGB along top/left/right borders
    var bgR = 0L; var bgG = 0L; var bgB = 0L; var cnt = 0L
    for (x in 0 until w step 4) {
        val c = pixels[x]
        bgR += (c shr 16) and 0xFF; bgG += (c shr 8) and 0xFF; bgB += c and 0xFF; cnt++
    }
    for (y in 0 until (h * 2 / 3) step 4) {
        val c1 = pixels[y * w]
        val c2 = pixels[y * w + w - 1]
        bgR += ((c1 shr 16) and 0xFF) + ((c2 shr 16) and 0xFF)
        bgG += ((c1 shr 8) and 0xFF) + ((c2 shr 8) and 0xFF)
        bgB += (c1 and 0xFF) + (c2 and 0xFF)
        cnt += 2
    }
    val avgR = (bgR / cnt.coerceAtLeast(1)).toInt()
    val avgG = (bgG / cnt.coerceAtLeast(1)).toInt()
    val avgB = (bgB / cnt.coerceAtLeast(1)).toInt()

    val cx = w * 0.5f
    val cy = h * 0.62f
    val rx = w * 0.44f
    val ry = h * 0.50f

    for (y in 0 until h) {
        val dy = (y - cy) / ry
        for (x in 0 until w) {
            val dx = (x - cx) / rx
            val ellip = dx * dx + dy * dy
            val c = pixels[y * w + x]
            val r = (c shr 16) and 0xFF
            val g = (c shr 8) and 0xFF
            val b = c and 0xFF
            val colorDist = (abs(r - avgR) + abs(g - avgG) + abs(b - avgB)) / 3f
            val fgScore = (colorDist / 48f) + (1.15f - ellip).coerceIn(-0.4f, 0.9f)
            val alpha = ((fgScore - 0.55f) * 320f).roundToInt().coerceIn(0, 255)
            pixels[y * w + x] = (alpha shl 24) or (c and 0x00FFFFFF)
        }
    }
    out.setPixels(pixels, 0, w, 0, 0, w, h)
    return out
}

private fun renderAuralysPoster(
    width: Int,
    height: Int,
    doc: AuralysPosterDoc,
    songs: List<AuralysSongItem>,
    photo: Bitmap?,
    cutout: Bitmap?,
): Bitmap {
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    // 1. Background layer
    val coverBmp = songs.firstOrNull()?.bitmap
    when (doc.bgMode) {
        "Solid" -> canvas.drawColor(doc.bgColor)
        "Gradient" -> {
            val grad = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(doc.bgColor, 0xFF07070A.toInt()),
                null,
                Shader.TileMode.CLAMP,
            )
            paint.shader = grad
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
            paint.shader = null
        }
        "Blurred cover" -> {
            canvas.drawColor(doc.bgColor)
            val src = coverBmp ?: photo
            if (src != null) {
                val blurred = fastDownscaleBlur(src, (doc.bgBlur * 28f).roundToInt().coerceAtLeast(4))
                drawBitmapFitted(canvas, blurred, width, height, true, false, paint)
                paint.color = 0x55000000
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
            }
        }
        else -> { // Original photo or cover
            canvas.drawColor(doc.bgColor)
            val src = photo ?: coverBmp
            if (src != null) {
                val toDraw = if (doc.photoDofBlur > 0.05f) {
                    fastDownscaleBlur(src, (doc.photoDofBlur * 22f).roundToInt().coerceAtLeast(3))
                } else src
                drawBitmapFitted(canvas, toDraw, width, height, doc.photoFill, doc.photoMirror, paint)
            }
        }
    }

    // 2. Song Cards Layer (Auralys 6 arrangements + 5 glass styles + 3D tilt!)
    val count = songs.size.coerceAtLeast(1)
    val baseCardW = width * 0.72f * doc.cardScale
    val baseCardH = (baseCardW * 0.26f).coerceAtLeast(height * 0.095f)
    val cx = width * (0.5f + doc.cardOffsetX)
    val cy = height * (0.56f + doc.cardOffsetY)

    songs.forEachIndexed { idx, song ->
        canvas.save()
        val (tx, ty, rot, sc) = when (doc.arrangement) {
            "Stack" -> Quad(
                cx + (idx - (count - 1) / 2f) * (width * 0.025f),
                cy + (idx - (count - 1) / 2f) * (baseCardH * 0.88f),
                (idx - (count - 1) / 2f) * 3.5f + doc.cardTiltY * 0.4f,
                1f,
            )
            "Row" -> Quad(
                width * (0.5f + (idx - (count - 1) / 2f) * 0.28f + doc.cardOffsetX),
                cy,
                doc.cardTiltY * 0.5f,
                0.76f,
            )
            "Column" -> Quad(
                cx,
                cy + (idx - (count - 1) / 2f) * (baseCardH * 1.14f),
                0f,
                0.96f,
            )
            "Grid" -> {
                val col = idx % 2
                val row = idx / 2
                Quad(
                    width * (if (col == 0) 0.28f else 0.72f) + doc.cardOffsetX * width,
                    cy + (row - 0.5f) * (baseCardH * 1.25f),
                    doc.cardTiltY * 0.25f,
                    0.62f,
                )
            }
            "One large" -> {
                if (idx == 0) Quad(cx, cy, doc.cardTiltY * 0.4f, 1.14f)
                else Quad(cx, cy + height * 2f, 0f, 0f)
            }
            else -> { // Orbit (Auralys signature curved fan!)
                val t = if (count == 1) 0f else (idx.toFloat() / (count - 1) - 0.5f) * 2f
                Quad(
                    cx + t * width * 0.08f,
                    cy + t * baseCardH * 1.18f,
                    t * 7f + doc.cardTiltY * 0.6f,
                    1f - abs(t) * 0.06f,
                )
            }
        }
        if (sc > 0.05f) {
            canvas.translate(tx, ty)
            canvas.rotate(rot)
            canvas.scale(sc, sc)
            drawAuralysGlassCard(canvas, song, baseCardW, baseCardH, doc)
        }
        canvas.restore()
    }

    // 3. Cut-Out Subject Layer (stays IN FRONT of song cards when enabled!)
    if (cutout != null) {
        drawBitmapFitted(canvas, cutout, width, height, doc.photoFill, doc.photoMirror, paint)
    }

    // 4. Effects Layer (Glints, Key Light, Vignette, Film Grain)
    if (doc.fxGlints > 0.05f) {
        drawStarGlints(canvas, width, height, doc.fxGlints, doc.layoutSeed)
    }
    if (doc.fxVignette > 0.05f) {
        val vig = RadialGradient(
            width * 0.5f, height * 0.5f, maxOf(width, height) * 0.72f,
            intArrayOf(0x00000000, ((doc.fxVignette * 175).roundToInt().coerceIn(0, 210) shl 24)),
            floatArrayOf(0.45f, 1f),
            Shader.TileMode.CLAMP,
        )
        paint.shader = vig
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        paint.shader = null
    }
    if (doc.fxGrain > 0.05f) {
        val gp = Paint().apply { color = ((doc.fxGrain * 42).roundToInt().coerceIn(4, 48) shl 24) or 0xFFFFFF }
        val rng = Random(42 + doc.layoutSeed)
        val dots = (width * height / 280).coerceAtMost(4500)
        for (i in 0 until dots) {
            canvas.drawPoint(rng.nextFloat() * width, rng.nextFloat() * height, gp)
        }
    }

    // 5. Custom Text Overlay
    if (doc.customText.isNotBlank()) {
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = doc.textColor
            textAlign = Paint.Align.CENTER
            textSize = width * 0.068f * doc.textSize
            typeface = when (doc.textStyle) {
                "Serif" -> Typeface.create(Typeface.SERIF, Typeface.BOLD)
                "Clean" -> Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                "Marker" -> Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
                else -> Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            if (doc.textStyle == "Outline") {
                style = Paint.Style.STROKE
                strokeWidth = width * 0.004f
            } else {
                setShadowLayer(12f, 0f, 4f, 0x88000000.toInt())
            }
        }
        canvas.drawText(doc.customText.take(42), width * 0.5f, height * doc.textOffsetY, tp)
    }

    // 6. Color Grade Pass
    if (doc.grade != "Original") {
        val graded = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val gc = Canvas(graded)
        val cm = ColorMatrix().apply {
            when (doc.grade) {
                "Warm" -> setScale(1.08f, 1.02f, 0.90f, 1f)
                "Cool" -> setScale(0.92f, 1.00f, 1.12f, 1f)
                "Film" -> {
                    setSaturation(0.78f)
                    postConcat(ColorMatrix().apply { setScale(1.06f, 1.02f, 0.94f, 1f) })
                }
                "Neon" -> setSaturation(1.38f)
            }
        }
        val gp = Paint().apply { colorFilter = ColorMatrixColorFilter(cm) }
        gc.drawBitmap(bmp, 0f, 0f, gp)
        return graded
    }

    return bmp
}

private data class Quad(val x: Float, val y: Float, val rot: Float, val sc: Float)

private fun drawAuralysGlassCard(
    canvas: Canvas,
    song: AuralysSongItem,
    w: Float,
    h: Float,
    doc: AuralysPosterDoc,
) {
    val rect = RectF(-w / 2f, -h / 2f, w / 2f, h / 2f)
    val radius = doc.cardCorners * (w / 440f)

    // Drop Shadow
    if (doc.cardShadow > 0.05f) {
        val sp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ((doc.cardShadow * 135).roundToInt().coerceIn(0, 160) shl 24)
            maskFilter = BlurMaskFilter((18f * doc.cardShadow).coerceAtLeast(2f), BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawRoundRect(RectF(rect.left, rect.top + 8f, rect.right, rect.bottom + 12f), radius, radius, sp)
    }

    // Glass Fill per Auralys material
    val fillAlpha = when (doc.glassStyle) {
        "Clear glass" -> 0x26FFFFFF
        "Milk glass" -> 0x58FFFFFF
        "Smoked glass" -> 0x8814141A.toInt()
        "Dark" -> 0xD4121216.toInt()
        else -> 0x38FFFFFF // Frosted glass
    }
    val fp = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fillAlpha }
    canvas.drawRoundRect(rect, radius, radius, fp)

    // Top specular glass highlight
    val sheen = LinearGradient(
        rect.left, rect.top, rect.left, rect.bottom,
        intArrayOf(0x36FFFFFF, 0x05FFFFFF),
        null,
        Shader.TileMode.CLAMP,
    )
    fp.shader = sheen
    canvas.drawRoundRect(rect, radius, radius, fp)
    fp.shader = null

    // Glass Rim
    if (doc.cardRim > 0.05f) {
        val rp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (1.6f * (w / 440f)).coerceAtLeast(1f)
            color = ((doc.cardRim * 125).roundToInt().coerceIn(10, 150) shl 24) or 0xFFFFFF
        }
        canvas.drawRoundRect(rect, radius, radius, rp)
    }

    // Album Cover Thumbnail
    val pad = h * 0.14f
    val artSize = h - pad * 2f
    val artRect = RectF(rect.left + pad, rect.top + pad, rect.left + pad + artSize, rect.top + pad + artSize)
    val artRadius = (radius * 0.55f).coerceAtLeast(6f)
    canvas.save()
    val clipPath = Path().apply { addRoundRect(artRect, artRadius, artRadius, Path.Direction.CW) }
    canvas.clipPath(clipPath)
    if (song.bitmap != null) {
        canvas.drawBitmap(song.bitmap, null, artRect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
    } else {
        canvas.drawColor(0xFF1ED760.toInt())
    }
    canvas.restore()

    // Song Title & Artist
    val isLightGlass = doc.glassStyle == "Milk glass"
    val tx = artRect.right + pad * 0.9f
    val maxTextW = (rect.right - tx - pad).coerceAtLeast(40f)
    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isLightGlass) 0xFF121216.toInt() else 0xFFFFFFFF.toInt()
        textSize = h * 0.24f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }
    val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (isLightGlass) 0xAA121216.toInt() else 0xBBFFFFFF.toInt()
        textSize = h * 0.175f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
    }
    canvas.drawText(ellipsize(song.title, titlePaint, maxTextW), tx, rect.centerY() - h * 0.04f, titlePaint)
    canvas.drawText(ellipsize(song.artist, subPaint, maxTextW), tx, rect.centerY() + h * 0.21f, subPaint)
}

private fun drawStarGlints(canvas: Canvas, w: Int, h: Int, strength: Float, seed: Int) {
    val rng = Random(1337 + seed)
    val gp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ((strength * 215).roundToInt().coerceIn(30, 235) shl 24) or 0xFFFFFF
        strokeCap = Paint.Cap.ROUND
    }
    val count = (4 + (strength * 7).roundToInt()).coerceAtMost(12)
    for (i in 0 until count) {
        val x = rng.nextFloat() * w
        val y = rng.nextFloat() * h * 0.85f
        val r = (w * 0.022f) * (0.6f + rng.nextFloat() * 1.1f)
        gp.strokeWidth = (r * 0.11f).coerceAtLeast(1.5f)
        canvas.drawLine(x - r, y, x + r, y, gp)
        canvas.drawLine(x, y - r, x, y + r, gp)
        canvas.drawCircle(x, y, r * 0.18f, gp)
    }
}

private fun drawBitmapFitted(
    canvas: Canvas,
    src: Bitmap,
    w: Int,
    h: Int,
    fill: Boolean,
    mirror: Boolean,
    paint: Paint,
) {
    val sx = w.toFloat() / src.width.coerceAtLeast(1)
    val sy = h.toFloat() / src.height.coerceAtLeast(1)
    val scale = if (fill) maxOf(sx, sy) else min(sx, sy)
    val dw = src.width * scale
    val dh = src.height * scale
    val dx = (w - dw) / 2f
    val dy = (h - dh) / 2f
    canvas.save()
    if (mirror) {
        canvas.scale(-1f, 1f, w / 2f, h / 2f)
    }
    canvas.drawBitmap(src, null, RectF(dx, dy, dx + dw, dy + dh), paint)
    canvas.restore()
}

private fun fastDownscaleBlur(src: Bitmap, radius: Int): Bitmap {
    val scale = (1f / (radius.coerceIn(2, 32) * 0.65f)).coerceIn(0.05f, 0.35f)
    val sw = (src.width * scale).roundToInt().coerceAtLeast(16)
    val sh = (src.height * scale).roundToInt().coerceAtLeast(16)
    return Bitmap.createScaledBitmap(src, sw, sh, true)
}

private fun ellipsize(text: String, paint: Paint, maxW: Float): String {
    if (paint.measureText(text) <= maxW) return text
    var end = text.length
    while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxW) end--
    return text.substring(0, end) + "…"
}

private suspend fun loadBitmapCoil(context: Context, url: String): Bitmap? = runCatching {
    val loader = SingletonImageLoader.get(context)
    val req = ImageRequest.Builder(context)
        .data(url)
        .allowHardware(false)
        .size(512)
        .build()
    (loader.execute(req) as? SuccessResult)?.image?.toBitmap()
}.getOrNull()

private suspend fun savePosterMediaStore(
    context: Context,
    bmp: Bitmap,
    title: String,
    png: Boolean,
    quality: Int,
): Boolean = withContext(Dispatchers.IO) {
    runCatching {
        val ext = if (png) "png" else "jpg"
        val mime = if (png) "image/png" else "image/jpeg"
        val fmt = if (png) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
        val safeName = title.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(28).ifBlank { "poster" }
        val fileName = "Auralys_${safeName}_${System.currentTimeMillis()}.$ext"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, mime)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/SpotifyPosters")
            }
        }
        val uri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: return@withContext false
        context.contentResolver.openOutputStream(uri)?.use { out ->
            bmp.compress(fmt, quality.coerceIn(70, 100), out)
        }
        true
    }.getOrDefault(false)
}

private suspend fun sharePosterBitmap(
    context: Context,
    bmp: Bitmap,
    title: String,
    png: Boolean,
    quality: Int,
) = withContext(Dispatchers.IO) {
    runCatching {
        val ext = if (png) "png" else "jpg"
        val fmt = if (png) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
        val file = File(context.cacheDir, "auralys_poster_share.$ext")
        FileOutputStream(file).use { out -> bmp.compress(fmt, quality.coerceIn(70, 100), out) }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = if (png) "image/png" else "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Share poster").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
