package com.music.bitchord.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.music.bitchord.data.settings.AppSettings

data class MaterialAccentPreset(
    val id: String,
    val label: String,
    val hex: String,
    val color: Color,
)

val MaterialAccentPresets: List<MaterialAccentPreset> = listOf(
    MaterialAccentPreset("iris", "Iris", "D0BCFF", Color(0xFFD0BCFF)),
    MaterialAccentPreset("ocean", "Ocean", "A8C7FA", Color(0xFFA8C7FA)),
    MaterialAccentPreset("teal", "Teal", "7AD8D1", Color(0xFF7AD8D1)),
    MaterialAccentPreset("sage", "Sage", "A6D39A", Color(0xFFA6D39A)),
    MaterialAccentPreset("amber", "Amber", "F2C97D", Color(0xFFF2C97D)),
    MaterialAccentPreset("coral", "Coral", "FFB4A2", Color(0xFFFFB4A2)),
    MaterialAccentPreset("rose", "Rose", "F2B8D0", Color(0xFFF2B8D0)),
    MaterialAccentPreset("crimson", "Crimson", "FFB3B8", Color(0xFFFFB3B8)),
)

enum class MaterialPaletteStyle(val key: String, val labelEn: String, val labelId: String) {
    TONAL("TONAL", "Tonal", "Tonal"),
    VIBRANT("VIBRANT", "Vibrant", "Cerah"),
    EXPRESSIVE("EXPRESSIVE", "Expressive", "Ekspresif");

    companion object {
        fun fromKey(key: String?): MaterialPaletteStyle =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: TONAL
    }
}

/**
 * Harmonious Material 3 Expressive dark tonal palette used on Android 8–11
 * (including Tinydroid) or when custom accent seed is selected.
 */
val MaterialYouFallbackDarkScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFFD0BCFF),
    onPrimary = Color(0xFF381E72),
    primaryContainer = Color(0xFF4F378B),
    onPrimaryContainer = Color(0xFFEADDFF),
    inversePrimary = Color(0xFF6750A4),
    secondary = Color(0xFFCCC2DC),
    onSecondary = Color(0xFF332D41),
    secondaryContainer = Color(0xFF4A4458),
    onSecondaryContainer = Color(0xFFE8DEF8),
    tertiary = Color(0xFFEFB8C8),
    onTertiary = Color(0xFF492532),
    tertiaryContainer = Color(0xFF633B48),
    onTertiaryContainer = Color(0xFFFFD8E4),
    background = Color(0xFF141218),
    onBackground = Color(0xFFE6E0E9),
    surface = Color(0xFF141218),
    onSurface = Color(0xFFE6E0E9),
    surfaceVariant = Color(0xFF49454F),
    onSurfaceVariant = Color(0xFFCAC4D0),
    surfaceTint = Color(0xFFD0BCFF),
    inverseSurface = Color(0xFFE6E0E9),
    inverseOnSurface = Color(0xFF322F35),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
    outline = Color(0xFF938F99),
    outlineVariant = Color(0xFF49454F),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF3B383E),
    surfaceDim = Color(0xFF141218),
    surfaceContainerLowest = Color(0xFF0F0D13),
    surfaceContainerLow = Color(0xFF1D1B20),
    surfaceContainer = Color(0xFF211F26),
    surfaceContainerHigh = Color(0xFF2B2930),
    surfaceContainerHighest = Color(0xFF36343B),
)

/** Softly rounded Material 3 Expressive shape scale (zero sharp corners). */
val MaterialYouShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

private fun hslToColor(h: Float, s: Float, l: Float): Color {
    val hue = ((h % 360f) + 360f) % 360f
    val sat = s.coerceIn(0f, 1f)
    val lig = l.coerceIn(0f, 1f)
    val c = (1f - kotlin.math.abs(2f * lig - 1f)) * sat
    val x = c * (1f - kotlin.math.abs((hue / 60f) % 2f - 1f))
    val m = lig - c / 2f
    val (r1, g1, b1) = when {
        hue < 60f -> Triple(c, x, 0f)
        hue < 120f -> Triple(x, c, 0f)
        hue < 180f -> Triple(0f, c, x)
        hue < 240f -> Triple(0f, x, c)
        hue < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return Color(r1 + m, g1 + m, b1 + m, 1f)
}

private fun colorToHueSat(c: Color): Pair<Float, Float> {
    val maxC = maxOf(c.red, c.green, c.blue)
    val minC = minOf(c.red, c.green, c.blue)
    val delta = maxC - minC
    val l = (maxC + minC) * 0.5f
    val s = if (delta < 0.0001f) 0f else delta / (1f - kotlin.math.abs(2f * l - 1f)).coerceAtLeast(0.0001f)
    val h = when {
        delta < 0.0001f -> 265f
        maxC == c.red -> 60f * (((c.green - c.blue) / delta) % 6f)
        maxC == c.green -> 60f * (((c.blue - c.red) / delta) + 2f)
        else -> 60f * (((c.red - c.green) / delta) + 4f)
    }
    return ((h + 360f) % 360f) to s.coerceIn(0.18f, 0.95f)
}

private fun parseAccentHex(hex: String): Color =
    MaterialAccentPresets.firstOrNull { it.hex.equals(hex, ignoreCase = true) }?.color
        ?: runCatching {
            val clean = hex.trim().removePrefix("#")
            Color(android.graphics.Color.parseColor("#$clean"))
        }.getOrDefault(MaterialAccentPresets.first().color)

/**
 * Generates an accessible Material 3 Expressive dark ColorScheme from a single seed color.
 */
fun generateMaterialYouDarkScheme(
    seedColor: Color,
    style: MaterialPaletteStyle,
    amoled: Boolean,
): ColorScheme {
    val (hue, rawSat) = colorToHueSat(seedColor)
    val satMult = when (style) {
        MaterialPaletteStyle.TONAL -> 0.85f
        MaterialPaletteStyle.VIBRANT -> 1.18f
        MaterialPaletteStyle.EXPRESSIVE -> 1.08f
    }
    val secHueShift = when (style) {
        MaterialPaletteStyle.TONAL -> 8f
        MaterialPaletteStyle.VIBRANT -> 16f
        MaterialPaletteStyle.EXPRESSIVE -> 48f
    }
    val tertHueShift = when (style) {
        MaterialPaletteStyle.TONAL -> 60f
        MaterialPaletteStyle.VIBRANT -> -36f
        MaterialPaletteStyle.EXPRESSIVE -> 125f
    }
    val neuSat = when (style) {
        MaterialPaletteStyle.TONAL -> 0.14f
        MaterialPaletteStyle.VIBRANT -> 0.20f
        MaterialPaletteStyle.EXPRESSIVE -> 0.17f
    }
    val pSat = (rawSat * satMult).coerceIn(0.32f, 0.94f)
    val sSat = (pSat * 0.48f).coerceIn(0.18f, 0.56f)
    val tSat = (pSat * 0.64f).coerceIn(0.28f, 0.72f)
    val bg = if (amoled) Color.Black else hslToColor(hue, neuSat, 0.08f)

    return darkColorScheme(
        primary = hslToColor(hue, pSat, 0.82f),
        onPrimary = hslToColor(hue, pSat, 0.20f),
        primaryContainer = hslToColor(hue, (pSat * 0.82f).coerceIn(0.28f, 0.85f), 0.32f),
        onPrimaryContainer = hslToColor(hue, (pSat * 0.90f).coerceIn(0.30f, 0.95f), 0.92f),
        inversePrimary = hslToColor(hue, pSat, 0.44f),
        secondary = hslToColor(hue + secHueShift, sSat, 0.80f),
        onSecondary = hslToColor(hue + secHueShift, sSat, 0.20f),
        secondaryContainer = hslToColor(hue + secHueShift, sSat * 0.86f, 0.28f),
        onSecondaryContainer = hslToColor(hue + secHueShift, sSat, 0.91f),
        tertiary = hslToColor(hue + tertHueShift, tSat, 0.81f),
        onTertiary = hslToColor(hue + tertHueShift, tSat, 0.20f),
        tertiaryContainer = hslToColor(hue + tertHueShift, tSat * 0.82f, 0.30f),
        onTertiaryContainer = hslToColor(hue + tertHueShift, tSat, 0.92f),
        background = bg,
        onBackground = hslToColor(hue, 0.14f, 0.91f),
        surface = bg,
        onSurface = hslToColor(hue, 0.14f, 0.91f),
        surfaceVariant = hslToColor(hue, neuSat * 1.15f, 0.29f),
        onSurfaceVariant = hslToColor(hue, 0.14f, 0.78f),
        surfaceTint = hslToColor(hue, pSat, 0.82f),
        inverseSurface = hslToColor(hue, 0.12f, 0.90f),
        inverseOnSurface = hslToColor(hue, neuSat, 0.20f),
        error = Color(0xFFF2B8B5),
        onError = Color(0xFF601410),
        errorContainer = Color(0xFF8C1D18),
        onErrorContainer = Color(0xFFF9DEDC),
        outline = hslToColor(hue, 0.12f, 0.56f),
        outlineVariant = hslToColor(hue, neuSat * 1.2f, 0.28f),
        scrim = Color.Black,
        surfaceBright = hslToColor(hue, neuSat, 0.23f),
        surfaceDim = bg,
        surfaceContainerLowest = if (amoled) Color.Black else hslToColor(hue, neuSat, 0.06f),
        surfaceContainerLow = if (amoled) hslToColor(hue, neuSat * 0.7f, 0.07f) else hslToColor(hue, neuSat, 0.11f),
        surfaceContainer = if (amoled) hslToColor(hue, neuSat * 0.8f, 0.09f) else hslToColor(hue, neuSat, 0.135f),
        surfaceContainerHigh = if (amoled) hslToColor(hue, neuSat * 0.9f, 0.125f) else hslToColor(hue, neuSat, 0.17f),
        surfaceContainerHighest = if (amoled) hslToColor(hue, neuSat, 0.165f) else hslToColor(hue, neuSat, 0.215f),
    )
}

fun resolveMaterialYouDarkScheme(
    context: Context,
    useDynamic: Boolean,
    accentHex: String,
    style: MaterialPaletteStyle,
    amoled: Boolean,
): ColorScheme {
    val base = if (useDynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        runCatching { dynamicDarkColorScheme(context) }
            .getOrElse { generateMaterialYouDarkScheme(parseAccentHex(accentHex), style, amoled) }
    } else {
        generateMaterialYouDarkScheme(parseAccentHex(accentHex), style, amoled)
    }
    return if (amoled) {
        base.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceDim = Color.Black,
            surfaceContainerLowest = Color.Black,
        )
    } else {
        base
    }
}

@Composable
fun rememberMaterialYouColorScheme(): ColorScheme {
    val context = LocalContext.current
    val useDynamic by AppSettings.materialUseDynamic.collectAsStateWithLifecycle()
    val accentHex by AppSettings.materialAccentHex.collectAsStateWithLifecycle()
    val styleKey by AppSettings.materialPaletteStyle.collectAsStateWithLifecycle()
    val amoled by AppSettings.materialAmoledDark.collectAsStateWithLifecycle()
    val style = remember(styleKey) { MaterialPaletteStyle.fromKey(styleKey) }
    return remember(context, useDynamic, accentHex, style, amoled) {
        resolveMaterialYouDarkScheme(context, useDynamic, accentHex, style, amoled)
    }
}
