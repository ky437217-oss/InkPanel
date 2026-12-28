package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

@Immutable
data class InkPanelExtendedColors(
    val gold: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val freeGreen: Color,
    val freeGreenContainer: Color,
    val onFreeGreenContainer: Color,
    val outlineSubtle: Color,
    val infoBlue: Color,
    val infoBlueContainer: Color,
    val isDark: Boolean
)

val LocalInkPanelColors = staticCompositionLocalOf {
    InkPanelExtendedColors(
        gold = FoilGold,
        goldContainer = FoilGoldContainer,
        onGoldContainer = OnFoilGoldContainer,
        freeGreen = EmeraldFree,
        freeGreenContainer = EmeraldFreeContainer,
        onFreeGreenContainer = OnEmeraldFreeContainer,
        outlineSubtle = PaperOutlineSubtle,
        infoBlue = CobaltInfo,
        infoBlueContainer = CobaltInfoContainer,
        isDark = false
    )
}

private val LightColorScheme = lightColorScheme(
    primary = ComicVermilion,
    onPrimary = Color.White,
    primaryContainer = ComicVermilionContainer,
    onPrimaryContainer = OnComicVermilionContainer,
    secondary = InkCharcoal,
    onSecondary = Color.White,
    secondaryContainer = PaperSurfaceVariant,
    onSecondaryContainer = InkBlack,
    tertiary = FoilGold,
    onTertiary = InkBlack,
    tertiaryContainer = FoilGoldContainer,
    onTertiaryContainer = OnFoilGoldContainer,
    background = PaperBackground,
    onBackground = InkBlack,
    surface = PaperSurface,
    onSurface = InkBlack,
    surfaceVariant = PaperSurfaceVariant,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = PaperSurfaceLow,
    surfaceContainer = PaperSurfaceVariant,
    surfaceContainerHigh = Color(0xFFE7DFD0),
    surfaceContainerHighest = Color(0xFFDFD6C5),
    outline = PaperOutline,
    outlineVariant = PaperOutlineSubtle,
    error = ComicVermilion,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkVermilion,
    onPrimary = InkBlack,
    primaryContainer = DarkVermilionContainer,
    onPrimaryContainer = OnDarkVermilionContainer,
    secondary = CreamInk,
    onSecondary = ObsidianBackground,
    secondaryContainer = ObsidianSurfaceVariant,
    onSecondaryContainer = CreamInk,
    tertiary = DarkGold,
    onTertiary = InkBlack,
    tertiaryContainer = DarkGoldContainer,
    onTertiaryContainer = DarkGold,
    background = ObsidianBackground,
    onBackground = CreamInk,
    surface = ObsidianSurface,
    onSurface = CreamInk,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = CreamMuted,
    surfaceContainerLowest = Color(0xFF0B0C10),
    surfaceContainerLow = ObsidianSurfaceLow,
    surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceVariant,
    surfaceContainerHighest = Color(0xFF2B2F3E),
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineSubtle,
    error = DarkVermilion,
    onError = InkBlack
)

val InkPanelShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Paper Light"),
    DARK("Obsidian Dark")
}

@Composable
fun InkPanelTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
    val extendedColors = if (isDark) {
        InkPanelExtendedColors(
            gold = DarkGold,
            goldContainer = DarkGoldContainer,
            onGoldContainer = DarkGold,
            freeGreen = DarkEmerald,
            freeGreenContainer = DarkEmeraldContainer,
            onFreeGreenContainer = DarkEmerald,
            outlineSubtle = ObsidianOutlineSubtle,
            infoBlue = Color(0xFF7BB1F5),
            infoBlueContainer = Color(0xFF152942),
            isDark = true
        )
    } else {
        InkPanelExtendedColors(
            gold = FoilGold,
            goldContainer = FoilGoldContainer,
            onGoldContainer = OnFoilGoldContainer,
            freeGreen = EmeraldFree,
            freeGreenContainer = EmeraldFreeContainer,
            onFreeGreenContainer = OnEmeraldFreeContainer,
            outlineSubtle = PaperOutlineSubtle,
            infoBlue = CobaltInfo,
            infoBlueContainer = CobaltInfoContainer,
            isDark = false
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    CompositionLocalProvider(LocalInkPanelColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = InkPanelTypography,
            shapes = InkPanelShapes,
            content = content
        )
    }
}
