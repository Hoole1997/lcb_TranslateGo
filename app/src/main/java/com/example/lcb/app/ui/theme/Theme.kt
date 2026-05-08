package com.example.lcb.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf

// —— Material 3 颜色方案：把 Figma 主色映射到 ColorScheme 的语义槽位 ——

private val LightColorScheme = lightColorScheme(
    primary = TranslateGoColors.Primary,
    onPrimary = TranslateGoColors.Background,
    primaryContainer = TranslateGoColors.PrimaryLight,
    onPrimaryContainer = TranslateGoColors.Primary,

    secondary = TranslateGoColors.Primary,
    onSecondary = TranslateGoColors.Background,

    background = TranslateGoColors.Background,
    onBackground = TranslateGoColors.TextPrimary,

    surface = TranslateGoColors.Surface,
    onSurface = TranslateGoColors.TextPrimary,
    surfaceVariant = TranslateGoColors.SurfaceVariant,
    onSurfaceVariant = TranslateGoColors.TextSecondary,

    outline = TranslateGoColors.Divider,
    outlineVariant = TranslateGoColors.DividerLight,

    error = TranslateGoColors.DangerRed,
    onError = TranslateGoColors.Background,

    scrim = TranslateGoColors.Scrim,
)

private val DarkColorScheme = darkColorScheme(
    primary = TranslateGoColorsDark.Primary,
    onPrimary = TranslateGoColorsDark.Background,
    primaryContainer = TranslateGoColorsDark.PrimaryLight,
    onPrimaryContainer = TranslateGoColorsDark.Primary,

    secondary = TranslateGoColorsDark.Primary,
    onSecondary = TranslateGoColorsDark.Background,

    background = TranslateGoColorsDark.Background,
    onBackground = TranslateGoColorsDark.TextPrimary,

    surface = TranslateGoColorsDark.Surface,
    onSurface = TranslateGoColorsDark.TextPrimary,
    surfaceVariant = TranslateGoColorsDark.SurfaceVariant,
    onSurfaceVariant = TranslateGoColorsDark.TextSecondary,

    outline = TranslateGoColorsDark.Divider,
    outlineVariant = TranslateGoColorsDark.DividerLight,

    error = TranslateGoColorsDark.DangerRed,
    onError = TranslateGoColorsDark.Background,

    scrim = TranslateGoColorsDark.Scrim,
)

/**
 * 业务专属调色板（不在 Material 体系内的私有色，例如收藏星色、删除红、占位符灰）。
 *
 * 通过 [CompositionLocalProvider] 暴露：
 *   `val palette = LocalTranslateGoPalette.current`
 *   `Icon(tint = palette.favoriteStar, ...)`
 */
data class TranslateGoPalette(
    val textPrimary: androidx.compose.ui.graphics.Color,
    val textSecondary: androidx.compose.ui.graphics.Color,
    val textPlaceholder: androidx.compose.ui.graphics.Color,
    val divider: androidx.compose.ui.graphics.Color,
    val primaryLight: androidx.compose.ui.graphics.Color,
    val favoriteStar: androidx.compose.ui.graphics.Color,
    val dangerRed: androidx.compose.ui.graphics.Color,
    val translatedText: androidx.compose.ui.graphics.Color,
)

private val LightPalette = TranslateGoPalette(
    textPrimary = TranslateGoColors.TextPrimary,
    textSecondary = TranslateGoColors.TextSecondary,
    textPlaceholder = TranslateGoColors.TextPlaceholder,
    divider = TranslateGoColors.Divider,
    primaryLight = TranslateGoColors.PrimaryLight,
    favoriteStar = TranslateGoColors.FavoriteStar,
    dangerRed = TranslateGoColors.DangerRed,
    translatedText = TranslateGoColors.Primary,
)

private val DarkPalette = TranslateGoPalette(
    textPrimary = TranslateGoColorsDark.TextPrimary,
    textSecondary = TranslateGoColorsDark.TextSecondary,
    textPlaceholder = TranslateGoColorsDark.TextPlaceholder,
    divider = TranslateGoColorsDark.Divider,
    primaryLight = TranslateGoColorsDark.PrimaryLight,
    favoriteStar = TranslateGoColorsDark.FavoriteStar,
    dangerRed = TranslateGoColorsDark.DangerRed,
    translatedText = TranslateGoColorsDark.Primary,
)

val LocalTranslateGoPalette = staticCompositionLocalOf { LightPalette }

/**
 * App 全局主题包装。所有 Compose 屏幕都应该被它包住。
 */
@Composable
fun TranslateGoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val palette = if (darkTheme) DarkPalette else LightPalette

    CompositionLocalProvider(LocalTranslateGoPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = TranslateGoTypography,
            shapes = TranslateGoShapes,
            content = content,
        )
    }
}
