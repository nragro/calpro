package com.bengalbytes.calpro.design

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.bengalbytes.calpro.datastore.ThemeMode

private val GraphiteColorScheme = darkColorScheme(
    primary = BrandMint,
    onPrimary = BrandInk,
    secondary = BrandMint,
    onSecondary = BrandInk,
    background = BrandInk,
    onBackground = BrandPaper,
    surface = BrandSlate,
    onSurface = BrandPaper,
    surfaceVariant = Color(0xFF26354A),
    onSurfaceVariant = Color(0xFF94A3B8),
    error = BrandRed
)

private val PaperColorScheme = lightColorScheme(
    primary = BrandInk,
    onPrimary = Color.White,
    secondary = BrandMint,
    onSecondary = BrandInk,
    background = BrandPaper,
    onBackground = BrandInk,
    surface = Color.White,
    onSurface = BrandInk,
    surfaceVariant = Color(0xFFE2E8F0),
    onSurfaceVariant = Color(0xFF64748B),
    error = BrandRed
)

private val MintColorScheme = darkColorScheme(
    primary = BrandMint,
    onPrimary = Color(0xFF062217),
    secondary = BrandMint,
    onSecondary = Color(0xFF062217),
    background = Color(0xFF062217),
    onBackground = Color(0xFFE6FFF5),
    surface = Color(0xFF0F3827),
    onSurface = Color(0xFFE6FFF5),
    surfaceVariant = Color(0xFF174D37),
    onSurfaceVariant = Color(0xFFA3E6CA),
    error = BrandRed
)

private val TerminalColorScheme = darkColorScheme(
    primary = TerminalGreen,
    onPrimary = TerminalBackground,
    secondary = TerminalGreen,
    onSecondary = TerminalBackground,
    background = TerminalBackground,
    onBackground = TerminalGreen,
    surface = TerminalSurface,
    onSurface = TerminalGreen,
    surfaceVariant = Color(0xFF1C3328),
    onSurfaceVariant = Color(0xFF00CC52),
    error = BrandRed
)

private val MidnightColorScheme = darkColorScheme(
    primary = BrandMint,
    onPrimary = Color.Black,
    secondary = BrandMint,
    onSecondary = Color.Black,
    background = MidnightBackground,
    onBackground = Color.White,
    surface = MidnightSurface,
    onSurface = Color.White,
    surfaceVariant = Color(0xFF222222),
    onSurfaceVariant = Color(0xFFAAAAAA),
    error = BrandRed
)

@Composable
fun CalProTheme(
    themeMode: ThemeMode = ThemeMode.GRAPHITE,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when (themeMode) {
        ThemeMode.GRAPHITE -> GraphiteColorScheme
        ThemeMode.PAPER -> PaperColorScheme
        ThemeMode.MINT -> MintColorScheme
        ThemeMode.TERMINAL -> TerminalColorScheme
        ThemeMode.MIDNIGHT -> MidnightColorScheme
        ThemeMode.DYNAMIC -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else {
                if (darkTheme) GraphiteColorScheme else PaperColorScheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

// Typography with Tabular Figures (tnum)
val Typography = Typography()
