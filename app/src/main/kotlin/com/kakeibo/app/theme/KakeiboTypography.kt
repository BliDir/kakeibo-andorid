package com.kakeibo.app.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object KakeiboTextStyles {
    val display = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
    )
    val title = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
    )
    val headline = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
    )
    val body = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
    )
    val label = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
    )
    val amount = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Normal,
        fontSize = 18.sp,
    ).plus(SpanStyle(fontFeatureSettings = "tnum"))
}

val KakeiboTypography: Typography = Typography(
    displayLarge = KakeiboTextStyles.display,
    displayMedium = KakeiboTextStyles.display,
    displaySmall = KakeiboTextStyles.display,
    headlineLarge = KakeiboTextStyles.headline,
    headlineMedium = KakeiboTextStyles.headline,
    headlineSmall = KakeiboTextStyles.headline,
    titleLarge = KakeiboTextStyles.title,
    titleMedium = KakeiboTextStyles.title,
    titleSmall = KakeiboTextStyles.title,
    bodyLarge = KakeiboTextStyles.body,
    bodyMedium = KakeiboTextStyles.body,
    bodySmall = KakeiboTextStyles.body,
    labelLarge = KakeiboTextStyles.label,
    labelMedium = KakeiboTextStyles.label,
    labelSmall = KakeiboTextStyles.label,
)
