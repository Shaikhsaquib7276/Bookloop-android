package com.bookloop.app.ui.theme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
private val BookLoopColors = lightColorScheme(
    primary = Color(0xFF1769AA), onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E9FF), secondary = Color(0xFF365F83),
    background = Color(0xFFF6F8FC), surface = Color.White, onSurface = Color(0xFF17212B)
)
@Composable
fun BookLoopTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = BookLoopColors, content = content)
}
