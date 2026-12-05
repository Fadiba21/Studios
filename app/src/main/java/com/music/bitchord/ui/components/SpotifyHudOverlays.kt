package com.music.bitchord.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.BluetoothAudio
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Tag
import com.music.bitchord.ui.UpdatePopupEvent
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Earbuds
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.lerp as lerpDp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.R
import com.music.bitchord.playback.AudioRouting
import com.music.bitchord.ui.BtConnectBanner
import com.music.bitchord.ui.SpotifyModState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Crisp Mochy-style Home Top-Left Header rendered ABOVE TopFadeBlur so
 * neither the Spotify mark nor the "Home" title is ever blurred by BitChord's progressive top blur.
 */
@Composable
fun CrispHomeLogoHeader(modifier: Modifier = Modifier) {
    val homeScrolled by SpotifyModState.homeScrolled.collectAsStateWithLifecycle()
    val splashLanded by SpotifyModState.splashLanded.collectAsStateWithLifecycle()
    val pullProg by SpotifyModState.searchPullProgress.collectAsStateWithLifecycle()
    val topBarProgress by animateFloatAsState(
        targetValue = if (homeScrolled) 1f else 0f,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "crispHomeTopBarMorph",
    )
    Box(
        modifier = modifier
            .statusBarsPadding()
            .padding(start = 18.dp, top = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        val logoBlurDp = (topBarProgress * 12f).dp
        Icon(
            painter = painterResource(id = R.drawable.ic_spotify_mark),
            contentDescription = "Spotify",
            tint = Color.White,
            modifier = Modifier
                .size(42.dp)
                .onGloballyPositioned { coords ->
                    val r = coords.boundsInRoot()
                    if (r.width > 0f && r.height > 0f) {
                        SpotifyModState.homeLogoBounds.value =
                            floatArrayOf(r.left, r.top, r.right, r.bottom)
                    }
                }
                .then(if (logoBlurDp > 0.3.dp) Modifier.blur(logoBlurDp) else Modifier)
                .graphicsLayer {
                    val baseAlpha = if (splashLanded) 1f else 0f
                    alpha = baseAlpha * (1f - topBarProgress) * (1f - (pullProg * 0.45f).coerceIn(0f, 0.7f))
                    val scale = 1f - topBarProgress * 0.25f
                    scaleX = scale
                    scaleY = scale
                    translationY = -topBarProgress * 8f
                    transformOrigin = TransformOrigin(0f, 0.5f)
                },
        )
        if (topBarProgress > 0.01f) {
            val homeBlurDp = ((1f - topBarProgress) * 12f).dp
            Text(
                text = "Home",
                fontWeight = FontWeight.Bold,
                fontSize = 30.sp,
                letterSpacing = (-0.04).em,
                color = Color.White,
                maxLines = 1,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        SpotifyModState.homeScrollToTopTrigger.value++
                    }
                    .padding(vertical = 2.dp, horizontal = 2.dp)
                    .then(if (homeBlurDp > 0.3.dp) Modifier.blur(homeBlurDp) else Modifier)
                    .graphicsLayer {
                        alpha = topBarProgress
                        val sc = 0.90f + 0.10f * topBarProgress
                        scaleX = sc
                        scaleY = sc
                        translationY = (1f - topBarProgress) * 10f
                        transformOrigin = TransformOrigin(0f, 0.5f)
                    },
            )
        }
    }
}

private val AppleOutEasing = CubicBezierEasing(0.32f, 0f, 0.18f, 1f)
private val AppleInEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

private fun audioDeviceIcon(
    kind: AudioRouting.Kind,
    form: AudioRouting.Form,
    volumeFraction: Float = 0.7f,
): ImageVector = when (kind) {
    AudioRouting.Kind.BLUETOOTH -> when (form) {
        AudioRouting.Form.BUDS -> Icons.Rounded.Earbuds
        AudioRouting.Form.HEADPHONES -> Icons.Rounded.Headphones
        AudioRouting.Form.SPEAKER -> Icons.Rounded.Speaker
        AudioRouting.Form.CAR -> Icons.Rounded.DirectionsCar
        AudioRouting.Form.UNKNOWN -> Icons.Rounded.BluetoothAudio
    }
    AudioRouting.Kind.WIRED -> Icons.Rounded.Headphones
    AudioRouting.Kind.USB -> Icons.Rounded.Usb
    AudioRouting.Kind.HDMI -> Icons.Rounded.Speaker
    else -> when {
        volumeFraction <= 0.01f -> Icons.AutoMirrored.Rounded.VolumeOff
        volumeFraction < 0.5f -> Icons.AutoMirrored.Rounded.VolumeDown
        else -> Icons.AutoMirrored.Rounded.VolumeUp
    }
}

private fun iconForFormString(form: String, isDisconnected: Boolean): ImageVector {
    if (isDisconnected) return Icons.Rounded.BluetoothDisabled
    return when (form) {
        "BUDS" -> Icons.Rounded.Earbuds
        "HEADPHONES", "WIRED" -> Icons.Rounded.Headphones
        "SPEAKER" -> Icons.Rounded.Speaker
        "CAR" -> Icons.Rounded.DirectionsCar
        "USB" -> Icons.Rounded.Usb
        "PHONE" -> Icons.AutoMirrored.Rounded.VolumeUp
        else -> Icons.Rounded.BluetoothAudio
    }
}

/**
 * Unified iOS 26 / macOS Liquid Glass Punch-Hole Pill for:
 * 1. Volume Control (triggered from hardware keys OR Bluetooth AVRCP volume controls, with clickable output switcher)
 * 2. Bluetooth Audio Connected Popup (3.5s idle, iOS Duo circular white battery ring animating 0 -> level around device icon)
 * 3. Bluetooth Audio Disconnected Popup (3.5s idle, crisp white BluetoothDisabled icon)
 */
@Composable
fun MacOsVolumeHudOverlay(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }
    val selectedRouteId by AudioRouting.selectedId.collectAsStateWithLifecycle()
    val liveBtBattery by SpotifyModState.activeBtBatteryPct.collectAsStateWithLifecycle()

    val openAnim = remember { Animatable(0f) }
    val nudgeAnim = remember { Animatable(0f) }
    val iconPop = remember { Animatable(1f) }
    val batteryRingAnim = remember { Animatable(0f) }

    var visible by remember { mutableStateOf(false) }
    var isDragging by remember { mutableStateOf(false) }
    var dragPing by remember { mutableIntStateOf(0) }
    var eventSeq by remember { mutableIntStateOf(0) }
    var pressCount by remember { mutableIntStateOf(0) }
    var targetVol by remember { mutableFloatStateOf(0.5f) }
    var activeBanner by remember { mutableStateOf<BtConnectBanner?>(null) }
    var activeUpdate by remember { mutableStateOf<UpdatePopupEvent?>(null) }

    val btPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { _ ->
        eventSeq++
    }

    val activeDevice = remember(selectedRouteId, eventSeq, visible) {
        audioManager?.let { am -> AudioRouting.outputs(am).firstOrNull { it.isActive } }
    }

    LaunchedEffect(visible) {
        SpotifyModState.volumeHudVisible.value = visible
    }

    // Animate iOS circular battery ring smoothly from 0 -> level for BOTH BT Connect Pill AND Volume Pill (including delayed Android battery arrival!)
    val effectiveBatteryPct = when {
        liveBtBattery in 0..100 -> liveBtBattery
        activeBanner != null && activeBanner!!.batteryPct in 0..100 -> activeBanner!!.batteryPct
        else -> -1
    }
    LaunchedEffect(visible, activeBanner?.timestampMs, effectiveBatteryPct) {
        val isBtActive = (activeBanner != null && !activeBanner!!.isDisconnected) ||
            (activeBanner == null && activeDevice?.kind == AudioRouting.Kind.BLUETOOTH)
        if (visible && isBtActive && effectiveBatteryPct in 0..100) {
            if (batteryRingAnim.value < 0.01f) {
                delay(100L)
            }
            batteryRingAnim.animateTo(
                targetValue = (effectiveBatteryPct / 100f).coerceIn(0f, 1f),
                animationSpec = tween(durationMillis = 680, easing = AppleInEasing),
            )
        } else if (!visible) {
            batteryRingAnim.snapTo(0f)
        }
    }

    val showingUpdate = activeUpdate != null
    val showingBanner = activeBanner != null || showingUpdate
    val slimMode = !showingBanner && pressCount >= 2 && !isDragging

    val smoothVol by animateFloatAsState(
        targetValue = targetVol,
        animationSpec = spring(dampingRatio = 0.86f, stiffness = 360f),
        label = "macOsVolFill",
    )
    val stageWidth by animateDpAsState(
        targetValue = when {
            showingBanner -> 248.dp
            slimMode -> 164.dp
            else -> 218.dp
        },
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 290f),
        label = "volStageW",
    )
    val stageHeight by animateDpAsState(
        targetValue = when {
            showingBanner -> 50.dp
            slimMode -> 25.dp
            else -> 42.dp
        },
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 290f),
        label = "volStageH",
    )
    val iconPresence by animateFloatAsState(
        targetValue = if (slimMode) 0f else 1f,
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        label = "volIconPresence",
    )

    fun applyTouchVolume(fraction: Float) {
        val clamped = fraction.coerceIn(0f, 1f)
        targetVol = clamped
        val am = audioManager ?: return
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val idx = (clamped * max).roundToInt().coerceIn(0, max)
        SpotifyModState.lastInternalVolumeChangeMs = System.currentTimeMillis()
        am.setStreamVolume(AudioManager.STREAM_MUSIC, idx, 0)
        dragPing++
    }

    fun switchAudioOutput() {
        val am = audioManager ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED
        ) {
            btPermLauncher.launch(Manifest.permission.BLUETOOTH_CONNECT)
        }
        val outputs = AudioRouting.outputs(am)
        if (outputs.size < 2) {
            val curName = outputs.firstOrNull()?.name?.ifBlank { "Phone Speaker" } ?: "Phone Speaker"
            activeBanner = BtConnectBanner(
                deviceName = curName,
                form = outputs.firstOrNull()?.let {
                    if (it.kind == AudioRouting.Kind.BLUETOOTH) it.form.name else it.kind.name
                } ?: "PHONE",
                subtitle = "Connected",
            )
            eventSeq++
            return
        }
        val currentIdx = outputs.indexOfFirst { it.isActive }.coerceAtLeast(0)
        val next = outputs[(currentIdx + 1) % outputs.size]
        AudioRouting.select(next.id)
        val label = next.name.ifBlank {
            when (next.kind) {
                AudioRouting.Kind.PHONE -> "Phone Speaker"
                AudioRouting.Kind.BLUETOOTH -> "Bluetooth Audio"
                AudioRouting.Kind.WIRED -> "Wired Headphones"
                AudioRouting.Kind.USB -> "USB Audio"
                else -> "Audio Output"
            }
        }
        val formStr = if (next.kind == AudioRouting.Kind.BLUETOOTH) next.form.name else next.kind.name
        activeBanner = BtConnectBanner(
            deviceName = label,
            form = formStr,
            subtitle = "Connected to $label",
            batteryPct = if (next.kind == AudioRouting.Kind.BLUETOOTH) readConnectedBtBattery(context, label) else -1,
        )
        pressCount = 1
        eventSeq++
    }

    // Collector 1: Hardware volume keys OR Bluetooth AVRCP volume changes
    LaunchedEffect(Unit) {
        SpotifyModState.volumeHudEvent.collect { ev ->
            val (fraction, dir, ts) = ev
            if (System.currentTimeMillis() - ts > 450L) return@collect
            activeBanner = null
            targetVol = fraction.coerceIn(0f, 1f)
            eventSeq++
            if (!visible) {
                pressCount = 1
                visible = true
            } else {
                pressCount = (pressCount + 1).coerceAtMost(10)
            }

            launch {
                nudgeAnim.animateTo(
                    targetValue = dir * 2.0f,
                    animationSpec = tween(durationMillis = 100, easing = AppleInEasing),
                )
                nudgeAnim.animateTo(
                    targetValue = 0f,
                    animationSpec = spring(dampingRatio = 0.80f, stiffness = 240f),
                )
            }
            launch {
                iconPop.snapTo(1.12f)
                iconPop.animateTo(1f, spring(dampingRatio = 0.70f, stiffness = 300f))
            }
            launch {
                openAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.80f, stiffness = 240f),
                )
            }
        }
    }

    // Collector 2: Bluetooth Audio Connected / Disconnected popup (3.5s idle)
    LaunchedEffect(Unit) {
        SpotifyModState.btConnectEvent.collect { banner ->
            if (System.currentTimeMillis() - banner.timestampMs > 2500L) return@collect
            activeUpdate = null
            activeBanner = banner
            pressCount = 1
            visible = true
            eventSeq++
            launch {
                iconPop.snapTo(1.15f)
                iconPop.animateTo(1f, spring(dampingRatio = 0.70f, stiffness = 280f))
            }
            launch {
                openAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 235f),
                )
            }
        }
    }

    // Collector 3: GitHub Releases Update Notification Pill (5s idle, Download icon + # Update button)
    LaunchedEffect(Unit) {
        SpotifyModState.updatePopupEvents.collect { upd ->
            activeBanner = null
            activeUpdate = upd
            pressCount = 1
            visible = true
            eventSeq++
            launch {
                iconPop.snapTo(1.16f)
                iconPop.animateTo(1f, spring(dampingRatio = 0.70f, stiffness = 280f))
            }
            launch {
                openAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.78f, stiffness = 235f),
                )
            }
        }
    }

    // Auto-hide timer: 5 seconds for Update Pill, 3.5 seconds for BT Connect/Disconnect banners, 1.9 seconds for Volume Pill
    LaunchedEffect(eventSeq, dragPing, isDragging, visible, showingBanner, showingUpdate) {
        if (!visible || isDragging) return@LaunchedEffect
        val hideMs = when {
            showingUpdate -> 5000L
            showingBanner -> 3500L
            else -> 1900L
        }
        delay(hideMs)
        openAnim.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 340, easing = AppleOutEasing),
        )
        visible = false
        activeBanner = null
        activeUpdate = null
        pressCount = 0
    }

    if (!visible) return

    val p = openAnim.value.coerceIn(0f, 1.15f)
    val pClamped = p.coerceIn(0f, 1f)
    val pillW = lerpDp(32.dp, stageWidth, pClamped)
    val pillH = lerpDp(32.dp, stageHeight, pClamped)
    val yOffsetDp = lerpDp(6.dp, 48.dp, pClamped)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = yOffsetDp)
            .graphicsLayer {
                translationX = nudgeAnim.value.dp.toPx()
                val sc = 0.68f + 0.32f * p
                scaleX = sc
                scaleY = sc
                alpha = AppleInEasing.transform(pClamped)
            },
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .width(pillW)
                .height(pillH)
                .then(
                    if (isGlassSupported()) {
                        Modifier
                            .liquidGlass(
                                shape = CircleShape,
                                surfaceTint = Color.White.copy(alpha = 0.11f),
                            )
                            .border(0.65.dp, Color.White.copy(alpha = 0.24f), CircleShape)
                    } else {
                        Modifier
                            .clip(CircleShape)
                            .background(Color(0xFF282A30).copy(alpha = 0.62f))
                            .border(0.65.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                    },
                )
                .then(
                    if (!showingBanner) {
                        Modifier
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    if (size.width > 0 && offset.x > 42.dp.toPx()) {
                                        applyTouchVolume(offset.x / size.width.toFloat())
                                    }
                                }
                            }
                            .pointerInput(Unit) {
                                detectHorizontalDragGestures(
                                    onDragStart = { isDragging = true },
                                    onDragEnd = { isDragging = false },
                                    onDragCancel = { isDragging = false },
                                    onHorizontalDrag = { change, _ ->
                                        change.consume()
                                        if (size.width > 0) {
                                            applyTouchVolume(change.position.x / size.width.toFloat())
                                        }
                                    },
                                )
                            }
                    } else if (showingUpdate) {
                        Modifier
                    } else {
                        Modifier.clickable {
                            if (activeBanner?.isDisconnected == false) switchAudioOutput()
                        }
                    },
                )
                .padding(horizontal = if (slimMode) 10.dp else 13.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (pClamped > 0.30f) {
                val contentAlpha = ((pClamped - 0.30f) / 0.70f).coerceIn(0f, 1f)
                if (activeUpdate != null) {
                    val upd = activeUpdate!!
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { alpha = contentAlpha },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = "Update available",
                            tint = Color.White,
                            modifier = Modifier
                                .size(21.dp)
                                .graphicsLayer {
                                    scaleX = iconPop.value
                                    scaleY = iconPop.value
                                },
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Update v${upd.version}",
                                color = Color.White,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "New Studios release",
                                color = Color.White.copy(alpha = 0.68f),
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.22f))
                                .border(0.6.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                                .clickable {
                                    runCatching {
                                        val intent = android.content.Intent(
                                            android.content.Intent.ACTION_VIEW,
                                            android.net.Uri.parse(upd.downloadUrl),
                                        ).addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                                        context.startActivity(intent)
                                    }
                                    activeUpdate = null
                                    visible = false
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tag,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp),
                            )
                            Text(
                                text = "Update",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                } else AnimatedContent(
                    targetState = activeBanner,
                    transitionSpec = {
                        (fadeIn(tween(220, easing = AppleInEasing)) +
                            scaleIn(spring(0.78f, 320f), initialScale = 0.90f)) togetherWith
                            (fadeOut(tween(150)) + scaleOut(tween(150), targetScale = 0.90f))
                    },
                    label = "pillModeMorph",
                ) { banner ->
                    if (banner != null) {
                        val hasBatteryRing = !banner.isDisconnected && effectiveBatteryPct in 0..100
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer { alpha = contentAlpha },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(11.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .graphicsLayer {
                                        scaleX = iconPop.value
                                        scaleY = iconPop.value
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (hasBatteryRing) {
                                    // iOS Duo Circular White Battery Ring (0-100% starting at top-center -90 deg, no % text!)
                                    val sweep = batteryRingAnim.value.coerceIn(0f, 1f) * 360f
                                    Canvas(modifier = Modifier.size(34.dp)) {
                                        val strokeW = 2.4.dp.toPx()
                                        val inset = strokeW / 2f
                                        val arcSize = Size(size.width - strokeW, size.height - strokeW)
                                        val topLeft = Offset(inset, inset)
                                        drawArc(
                                            color = Color.White.copy(alpha = 0.16f),
                                            startAngle = -90f,
                                            sweepAngle = 360f,
                                            useCenter = false,
                                            topLeft = topLeft,
                                            size = arcSize,
                                            style = Stroke(width = strokeW, cap = StrokeCap.Round),
                                        )
                                        if (sweep > 0.5f) {
                                            drawArc(
                                                color = Color.White,
                                                startAngle = -90f,
                                                sweepAngle = sweep,
                                                useCenter = false,
                                                topLeft = topLeft,
                                                size = arcSize,
                                                style = Stroke(width = strokeW, cap = StrokeCap.Round),
                                            )
                                        }
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = if (banner.isDisconnected) 0.10f else 0.14f)),
                                    )
                                }
                                Icon(
                                    imageVector = iconForFormString(banner.form, banner.isDisconnected),
                                    contentDescription = banner.deviceName,
                                    tint = if (banner.isDisconnected) Color.White.copy(alpha = 0.88f) else Color.White,
                                    modifier = Modifier.size(16.5.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = banner.deviceName,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = banner.subtitle,
                                    color = Color.White.copy(alpha = if (banner.isDisconnected) 0.62f else 0.74f),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer { alpha = contentAlpha },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(
                                if (iconPresence > 0.05f) (10f * iconPresence).dp else 0.dp,
                            ),
                        ) {
                            if (iconPresence > 0.05f) {
                                val devKind = activeDevice?.kind ?: AudioRouting.Kind.PHONE
                                val devForm = activeDevice?.form ?: AudioRouting.Form.UNKNOWN
                                val volTier = when {
                                    smoothVol <= 0.01f -> 0
                                    smoothVol < 0.5f -> 1
                                    else -> 2
                                }
                                val iconKey = "${devKind.name}_${devForm.name}_$volTier"
                                val showVolBtRing = devKind == AudioRouting.Kind.BLUETOOTH && effectiveBatteryPct in 0..100
                                Box(
                                    modifier = Modifier
                                        .size(((if (showVolBtRing) 30f else 24f) * iconPresence).dp)
                                        .clip(CircleShape)
                                        .clickable { switchAudioOutput() }
                                        .graphicsLayer {
                                            alpha = iconPresence
                                            val sc = iconPresence * iconPop.value
                                            scaleX = sc
                                            scaleY = sc
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (showVolBtRing) {
                                        val sweep = batteryRingAnim.value.coerceIn(0f, 1f) * 360f
                                        Canvas(modifier = Modifier.size(30.dp)) {
                                            val strokeW = 2.2.dp.toPx()
                                            val inset = strokeW / 2f
                                            val arcSize = Size(size.width - strokeW, size.height - strokeW)
                                            val topLeft = Offset(inset, inset)
                                            drawArc(
                                                color = Color.White.copy(alpha = 0.16f),
                                                startAngle = -90f,
                                                sweepAngle = 360f,
                                                useCenter = false,
                                                topLeft = topLeft,
                                                size = arcSize,
                                                style = Stroke(width = strokeW, cap = StrokeCap.Round),
                                            )
                                            if (sweep > 0.5f) {
                                                drawArc(
                                                    color = Color.White,
                                                    startAngle = -90f,
                                                    sweepAngle = sweep,
                                                    useCenter = false,
                                                    topLeft = topLeft,
                                                    size = arcSize,
                                                    style = Stroke(width = strokeW, cap = StrokeCap.Round),
                                                )
                                            }
                                        }
                                    }
                                    AnimatedContent(
                                        targetState = iconKey,
                                        transitionSpec = {
                                            (scaleIn(spring(0.70f, 380f), initialScale = 0.62f) +
                                                fadeIn(tween(170))) togetherWith
                                                (scaleOut(tween(130), targetScale = 0.62f) +
                                                    fadeOut(tween(110)))
                                        },
                                        label = "volOutputMorphIcon",
                                    ) {
                                        Icon(
                                            imageVector = audioDeviceIcon(devKind, devForm, smoothVol),
                                            contentDescription = "Switch Audio Output",
                                            tint = Color.White,
                                            modifier = Modifier.size(if (showVolBtRing) 15.dp else 19.dp),
                                        )
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(if (slimMode) 6.dp else 7.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.24f)),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(smoothVol.coerceIn(0f, 1f))
                                        .clip(CircleShape)
                                        .background(Color.White),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Reads the battery level (0..100, or -1 if unsupported/unavailable) of the connected Bluetooth device
 * using Android's standard BluetoothDevice.getBatteryLevel() API.
 */
@Suppress("MissingPermission", "DEPRECATION")
internal fun readConnectedBtBattery(context: Context, deviceName: String): Int {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED
    ) {
        return -1
    }
    return runCatching {
        val adapter = android.bluetooth.BluetoothAdapter.getDefaultAdapter() ?: return -1
        val bonded = adapter.bondedDevices ?: return -1
        val method = android.bluetooth.BluetoothDevice::class.java.getMethod("getBatteryLevel")
        // Prefer exact name match, otherwise first connected device with a valid battery reading
        val exact = bonded.firstOrNull { it.name.equals(deviceName, ignoreCase = true) }
        if (exact != null) {
            val lvl = (method.invoke(exact) as? Int) ?: -1
            if (lvl in 0..100) return lvl
        }
        for (dev in bonded) {
            val lvl = (method.invoke(dev) as? Int) ?: -1
            if (lvl in 0..100) return lvl
        }
        -1
    }.getOrDefault(-1)
}
