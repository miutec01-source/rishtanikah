package com.rishtanikah.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

val GreenPrimary = Color(0xFF176B45)
val GreenSecondary = Color(0xFFE8F5EE)
val BackgroundColor = Color(0xFFF6F8F6)

private val LightColorScheme = lightColorScheme(
    primary = GreenPrimary,
    secondary = GreenSecondary,
    background = BackgroundColor,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = GreenPrimary,
    onBackground = Color.Black,
    onSurface = Color.Black
)

@Composable
fun RishtaNikahTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                content()
            }
        }
    )
}
