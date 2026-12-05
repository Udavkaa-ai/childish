package ru.udavkaa.familycircle.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Cream = Color(0xFFFFF9F2)
val Coral = Color(0xFFEF6B52)
val DeepTeal = Color(0xFF2F7D6D)
val WarmText = Color(0xFF3D302B)
val SparkYellow = Color(0xFFF7C95C)
val SoftCoral = Color(0xFFF8DFD3)
val SoftTeal = Color(0xFFE2F0E9)
val SoftLavender = Color(0xFFEDE4F6)
val SoftPink = Color(0xFFF8DFE7)

private val palette = lightColorScheme(
    primary = Coral,
    onPrimary = Color.White,
    secondary = DeepTeal,
    onSecondary = Color.White,
    tertiary = SparkYellow,
    background = Cream,
    onBackground = WarmText,
    surface = Color.White,
    onSurface = WarmText,
    surfaceVariant = Color(0xFFF4ECE3),
    onSurfaceVariant = Color(0xFF76655C),
    outline = Color(0xFFDCCFC2)
)

@Composable
fun FamilyCircleTheme(content: @Composable () -> Unit) {
    isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = palette,
        content = content
    )
}
