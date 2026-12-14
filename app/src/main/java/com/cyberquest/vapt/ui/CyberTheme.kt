package com.cyberquest.vapt.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class CyberPalette(
    val background: Color,
    val backgroundAlt: Color,
    val card: Color,
    val elevated: Color,
    val primary: Color,
    val violet: Color,
    val neon: Color,
    val cyan: Color,
    val blue: Color,
    val pink: Color,
    val text: Color,
    val secondaryText: Color,
    val muted: Color,
    val border: Color,
    val success: Color
)

private val Night = CyberPalette(
    background = Color(0xFF030207),
    backgroundAlt = Color(0xFF080511),
    card = Color(0xFF100A1C),
    elevated = Color(0xFF171025),
    primary = Color(0xFF8B27F5),
    violet = Color(0xFFB44CFF),
    neon = Color(0xFFD15CFF),
    cyan = Color(0xFF35DDF5),
    blue = Color(0xFF4268FF),
    pink = Color(0xFFED4BFF),
    text = Color.White,
    secondaryText = Color(0xFFA8A0B8),
    muted = Color(0xFF716A7E),
    border = Color(0x478E39C5),
    success = Color(0xFF6EE7B7)
)

private val Day = CyberPalette(
    background = Color(0xFFF7F4FB),
    backgroundAlt = Color(0xFFF0EAF8),
    card = Color.White,
    elevated = Color(0xFFF2ECFA),
    primary = Color(0xFF7624D3),
    violet = Color(0xFF8F3FE0),
    neon = Color(0xFF9C35C6),
    cyan = Color(0xFF008DA3),
    blue = Color(0xFF4167C8),
    pink = Color(0xFFB638C3),
    text = Color(0xFF211729),
    secondaryText = Color(0xFF62556F),
    muted = Color(0xFF887D91),
    border = Color(0x338B27F5),
    success = Color(0xFF147D5A)
)

val LocalCyberPalette = staticCompositionLocalOf { Night }

@Composable
fun CyberQuestTheme(dark: Boolean, content: @Composable () -> Unit) {
    val palette = if (dark) Night else Day
    val scheme = if (dark) {
        darkColorScheme(
            primary = palette.primary,
            secondary = palette.violet,
            tertiary = palette.pink,
            background = palette.background,
            surface = palette.card,
            surfaceVariant = palette.elevated,
            onPrimary = Color.White,
            onBackground = palette.text,
            onSurface = palette.text,
            outline = palette.border
        )
    } else {
        lightColorScheme(
            primary = palette.primary,
            secondary = palette.violet,
            tertiary = palette.pink,
            background = palette.background,
            surface = palette.card,
            surfaceVariant = palette.elevated,
            onPrimary = Color.White,
            onBackground = palette.text,
            onSurface = palette.text,
            outline = palette.border
        )
    }
    CompositionLocalProvider(LocalCyberPalette provides palette) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
