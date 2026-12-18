package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage

val LocalAppLanguage = compositionLocalOf { AppLanguage.ARABIC }

fun localize(language: AppLanguage, arabic: String, english: String): String {
    return if (language == AppLanguage.ENGLISH) english else arabic
}

@Composable
fun tr(arabic: String, english: String): String {
    return localize(LocalAppLanguage.current, arabic, english)
}

private val DarkColorScheme = darkColorScheme(
    primary = NightEmerald,
    onPrimary = NightEmeraldOn,
    primaryContainer = NightEmeraldContainer,
    onPrimaryContainer = NightEmeraldOnContainer,
    secondary = NightGold,
    onSecondary = NightGoldOn,
    secondaryContainer = NightGoldContainer,
    onSecondaryContainer = NightGoldOnContainer,
    tertiary = NightCrimson,
    onTertiary = NightCrimsonOn,
    tertiaryContainer = NightCrimsonContainer,
    onTertiaryContainer = NightCrimsonOnContainer,
    background = DamascusNightBg,
    onBackground = WarmParchmentText,
    surface = DeepWalnutSurface,
    onSurface = WarmParchmentText,
    surfaceVariant = DarkAblaqSurface,
    onSurfaceVariant = MutedSandText,
    outline = DarkTravertineOutline,
    outlineVariant = DarkTravertineSubtle
)

private val LightColorScheme = lightColorScheme(
    primary = DamasceneEmerald,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = JasmineMint,
    onPrimaryContainer = DamasceneEmeraldDark,
    secondary = BrassGold,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    secondaryContainer = BrassGoldLight,
    onSecondaryContainer = BrassGoldDark,
    tertiary = PomegranateCrimson,
    onTertiary = androidx.compose.ui.graphics.Color.White,
    tertiaryContainer = PomegranateWash,
    onTertiaryContainer = PomegranateDark,
    background = ParchmentCream,
    onBackground = BasaltCharcoal,
    surface = WarmIvory,
    onSurface = BasaltCharcoal,
    surfaceVariant = AblaqLimestone,
    onSurfaceVariant = WarmStoneText,
    outline = TravertineOutline,
    outlineVariant = TravertineSubtle
)

val RafeeqiShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

@Composable
fun RafeeqiTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    appLanguage: AppLanguage = AppLanguage.ARABIC,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val direction = if (appLanguage == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalLayoutDirection provides direction,
        LocalAppLanguage provides appLanguage
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RafeeqiTypography,
            shapes = RafeeqiShapes,
            content = content
        )
    }
}
