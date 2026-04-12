package com.example.chinesecalendar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Red500 = Color(0xFFE53935)
val Red700 = Color(0xFFC62828)
val RedLight = Color(0xFFFFEBEE)
val Blue500 = Color(0xFF1E88E5)
val GreenDark = Color(0xFF2E7D32)
val OrangeAccent = Color(0xFFFF6F00)
val GrayText = Color(0xFF757575)
val GrayLight = Color(0xFFF5F5F5)
val GoldAccent = Color(0xFFFFB300)

private val LightColorScheme = lightColorScheme(
    primary = Red700,
    secondary = Blue500,
    tertiary = GoldAccent,
    background = Color.White,
    surface = Color.White,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF212121),
    onSurface = Color(0xFF212121),
)

@Composable
fun ChineseCalendarTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        content = content
    )
}
