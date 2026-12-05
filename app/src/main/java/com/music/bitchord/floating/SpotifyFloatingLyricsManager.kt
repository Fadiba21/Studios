package com.music.bitchord.floating

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.music.bitchord.MainActivity
import com.music.bitchord.data.settings.SpotifyModPrefs
import com.music.bitchord.ui.SpotifyModState
import kotlin.math.abs

/**
 * Sleek, lightweight, animated Floating Lyrics pill with 5 selectable themes.
 * - Smooth slide-up + fade-in transition whenever the active lyric line changes
 * - Draggable anywhere on screen (persists X/Y position)
 * - Tap = Play/Pause, Long-press = Open Spotify
 */
object SpotifyFloatingLyricsManager {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val animInterpolator = DecelerateInterpolator(1.8f)

    private var windowManager: WindowManager? = null
    private var rootView: LinearLayout? = null
    private var accentDot: View? = null
    private var lyricText: TextView? = null
    private var subText: TextView? = null
    private var closeBtn: TextView? = null
    private var params: WindowManager.LayoutParams? = null
    private var onPlayPauseCallback: (() -> Unit)? = null
    private var appContext: Context? = null
    private var lastAnimatedLyric: String = ""
    private var lastAppliedThemeKey: String = ""

    data class FloatingTheme(
        val id: String,
        val label: String,
        val bgColor: Int,
        val strokeColor: Int,
        val primaryText: Int,
        val secondaryText: Int,
        val dotColor: Int,
    )

    val themes: List<FloatingTheme> = listOf(
        FloatingTheme(
            id = "GLASS_DARK",
            label = "Glass Dark",
            bgColor = Color.rgb(18, 18, 22),
            strokeColor = Color.argb(64, 255, 255, 255),
            primaryText = Color.WHITE,
            secondaryText = Color.argb(175, 255, 255, 255),
            dotColor = Color.rgb(30, 215, 96),
        ),
        FloatingTheme(
            id = "AMOLED",
            label = "AMOLED",
            bgColor = Color.rgb(0, 0, 0),
            strokeColor = Color.argb(48, 255, 255, 255),
            primaryText = Color.WHITE,
            secondaryText = Color.argb(150, 220, 220, 220),
            dotColor = Color.WHITE,
        ),
        FloatingTheme(
            id = "SPOTIFY_NEON",
            label = "Spotify Neon",
            bgColor = Color.rgb(8, 26, 15),
            strokeColor = Color.argb(170, 30, 215, 96),
            primaryText = Color.rgb(235, 255, 242),
            secondaryText = Color.rgb(30, 215, 96),
            dotColor = Color.rgb(30, 215, 96),
        ),
        FloatingTheme(
            id = "FROSTED_LIGHT",
            label = "Frosted Light",
            bgColor = Color.rgb(245, 245, 248),
            strokeColor = Color.argb(45, 0, 0, 0),
            primaryText = Color.rgb(18, 18, 22),
            secondaryText = Color.argb(160, 20, 20, 28),
            dotColor = Color.rgb(22, 163, 74),
        ),
        FloatingTheme(
            id = "WARM_SUNSET",
            label = "Warm Sunset",
            bgColor = Color.rgb(42, 22, 16),
            strokeColor = Color.argb(130, 255, 180, 110),
            primaryText = Color.rgb(255, 244, 230),
            secondaryText = Color.argb(190, 255, 200, 150),
            dotColor = Color.rgb(255, 168, 76),
        ),
    )

    private fun currentTheme(): FloatingTheme {
        val id = SpotifyModState.floatingLyricsTheme.value
        return themes.firstOrNull { it.id == id } ?: themes.first()
    }

    fun canDrawOverlays(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(context)

    fun requestOverlayPermission(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(context)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}"),
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(intent) }
        }
    }

    fun attachPlayPauseHandler(handler: () -> Unit) {
        onPlayPauseCallback = handler
    }

    fun syncState(context: Context) {
        appContext = context.applicationContext
        mainHandler.post {
            if (SpotifyModState.floatingLyricsEnabled.value && canDrawOverlays(context)) {
                show(context)
            } else {
                hide()
            }
            if (SpotifyModState.dynamicIslandLyricsEnabled.value) {
                XiaomiHyperIslandLyrics.update(
                    context = context,
                    lyricLine = SpotifyModState.floatingCurrentLine.value,
                    title = SpotifyModState.floatingSongTitle.value,
                    artist = SpotifyModState.floatingSongArtist.value,
                    isPlaying = SpotifyModState.floatingIsPlaying.value,
                    positionMs = SpotifyModState.livePositionReader?.invoke() ?: 0L,
                    durationMs = SpotifyModState.floatingDurationMs.value,
                )
            } else {
                XiaomiHyperIslandLyrics.cancel(context)
            }
            updateContent()
        }
    }

    fun updateContent() {
        mainHandler.post {
            val lt = lyricText ?: return@post
            val st = subText ?: return@post
            val root = rootView ?: return@post
            val dot = accentDot
            val close = closeBtn

            val line = SpotifyModState.floatingCurrentLine.value.trim()
            val title = SpotifyModState.floatingSongTitle.value.trim()
            val artist = SpotifyModState.floatingSongArtist.value.trim()
            val playing = SpotifyModState.floatingIsPlaying.value

            val primary = when {
                line.isNotEmpty() -> line
                title.isNotEmpty() -> title
                else -> "Spotify • Floating Lyrics"
            }
            val secondary = when {
                title.isNotEmpty() && artist.isNotEmpty() -> "${if (playing) "●" else "❚❚"} $title · $artist"
                title.isNotEmpty() -> "${if (playing) "●" else "❚❚"} $title"
                else -> "Tap play/pause · Tahan buka"
            }

            if (primary != lastAnimatedLyric) {
                lastAnimatedLyric = primary
                lt.animate().cancel()
                lt.alpha = 0f
                lt.translationY = dp(root.context, 8f)
                lt.text = primary
                lt.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setDuration(220L)
                    .setInterpolator(animInterpolator)
                    .start()
            }
            lt.setTextSize(TypedValue.COMPLEX_UNIT_SP, SpotifyModState.floatingLyricsFontSizeSp.value)
            st.text = secondary

            val theme = currentTheme()
            val opacity = SpotifyModState.floatingLyricsOpacity.value.coerceIn(0.40f, 1.0f)
            val styleKey = "${theme.id}|${(opacity * 100).toInt()}"
            if (styleKey != lastAppliedThemeKey) {
                lastAppliedThemeKey = styleKey
                val alphaInt = (opacity * 255).toInt()
                val bg = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dp(root.context, 24f)
                    setColor(
                        Color.argb(
                            alphaInt,
                            Color.red(theme.bgColor),
                            Color.green(theme.bgColor),
                            Color.blue(theme.bgColor),
                        ),
                    )
                    setStroke(dp(root.context, 1f).toInt().coerceAtLeast(1), theme.strokeColor)
                }
                root.background = bg
                lt.setTextColor(theme.primaryText)
                st.setTextColor(theme.secondaryText)
                close?.setTextColor(theme.secondaryText)
                dot?.background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(theme.dotColor)
                }
            }
        }
    }

    fun show(context: Context) {
        if (!canDrawOverlays(context)) return
        if (rootView != null) {
            updateContent()
            return
        }
        val appCtx = context.applicationContext
        appContext = appCtx
        val wm = appCtx.getSystemService(Context.WINDOW_SERVICE) as? WindowManager ?: return
        windowManager = wm
        lastAppliedThemeKey = ""
        lastAnimatedLyric = ""

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = SpotifyModState.floatingLyricsPosX.value
            y = SpotifyModState.floatingLyricsPosY.value
        }
        params = lp

        val container = LinearLayout(appCtx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(appCtx, 13f).toInt(), dp(appCtx, 8f).toInt(), dp(appCtx, 10f).toInt(), dp(appCtx, 8f).toInt())
            elevation = dp(appCtx, 8f)
            alpha = 0f
            scaleX = 0.92f
            scaleY = 0.92f
        }

        val dotSize = dp(appCtx, 7f).toInt()
        val dot = View(appCtx).apply {
            layoutParams = LinearLayout.LayoutParams(dotSize, dotSize).apply {
                marginEnd = dp(appCtx, 9f).toInt()
            }
        }

        val textCol = LinearLayout(appCtx).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = dp(appCtx, 8f).toInt()
            }
        }

        val maxW = (appCtx.resources.displayMetrics.widthPixels * 0.72f).toInt()
        val lView = TextView(appCtx).apply {
            setTypeface(Typeface.DEFAULT_BOLD)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, SpotifyModState.floatingLyricsFontSizeSp.value)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
            maxWidth = maxW
        }

        val sView = TextView(appCtx).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            maxWidth = maxW
            setPadding(0, dp(appCtx, 1f).toInt(), 0, 0)
        }

        textCol.addView(lView)
        textCol.addView(sView)

        val cBtn = TextView(appCtx).apply {
            text = "✕"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
            setPadding(dp(appCtx, 6f).toInt(), dp(appCtx, 4f).toInt(), dp(appCtx, 4f).toInt(), dp(appCtx, 4f).toInt())
            setOnClickListener {
                SpotifyModState.floatingLyricsEnabled.value = false
                SpotifyModPrefs.saveAll()
                hide()
            }
        }

        container.addView(dot)
        container.addView(textCol)
        container.addView(cBtn)

        var startX = 0
        var startY = 0
        var touchX = 0f
        var touchY = 0f
        var moved = false
        var downTime = 0L

        container.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    startX = lp.x
                    startY = lp.y
                    touchX = event.rawX
                    touchY = event.rawY
                    moved = false
                    downTime = System.currentTimeMillis()
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - touchX).toInt()
                    val dy = (event.rawY - touchY).toInt()
                    if (abs(dx) > 10 || abs(dy) > 10) moved = true
                    lp.x = startX + dx
                    lp.y = startY + dy
                    runCatching { wm.updateViewLayout(container, lp) }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (moved) {
                        SpotifyModState.floatingLyricsPosX.value = lp.x
                        SpotifyModState.floatingLyricsPosY.value = lp.y
                        SpotifyModPrefs.saveAll()
                    } else {
                        val held = System.currentTimeMillis() - downTime
                        if (held > 480L) {
                            val open = Intent(appCtx, MainActivity::class.java).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                            }
                            runCatching { appCtx.startActivity(open) }
                        } else {
                            onPlayPauseCallback?.invoke() ?: run {
                                Toast.makeText(appCtx, "Spotify Floating Lyrics", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    true
                }
                else -> false
            }
        }

        runCatching {
            wm.addView(container, lp)
            rootView = container
            accentDot = dot
            lyricText = lView
            subText = sView
            closeBtn = cBtn
            updateContent()
            container.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(240L)
                .setInterpolator(animInterpolator)
                .start()
        }
    }

    fun hide() {
        mainHandler.post {
            val v = rootView ?: return@post
            rootView = null
            accentDot = null
            lyricText = null
            subText = null
            closeBtn = null
            lastAppliedThemeKey = ""
            lastAnimatedLyric = ""
            runCatching { windowManager?.removeViewImmediate(v) }
        }
    }

    private fun dp(context: Context, value: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, context.resources.displayMetrics)
}
