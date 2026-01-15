package com.example.appcontacts.view.Theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
// Palette de couleurs Samsung One UI
private val SamsungPurple = Color(0xFF8A2BE2)
private val SamsungPurpleDark = Color(0xFF6200EE)
private val SamsungGray = Color(0xFFF5F5F5)
private val SamsungGrayDark = Color(0xFF121212)
private val SamsungWhite = Color(0xFFFFFFFF)
private val SamsungBlack = Color(0xFF000000)
private val SamsungError = Color(0xFFFF3B30)

private val DarkColorScheme = darkColorScheme(
    primary = SamsungPurple,
    secondary = SamsungPurpleDark,
    background = SamsungGrayDark,
    surface = Color(0xFF1E1E1E),
    error = SamsungError
)

private val LightColorScheme = lightColorScheme(
    primary = SamsungPurple,
    secondary = SamsungPurpleDark,
    background = SamsungGray,
    surface = SamsungWhite,
    error = SamsungError
)

@Composable
fun SamsungContactsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(),
        shapes = Shapes(
            extraSmall = RoundedCornerShape(4.dp),
            small = RoundedCornerShape(8.dp),
            medium = RoundedCornerShape(12.dp),
            large = RoundedCornerShape(16.dp),
            extraLarge = RoundedCornerShape(24.dp)
        ),
        content = content
    )
}

// Extension pour utiliser dp (pour les étudiants)
