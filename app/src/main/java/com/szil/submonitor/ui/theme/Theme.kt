package com.szil.submonitor.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Light scheme — warm stone paper, amber ink
private val LightColorScheme = lightColorScheme(
    primary = Color(0xFFF59E0B),           // Amber 500
    onPrimary = Color(0xFF1F2937),         // Gray 800 (near-black text on amber)
    primaryContainer = Color(0xFFFDE68A),  // Amber 200
    onPrimaryContainer = Color(0xFF78350F),// Amber 900
    secondary = Color(0xFF78716C),         // Stone 500
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE7E5E4),// Stone 200
    onSecondaryContainer = Color(0xFF44403C),// Stone 700
    tertiary = Color(0xFF57534E),          // Stone 600
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD6D3D1), // Stone 300
    onTertiaryContainer = Color(0xFF292524),// Stone 800
    background = Color(0xFFFAFAF9),        // Stone 50
    onBackground = Color(0xFF1C1917),      // Stone 900
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1C1917),
    surfaceVariant = Color(0xFFF5F5F4),    // Stone 100
    onSurfaceVariant = Color(0xFF57534E),
    outline = Color(0xFFA8A29E),           // Stone 400
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B)
)

// Dark scheme — charcoal workshop, glowing amber
private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFFBBF24),           // Amber 400 (slightly lighter for dark)
    onPrimary = Color(0xFF1F2937),
    primaryContainer = Color(0xFFB45309),  // Amber 700
    onPrimaryContainer = Color(0xFFFEF3C7),// Amber 100
    secondary = Color(0xFFA8A29E),         // Stone 400
    onSecondary = Color(0xFF1C1917),
    secondaryContainer = Color(0xFF44403C),// Stone 700
    onSecondaryContainer = Color(0xFFE7E5E4),
    tertiary = Color(0xFFD6D3D1),          // Stone 300
    onTertiary = Color(0xFF1C1917),
    tertiaryContainer = Color(0xFF57534E), // Stone 600
    onTertiaryContainer = Color(0xFFF5F5F4),
    background = Color(0xFF111827),        // Gray 900 (charcoal)
    onBackground = Color(0xFFF5F5F4),      // Stone 100
    surface = Color(0xFF1F2937),           // Gray 800
    onSurface = Color(0xFFFAFAF9),
    surfaceVariant = Color(0xFF374151),    // Gray 700
    onSurfaceVariant = Color(0xFFD6D3D1),
    outline = Color(0xFF57534E),
    error = Color(0xFFEF4444),
    onError = Color(0xFF1F2937),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

@Composable
fun SubMonitorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,         // Disabled by default — brand colors are intentional
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}