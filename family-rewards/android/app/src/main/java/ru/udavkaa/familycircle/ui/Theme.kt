package ru.udavka.familycircle.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

val Cream = Color(0xFFFFF8ED)
val Coral = Color(0xFFFF6B57)
val DeepTeal = Color(0xFF168A78)
val WarmText = Color(0xFF3D302B)
val SparkYellow = Color(0xFFFFCE45)
val SoftCoral = Color(0xFFFFE1D2)
val SoftTeal = Color(0xFFDDF5E9)
val SoftLavender = Color(0xFFEEE4FF)
val SoftPink = Color(0xFFFFE0ED)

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
    surfaceVariant = Color(0xFFFFF0DE),
    onSurfaceVariant = Color(0xFF76655C),
    outline = Color(0xFFE4D3C2)
)

@Composable
fun FamilyCircleTheme(fontScale: Float = 1.12f, content: @Composable () -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(density.density, density.fontScale * fontScale.coerceIn(0.95f, 1.35f))
    ) {
        MaterialTheme(colorScheme = palette, content = content)
    }
}
