package com.music.spotui.ui.theme

import android.app.Activity
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

/**
 * Apffiy's light palette, so the Material components that read the scheme (switches,
 * sliders, dialogs, spinners, text fields, menus) look like the official app: accent
 * Apple Music-inspired red accent, near-white background, crisp black text and soft
 * neutral surfaces, while extension themes can still supply their own colours.
 */
private fun appleMusicColorScheme(accent: Color): ColorScheme {
    if (AppBackground.luminance() < 0.5f) return darkColorScheme(
        primary = accent,
        onPrimary = Color.White,
        primaryContainer = Color(0xFF5C1223),
        onPrimaryContainer = Color(0xFFFFD9E0),
        secondary = Color(0xFFB3B3B8),
        onSecondary = Color.Black,
        secondaryContainer = Color(0xFF2C2C2E),
        onSecondaryContainer = Color.White,
        tertiary = accent,
        onTertiary = Color.White,
        background = AppBackground,
        onBackground = AppText,
        surface = AppBackground,
        onSurface = AppText,
        surfaceVariant = Color(0xFF2C2C2E),
        onSurfaceVariant = AppMuted,
        surfaceTint = Color.Transparent,
        surfaceDim = AppBackground,
        surfaceBright = Color(0xFF3A3A3C),
        surfaceContainerLowest = AppBackground,
        surfaceContainerLow = Color(0xFF1C1C1E),
        surfaceContainer = Color(0xFF242426),
        surfaceContainerHigh = Color(0xFF2C2C2E),
        surfaceContainerHighest = Color(0xFF3A3A3C),
        inverseSurface = Color.White,
        inverseOnSurface = Color.Black,
        inversePrimary = Color(0xFFFFB2BD),
        outline = Color(0xFF727272),
        outlineVariant = Color(0xFF3E3E3E),
        error = Color(0xFFFF453A),
        onError = Color.White,
        scrim = Color.Black,
    )
    return lightColorScheme(
    primary = accent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFE8EC),
    onPrimaryContainer = Color(0xFF8B0018),
    secondary = Color(0xFF6C6C70),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF1F1F4),
    onSecondaryContainer = Color(0xFF1C1C1E),
    tertiary = accent,
    onTertiary = Color.White,
    background = AppBackground,
    onBackground = AppText,
    surface = AppBackground,
    onSurface = AppText,
    surfaceVariant = Color(0xFFF1F1F4),
    onSurfaceVariant = AppMuted,
    surfaceTint = Color.Transparent,
    surfaceDim = AppBackground,
    surfaceBright = Color.White,
    surfaceContainerLowest = AppBackground,
    surfaceContainerLow = Color(0xFFF8F8FA),
    surfaceContainer = Color(0xFFF2F2F5),
    surfaceContainerHigh = Color(0xFFECECF0),
    surfaceContainerHighest = Color(0xFFE5E5EA),
    inverseSurface = Color(0xFF2C2C2E),
    inverseOnSurface = Color.White,
    inversePrimary = Color(0xFFFFB2BD),
    outline = Color(0xFFC7C7CC),
    outlineVariant = Color(0xFFE5E5EA),
    error = Color(0xFFD70015),
    onError = Color.White,
    scrim = Color.Black,
    )
}

@Composable
fun SpotuiTheme(
    content: @Composable () -> Unit
) {
    val energy by app.myspoti.power.EnergySettings.state.collectAsStateWithLifecycle()
    val policy = energy.policy
    androidx.compose.runtime.LaunchedEffect(policy.videoMaxHeight, policy.allowBackgroundLookups) {
        com.music.spotui.video.MusicVideoController.onEnergyPolicyChanged()
    }
    // A new wallpaper recreates the activity: its accent is read again (Material You, see DynamicColorPref).
    val configuration = androidx.compose.ui.platform.LocalConfiguration.current
    androidx.compose.runtime.remember(configuration) { com.music.spotui.data.preferences.DynamicColorPref.refresh() }
    // A clean light palette across native Material controls, dialogs and settings.
    val visualScheme: ColorScheme = appleMusicColorScheme(AppAccent)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // The screen mode: 120 Hz when asked for (and the phone is not hot), 60 with the saver or the heat.
            // Set only when it changes: each change lays the window out again.
            val display = view.display
            val modeId = if (display == null) 0 else {
                val m = display.mode
                app.myspoti.power.DisplayModes.pick(
                    display.supportedModes.map { app.myspoti.power.DisplayModeInfo(it.modeId, it.physicalWidth, it.physicalHeight, it.refreshRate) },
                    app.myspoti.power.DisplayModeInfo(m.modeId, m.physicalWidth, m.physicalHeight, m.refreshRate),
                    policy.displayRefreshCap, policy.preferHighRefresh,
                )
            }
            val attrs = window.attributes
            if (attrs.preferredRefreshRate != policy.displayRefreshCap || attrs.preferredDisplayModeId != modeId) {
                window.attributes = attrs.apply { preferredRefreshRate = policy.displayRefreshCap; preferredDisplayModeId = modeId }
            }
            window.statusBarColor = Color.Transparent.toArgb()
            // Match system-bar icon contrast to the actual page, including extension themes.
            val lightSystemBars = androidx.core.graphics.ColorUtils.calculateLuminance(AppBackground.toArgb()) > 0.5
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = lightSystemBars
            // B19: the navigation bar was left to the system — a white band under the always-dark
            // UI (reported in the modal sheets, where the bar was opaque) with dark icons on it.
            window.navigationBarColor = Color.Transparent.toArgb()
            // Without this Android lays its own translucent scrim on a transparent bar (API 29+),
            // which showed as a differently coloured strip under the full-screen Canvas.
            window.isNavigationBarContrastEnforced = false
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = lightSystemBars
            // Behind the first frame and under overscroll: the palette's page colour.
            window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(AppBackground.toArgb()))
        }
    }

    MaterialTheme(
        colorScheme = visualScheme,
        typography = Typography,
    ) {
        // Bare Text() uses LocalTextStyle, which MaterialTheme does NOT derive
        // from the typography — so provide Montserrat as the global default so
        // every screen picks it up without touching each Text call.
        // An extension's look may make the text a little smaller or larger (ui.styles.text.scale).
        val density = androidx.compose.ui.platform.LocalDensity.current
        val scale = com.music.spotui.extensions.ExtensionLook.textScale
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.ui.platform.LocalDensity provides
                if (scale == 1f) density else androidx.compose.ui.unit.Density(density.density, density.fontScale * scale),
        ) {
            androidx.compose.material3.ProvideTextStyle(
                value = androidx.compose.material3.LocalTextStyle.current.copy(
                    fontFamily = Montserrat,
                    letterSpacing = (-0.2).sp,
                ),
                content = content,
            )
        }
    }
}
