package com.selah.bible.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.selah.bible.domain.model.ReadingFont

private val SelahDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = Color(0xFF1A140A),
    primaryContainer = Color(0x33E9C788),
    onPrimaryContainer = ChampagneGoldSoft,
    secondary = TwilightIndigo,
    onSecondary = Color(0xFF0A1020),
    tertiary = SanctuaryTeal,
    background = ObsidianDeep,
    onBackground = IvoryText,
    surface = ObsidianMid,
    onSurface = IvoryText,
    surfaceVariant = Color(0x22FFFFFF),
    onSurfaceVariant = DarkSecondaryText,
    outline = Color(0x33FFFFFF),
    outlineVariant = Color(0x18FFFFFF),
    error = RoseErrorDark,
    onError = Color(0xFF2B0E0E)
)

private val SelahLightColorScheme = lightColorScheme(
    primary = BurnishedGold,
    onPrimary = Color(0xFFFDFBF6),
    primaryContainer = Color(0x28966A1F),
    onPrimaryContainer = Color(0xFF5D3E08),
    secondary = Color(0xFF4262A8),
    onSecondary = Color.White,
    tertiary = Color(0xFF2F7F85),
    background = AlabasterTop,
    onBackground = CharcoalInk,
    surface = AlabasterMid,
    onSurface = CharcoalInk,
    surfaceVariant = Color(0x99FFFFFF),
    onSurfaceVariant = LightSecondaryText,
    outline = Color(0x331A1E28),
    outlineVariant = Color(0x181A1E28),
    error = RoseErrorLight,
    onError = Color.White
)

@Composable
fun SelahTheme(
    darkTheme: Boolean,
    readingFont: ReadingFont = ReadingFont.SERIF,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SelahDarkColorScheme else SelahLightColorScheme
    val glassTokens = if (darkTheme) DarkGlassTokens else LightGlassTokens

    CompositionLocalProvider(
        LocalGlassTokens provides glassTokens
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SelahTypography,
            content = content
        )
    }
}

object SelahTheme {
    val glass: GlassTokens
        @Composable
        @ReadOnlyComposable
        get() = LocalGlassTokens.current
}
