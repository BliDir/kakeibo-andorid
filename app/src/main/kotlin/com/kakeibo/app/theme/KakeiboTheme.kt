package com.kakeibo.app.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class KakeiboColors(
    val background: Color,
    val surface: Color,
    val text: Color,
    val secondaryText: Color,
    val accent: Color,
    val destructive: Color,
)

val LocalKakeiboColors: ProvidableCompositionLocal<KakeiboColors> =
    staticCompositionLocalOf { Light }

private val Light = KakeiboColors(
    background = Color(0xFFFAFAFA),
    surface = Color.White,
    text = Color(0xFF1A1A1A),
    secondaryText = Color(0xFF666666),
    accent = Color(0xFF4F46E5),
    destructive = Color(0xFFDC2626),
)

private val Dark = KakeiboColors(
    background = Color(0xFF0F0F0F),
    surface = Color(0xFF1A1A1A),
    text = Color.White,
    secondaryText = Color(0xFFA8A8A8),
    accent = Color(0xFF818CF8),
    destructive = Color(0xFFF87171),
)

@Composable
fun KakeiboColorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) Dark else Light
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            background = colors.background,
            surface = colors.surface,
            onSurface = colors.text,
            primary = colors.accent,
            onPrimary = Color.White,
            error = colors.destructive,
            onError = Color.White,
        )
    } else {
        lightColorScheme(
            background = colors.background,
            surface = colors.surface,
            onSurface = colors.text,
            primary = colors.accent,
            onPrimary = Color.White,
            error = colors.destructive,
            onError = Color.White,
        )
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = KakeiboTypography
    ) {
        CompositionLocalProvider(LocalKakeiboColors provides colors) {
            content()
        }
    }
}

@Composable
fun KakeiboColors.current(): KakeiboColors = LocalKakeiboColors.current
