package com.music.bitchord.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * True when the user selects the Android 12+ Material You / Material 3 Expressive
 * theme ([ThemeMode.MATERIAL]). Read by both sharedUi tab screens and Android chrome
 * so Liquid Glass stays disabled and tonal M3 surfaces, chips, and shapes take over.
 */
val LocalMaterialUiEnabled = staticCompositionLocalOf { false }
