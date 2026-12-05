package com.music.bitchord.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.music.bitchord.R
import kotlinx.coroutines.launch

/**
 * Simple, Pure-Monochrome, Zero-Outline macOS Dark Rounded Window About Screen:
 * - Soft blurred monochrome photo backdrop + live accelerometer tilt & scroll parallax
 * - Minimalist macOS Dark Rounded Window (no borders/outlines) showcasing Diba's photo
 * - Monochrome Telegram link card (@Fadiba21 -> https://t.me/Fadiba21)
 * - Smooth iOS-style container morph enter & exit animation
 */
@Composable
fun SpotifyAboutOverlay(
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    val enter = remember { Animatable(0f) }

    fun dismissSmooth() {
        scope.launch {
            enter.animateTo(0f, tween(240, easing = FastOutSlowInEasing))
            onDismiss()
        }
    }

    BackHandler { dismissSmooth() }

    var tiltX by remember { mutableFloatStateOf(0f) }
    var tiltY by remember { mutableFloatStateOf(0f) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(e: SensorEvent) {
                val nx = (e.values[0] / 9.81f).coerceIn(-1f, 1f)
                val ny = (e.values[1] / 9.81f - 0.5f).coerceIn(-1f, 1f)
                tiltX += (nx - tiltX) * 0.12f
                tiltY += (ny - tiltY) * 0.12f
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        if (sensor != null) {
            sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose { sm?.unregisterListener(listener) }
    }

    LaunchedEffect(Unit) {
        enter.animateTo(1f, spring(dampingRatio = 0.82f, stiffness = 320f))
    }

    val backdropBlur = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AndroidRenderEffect
                .createBlurEffect(48f, 48f, Shader.TileMode.CLAMP)
                .asComposeRenderEffect()
        } else {
            null
        }
    }

    val p = enter.value.coerceIn(0f, 1f)
    val morphCorner = ((1f - p) * 38f).dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                val sc = 0.86f + 0.14f * p
                scaleX = sc
                scaleY = sc
                alpha = p
                clip = p < 0.995f
                shape = RoundedCornerShape(morphCorner)
            }
            .background(Color(0xFF080809)),
    ) {
        // Soft blurred ambient photo backdrop with live parallax
        Image(
            painter = painterResource(id = R.drawable.about_diba_photo),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = 1.24f
                    scaleY = 1.24f
                    translationX = tiltX * 24f
                    translationY = tiltY * 20f - scrollState.value * 0.16f
                    renderEffect = backdropBlur
                    alpha = 0.34f * p
                },
        )

        // Pure monochrome dark vignette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF0A0A0C).copy(alpha = 0.65f),
                            Color(0xFF080809).copy(alpha = 0.82f),
                            Color(0xFF050506).copy(alpha = 0.96f),
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 22.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Simple Monochrome Top Bar (no outlines)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "About",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.10f))
                        .clickable { dismissSmooth() }
                        .padding(horizontal = 15.dp, vertical = 7.dp),
                ) {
                    Text("Tutup", fontSize = 13.sp, fontWeight = FontWeight.Medium, color = Color.White.copy(alpha = 0.90f))
                }
            }

            Spacer(Modifier.height(24.dp))

            // Simple Monochrome macOS Dark Rounded Window (ZERO outlines/borders)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        rotationY = -tiltX * 5.0f
                        rotationX = tiltY * 4.0f
                        cameraDistance = 16f * density
                    }
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFF161618).copy(alpha = 0.94f)),
            ) {
                // Minimalist Monochrome macOS Titlebar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E1E21).copy(alpha = 0.95f))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            Modifier
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.72f))
                                .clickable { dismissSmooth() },
                        )
                        Box(Modifier.size(11.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.42f)))
                        Box(Modifier.size(11.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.22f)))
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = "Fadiba21",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.62f),
                    )
                }

                // Photo with smooth inner tilt + scroll parallax
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF0E0E10)),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.about_diba_photo),
                        contentDescription = "Fadiba21",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = 1.09f
                                scaleY = 1.09f
                                translationX = -tiltX * 16f
                                translationY = -tiltY * 14f + scrollState.value * 0.14f
                            },
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Spotify BitChord Studio",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                    )
                    Text(
                        text = "Custom Build",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(alpha = 0.52f),
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Simple Monochrome Telegram Card (ZERO outlines/borders)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFF161618).copy(alpha = 0.94f))
                    .clickable {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/Fadiba21")).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        runCatching { context.startActivity(intent) }
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF28282C)),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.size(20.dp)) {
                        val w = size.width
                        val h = size.height
                        val plane = Path().apply {
                            moveTo(w * 0.92f, h * 0.14f)
                            lineTo(w * 0.08f, h * 0.48f)
                            lineTo(w * 0.34f, h * 0.58f)
                            lineTo(w * 0.78f, h * 0.28f)
                            lineTo(w * 0.44f, h * 0.64f)
                            lineTo(w * 0.74f, h * 0.86f)
                            close()
                        }
                        drawPath(plane, color = Color.White)
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Telegram",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                    )
                    Text(
                        text = "@Fadiba21",
                        fontSize = 13.sp,
                        color = Color.White.copy(alpha = 0.58f),
                        fontWeight = FontWeight.Normal,
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.48f),
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(Modifier.height(36.dp))
        }
    }
}
